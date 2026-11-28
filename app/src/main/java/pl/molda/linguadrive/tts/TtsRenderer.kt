package pl.molda.linguadrive.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

/**
 * Zamienia tekst na pliki WAV systemowym syntezatorem mowy (offline, za darmo).
 * Każdy fragment jest cache'owany – drugi raz nie trzeba go syntezować.
 */
class TtsRenderer private constructor(private val context: Context) {

    data class Clip(val file: File, val durationMs: Long)

    private val dir = File(context.filesDir, "tts").apply { mkdirs() }
    private val initMutex = Mutex()
    private val synthMutex = Mutex()
    private val pending = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()
    @Volatile private var tts: TextToSpeech? = null

    private val listener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) {}
        override fun onDone(utteranceId: String) { pending[utteranceId]?.complete(true) }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String) { pending[utteranceId]?.complete(false) }

        override fun onError(utteranceId: String, errorCode: Int) { pending[utteranceId]?.complete(false) }
    }

    suspend fun ensureReady(): Boolean = initMutex.withLock {
        if (tts != null) return@withLock true
        val engine = withContext(Dispatchers.Main) { createEngine() } ?: return@withLock false
        engine.setOnUtteranceProgressListener(listener)
        tts = engine
        true
    }

    private suspend fun createEngine(): TextToSpeech? = suspendCancellableCoroutine { cont ->
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            val result = if (status == TextToSpeech.SUCCESS) engine else {
                engine?.shutdown(); null
            }
            if (cont.isActive) cont.resume(result)
        }
    }

    suspend fun isLanguageAvailable(locale: Locale): Boolean {
        if (!ensureReady()) return false
        val engine = tts ?: return false
        return withContext(Dispatchers.Main) { engine.isLanguageAvailable(locale) } >= TextToSpeech.LANG_AVAILABLE
    }

    suspend fun render(text: String, locale: Locale, rate: Float): Clip? {
        val file = File(dir, key(text, locale, rate) + ".wav")
        if (file.length() > WAV_HEADER) return Clip(file, WavInfo.durationMs(file))
        if (!ensureReady()) return null

        return synthMutex.withLock {
            if (file.length() > WAV_HEADER) return@withLock Clip(file, WavInfo.durationMs(file))
            val engine = tts ?: return@withLock null
            val tmp = File(dir, file.nameWithoutExtension + ".part")
            val utteranceId = file.nameWithoutExtension + "-" + System.nanoTime()
            val done = CompletableDeferred<Boolean>()
            pending[utteranceId] = done
            try {
                val queued = withContext(Dispatchers.Main) {
                    if (engine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
                        TextToSpeech.ERROR // brak głosu – nie syntezujemy w złym języku
                    } else {
                        engine.setSpeechRate(rate)
                        engine.synthesizeToFile(text, Bundle(), tmp, utteranceId)
                    }
                }
                if (queued != TextToSpeech.SUCCESS) return@withLock null

                val ok = withTimeoutOrNull(60_000) { done.await() } ?: false
                if (ok && tmp.length() > WAV_HEADER && tmp.renameTo(file)) {
                    Clip(file, WavInfo.durationMs(file))
                } else {
                    tmp.delete(); null
                }
            } finally {
                pending.remove(utteranceId)
            }
        }
    }

    fun clearCache() {
        dir.listFiles()?.forEach { it.delete() }
    }

    private fun key(text: String, locale: Locale, rate: Float): String {
        val digest = MessageDigest.getInstance("SHA-1")
            .digest("${locale.toLanguageTag()}|$rate|$text".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val WAV_HEADER = 44L

        @Volatile private var instance: TtsRenderer? = null

        fun get(context: Context): TtsRenderer =
            instance ?: synchronized(this) {
                instance ?: TtsRenderer(context.applicationContext).also { instance = it }
            }
    }
}

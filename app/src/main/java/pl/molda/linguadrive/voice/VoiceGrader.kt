package pl.molda.linguadrive.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import java.util.Locale

/** Jedno nasłuchiwanie odpowiedzi naraz. Wszystkie metody wołać z wątku głównego. */
class VoiceGrader(context: Context) {

    sealed interface Outcome {
        data class Heard(val texts: List<String>) : Outcome
        object Silence : Outcome
        data class Failed(val code: Int) : Outcome
    }

    enum class Tone { LISTEN, CORRECT, CLOSE, WRONG }

    private val ctx = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var callback: ((Outcome) -> Unit)? = null
    private var pendingStart: Runnable? = null
    private var tones: ToneGenerator? = null

    private val timeout = Runnable {
        runCatching { recognizer?.cancel() }
        deliver(Outcome.Silence)
    }

    private val recognitionListener = object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
            deliver(if (list.isEmpty()) Outcome.Silence else Outcome.Heard(list))
        }

        override fun onError(error: Int) {
            deliver(
                when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> Outcome.Silence
                    else -> Outcome.Failed(error)
                },
            )
        }

        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    fun isAvailable(): Boolean = hasMicPermission() && SpeechRecognizer.isRecognitionAvailable(ctx)

    fun listen(locale: Locale, timeoutMs: Long, startDelayMs: Long, cb: (Outcome) -> Unit) {
        cancel()
        if (!isAvailable()) {
            cb(Outcome.Failed(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))
            return
        }
        callback = cb
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.packageName)
        }
        val start = Runnable {
            pendingStart = null
            val rec = recognizer ?: SpeechRecognizer.createSpeechRecognizer(ctx).also {
                it.setRecognitionListener(recognitionListener)
                recognizer = it
            }
            try {
                rec.startListening(intent)
            } catch (e: Exception) {
                deliver(Outcome.Failed(SpeechRecognizer.ERROR_CLIENT))
            }
        }
        pendingStart = start
        main.postDelayed(start, startDelayMs)
        main.postDelayed(timeout, startDelayMs + timeoutMs)
    }

    fun cancel() {
        pendingStart?.let { main.removeCallbacks(it) }
        pendingStart = null
        main.removeCallbacks(timeout)
        if (callback != null) {
            callback = null
            runCatching { recognizer?.cancel() }
        }
    }

    fun tone(kind: Tone) {
        val gen = tones ?: runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()?.also { tones = it }
        when (kind) {
            Tone.LISTEN -> gen?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            Tone.CORRECT -> gen?.startTone(ToneGenerator.TONE_PROP_ACK, 250)
            Tone.CLOSE -> gen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 250)
            Tone.WRONG -> gen?.startTone(ToneGenerator.TONE_PROP_NACK, 300)
        }
    }

    fun release() {
        cancel()
        runCatching { recognizer?.destroy() }
        recognizer = null
        tones?.release()
        tones = null
    }

    private fun deliver(o: Outcome) {
        main.removeCallbacks(timeout)
        val cb = callback ?: return
        callback = null
        cb(o)
    }

    companion object {
        fun describeError(code: Int): String = when (code) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "brak dostępu do mikrofonu"
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "brak internetu do rozpoznawania mowy"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "rozpoznawanie mowy zajęte"
            SpeechRecognizer.ERROR_AUDIO -> "błąd mikrofonu"
            12, 13 -> "ten język nie jest dostępny w rozpoznawaniu mowy"
            else -> "błąd rozpoznawania ($code)"
        }
    }
}

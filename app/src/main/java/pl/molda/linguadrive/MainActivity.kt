package pl.molda.linguadrive

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import pl.molda.linguadrive.audio.LessonBuilder
import pl.molda.linguadrive.audio.Part
import pl.molda.linguadrive.audio.PartSpec
import pl.molda.linguadrive.model.Courses
import pl.molda.linguadrive.service.LinguaService
import pl.molda.linguadrive.srs.SrsStore
import pl.molda.linguadrive.tts.TtsRenderer

class MainActivity : Activity() {

    private val scope = MainScope()
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private lateinit var statsBox: LinearLayout
    private lateinit var status: TextView
    private lateinit var prepareButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        setContentView(buildUi())
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, LinguaService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
    }

    override fun onResume() {
        super.onResume()
        refreshStats()
    }

    override fun onStop() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onStop()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- akcje

    private fun withController(block: (MediaController) -> Unit) {
        val f = controllerFuture ?: return toast("Odtwarzacz jeszcze się łączy…")
        f.addListener({
            runCatching { f.get() }
                .onSuccess(block)
                .onFailure { toast("Błąd połączenia z odtwarzaczem") }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun play(mediaId: String) = withController {
        it.setMediaItem(MediaItem.Builder().setMediaId(mediaId).build())
        it.prepare()
        it.play()
    }

    private fun prepareAll() {
        prepareButton.isEnabled = false
        scope.launch {
            val tts = TtsRenderer.get(this@MainActivity)
            if (!tts.ensureReady()) {
                status.text = "Brak silnika syntezy mowy. Zainstaluj „Usługi mowy od Google”."
                prepareButton.isEnabled = true
                return@launch
            }
            val jobs = Courses.all(this@MainActivity).values.flatMap { c ->
                c.cards.map { LessonBuilder.cardSpecs(c, it) } + c.lectures.map { LessonBuilder.lectureSpecs(c, it) }
            }
            var missing = 0
            jobs.forEachIndexed { i, specs ->
                val parts = LessonBuilder.render(tts, specs)
                missing += specs.count { it is PartSpec.Speak } - parts.count { it is Part.Clip }
                status.text = "Przygotowywanie audio: ${i + 1} / ${jobs.size}"
            }
            status.text = if (missing == 0) "Audio gotowe – działa bez internetu."
            else "Gotowe, ale $missing fragmentów się nie udało. Sprawdź dostępność głosów."
            prepareButton.isEnabled = true
        }
    }

    private fun checkVoices() {
        scope.launch {
            val tts = TtsRenderer.get(this@MainActivity)
            if (!tts.ensureReady()) {
                status.text = "Brak silnika syntezy mowy. Zainstaluj „Usługi mowy od Google”."
                return@launch
            }
            val lines = mutableListOf("Polski: " + voiceState(tts.isLanguageAvailable(Config.POLISH)))
            for (c in Courses.all(this@MainActivity).values) {
                lines += "${c.name} (${c.locale.toLanguageTag()}): " + voiceState(tts.isLanguageAvailable(c.locale))
            }
            status.text = lines.joinToString("\n")
        }
    }

    private fun voiceState(ok: Boolean) = if (ok) "OK" else "BRAK – zainstaluj w ustawieniach syntezy mowy"

    private fun openTtsSettings() {
        runCatching { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    // ---------------------------------------------------------------- UI

    private fun refreshStats() {
        statsBox.removeAllViews()
        for ((code, course) in Courses.all(this)) {
            val st = SrsStore.get(this, code).stats(course.cards)
            statsBox += section(course.name)
            statsBox += label("Do powtórki: ${st.due} · nowe: ${st.new} · opanowane: ${st.learned} / ${st.total}", 14f)
            statsBox += row(
                button("▶ Powtórka") { play("review|$code") },
                button("Gramatyka") {
                    course.lectures.firstOrNull()?.let { play("lecture|$code|${it.id}") } ?: toast("Brak wykładów")
                },
            )
        }
    }

    private fun buildUi(): View {
        val pad = dp(16)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        root += label("LinguaDrive", 26f, bold = true)
        root += label(
            "W Android Auto wybierz kurs i „Powtórka słówek”. Po polskim słowie masz chwilę, " +
                "żeby powiedzieć odpowiedź na głos, potem słyszysz poprawną wersję i przykład.\n\n" +
                "⏭ Dalej = umiem\n⏮ Wstecz = nie umiem (słówko wróci za kilka kart)\n" +
                "Bez reakcji = „trudne” (wróci szybciej niż znane).",
            15f,
        )
        statsBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root += statsBox

        root += section("Test na telefonie")
        root += row(
            button("✓ Umiem") { withController { it.seekToNext() } },
            button("✗ Nie umiem") { withController { it.seekToPrevious() } },
            button("⏯") { withController { c -> if (c.isPlaying) c.pause() else c.play() } },
        )

        root += section("Audio i głosy")
        prepareButton = button("Przygotuj audio offline (na Wi-Fi)") { prepareAll() }
        root += prepareButton
        root += button("Sprawdź dostępność głosów") { checkVoices() }
        root += button("Ustawienia syntezy mowy") { openTtsSettings() }
        root += button("Wyczyść cache audio (po zmianie głosu)") {
            TtsRenderer.get(this).clearCache()
            toast("Wyczyszczono")
        }
        status = label("", 14f)
        root += status

        val scroll = ScrollView(this).apply { addView(root) }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }
        return scroll
    }

    private fun label(content: String, sizeSp: Float, bold: Boolean = false) = TextView(this).apply {
        text = content
        textSize = sizeSp
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun section(title: String) = label(title, 18f, bold = true).apply { setPadding(0, dp(16), 0, dp(4)) }

    private fun button(caption: String, onClick: () -> Unit) = Button(this).apply {
        text = caption
        isAllCaps = false
        setOnClickListener { onClick() }
    }

    private fun row(vararg views: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        views.forEach { addView(it, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)) }
    }

    private operator fun LinearLayout.plusAssign(view: View) = addView(view)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

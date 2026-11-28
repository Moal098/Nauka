package pl.molda.linguadrive

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import pl.molda.linguadrive.audio.LessonBuilder
import pl.molda.linguadrive.audio.Part
import pl.molda.linguadrive.audio.PartSpec
import pl.molda.linguadrive.model.Course
import pl.molda.linguadrive.model.Courses
import pl.molda.linguadrive.service.LinguaService
import pl.molda.linguadrive.srs.SrsStore
import pl.molda.linguadrive.stats.ProgressLog
import pl.molda.linguadrive.tts.TtsRenderer
import pl.molda.linguadrive.ui.BarChartView
import pl.molda.linguadrive.ui.Palette
import pl.molda.linguadrive.ui.UiKit
import pl.molda.linguadrive.ui.UiKit.Companion.MATCH
import pl.molda.linguadrive.ui.UiKit.Companion.WRAP
import pl.molda.linguadrive.voice.MicService
import pl.molda.linguadrive.voice.VoiceLog

class MainActivity : Activity() {

    private val scope = MainScope()
    private lateinit var p: Palette
    private lateinit var ui: UiKit

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private lateinit var streakChip: TextView
    private lateinit var todayChip: TextView
    private lateinit var accuracyChip: TextView
    private lateinit var chart: BarChartView
    private lateinit var coursesBox: LinearLayout
    private lateinit var nowTitle: TextView
    private lateinit var nowSubtitle: TextView
    private lateinit var voiceLine: TextView
    private lateinit var playButton: TextView
    private lateinit var voiceSwitch: Switch
    private lateinit var prepareButton: TextView
    private lateinit var prepareProgress: ProgressBar
    private lateinit var status: TextView
    private var updatingSwitch = false

    private val voiceListener: (String) -> Unit = { msg ->
        voiceLine.text = msg
        voiceLine.visibility = View.VISIBLE
    }

    private val playerListener = object : Player.Listener {
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            updateNowPlaying()
            refreshStats()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) = updateNowPlaying()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        p = Palette.of(this)
        ui = UiKit(this, p)
        window.decorView.setBackgroundColor(p.bg)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !p.dark
            isAppearanceLightNavigationBars = !p.dark
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
        }
        setContentView(buildUi())
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(this, ComponentName(this, LinguaService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching { future.get() }.onSuccess { c ->
                controller = c
                c.addListener(playerListener)
                updateNowPlaying()
            }
        }, ContextCompat.getMainExecutor(this))
        VoiceLog.add(voiceListener)
    }

    override fun onResume() {
        super.onResume()
        refreshStats()
        syncVoice()
    }

    override fun onStop() {
        VoiceLog.remove(voiceListener)
        controller?.removeListener(playerListener)
        controller = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onStop()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // ================================================================ układ ekranu

    private fun buildUi(): View {
        val root = ui.column().apply { setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(28)) }
        root.addView(buildHeader())
        root.addView(ui.sectionLabel("Ostatnie 14 dni"))
        root.addView(buildChartCard())
        root.addView(ui.sectionLabel("Kursy"))
        coursesBox = ui.column()
        root.addView(coursesBox)
        root.addView(ui.sectionLabel("Odtwarzacz"))
        root.addView(buildPlayerCard())
        root.addView(ui.sectionLabel("Ustawienia"))
        root.addView(buildSettingsCard())
        root.addView(buildHelpCard())

        val scroll = ScrollView(this).apply {
            addView(root)
            setBackgroundColor(p.bg)
            isVerticalScrollBarEnabled = false
        }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { v, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(b.left, b.top, b.right, b.bottom)
            insets
        }
        return scroll
    }

    private fun buildHeader(): View {
        val header = ui.column().apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR, intArrayOf(p.headerStart, p.headerEnd),
            ).apply { cornerRadius = ui.dpf(24f) }
            setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(18))
            layoutParams = ui.lp(bottom = 4)
        }
        header.addView(ui.text("LinguaDrive", 28f, bold = true, color = 0xFFFFFFFF.toInt()))
        header.addView(ui.text("Angielski · włoski · hiszpański – w drodze", 14f, color = 0xCCFFFFFF.toInt()))

        val chips = ui.row()
        streakChip = ui.chip("")
        todayChip = ui.chip("")
        accuracyChip = ui.chip("")
        chips.addView(streakChip)
        chips.addView(todayChip, ui.lp(WRAP, WRAP, start = 8))
        chips.addView(accuracyChip, ui.lp(WRAP, WRAP, start = 8))
        val chipsScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(chips)
        }
        header.addView(chipsScroll, ui.lp(top = 16))
        return header
    }

    private fun buildChartCard(): View {
        val card = ui.card()
        chart = BarChartView(this, p)
        card.addView(chart, ui.lp())
        val legend = ui.row()
        legend.addView(legendDot(p.success))
        legend.addView(ui.text("umiem", 12f, muted = true), ui.lp(WRAP, WRAP, start = 6, end = 16))
        legend.addView(legendDot(p.primarySoft))
        legend.addView(ui.text("trudne lub do poprawy", 12f, muted = true), ui.lp(WRAP, WRAP, start = 6))
        card.addView(legend, ui.lp(top = 8))
        return card
    }

    private fun legendDot(color: Int) = View(this).apply {
        background = ui.rounded(color, 4)
        layoutParams = ui.lp(ui.dp(10), ui.dp(10))
    }

    private fun courseCard(code: String, c: Course): View {
        val st = SrsStore.get(this, code).stats(c.cards)
        val seen = st.total - st.new
        val levels = c.cards.mapNotNull { it.level?.takeIf { l -> l.isNotBlank() } }.distinct().sorted()
        val levelText = when (levels.size) {
            0 -> ""
            1 -> levels[0] + " · "
            else -> "${levels.first()}–${levels.last()} · "
        }

        val card = ui.card()
        val head = ui.row()
        head.addView(ui.text(FLAGS[code] ?: "🌍", 30f))
        val names = ui.column()
        names.addView(ui.text(c.name, 19f, bold = true))
        names.addView(ui.text("$levelText${c.cards.size} słówek · ${c.lectures.size} wykładów", 13f, muted = true))
        head.addView(names, ui.lp(0, WRAP, 1f, start = 12))
        if (st.due > 0) head.addView(ui.badge("${st.due} do powtórki"))
        card.addView(head)

        card.addView(ui.progress(st.total, st.learned, seen), ui.lp(MATCH, ui.dp(8), top = 16))
        card.addView(
            ui.text("Opanowane ${st.learned} · w nauce ${seen - st.learned} · nowe ${st.new}", 13f, muted = true),
            ui.lp(top = 8),
        )

        val buttons = ui.row()
        buttons.addView(ui.button("▶  Powtórka", UiKit.Style.FILLED) { play("review|$code") }, ui.lp(0, WRAP, 1f))
        buttons.addView(
            ui.button("📖  Gramatyka", UiKit.Style.TONAL) {
                c.lectures.firstOrNull()?.let { play("lecture|$code|${it.id}") } ?: toast("Brak wykładów")
            },
            ui.lp(0, WRAP, 1f, start = 10),
        )
        card.addView(buttons, ui.lp(top = 14))
        return card
    }

    private fun buildPlayerCard(): View {
        val card = ui.card()
        nowTitle = ui.text("Nic teraz nie gra", 17f, bold = true)
        nowSubtitle = ui.text("Wybierz powtórkę albo gramatykę powyżej.", 13f, muted = true)
        voiceLine = ui.text("", 14f, bold = true, color = p.primary).apply { visibility = View.GONE }
        card.addView(nowTitle)
        card.addView(nowSubtitle)
        card.addView(voiceLine, ui.lp(top = 8))

        val controls = ui.row().apply { gravity = Gravity.CENTER }
        controls.addView(control("✗", "Nie umiem", p.dangerContainer, p.danger, 56) { withController { it.seekToPrevious() } })
        playButton = ui.roundButton("▶", p.primary, p.onPrimary, 68) {
            withController { c -> if (c.isPlaying) c.pause() else c.play() }
        }
        controls.addView(captioned(playButton, "Pauza / start", 68), ui.lp(WRAP, WRAP, start = 28, end = 28))
        controls.addView(control("✓", "Umiem", p.successContainer, p.success, 56) { withController { it.seekToNext() } })
        card.addView(controls, ui.lp(top = 16))
        return card
    }

    private fun control(symbol: String, caption: String, bg: Int, fg: Int, size: Int, onClick: () -> Unit): View =
        captioned(ui.roundButton(symbol, bg, fg, size, onClick), caption, size)

    private fun captioned(button: View, caption: String, size: Int): View {
        val col = ui.column().apply { gravity = Gravity.CENTER_HORIZONTAL }
        col.addView(button, LinearLayout.LayoutParams(ui.dp(size), ui.dp(size)))
        col.addView(ui.text(caption, 12f, muted = true).apply { gravity = Gravity.CENTER }, ui.lp(WRAP, WRAP, top = 6))
        return col
    }

    private fun buildSettingsCard(): View {
        val card = ui.card()

        val voiceRow = ui.row()
        val texts = ui.column()
        texts.addView(ui.text("🎤  Odpowiedzi głosowe", 16f, bold = true))
        texts.addView(
            ui.text(
                "Po sygnale powiedz odpowiedź na głos – aplikacja sama ją oceni i zapisze postęp. " +
                    "Przyciski nadal działają.",
                13f, muted = true,
            ),
        )
        voiceRow.addView(texts, ui.lp(0, WRAP, 1f, end = 12))
        voiceSwitch = Switch(this).apply {
            val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
            thumbTintList = ColorStateList(states, intArrayOf(p.primary, p.outlineStrong))
            trackTintList = ColorStateList(states, intArrayOf(p.primarySoft, p.track))
            setOnCheckedChangeListener { _, checked -> onVoiceToggled(checked) }
        }
        voiceRow.addView(voiceSwitch)
        card.addView(voiceRow)

        card.addView(ui.divider())

        prepareButton = ui.button("⬇  Przygotuj audio offline (na Wi-Fi)", UiKit.Style.TONAL) { prepareAll() }
        card.addView(prepareButton)
        prepareProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            visibility = View.GONE
            progressTintList = ColorStateList.valueOf(p.primary)
            progressBackgroundTintList = ColorStateList.valueOf(p.track)
        }
        card.addView(prepareProgress, ui.lp(top = 10))

        val row = ui.row()
        row.addView(ui.button("Sprawdź głosy", UiKit.Style.OUTLINED) { checkVoices() }, ui.lp(0, WRAP, 1f))
        row.addView(ui.button("Ustawienia mowy", UiKit.Style.OUTLINED) { openTtsSettings() }, ui.lp(0, WRAP, 1f, start = 10))
        card.addView(row, ui.lp(top = 10))

        card.addView(
            ui.button("Wyczyść cache audio (po zmianie głosu)", UiKit.Style.TEXT) {
                TtsRenderer.get(this).clearCache()
                toast("Wyczyszczono")
            },
            ui.lp(top = 4),
        )
        status = ui.text("", 13f, muted = true)
        card.addView(status, ui.lp(top = 4))
        return card
    }

    private fun buildHelpCard(): View {
        val card = ui.card()
        card.addView(ui.text("Jak to działa", 16f, bold = true))
        card.addView(
            ui.text(
                "• Słyszysz polskie słowo, masz chwilę na odpowiedź, potem poprawna wersja i przykład.\n" +
                    "• ⏭ dalej = umiem, ⏮ wstecz = nie umiem (słówko wróci za kilka kart).\n" +
                    "• Tryb głosowy: po krótkim sygnale mów odpowiedź. Wysoki dźwięk = dobrze, " +
                    "podwójny = prawie (np. bez rodzajnika), niski = źle.\n" +
                    "• W samochodzie włącz tryb głosowy na telefonie przed jazdą – " +
                    "Android pozwala uruchomić mikrofon tylko z otwartej aplikacji.",
                13f, muted = true,
            ),
            ui.lp(top = 6),
        )
        return card
    }

    // ================================================================ dane na ekranie

    private fun refreshStats() {
        val log = ProgressLog.get(this)
        val days = log.lastDays(14)
        chart.days = days

        val streak = log.streak()
        streakChip.text = if (streak > 0) "🔥 $streak ${daysWord(streak)} z rzędu" else "🔥 Zacznij serię"
        val today = days.last()
        todayChip.text = "Dziś: ${today.reviews}"
        val week = days.takeLast(7)
        val reviews = week.sumOf { it.reviews }
        accuracyChip.text = if (reviews > 0) "Trafność 7 dni: ${week.sumOf { it.known } * 100 / reviews}%" else "Trafność: –"

        coursesBox.removeAllViews()
        for ((code, course) in Courses.all(this)) coursesBox.addView(courseCard(code, course))
    }

    private fun updateNowPlaying() {
        val c = controller
        val meta = c?.mediaMetadata
        if (c == null || c.mediaItemCount == 0 || meta == null) {
            nowTitle.text = "Nic teraz nie gra"
            nowSubtitle.text = "Wybierz powtórkę albo gramatykę powyżej."
        } else {
            nowTitle.text = meta.title ?: "LinguaDrive"
            nowSubtitle.text = meta.artist ?: ""
        }
        playButton.text = if (c?.isPlaying == true) "❚❚" else "▶"
    }

    // ================================================================ akcje

    private fun withController(block: (MediaController) -> Unit) {
        controller?.let { block(it); return }
        val f = controllerFuture ?: return toast("Odtwarzacz jeszcze się łączy…")
        f.addListener({
            runCatching { f.get() }.onSuccess(block).onFailure { toast("Błąd połączenia z odtwarzaczem") }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun play(mediaId: String) = withController {
        it.setMediaItem(MediaItem.Builder().setMediaId(mediaId).build())
        it.prepare()
        it.play()
    }

    private fun syncVoice() {
        val enabled = Prefs.voiceEnabled(this)
        val granted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (enabled && !granted) Prefs.setVoiceEnabled(this, false)
        setSwitch(enabled && granted)
        if (enabled && granted && !MicService.running) MicService.start(this)
    }

    private fun setSwitch(on: Boolean) {
        updatingSwitch = true
        voiceSwitch.isChecked = on
        updatingSwitch = false
    }

    private fun onVoiceToggled(on: Boolean) {
        if (updatingSwitch) return
        if (!on) {
            Prefs.setVoiceEnabled(this, false)
            MicService.stop(this)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            toast("Brak usługi rozpoznawania mowy – zainstaluj lub zaktualizuj aplikację Google.")
            setSwitch(false)
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC)
            return
        }
        enableVoice()
    }

    private fun enableVoice() {
        Prefs.setVoiceEnabled(this, true)
        MicService.start(this)
        toast("Tryb głosowy włączony – działa od następnej powtórki.")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_MIC) return
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            enableVoice()
        } else {
            setSwitch(false)
            toast("Bez dostępu do mikrofonu tryb głosowy nie zadziała.")
        }
    }

    private fun prepareAll() {
        prepareButton.isEnabled = false
        prepareButton.alpha = 0.5f
        prepareProgress.visibility = View.VISIBLE
        scope.launch {
            val tts = TtsRenderer.get(this@MainActivity)
            if (!tts.ensureReady()) {
                status.text = "Brak silnika syntezy mowy. Zainstaluj „Usługi mowy od Google”."
                finishPrepare()
                return@launch
            }
            val jobs = Courses.all(this@MainActivity).values.flatMap { c ->
                c.cards.map { LessonBuilder.cardSpecs(c, it) } + c.lectures.map { LessonBuilder.lectureSpecs(c, it) }
            }
            prepareProgress.max = jobs.size
            var missing = 0
            jobs.forEachIndexed { i, specs ->
                val parts = LessonBuilder.render(tts, specs)
                missing += specs.count { it is PartSpec.Speak } - parts.count { it is Part.Clip }
                prepareProgress.progress = i + 1
                status.text = "Przygotowywanie audio: ${i + 1} / ${jobs.size}"
            }
            status.text = if (missing == 0) "✓ Audio gotowe – działa bez internetu."
            else "Gotowe, ale $missing fragmentów się nie udało. Sprawdź głosy."
            finishPrepare()
        }
    }

    private fun finishPrepare() {
        prepareButton.isEnabled = true
        prepareButton.alpha = 1f
        prepareProgress.visibility = View.GONE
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
                lines += "${FLAGS[c.code] ?: ""} ${c.name}: " + voiceState(tts.isLanguageAvailable(c.locale))
            }
            lines += "Rozpoznawanie mowy: " +
                if (SpeechRecognizer.isRecognitionAvailable(this@MainActivity)) "OK" else "BRAK (aplikacja Google)"
            status.text = lines.joinToString("\n")
        }
    }

    private fun voiceState(ok: Boolean) = if (ok) "OK" else "BRAK – zainstaluj w ustawieniach mowy"

    private fun openTtsSettings() {
        runCatching { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            .onFailure { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun daysWord(n: Int): String = when {
        n == 1 -> "dzień"
        else -> "dni"
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val REQ_NOTIFICATIONS = 1
        private const val REQ_MIC = 2
        private val FLAGS = mapOf("en" to "🇬🇧", "it" to "🇮🇹", "es" to "🇪🇸")
    }
}

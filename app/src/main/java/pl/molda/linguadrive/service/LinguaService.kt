package pl.molda.linguadrive.service

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.guava.future
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import pl.molda.linguadrive.Config
import pl.molda.linguadrive.Prefs
import pl.molda.linguadrive.audio.CompositionRegistry
import pl.molda.linguadrive.audio.LessonBuilder
import pl.molda.linguadrive.audio.LessonMediaSourceFactory
import pl.molda.linguadrive.audio.Part
import pl.molda.linguadrive.model.Card
import pl.molda.linguadrive.model.Course
import pl.molda.linguadrive.model.Courses
import pl.molda.linguadrive.model.Lecture
import pl.molda.linguadrive.playback.LessonPlayer
import pl.molda.linguadrive.srs.Rating
import pl.molda.linguadrive.srs.SrsStore
import pl.molda.linguadrive.stats.ProgressLog
import pl.molda.linguadrive.tts.TtsRenderer
import pl.molda.linguadrive.voice.AnswerChecker
import pl.molda.linguadrive.voice.MicService
import pl.molda.linguadrive.voice.VoiceGrader
import pl.molda.linguadrive.voice.VoiceLog
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

/**
 * Serce aplikacji: odtwarzacz + drzewo menu widoczne w Android Auto.
 *
 * Identyfikatory pozycji:
 *   root                        – korzeń
 *   course|it                   – folder kursu
 *   review|it                   – "Powtórka słówek" (odtwarzalne)
 *   lectures|it                 – folder "Gramatyka"
 *   lecture|it|<id>             – wykład (odtwarzalne)
 *   card|it|<cardId>|s3[#r1]    – karta w kolejce (s = numer sesji, r = powtórzenie)
 */
class LinguaService : MediaLibraryService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var exo: ExoPlayer
    private lateinit var player: LessonPlayer
    private lateinit var session: MediaLibrarySession
    private lateinit var tts: TtsRenderer
    private var fillJob: Job? = null
    private var sessionNo = 0
    private var requeueNo = 0

    // ---- tryb głosowy
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var voice: VoiceGrader
    private var voiceMessage: PlayerMessage? = null
    private var pendingSeek: Runnable? = null
    private val timings = ConcurrentHashMap<String, CardTiming>()

    /** Gdzie w ścieżce karty kończy się pytanie i zaczyna odpowiedź – do zsynchronizowania mikrofonu. */
    private data class CardTiming(
        val promptEndMs: Long,
        val answerStartMs: Long,
        val expected: String,
        val accept: List<String>,
        val lang: String,
        val locale: Locale,
    )

    private val playerCallbacks = object : LessonPlayer.Callbacks {
        override fun onGrade(item: MediaItem, rating: Rating) {
            val parts = item.mediaId.substringBefore('#').split("|")
            if (parts.size < 3) return
            val code = parts[1]
            SrsStore.get(this@LinguaService, code).grade(parts[2], rating)
            ProgressLog.get(this@LinguaService).record(rating)
            session.notifyChildrenChanged(ROOT, Courses.CODES.size, null)
            session.notifyChildrenChanged("course|$code", 2, null)
        }

        override fun onRequeue(item: MediaItem) {
            val count = exo.mediaItemCount
            val endsWithEnd = count > 0 && exo.getMediaItemAt(count - 1).mediaId.startsWith("end|")
            val limit = if (endsWithEnd) count - 1 else count
            val at = min(exo.currentMediaItemIndex + 1 + Config.REQUEUE_OFFSET, limit)
            val copy = item.buildUpon()
                .setMediaId(item.mediaId.substringBefore('#') + "#r" + (++requeueNo))
                .setMediaMetadata(item.mediaMetadata.buildUpon().setTitle("Powtórka trudnego słówka").build())
                .build()
            exo.addMediaItem(at, copy)
        }

        override fun onItemStarted(item: MediaItem?) {
            stopListening()
            if (item == null || !LessonPlayer.isCard(item) || !voiceActive()) return
            val key = item.localConfiguration?.uri?.toString() ?: return
            val timing = timings[key] ?: return
            voiceMessage = exo.createMessage { _, _ -> startListening(item, timing) }
                .setLooper(Looper.getMainLooper())
                .setPosition(exo.currentMediaItemIndex, timing.promptEndMs)
                .setDeleteAfterDelivery(true)
                .send()
        }

        override fun onUserAction() = stopListening()
    }

    override fun onCreate() {
        super.onCreate()
        tts = TtsRenderer.get(this)
        voice = VoiceGrader(this)
        exo = ExoPlayer.Builder(this)
            .setMediaSourceFactory(LessonMediaSourceFactory(this))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    // "mowa": komunikat nawigacji PAUZUJE lekcję zamiast ją ściszać
                    .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        player = LessonPlayer(exo, playerCallbacks)
        session = MediaLibrarySession.Builder(this, player, LibraryCallback()).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!exo.playWhenReady || exo.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        stopListening()
        voice.release()
        fillJob?.cancel()
        scope.cancel()
        session.release()
        player.release()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- kolejki

    private suspend fun buildQueue(requestedId: String, query: String?): MediaItemsWithStartPosition {
        fillJob?.cancel()
        player.resetSession()
        sessionNo++

        val id = requestedId.ifBlank { matchQuery(query) ?: "review|${lastCourse()}" }
        val p = id.split("|")
        return when (p[0]) {
            "review", "course" -> reviewQueue(p.getOrElse(1) { lastCourse() })
            "lectures" -> {
                val course = Courses.get(this, p.getOrElse(1) { "" })
                course?.lectures?.firstOrNull()?.let { lectureQueue(course.code, it.id) }
                    ?: messageQueue("Brak wykładów w tym kursie.")
            }
            "lecture" -> lectureQueue(p.getOrElse(1) { "" }, p.getOrElse(2) { "" })
            else -> reviewQueue(lastCourse())
        }
    }

    private suspend fun reviewQueue(code: String): MediaItemsWithStartPosition {
        val course = Courses.get(this, code) ?: return messageQueue("Nie znaleziono kursu.")
        rememberCourse(code)
        val srs = SrsStore.get(this, code)
        val cards = srs.buildSession(course.cards, Config.NEW_CARDS_PER_SESSION, Config.MAX_CARDS_PER_SESSION)
        if (cards.isEmpty()) {
            return messageQueue("${course.name}: na dziś wszystko powtórzone. Możesz posłuchać wykładu z gramatyki.")
        }

        val newCount = cards.count { srs.isNew(it.id) }
        val voiceNow = voiceActive()
        val hint = when {
            voiceNow -> " Po sygnale powiedz odpowiedź na głos."
            Prefs.voiceEnabled(this) -> " Odpowiedzi głosowe są nieaktywne. Włącz je w aplikacji na telefonie."
            Config.SPEAK_BUTTON_HINT -> " Dalej znaczy umiem, wstecz znaczy nie umiem."
            else -> ""
        }
        val intro = spokenItem(
            mediaId = "intro|$code|s$sessionNo",
            text = "${course.name}. Do powtórki ${cards.size - newCount}, nowe $newCount.$hint",
            title = "${course.name} – powtórka",
            subtitle = "${cards.size} kart",
        )
        val first = cards.take(Config.PRERENDER_FIRST).mapIndexed { i, c -> cardItem(course, c, i, cards.size, voiceNow) }

        launchFill(intro.mediaId) {
            cards.drop(Config.PRERENDER_FIRST).forEachIndexed { j, c ->
                exo.addMediaItem(cardItem(course, c, j + Config.PRERENDER_FIRST, cards.size, voiceNow))
            }
            exo.addMediaItem(
                spokenItem("end|s$sessionNo", "Koniec powtórki. Dobra robota!", "Koniec powtórki", course.name),
            )
        }
        return MediaItemsWithStartPosition(listOf(intro) + first, 0, C.TIME_UNSET)
    }

    private suspend fun lectureQueue(code: String, lectureId: String): MediaItemsWithStartPosition {
        val course = Courses.get(this, code) ?: return messageQueue("Nie znaleziono kursu.")
        val start = course.lectures.indexOfFirst { it.id == lectureId }.coerceAtLeast(0)
        val list = course.lectures.drop(start)
        if (list.isEmpty()) return messageQueue("${course.name}: brak wykładów.")

        val first = lectureItem(course, list.first())
        launchFill(first.mediaId) {
            list.drop(1).forEach { exo.addMediaItem(lectureItem(course, it)) }
        }
        return MediaItemsWithStartPosition(listOf(first), 0, C.TIME_UNSET)
    }

    private suspend fun messageQueue(text: String): MediaItemsWithStartPosition =
        MediaItemsWithStartPosition(
            listOf(spokenItem("msg|s$sessionNo", text, "LinguaDrive", text)), 0, C.TIME_UNSET,
        )

    /** Dogrywa resztę kolejki w tle – dopiero gdy sesja faktycznie ustawi pierwsze pozycje. */
    private fun launchFill(firstMediaId: String, block: suspend () -> Unit) {
        fillJob = scope.launch {
            val ready = withTimeoutOrNull(10_000) {
                while (exo.mediaItemCount == 0 || exo.getMediaItemAt(0).mediaId != firstMediaId) delay(50)
                true
            }
            if (ready == true) block()
        }
    }

    private suspend fun cardItem(course: Course, card: Card, index: Int, total: Int, voiceMode: Boolean): MediaItem {
        val key = "lesson://card/${course.code}/${card.id}" + if (voiceMode) "?v=1" else ""
        val parts = LessonBuilder.render(tts, LessonBuilder.cardSpecs(course, card, voiceMode))
        CompositionRegistry.put(key, parts)
        (parts.firstOrNull() as? Part.Clip)?.let { prompt ->
            val pause = if (voiceMode) Config.VOICE_PAUSE_MS else Config.ANSWER_PAUSE_MS
            timings[key] = CardTiming(
                promptEndMs = prompt.durationMs,
                answerStartMs = prompt.durationMs + pause,
                expected = card.target,
                accept = card.accept,
                lang = course.code,
                locale = course.locale,
            )
        }
        // Na ekranie celowo nie ma słówka – kierowca ma słuchać, nie czytać.
        return playableQueueItem(
            "card|${course.code}|${card.id}|s$sessionNo", key,
            "Słówko ${index + 1} z $total", course.name,
        )
    }

    private suspend fun lectureItem(course: Course, lecture: Lecture): MediaItem {
        val key = "lesson://lecture/${course.code}/${lecture.id}"
        CompositionRegistry.put(key, LessonBuilder.render(tts, LessonBuilder.lectureSpecs(course, lecture)))
        return playableQueueItem(
            "lecture|${course.code}|${lecture.id}|s$sessionNo", key,
            lecture.title, "${course.name} – gramatyka",
        )
    }

    private suspend fun spokenItem(mediaId: String, text: String, title: String, subtitle: String): MediaItem {
        val key = "lesson://msg/$sessionNo/${mediaId.substringBefore('|')}"
        CompositionRegistry.put(key, LessonBuilder.render(tts, LessonBuilder.announcement(text)))
        return playableQueueItem(mediaId, key, title, subtitle)
    }

    private fun playableQueueItem(mediaId: String, uri: String, title: String, subtitle: String): MediaItem =
        MediaItem.Builder()
            .setMediaId(mediaId)
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(subtitle)
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build(),
            )
            .build()

    // ---------------------------------------------------------------- tryb głosowy

    private fun voiceActive(): Boolean =
        Prefs.voiceEnabled(this) && MicService.running && voice.isAvailable()

    private fun stopListening() {
        voiceMessage?.cancel()
        voiceMessage = null
        voice.cancel()
        pendingSeek?.let { handler.removeCallbacks(it) }
        pendingSeek = null
    }

    /** Wywoływane dokładnie po zakończeniu pytania – w trakcie ciszy na odpowiedź. */
    private fun startListening(item: MediaItem, t: CardTiming) {
        if (exo.currentMediaItem?.mediaId != item.mediaId) return
        voice.tone(VoiceGrader.Tone.LISTEN)
        voice.listen(t.locale, Config.VOICE_LISTEN_MS, startDelayMs = 250) { outcome ->
            if (exo.currentMediaItem?.mediaId != item.mediaId) return@listen

            val verdict: AnswerChecker.Verdict? = when (outcome) {
                is VoiceGrader.Outcome.Heard -> AnswerChecker.check(t.expected, t.accept, outcome.texts, t.lang)
                VoiceGrader.Outcome.Silence -> AnswerChecker.Verdict.WRONG
                is VoiceGrader.Outcome.Failed -> null
            }
            when (verdict) {
                AnswerChecker.Verdict.CORRECT -> {
                    voice.tone(VoiceGrader.Tone.CORRECT); player.gradeFromVoice(item, Rating.KNOWN)
                }
                AnswerChecker.Verdict.CLOSE -> {
                    voice.tone(VoiceGrader.Tone.CLOSE); player.gradeFromVoice(item, Rating.NONE)
                }
                AnswerChecker.Verdict.WRONG -> {
                    voice.tone(VoiceGrader.Tone.WRONG); player.gradeFromVoice(item, Rating.UNKNOWN)
                }
                null -> Unit // błąd rozpoznawania – ocena jak bez trybu głosowego
            }
            VoiceLog.post(describe(outcome, verdict, t.expected))

            // Przeskocz resztę ciszy – od razu poprawna odpowiedź (po krótkim sygnale).
            val seek = Runnable {
                if (exo.currentMediaItem?.mediaId == item.mediaId && exo.currentPosition < t.answerStartMs) {
                    exo.seekTo(t.answerStartMs)
                }
            }
            pendingSeek = seek
            handler.postDelayed(seek, 450)
        }
    }

    private fun describe(outcome: VoiceGrader.Outcome, verdict: AnswerChecker.Verdict?, expected: String): String {
        val heard = (outcome as? VoiceGrader.Outcome.Heard)?.texts?.firstOrNull()
        val what = heard?.let { "„$it”" } ?: "cisza"
        return when (verdict) {
            AnswerChecker.Verdict.CORRECT -> "🎤 $what  ✓ dobrze"
            AnswerChecker.Verdict.CLOSE -> "🎤 $what  ≈ prawie: $expected"
            AnswerChecker.Verdict.WRONG -> "🎤 $what  ✗ poprawnie: $expected"
            null -> "🎤 " + VoiceGrader.describeError((outcome as? VoiceGrader.Outcome.Failed)?.code ?: -1)
        }
    }

    /** Komendy głosowe typu "Hej Google, puść włoski w LinguaDrive". */
    private fun matchQuery(query: String?): String? {
        val q = query?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
        val code = when {
            "wło" in q || "wlo" in q || "ital" in q -> "it"
            "hiszp" in q || "span" in q || "españ" in q -> "es"
            "ang" in q || "engl" in q -> "en"
            else -> lastCourse()
        }
        val course = Courses.get(this, code) ?: return null
        return if ("gramat" in q || "grammar" in q) {
            course.lectures.firstOrNull()?.let { "lecture|$code|${it.id}" } ?: "review|$code"
        } else "review|$code"
    }

    private fun lastCourse(): String =
        getSharedPreferences(PREFS, MODE_PRIVATE).getString("lastCourse", null) ?: Courses.CODES.first()

    private fun rememberCourse(code: String) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("lastCourse", code).apply()
    }

    // ---------------------------------------------------------------- drzewo menu

    private fun children(parentId: String): List<MediaItem> {
        if (parentId == ROOT) {
            return Courses.CODES.mapNotNull { code ->
                Courses.get(this, code)?.let { c ->
                    val st = SrsStore.get(this, code).stats(c.cards)
                    folder("course|$code", c.name, "do powtórki: ${st.due} · nowe: ${st.new}")
                }
            }
        }
        val p = parentId.split("|")
        val course = Courses.get(this, p.getOrNull(1) ?: return emptyList()) ?: return emptyList()
        return when (p[0]) {
            "course" -> {
                val st = SrsStore.get(this, course.code).stats(course.cards)
                listOf(
                    playable(
                        "review|${course.code}", "Powtórka słówek",
                        "do powtórki: ${st.due} · nowe w sesji: ${min(st.new, Config.NEW_CARDS_PER_SESSION)}",
                    ),
                    folder("lectures|${course.code}", "Gramatyka", "wykładów: ${course.lectures.size}"),
                )
            }
            "lectures" -> course.lectures.map { playable("lecture|${course.code}|${it.id}", it.title, course.name) }
            else -> emptyList()
        }
    }

    private fun findItem(mediaId: String): MediaItem? {
        if (mediaId == ROOT) return rootItem()
        val p = mediaId.split("|")
        val code = p.getOrNull(1) ?: return null
        val parent = when (p[0]) {
            "course" -> ROOT
            "review", "lectures" -> "course|$code"
            "lecture" -> "lectures|$code"
            else -> return null
        }
        return children(parent).firstOrNull { it.mediaId == mediaId }
    }

    private fun rootItem() = folder(ROOT, "LinguaDrive", null)

    private fun folder(id: String, title: String, subtitle: String?) = MediaItem.Builder()
        .setMediaId(id)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                .build(),
        )
        .build()

    private fun playable(id: String, title: String, subtitle: String) = MediaItem.Builder()
        .setMediaId(id)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_AUDIO_BOOK_CHAPTER)
                .build(),
        )
        .build()

    private inner class LibraryCallback : MediaLibrarySession.Callback {

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<MediaItem>> =
            Futures.immediateFuture(LibraryResult.ofItem(rootItem(), params))

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> =
            Futures.immediateFuture(LibraryResult.ofItemList(children(parentId), params))

        override fun onGetItem(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            mediaId: String,
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val item = findItem(mediaId)
            return Futures.immediateFuture(
                if (item != null) LibraryResult.ofItem(item, null)
                else LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE),
            )
        }

        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
            startIndex: Int,
            startPositionMs: Long,
        ): ListenableFuture<MediaItemsWithStartPosition> {
            val first = mediaItems.firstOrNull()
            return scope.future {
                buildQueue(first?.mediaId.orEmpty(), first?.requestMetadata?.searchQuery)
            }
        }

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>,
        ): ListenableFuture<MutableList<MediaItem>> {
            val first = mediaItems.firstOrNull()
            return scope.future {
                buildQueue(first?.mediaId.orEmpty(), first?.requestMetadata?.searchQuery)
                    .mediaItems.toMutableList()
            }
        }

        /** "Play" po wejściu do auta bez wybierania niczego -> powtórka ostatniego kursu. */
        override fun onPlaybackResumption(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): ListenableFuture<MediaItemsWithStartPosition> =
            scope.future { buildQueue("review|${lastCourse()}", null) }
    }

    companion object {
        private const val ROOT = "root"
        private const val PREFS = "lingua"
    }
}

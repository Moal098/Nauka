package pl.molda.linguadrive.audio

import pl.molda.linguadrive.Config
import pl.molda.linguadrive.model.Card
import pl.molda.linguadrive.model.Course
import pl.molda.linguadrive.model.Lecture
import pl.molda.linguadrive.tts.TtsRenderer
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Gotowy fragment ścieżki: nagranie albo cisza. */
sealed interface Part {
    data class Clip(val file: File, val durationMs: Long) : Part
    data class Silence(val durationMs: Long) : Part
}

/** Przepis na fragment, zanim zostanie zsyntezowany. */
sealed interface PartSpec {
    data class Speak(val text: String, val locale: Locale, val rate: Float) : PartSpec
    data class Pause(val ms: Long) : PartSpec
}

/** Mapa: adres "lesson://…" -> lista fragmentów, z których odtwarzacz składa jedną ścieżkę. */
object CompositionRegistry {
    private val map = ConcurrentHashMap<String, List<Part>>()
    fun put(key: String, parts: List<Part>) { map[key] = parts }
    fun get(key: String): List<Part>? = map[key]
}

object LessonBuilder {

    /** Karta: PL -> pauza na odpowiedź -> wersja obca -> przykład -> tłumaczenie przykładu. */
    fun cardSpecs(course: Course, card: Card, voice: Boolean = false): List<PartSpec> = buildList {
        add(PartSpec.Speak(card.pl, Config.POLISH, Config.RATE_PL))
        add(PartSpec.Pause(if (voice) Config.VOICE_PAUSE_MS else Config.ANSWER_PAUSE_MS))
        add(PartSpec.Speak(card.target, course.locale, Config.RATE_TARGET))
        add(PartSpec.Pause(Config.AFTER_ANSWER_PAUSE_MS))
        card.example?.let {
            add(PartSpec.Speak(it, course.locale, Config.RATE_TARGET))
            add(PartSpec.Pause(Config.AFTER_EXAMPLE_PAUSE_MS))
        }
        card.examplePl?.let { add(PartSpec.Speak(it, Config.POLISH, Config.RATE_PL)) }
        add(PartSpec.Pause(Config.END_OF_CARD_PAUSE_MS))
    }

    fun lectureSpecs(course: Course, lecture: Lecture): List<PartSpec> =
        lecture.segments.flatMap { s ->
            val rate = if (s.lang == "pl") Config.RATE_PL else Config.RATE_TARGET
            listOf(PartSpec.Speak(s.text, course.localeFor(s.lang), rate), PartSpec.Pause(s.pauseMs))
        }

    fun announcement(text: String): List<PartSpec> =
        listOf(PartSpec.Speak(text, Config.POLISH, Config.RATE_PL), PartSpec.Pause(600))

    /** Fragmenty, których nie da się zsyntezować (np. brak głosu), są pomijane. */
    suspend fun render(tts: TtsRenderer, specs: List<PartSpec>): List<Part> =
        specs.mapNotNull { spec ->
            when (spec) {
                is PartSpec.Pause -> Part.Silence(spec.ms)
                is PartSpec.Speak -> tts.render(spec.text, spec.locale, spec.rate)
                    ?.let { Part.Clip(it.file, it.durationMs) }
            }
        }
}

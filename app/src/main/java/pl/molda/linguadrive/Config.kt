package pl.molda.linguadrive

import java.util.Locale

/** Wszystkie "pokrętła" aplikacji w jednym miejscu. */
object Config {
    /** Ile nowych słówek wprowadzać w jednej sesji. */
    const val NEW_CARDS_PER_SESSION = 10

    /** Maksymalna długość sesji (powtórki + nowe). */
    const val MAX_CARDS_PER_SESSION = 40

    /** Czas na odpowiedź na głos po usłyszeniu polskiego słowa. */
    const val ANSWER_PAUSE_MS = 4000L
    const val AFTER_ANSWER_PAUSE_MS = 700L
    const val AFTER_EXAMPLE_PAUSE_MS = 600L
    const val END_OF_CARD_PAUSE_MS = 1200L

    /** Słówko oznaczone "nie umiem" wraca po tylu kartach. */
    const val REQUEUE_OFFSET = 4

    /** Ile kart przygotować przed startem odtwarzania (reszta dogrywa się w tle). */
    const val PRERENDER_FIRST = 3

    /** Czy na początku sesji przypominać, co robią przyciski. */
    const val SPEAK_BUTTON_HINT = true

    /** Tryb głosowy: cisza na odpowiedź (mikrofon słucha w tym czasie). */
    const val VOICE_PAUSE_MS = 8000L

    /** Tryb głosowy: maksymalny czas słuchania odpowiedzi. */
    const val VOICE_LISTEN_MS = 6500L

    const val RATE_PL = 1.0f
    const val RATE_TARGET = 0.9f

    val POLISH: Locale = Locale.forLanguageTag("pl-PL")
}

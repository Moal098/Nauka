package pl.molda.linguadrive.voice

import java.text.Normalizer
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Porównuje to, co usłyszał rozpoznawacz mowy, z poprawną odpowiedzią.
 * Wyrozumiale: ignoruje wielkość liter, akcenty i interpunkcję, toleruje drobne przekłamania.
 */
object AnswerChecker {

    enum class Verdict { CORRECT, CLOSE, WRONG }

    private val ARTICLES = mapOf(
        "it" to setOf("il", "lo", "la", "i", "gli", "le", "l", "un", "uno", "una"),
        "es" to setOf("el", "la", "los", "las", "un", "una", "unos", "unas"),
        "en" to setOf("to", "a", "an", "the"),
    )

    fun check(expected: String, accept: List<String>, heard: List<String>, lang: String): Verdict {
        val targets = (listOf(expected) + accept).map { normalize(it) }.filter { it.isNotEmpty() }
        var best = Verdict.WRONG
        for (raw in heard) {
            val h = normalize(raw)
            if (h.isEmpty()) continue
            for (t in targets) {
                val v = compare(h, t, lang)
                if (v.ordinal < best.ordinal) best = v
                if (best == Verdict.CORRECT) return best
            }
        }
        return best
    }

    private fun compare(h: String, t: String, lang: String): Verdict {
        // 1. Dokładnie (także sklejone/rozdzielone słowa, np. "buon giorno")
        if (containsPhrase(h, t) || h.replace(" ", "") == t.replace(" ", "")) return Verdict.CORRECT

        // 2. Bez rodzajnika albo z innym rodzajnikiem (po angielsku brak "to"/"a" jest OK)
        val core = stripArticle(t, lang)
        val partial = if (lang == "en") Verdict.CORRECT else Verdict.CLOSE
        if (core != t && (containsPhrase(h, core) || stripArticle(h, lang) == core)) return partial

        // 3. Drobne przekłamania rozpoznawania – krótkie słowa oceniamy surowiej
        val threshold = if (t.length <= 8) 0.9 else 0.8
        if (similarity(h, t) >= threshold) return Verdict.CORRECT
        if (core != t && similarity(stripArticle(h, lang), core) >= 0.85) return partial

        return if (similarity(h, t) >= 0.6) Verdict.CLOSE else Verdict.WRONG
    }

    fun normalize(s: String): String {
        val noMarks = Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return noMarks.replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim().replace(Regex("\\s+"), " ")
    }

    private fun stripArticle(t: String, lang: String): String {
        val words = t.split(" ")
        val articles = ARTICLES[lang] ?: return t
        return if (words.size > 1 && words[0] in articles) words.drop(1).joinToString(" ") else t
    }

    private fun containsPhrase(h: String, t: String): Boolean = " $h ".contains(" $t ")

    private fun similarity(a: String, b: String): Double {
        if (a == b) return 1.0
        val longest = max(a.length, b.length)
        if (longest == 0) return 1.0
        return 1.0 - levenshtein(a, b).toDouble() / longest
    }

    private fun levenshtein(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = min(min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            val tmp = prev; prev = cur; cur = tmp
        }
        return prev[b.length]
    }
}

package pl.molda.linguadrive.srs

import android.content.Context
import org.json.JSONObject
import pl.molda.linguadrive.model.Card
import java.io.File
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/** Ocena karty: przycisk "dalej", przycisk "wstecz" albo brak reakcji. */
enum class Rating { KNOWN, UNKNOWN, NONE }

data class CardState(
    val intervalDays: Double,
    val ease: Double,
    val dueDay: Long,
    val reps: Int,
    val lapses: Int,
)

data class Stats(val due: Int, val new: Int, val learned: Int, val total: Int)

/**
 * Uproszczony algorytm SM-2 (jak w Anki). Stan każdego słówka zapisywany
 * w pliku JSON w pamięci aplikacji – osobno dla każdego języka.
 */
class SrsStore private constructor(context: Context, val code: String) {

    private val file = File(context.filesDir, "srs_$code.json")
    private val states = HashMap<String, CardState>()

    init { load() }

    private fun today(): Long = LocalDate.now().toEpochDay()

    @Synchronized
    fun isNew(cardId: String): Boolean = cardId !in states

    /** Sesja: zaległe powtórki (najstarsze najpierw), co trzecią kartę przeplatane nowym słówkiem. */
    @Synchronized
    fun buildSession(cards: List<Card>, newLimit: Int, maxTotal: Int): List<Card> {
        val t = today()
        val due = cards
            .mapNotNull { c -> states[c.id]?.takeIf { it.dueDay <= t }?.let { c to it } }
            .sortedWith(compareBy({ it.second.dueDay }, { it.second.intervalDays }))
            .map { it.first }
        val fresh = cards.filter { it.id !in states }.take(newLimit)

        val result = ArrayList<Card>()
        val d = due.iterator()
        val n = fresh.iterator()
        while ((d.hasNext() || n.hasNext()) && result.size < maxTotal) {
            repeat(3) { if (d.hasNext() && result.size < maxTotal) result += d.next() }
            if (n.hasNext() && result.size < maxTotal) result += n.next()
        }
        return result
    }

    @Synchronized
    fun grade(cardId: String, rating: Rating) {
        val t = today()
        val s = states[cardId]
        val lapses = s?.lapses ?: 0
        val ease = s?.ease ?: 2.5
        val firstTime = s == null || s.reps == 0

        val next = when (rating) {
            Rating.UNKNOWN ->
                CardState(0.0, max(1.3, ease - 0.2), t, 0, lapses + 1)

            Rating.KNOWN ->
                if (firstTime) CardState(1.0, ease, t + 1, 1, lapses)
                else {
                    val i = max(1.0, s!!.intervalDays * s.ease)
                    CardState(i, min(3.0, ease + 0.05), t + i.roundToLong(), s.reps + 1, lapses)
                }

            Rating.NONE ->
                if (firstTime) CardState(1.0, max(1.3, ease - 0.1), t + 1, 1, lapses)
                else {
                    val i = max(1.0, s!!.intervalDays * 1.2)
                    CardState(i, max(1.3, ease - 0.15), t + i.roundToLong(), s.reps + 1, lapses)
                }
        }
        states[cardId] = next
        save()
    }

    @Synchronized
    fun stats(cards: List<Card>): Stats {
        val t = today()
        var due = 0
        var new = 0
        var learned = 0
        for (c in cards) {
            val s = states[c.id]
            if (s == null) new++ else {
                if (s.dueDay <= t) due++
                if (s.intervalDays >= 21) learned++
            }
        }
        return Stats(due, new, learned, cards.size)
    }

    @Synchronized
    fun reset() {
        states.clear()
        save()
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val json = JSONObject(file.readText())
            for (id in json.keys()) {
                val o = json.getJSONObject(id)
                states[id] = CardState(
                    o.getDouble("i"), o.getDouble("e"), o.getLong("d"), o.getInt("r"), o.getInt("l"),
                )
            }
        }
    }

    private fun save() {
        val json = JSONObject()
        for ((id, s) in states) {
            json.put(id, JSONObject().apply {
                put("i", s.intervalDays); put("e", s.ease); put("d", s.dueDay)
                put("r", s.reps); put("l", s.lapses)
            })
        }
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.toString())
        tmp.renameTo(file)
    }

    companion object {
        private val instances = HashMap<String, SrsStore>()

        @Synchronized
        fun get(context: Context, code: String): SrsStore =
            instances.getOrPut(code) { SrsStore(context.applicationContext, code) }
    }
}

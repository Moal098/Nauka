package pl.molda.linguadrive.stats

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pl.molda.linguadrive.srs.Rating
import java.io.File
import java.time.LocalDate

data class DayStat(val date: LocalDate, val reviews: Int, val known: Int, val unknown: Int, val hard: Int)

/** Dzienne liczniki powtórek – do serii dni, wykresu i trafności. */
class ProgressLog private constructor(context: Context) {

    private val file = File(context.filesDir, "progress.json")
    private val days = HashMap<Long, IntArray>() // epochDay -> [powtórki, umiem, nie umiem, trudne]

    init { load() }

    @Synchronized
    fun record(rating: Rating) {
        val d = days.getOrPut(LocalDate.now().toEpochDay()) { IntArray(4) }
        d[0]++
        when (rating) {
            Rating.KNOWN -> d[1]++
            Rating.UNKNOWN -> d[2]++
            Rating.NONE -> d[3]++
        }
        save()
    }

    @Synchronized
    fun lastDays(n: Int): List<DayStat> {
        val today = LocalDate.now()
        return (n - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val a = days[date.toEpochDay()] ?: IntArray(4)
            DayStat(date, a[0], a[1], a[2], a[3])
        }
    }

    /** Ile dni z rzędu była co najmniej jedna powtórka (dzisiaj jeszcze nie przerywa serii). */
    @Synchronized
    fun streak(): Int {
        var day = LocalDate.now().toEpochDay()
        if ((days[day]?.get(0) ?: 0) == 0) day -= 1
        var count = 0
        while ((days[day]?.get(0) ?: 0) > 0) {
            count++
            day--
        }
        return count
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val json = JSONObject(file.readText())
            for (key in json.keys()) {
                val arr = json.getJSONArray(key)
                days[key.toLong()] = IntArray(4) { arr.optInt(it) }
            }
        }
    }

    private fun save() {
        val json = JSONObject()
        for ((day, a) in days) json.put(day.toString(), JSONArray(a.toList()))
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.toString())
        tmp.renameTo(file)
    }

    companion object {
        @Volatile private var instance: ProgressLog? = null

        fun get(context: Context): ProgressLog =
            instance ?: synchronized(this) {
                instance ?: ProgressLog(context.applicationContext).also { instance = it }
            }
    }
}

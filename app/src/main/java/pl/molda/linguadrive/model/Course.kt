package pl.molda.linguadrive.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pl.molda.linguadrive.Config
import java.util.Locale

data class Card(
    val id: String,
    val pl: String,
    val target: String,
    val example: String?,
    val examplePl: String?,
    val level: String?,
    /** Dodatkowe akceptowane odpowiedzi (np. "3" dla "tre"). */
    val accept: List<String> = emptyList(),
)

/** Fragment wykładu: [lang] = "pl" albo kod języka kursu; [pauseMs] = cisza po fragmencie. */
data class Segment(val lang: String, val text: String, val pauseMs: Long)

data class Lecture(val id: String, val title: String, val segments: List<Segment>)

data class Course(
    val code: String,
    val name: String,
    val locale: Locale,
    val cards: List<Card>,
    val lectures: List<Lecture>,
) {
    fun localeFor(lang: String): Locale = if (lang == "pl") Config.POLISH else locale
}

/** Kursy wczytywane z assets/courses/<kod>.json */
object Courses {
    val CODES = listOf("en", "it", "es")

    @Volatile private var cache: Map<String, Course>? = null

    fun all(context: Context): Map<String, Course> =
        cache ?: synchronized(this) {
            cache ?: CODES.associateWith { load(context.applicationContext, it) }.also { cache = it }
        }

    fun get(context: Context, code: String): Course? = all(context)[code]

    private fun load(context: Context, code: String): Course {
        val raw = context.assets.open("courses/$code.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val json = JSONObject(raw)

        val cards = json.getJSONArray("cards").objects().map { o ->
            Card(
                id = o.getString("id"),
                pl = o.getString("pl"),
                target = o.getString("target"),
                example = o.optText("example"),
                examplePl = o.optText("examplePl"),
                level = o.optText("level"),
                accept = o.optJSONArray("accept")?.let { a -> (0 until a.length()).map { a.getString(it) } }
                    ?: emptyList(),
            )
        }

        val lectures = (json.optJSONArray("lectures") ?: JSONArray()).objects().map { o ->
            Lecture(
                id = o.getString("id"),
                title = o.getString("title"),
                segments = o.getJSONArray("segments").objects().map { s ->
                    Segment(s.getString("lang"), s.getString("text"), s.optLong("pause", 500L))
                },
            )
        }

        return Course(
            code = code,
            name = json.getString("name"),
            locale = Locale.forLanguageTag(json.getString("locale")),
            cards = cards,
            lectures = lectures,
        )
    }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    private fun JSONObject.optText(key: String): String? =
        if (has(key) && !isNull(key)) getString(key).takeIf { it.isNotBlank() } else null
}

package pl.molda.linguadrive.voice

import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArraySet

/** Ostatni wynik rozpoznawania – pokazywany w aplikacji na telefonie. */
object VoiceLog {
    private val main = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArraySet<(String) -> Unit>()

    @Volatile var last: String? = null
        private set

    fun post(message: String) {
        last = message
        main.post { listeners.forEach { it(message) } }
    }

    fun add(listener: (String) -> Unit) { listeners.add(listener) }
    fun remove(listener: (String) -> Unit) { listeners.remove(listener) }
}

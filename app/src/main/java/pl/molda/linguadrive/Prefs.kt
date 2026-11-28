package pl.molda.linguadrive

import android.content.Context

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("lingua", Context.MODE_PRIVATE)

    fun voiceEnabled(c: Context): Boolean = sp(c).getBoolean("voice", false)

    fun setVoiceEnabled(c: Context, on: Boolean) {
        sp(c).edit().putBoolean("voice", on).apply()
    }
}

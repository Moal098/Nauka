package pl.molda.linguadrive.ui

import android.content.Context
import android.content.res.Configuration

/** Kolory aplikacji – jasne i ciemne, zgodnie z ustawieniem telefonu. */
class Palette(val dark: Boolean) {
    private fun c(light: Long, dark: Long) = (if (this.dark) dark else light).toInt()

    val bg = c(0xFFF3F5F9, 0xFF0E1318)
    val surface = c(0xFFFFFFFF, 0xFF18202A)
    val outline = c(0xFFE3E8EF, 0xFF26313D)
    val outlineStrong = c(0xFFC5CFDB, 0xFF3A4757)
    val primary = c(0xFF0B5394, 0xFF7DB8F0)
    val onPrimary = c(0xFFFFFFFF, 0xFF0B1A2A)
    val primaryContainer = c(0xFFDCEAF8, 0xFF1F3A57)
    val onPrimaryContainer = c(0xFF0B3D6B, 0xFFCFE4FA)
    val primarySoft = c(0xFFA9CBEE, 0xFF3D6A96)
    val text = c(0xFF1B2430, 0xFFE7ECF2)
    val textMuted = c(0xFF5E6B7A, 0xFF9AA6B4)
    val success = c(0xFF2E9D57, 0xFF5CC985)
    val successContainer = c(0xFFDDF3E4, 0xFF1E3A2A)
    val danger = c(0xFFD64545, 0xFFEF6B6B)
    val dangerContainer = c(0xFFFBE3E3, 0xFF3D2222)
    val track = c(0xFFE6EBF2, 0xFF26313D)
    val ripple = c(0x220B5394, 0x33FFFFFF)
    val accent = c(0xFFFFB300, 0xFFFFC233)
    val headerStart = c(0xFF0B5394, 0xFF0B3D6B)
    val headerEnd = c(0xFF2A7BD0, 0xFF1F5FA3)

    companion object {
        fun of(context: Context): Palette {
            val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            return Palette(night == Configuration.UI_MODE_NIGHT_YES)
        }
    }
}

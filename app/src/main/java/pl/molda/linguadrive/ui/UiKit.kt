package pl.molda.linguadrive.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import kotlin.math.max

/** Drobne "klocki" interfejsu budowane w kodzie, w jednym stylu. */
class UiKit(private val ctx: Context, val p: Palette) {

    enum class Style { FILLED, TONAL, OUTLINED, TEXT }

    private val density = ctx.resources.displayMetrics.density
    fun dp(v: Int): Int = (v * density).toInt()
    fun dpf(v: Float): Float = v * density

    fun column() = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }

    fun row() = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    fun lp(
        w: Int = MATCH, h: Int = WRAP, weight: Float = 0f,
        start: Int = 0, top: Int = 0, end: Int = 0, bottom: Int = 0,
    ) = LinearLayout.LayoutParams(w, h, weight).apply { setMargins(dp(start), dp(top), dp(end), dp(bottom)) }

    fun rounded(color: Int, radiusDp: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dpf(radiusDp.toFloat())
        stroke?.let { setStroke(dp(1), it) }
    }

    private fun ripple(content: Drawable, radiusDp: Int): Drawable =
        RippleDrawable(ColorStateList.valueOf(p.ripple), content, rounded(Color.WHITE, radiusDp))

    fun card(): LinearLayout = column().apply {
        background = rounded(p.surface, 20, p.outline)
        setPadding(dp(16), dp(16), dp(16), dp(16))
        layoutParams = lp(bottom = 12)
    }

    fun text(
        s: CharSequence, sizeSp: Float, bold: Boolean = false, muted: Boolean = false, color: Int? = null,
    ) = TextView(ctx).apply {
        text = s
        textSize = sizeSp
        setTextColor(color ?: if (muted) p.textMuted else p.text)
        if (bold) typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setLineSpacing(0f, 1.15f)
    }

    fun sectionLabel(s: String) = text(s.uppercase(), 12f, bold = true, muted = true).apply {
        letterSpacing = 0.08f
        layoutParams = lp(start = 4, top = 14, bottom = 8)
    }

    fun button(label: String, style: Style, onClick: () -> Unit) = TextView(ctx).apply {
        text = label
        textSize = 15f
        gravity = Gravity.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        val (bg, fg, stroke) = when (style) {
            Style.FILLED -> Triple(p.primary, p.onPrimary, null)
            Style.TONAL -> Triple(p.primaryContainer, p.onPrimaryContainer, null)
            Style.OUTLINED -> Triple(Color.TRANSPARENT, p.primary, p.outlineStrong)
            Style.TEXT -> Triple(Color.TRANSPARENT, p.textMuted, null)
        }
        setTextColor(fg)
        background = ripple(rounded(bg, 14, stroke), 14)
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    fun roundButton(symbol: String, bg: Int, fg: Int, sizeDp: Int, onClick: () -> Unit) = TextView(ctx).apply {
        text = symbol
        textSize = sizeDp / 2.8f
        gravity = Gravity.CENTER
        setTextColor(fg)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        background = RippleDrawable(
            ColorStateList.valueOf(p.ripple),
            GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(bg) },
            null,
        )
        isClickable = true
        setOnClickListener { onClick() }
    }

    fun chip(s: String) = text(s, 13f, bold = true, color = Color.WHITE).apply {
        background = rounded(0x33FFFFFF, 14)
        setPadding(dp(12), dp(6), dp(12), dp(6))
    }

    fun badge(s: String) = text(s, 13f, bold = true, color = Color.BLACK).apply {
        background = rounded(p.accent, 12)
        setPadding(dp(10), dp(3), dp(10), dp(3))
    }

    fun divider() = View(ctx).apply {
        setBackgroundColor(p.outline)
        layoutParams = lp(h = dp(1), top = 14, bottom = 14)
    }

    /** Pasek: zielony = opanowane, niebieski = w nauce, tło = jeszcze nie widziane. */
    fun progress(max: Int, value: Int, secondary: Int) =
        ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = false
            val layers = LayerDrawable(
                arrayOf(
                    rounded(p.track, 8),
                    ClipDrawable(rounded(p.primarySoft, 8), Gravity.START, ClipDrawable.HORIZONTAL),
                    ClipDrawable(rounded(p.success, 8), Gravity.START, ClipDrawable.HORIZONTAL),
                ),
            )
            layers.setId(0, android.R.id.background)
            layers.setId(1, android.R.id.secondaryProgress)
            layers.setId(2, android.R.id.progress)
            progressDrawable = layers
            this.max = max(1, max)
            progress = value
            secondaryProgress = secondary
        }

    companion object {
        const val MATCH = LinearLayout.LayoutParams.MATCH_PARENT
        const val WRAP = LinearLayout.LayoutParams.WRAP_CONTENT
    }
}

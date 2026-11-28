package pl.molda.linguadrive.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import pl.molda.linguadrive.stats.DayStat
import java.time.LocalDate
import kotlin.math.max

/** Słupki z ostatnich dni: wysokość = liczba powtórek, zielona część = "umiem". */
class BarChartView(context: Context, private val p: Palette) : View(context) {

    var days: List<DayStat> = emptyList()
        set(value) { field = value; invalidate() }

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density

    private val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.primarySoft }
    private val knownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.success }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.track }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = p.textMuted; textSize = dp(11f); textAlign = Paint.Align.CENTER
    }
    private val todayPaint = Paint(labelPaint).apply {
        color = p.primary; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val valuePaint = Paint(labelPaint).apply { color = p.text; textSize = dp(10f) }
    private val rect = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), dp(150f).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (days.isEmpty()) return
        val labelH = dp(20f)
        val top = dp(16f)
        val chartH = height - labelH - top
        val maxValue = max(1, days.maxOf { it.reviews })
        val slot = width.toFloat() / days.size
        val barW = slot * 0.56f
        val r = dp(5f)
        val today = LocalDate.now()

        days.forEachIndexed { i, d ->
            val cx = slot * i + slot / 2
            val left = cx - barW / 2
            val right = cx + barW / 2
            val bottom = top + chartH
            if (d.reviews == 0) {
                rect.set(left, bottom - dp(3f), right, bottom)
                canvas.drawRoundRect(rect, r, r, emptyPaint)
            } else {
                val totalH = chartH * d.reviews / maxValue
                rect.set(left, bottom - totalH, right, bottom)
                canvas.drawRoundRect(rect, r, r, totalPaint)
                val knownH = chartH * d.known / maxValue
                if (knownH > 0) {
                    rect.set(left, bottom - knownH, right, bottom)
                    canvas.drawRoundRect(rect, r, r, knownPaint)
                }
                if (d.reviews == maxValue || d.date == today) {
                    canvas.drawText(d.reviews.toString(), cx, bottom - totalH - dp(4f), valuePaint)
                }
            }
            val label = DAY_NAMES[d.date.dayOfWeek.value - 1]
            canvas.drawText(label, cx, height - dp(4f), if (d.date == today) todayPaint else labelPaint)
        }
    }

    companion object {
        private val DAY_NAMES = arrayOf("pn", "wt", "śr", "cz", "pt", "so", "nd")
    }
}

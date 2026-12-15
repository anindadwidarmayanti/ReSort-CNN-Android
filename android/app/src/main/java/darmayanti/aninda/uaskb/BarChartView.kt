package darmayanti.aninda.uaskb

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View

class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var data: List<Pair<String, Int>> = emptyList()

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9E9E9E"); strokeWidth = 3f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1B1B1B")
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 12f, resources.displayMetrics
        )
        textAlign = Paint.Align.CENTER
    }
    private val colors = listOf(
        "#8D6E63", "#2E7D32", "#0097A7", "#546E7A", "#F9A825", "#1565C0"
    ).map { Color.parseColor(it) }

    fun setData(newData: List<Pair<String, Int>>) {
        data = newData
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val maxValue = maxOf(data.maxOf { it.second }, 1)
        val left = 8f
        val right = width - 8f
        val top = textPaint.textSize * 2.5f
        val bottom = height - textPaint.textSize * 2.5f
        val slot = (right - left) / data.size
        val barWidth = slot * 0.6f

        data.forEachIndexed { i, (label, count) ->
            val cx = left + slot * i + slot / 2
            val barHeight = (bottom - top) * count / maxValue
            barPaint.color = colors[i % colors.size]
            canvas.drawRect(cx - barWidth / 2, bottom - barHeight, cx + barWidth / 2, bottom, barPaint)
            canvas.drawText(count.toString(), cx, bottom - barHeight - 12f, textPaint)
            canvas.drawText(label, cx, bottom + textPaint.textSize * 1.6f, textPaint)
        }
        canvas.drawLine(left, bottom, right, bottom, axisPaint)
    }
}
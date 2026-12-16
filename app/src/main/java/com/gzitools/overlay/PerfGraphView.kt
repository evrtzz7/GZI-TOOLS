package com.gzitools.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.gzitools.ui.Pal

/**
 * Compact 60-sample real-time FPS (green) & CPU (amber) line graph for the in-game HUD.
 */
class PerfGraphView(ctx: Context) : View(ctx) {
    private val maxSamples = 40
    private val fpsHistory = ArrayDeque<Int>(maxSamples)
    private val cpuHistory = ArrayDeque<Int>(maxSamples)

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#14191D")
        style = Paint.Style.FILL
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#242D34")
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }
    private val fpsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Pal.GREEN
        strokeWidth = 2.5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val cpuPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFB347")
        strokeWidth = 2f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()

    var maxFpsRef: Int = 60

    fun push(fps: Int, cpu: Int) {
        if (fpsHistory.size >= maxSamples) fpsHistory.removeFirst()
        if (cpuHistory.size >= maxSamples) cpuHistory.removeFirst()
        fpsHistory.addLast(fps.coerceAtLeast(0))
        cpuHistory.addLast(cpu.coerceIn(0, 100))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 4f || h <= 4f) return

        canvas.drawRoundRect(0f, 0f, w, h, 8f, 8f, bgPaint)
        canvas.drawLine(0f, h * 0.5f, w, h * 0.5f, gridPaint)

        drawSeries(canvas, cpuHistory, 100f, w, h, cpuPaint)
        drawSeries(canvas, fpsHistory, maxOf(60, maxFpsRef).toFloat(), w, h, fpsPaint)
    }

    private fun drawSeries(canvas: Canvas, data: ArrayDeque<Int>, maxVal: Float, w: Float, h: Float, p: Paint) {
        if (data.size < 2) return
        path.reset()
        val step = w / (maxSamples - 1).toFloat()
        val startIdx = maxSamples - data.size
        data.forEachIndexed { i, v ->
            val x = (startIdx + i) * step
            val norm = (v / maxVal).coerceIn(0f, 1f)
            val y = h - 4f - norm * (h - 8f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, p)
    }
}

package com.gzitools.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import com.gzitools.ui.Pal
import com.gzitools.ui.dp
import com.gzitools.ui.head
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hexagonal tactical action tile with crisp vector icons (zero emojis).
 * iconKind:
 * 0 = text glyph, 1 = audio, 2 = brightness, 3 = crosshair,
 * 4 = screen/reso, 5 = touch/sensi, 6 = clean/ram, 7 = lock
 */
class HexTile(
    ctx: Context,
    var glyph: String,
    var sub: String,
    var iconKind: Int = 0
) : View(ctx) {
    var lit: Boolean = false
        set(v) {
            field = v
            invalidate()
        }

    var locked: Boolean = false
        set(v) {
            field = v
            alpha = if (v) 0.42f else 1.0f
        }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ln = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Pal.LINE2
    }
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Pal.TEXT
    }
    private val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = ctx.dp(14).toFloat()
        color = Pal.TEXT
        typeface = ctx.head()
    }
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = ctx.dp(7).toFloat()
        color = Pal.MUTED
        typeface = ctx.head()
    }
    private val path = Path()

    init {
        isClickable = true
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val r = (w / 2f) - context.dp(2)
        if (r <= 0f) return
        val hh = 0.866f * r
        val cx = w / 2f
        val cy = context.dp(2) + hh

        path.reset()
        path.moveTo(cx - r, cy)
        path.lineTo(cx - r / 2f, cy - hh)
        path.lineTo(cx + r / 2f, cy - hh)
        path.lineTo(cx + r, cy)
        path.lineTo(cx + r / 2f, cy + hh)
        path.lineTo(cx - r / 2f, cy + hh)
        path.close()

        fill.color = if (lit) Color.argb(255, 118, 25, 19) else Pal.CARD2
        c.drawPath(path, fill)

        ln.color = if (lit) Pal.RED else Pal.LINE2
        ln.strokeWidth = context.dp(if (lit) 2 else 1).toFloat()
        c.drawPath(path, ln)

        iconPaint.color = if (lit) Pal.ON_RED else Pal.TEXT
        iconPaint.strokeWidth = context.dp(1).toFloat() * 1.6f
        val ir = r * 0.42f

        when (iconKind) {
            1 -> drawSpeaker(c, cx, cy, ir)
            2 -> drawSun(c, cx, cy, ir)
            3 -> drawTarget(c, cx, cy, ir)
            4 -> drawScreen(c, cx, cy, ir)
            5 -> drawBolt(c, cx, cy, ir)
            6 -> drawClean(c, cx, cy, ir)
            7 -> drawLock(c, cx, cy, ir)
            else -> {
                gp.color = if (lit) Pal.ON_RED else Pal.TEXT
                c.drawText(glyph, cx, cy + gp.textSize * 0.35f, gp)
            }
        }
        sp.color = if (lit) Pal.RED else Pal.MUTED
        c.drawText(sub, cx, cy + hh + context.dp(11), sp)
    }

    private fun drawSpeaker(c: Canvas, cx: Float, cy: Float, r: Float) {
        val p = Path()
        p.moveTo(cx - r * 0.8f, cy - r * 0.35f)
        p.lineTo(cx - r * 0.35f, cy - r * 0.35f)
        p.lineTo(cx + r * 0.25f, cy - r * 0.75f)
        p.lineTo(cx + r * 0.25f, cy + r * 0.75f)
        p.lineTo(cx - r * 0.35f, cy + r * 0.35f)
        p.lineTo(cx - r * 0.8f, cy + r * 0.35f)
        p.close()
        c.drawPath(p, iconPaint)
        c.drawArc(RectF(cx + r * 0.25f, cy - r * 0.45f, cx + r * 0.85f, cy + r * 0.45f), -50f, 100f, false, iconPaint)
    }

    private fun drawSun(c: Canvas, cx: Float, cy: Float, r: Float) {
        c.drawCircle(cx, cy, r * 0.42f, iconPaint)
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val x1 = cx + (r * 0.65f * cos(a)).toFloat()
            val y1 = cy + (r * 0.65f * sin(a)).toFloat()
            val x2 = cx + (r * 0.95f * cos(a)).toFloat()
            val y2 = cy + (r * 0.95f * sin(a)).toFloat()
            c.drawLine(x1, y1, x2, y2, iconPaint)
        }
    }

    private fun drawTarget(c: Canvas, cx: Float, cy: Float, r: Float) {
        c.drawCircle(cx, cy, r * 0.68f, iconPaint)
        c.drawLine(cx - r, cy, cx + r, cy, iconPaint)
        c.drawLine(cx, cy - r, cx, cy + r, iconPaint)
    }

    private fun drawScreen(c: Canvas, cx: Float, cy: Float, r: Float) {
        c.drawRect(cx - r * 0.85f, cy - r * 0.62f, cx + r * 0.85f, cy + r * 0.62f, iconPaint)
        c.drawLine(cx - r * 0.45f, cy + r * 0.2f, cx + r * 0.45f, cy - r * 0.2f, iconPaint)
    }

    private fun drawBolt(c: Canvas, cx: Float, cy: Float, r: Float) {
        val p = Path()
        p.moveTo(cx + r * 0.15f, cy - r * 0.9f)
        p.lineTo(cx - r * 0.55f, cy + r * 0.08f)
        p.lineTo(cx + r * 0.05f, cy + r * 0.08f)
        p.lineTo(cx - r * 0.15f, cy + r * 0.9f)
        p.lineTo(cx + r * 0.55f, cy - r * 0.08f)
        p.lineTo(cx - r * 0.05f, cy - r * 0.08f)
        p.close()
        c.drawPath(p, iconPaint)
    }

    private fun drawClean(c: Canvas, cx: Float, cy: Float, r: Float) {
        c.drawRect(cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy + r * 0.55f, iconPaint)
        c.drawLine(cx - r * 0.85f, cy - r * 0.25f, cx - r * 0.55f, cy - r * 0.25f, iconPaint)
        c.drawLine(cx - r * 0.85f, cy + r * 0.25f, cx - r * 0.55f, cy + r * 0.25f, iconPaint)
        c.drawLine(cx + r * 0.55f, cy - r * 0.25f, cx + r * 0.85f, cy - r * 0.25f, iconPaint)
        c.drawLine(cx + r * 0.55f, cy + r * 0.25f, cx + r * 0.85f, cy + r * 0.25f, iconPaint)
    }

    private fun drawLock(c: Canvas, cx: Float, cy: Float, r: Float) {
        c.drawRect(cx - r * 0.55f, cy - r * 0.1f, cx + r * 0.55f, cy + r * 0.72f, iconPaint)
        c.drawArc(RectF(cx - r * 0.36f, cy - r * 0.75f, cx + r * 0.36f, cy + r * 0.05f), 180f, 180f, false, iconPaint)
    }
}

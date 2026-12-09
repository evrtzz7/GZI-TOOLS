package com.gzitools.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.gzitools.R

object Pal {
    val BG = Color.parseColor("#08090A")
    val CARD = Color.parseColor("#0F1113")
    val CARD2 = Color.parseColor("#14171A")
    val LINE = Color.parseColor("#23272B")
    val LINE2 = Color.parseColor("#31363B")

    val RED = Color.parseColor("#E23B2E")
    val RED_HI = Color.parseColor("#F04A3C")
    val RED_DIM = Color.parseColor("#8E2A22")
    val RED_SOFT = Color.argb(28, 226, 59, 46)
    val ON_RED = Color.parseColor("#F5F7F8")

    val STEEL = Color.parseColor("#8A939C")
    val STEEL_HI = Color.parseColor("#B4BCC4")

    // Compatibility aliases
    val GREEN = RED
    val GREEN_SOFT = RED_SOFT
    val GREEN_D = RED_DIM
    val ON_GREEN = ON_RED

    val TEXT = Color.parseColor("#E4E7EA")
    val MUTED = Color.parseColor("#8A939C")
    val WARN = Color.parseColor("#FFB020")
    val BAD = Color.parseColor("#FF5A6E")
    val CYAN = STEEL_HI
}

const val MATCH = -1
const val WRAP = -2

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

fun Context.head(): Typeface = resources.getFont(R.font.oxanium_bold)

fun Context.body(): Typeface = resources.getFont(R.font.chakra_petch_medium)

fun chamferPath(l: Float, t: Float, r: Float, b: Float, cut: Float, diag: Boolean): Path {
    val p = Path()
    if (diag) {
        p.moveTo(l, t)
        p.lineTo(r, t)
        p.lineTo(r, b - cut)
        p.lineTo(r - cut, b)
        p.lineTo(l, b)
    } else {
        p.moveTo(l + cut, t)
        p.lineTo(r - cut, t)
        p.lineTo(r, t + cut)
        p.lineTo(r, b - cut)
        p.lineTo(r - cut, b)
        p.lineTo(l + cut, b)
        p.lineTo(l, b - cut)
        p.lineTo(l, t + cut)
    }
    p.close()
    return p
}

fun chamferOutline(cut: Float, diag: Boolean): ViewOutlineProvider =
    object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            if (view.width > 0 && view.height > 0) {
                outline.setConvexPath(
                    chamferPath(0f, 0f, view.width.toFloat(), view.height.toFloat(), cut, diag)
                )
            }
        }
    }

class ChamferBg(
    private val cut: Float,
    private val sw: Float,
    fillColor: Int = Color.argb(242, 15, 17, 19),
    private val strokeColor: Int = Pal.LINE2,
    private val glowOn: Boolean = false,
    private val diag: Boolean = true
) : Drawable() {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(46, 226, 59, 46)
        style = Paint.Style.STROKE
        strokeWidth = sw * 3f
    }
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = strokeColor
        style = Paint.Style.STROKE
        strokeWidth = sw
    }

    override fun draw(c: Canvas) {
        val ins = if (glowOn) sw * 1.5f else sw / 2f
        val b = bounds
        val p = chamferPath(b.left + ins, b.top + ins, b.right - ins, b.bottom - ins, cut, diag)
        if (Color.alpha(fill.color) > 0) c.drawPath(p, fill)
        if (glowOn) c.drawPath(p, glow)
        if (strokeColor != 0 && sw > 0f) c.drawPath(p, line)
    }

    override fun getOutline(outline: Outline) {
        val b = bounds
        if (b.width() > 0 && b.height() > 0) {
            outline.setConvexPath(
                chamferPath(b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), b.bottom.toFloat(), cut, diag)
            )
        }
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(cf: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

class GridBg(ctx: Context) : View(ctx) {
    private val gp = Paint().apply {
        color = Color.argb(9, 200, 205, 212)
        strokeWidth = 1f
    }
    private val glow1 = Paint()
    private val step = ctx.dp(26).toFloat()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        val wf = w.toFloat()
        glow1.shader = RadialGradient(
            wf * 0.25f, 0f, wf * 0.85f,
            Color.argb(22, 226, 59, 46), 0, Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(c: Canvas) {
        val wf = width.toFloat()
        val hf = height.toFloat()
        c.drawColor(Pal.BG)
        var x = 0f
        while (x < wf) {
            c.drawLine(x, 0f, x, hf, gp)
            x += step
        }
        var y = 0f
        while (y < hf) {
            c.drawLine(0f, y, wf, y, gp)
            y += step
        }
        c.drawRect(0f, 0f, wf, hf, glow1)
    }
}

class Stripes(ctx: Context) : View(ctx) {
    private val p = Paint().apply {
        color = Color.argb(10, 200, 205, 212)
        strokeWidth = ctx.dp(2).toFloat()
    }
    private val step = ctx.dp(16).toFloat()

    override fun onDraw(c: Canvas) {
        val wf = width.toFloat()
        val hf = height.toFloat()
        var x = -hf
        while (x < wf) {
            c.drawLine(x, hf, x + hf, 0f, p)
            x += step
        }
    }
}

fun shape(fill: Int, radius: Float, stroke: Int = 0, sw: Int = 0): Drawable =
    ChamferBg(radius * 0.6f, sw.toFloat(), fill, stroke, glowOn = false, diag = true)

fun Context.tx(
    s: String,
    sp: Float,
    color: Int = Pal.TEXT,
    heading: Boolean = false
): TextView = TextView(this).apply {
    text = s
    textSize = sp
    setTextColor(color)
    typeface = if (heading) head() else body()
}

fun Context.btn(
    label: String,
    primary: Boolean = true,
    onClick: () -> Unit
): TextView = TextView(this).apply {
    text = label
    textSize = 12.5f
    typeface = head()
    letterSpacing = 0.08f
    gravity = Gravity.CENTER
    setTextColor(if (primary) Pal.ON_RED else Pal.STEEL_HI)
    background = ChamferBg(
        dp(10).toFloat(),
        dp(1).toFloat(),
        if (primary) Pal.RED else Pal.CARD2,
        if (primary) 0 else Pal.LINE2,
        glowOn = false,
        diag = true
    )
    setPadding(dp(18), dp(11), dp(18), dp(11))
    isClickable = true
    setOnClickListener { onClick() }
}

fun Context.pill(label: String, color: Int = Pal.RED, fill: Int = Pal.RED_SOFT): TextView =
    tx(label, 10f, color, true).apply {
        letterSpacing = 0.08f
        background = shape(fill, dp(8).toFloat(), color, dp(1))
        setPadding(dp(8), dp(3), dp(8), dp(3))
    }

fun Context.card(accent: Boolean = false): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = ChamferBg(
        dp(14).toFloat(),
        dp(1).toFloat(),
        Pal.CARD,
        if (accent) Pal.LINE2 else Pal.LINE,
        glowOn = false,
        diag = true
    )
    setPadding(dp(16), dp(14), dp(16), dp(14))
}

fun Context.styledSwitch(checked: Boolean = false, onChanged: (Boolean) -> Unit): Switch =
    Switch(this).apply {
        isChecked = checked
        thumbTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(Pal.RED, Pal.MUTED)
        )
        trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(Color.argb(110, 226, 59, 46), Pal.LINE2)
        )
        setOnCheckedChangeListener { _, isChecked -> onChanged(isChecked) }
    }

fun Context.tintSeek(sb: SeekBar) {
    sb.progressTintList = ColorStateList.valueOf(Pal.RED)
    sb.thumbTintList = ColorStateList.valueOf(Pal.RED)
    sb.progressBackgroundTintList = ColorStateList.valueOf(Pal.LINE2)
}

fun LinearLayout.add(
    v: View,
    w: Int = MATCH,
    h: Int = WRAP,
    weight: Float = 0f,
    l: Int = 0,
    t: Int = 0,
    r: Int = 0,
    b: Int = 0
) {
    val lp = LinearLayout.LayoutParams(w, h, weight).apply {
        setMargins(context.dp(l), context.dp(t), context.dp(r), context.dp(b))
    }
    addView(v, lp)
}

fun FrameLayout.banner(msg: String, isWarn: Boolean = false) {
    val ctx = context
    val bgCol = if (isWarn) Pal.WARN else Pal.RED
    val prefix = if (isWarn) "AVISO  ·  " else "OK  ·  "
    val t = ctx.tx(prefix + msg, 12f, Pal.ON_RED, true).apply {
        gravity = Gravity.CENTER
        background = ChamferBg(ctx.dp(8).toFloat(), 0f, bgCol, 0, glowOn = false, diag = true)
        setPadding(ctx.dp(16), ctx.dp(10), ctx.dp(16), ctx.dp(10))
        alpha = 0f
    }
    val lp = FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
        topMargin = ctx.dp(14)
    }
    addView(t, lp)
    t.animate().alpha(1f).setDuration(150L).withEndAction {
        t.animate().alpha(0f).setStartDelay(2100L).setDuration(260L).withEndAction {
            removeView(t)
        }.start()
    }.start()
}

fun drawableToBitmap(d: android.graphics.drawable.Drawable, size: Int = 256): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    d.setBounds(0, 0, size, size)
    d.draw(c)
    return bmp
}

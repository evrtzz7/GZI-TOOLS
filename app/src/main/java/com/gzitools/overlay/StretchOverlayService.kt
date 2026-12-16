package com.gzitools.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import com.gzitools.core.Engine
import com.gzitools.core.Store
import java.util.Locale
import kotlin.math.abs

class StretchOverlayService : Service() {

    companion object {
        const val ACTION_START = "com.gzitools.stretch.START"
        const val ACTION_RESTORE = "com.gzitools.stretch.RESTORE"
        const val ACTION_STOP = "com.gzitools.stretch.STOP"
        private const val CHANNEL_ID = "gzi_stretch_channel"
        private const val NOTIF_ID = 4102

        @Volatile
        var running = false
    }

    private lateinit var wm: WindowManager
    private var bubbleView: View? = null
    private var panelView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var bubbleParams: WindowManager.LayoutParams? = null

    private var currentMultiplier = 1.20f
    private var currentSharp = 1.00f
    private var nativeDims = Engine.DisplayDims(1080, 2400, 420)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val st = Store(this)
        currentMultiplier = st.stretchScale.coerceIn(1.00f, 1.60f)
        currentSharp = st.stretchSharp.coerceIn(1.00f, 1.35f)
        startForegroundCompat()
        running = true
        Thread {
            nativeDims = Engine.readNativeDims(this)
        }.start()
        showBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_RESTORE -> {
                Thread {
                    Engine.restoreStretchResolution(this)
                }.start()
                currentMultiplier = 1.00f
                currentSharp = 1.00f
                Toast.makeText(this, "Tela restaurada para o padrão", Toast.LENGTH_SHORT).show()
            }
            ACTION_STOP -> {
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startForegroundCompat() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Tela Esticada (Beta)", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(ch)
        }
        val restoreIntent = Intent(this, StretchOverlayService::class.java).apply { action = ACTION_RESTORE }
        val piRestore = PendingIntent.getService(
            this, 1, restoreIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, StretchOverlayService::class.java).apply { action = ACTION_STOP }
        val piStop = PendingIntent.getService(
            this, 2, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notif = builder
            .setContentTitle("GZI Tela Esticada (Beta)")
            .setContentText("Toque em Restaurar se precisar voltar a tela ao normal")
            .setSmallIcon(android.R.drawable.ic_menu_crop)
            .addAction(Notification.Action.Builder(null, "RESTAURAR TELA", piRestore).build())
            .addAction(Notification.Action.Builder(null, "FECHAR", piStop).build())
            .setOngoing(true)
            .build()
        startForeground(NOTIF_ID, notif)
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun showBubble() {
        if (bubbleView != null) return
        val pill = TextView(this).apply {
            text = "TELA"
            setTextColor(Color.parseColor("#FFFFFF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#18122B"))
                setStroke(dp(1), Color.parseColor("#8B5CF6"))
                cornerRadius = dp(20).toFloat()
            }
            setPadding(dp(14), dp(9), dp(14), dp(9))
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18)
            y = dp(120)
        }

        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false

        pill.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.rawX
                    downY = ev.rawY
                    startX = lp.x
                    startY = lp.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (ev.rawX - downX).toInt()
                    val dy = (ev.rawY - downY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    lp.x = startX + dx
                    lp.y = startY + dy
                    wm.updateViewLayout(pill, lp)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) togglePanel()
                    true
                }
                else -> false
            }
        }

        bubbleView = pill
        bubbleParams = lp
        wm.addView(pill, lp)
    }

    private fun togglePanel() {
        if (panelView != null) {
            removePanel()
            return
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#EE0E1016"))
                setStroke(dp(1), Color.parseColor("#8B5CF6"))
                cornerRadius = dp(16).toFloat()
            }
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "TELA ESTICADA (BETA)"
            setTextColor(Color.parseColor("#F3F4F6"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val closeBtn = chipBtn("X", "#2F1215", "#EF4444") { removePanel() }
        header.addView(title)
        header.addView(closeBtn)
        card.addView(header)

        val previewLabel = TextView(this).apply {
            setTextColor(Color.parseColor("#A78BFA"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(0, dp(6), 0, dp(6))
        }
        fun updatePreview() {
            val (nw, nh) = Engine.calcStretchDims(nativeDims, currentMultiplier)
            previewLabel.text = String.format(
                Locale.US,
                "%.2fx  |  %dx%d -> %dx%d",
                currentMultiplier, nativeDims.shortPx, nativeDims.longPx, nw, nh
            )
        }
        updatePreview()
        card.addView(previewLabel)

        val seek = SeekBar(this).apply {
            max = 60 // 1.00 .. 1.60
            progress = ((currentMultiplier - 1.00f) * 100f).toInt().coerceIn(0, 60)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    currentMultiplier = 1.00f + (p / 100f)
                    updatePreview()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        card.addView(seek)

        // Presets row
        val presetsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(8))
        }
        listOf(1.10f, 1.25f, 1.45f).forEachIndexed { idx, v ->
            val b = chipBtn(String.format(Locale.US, "%.2fx", v), "#1C1F2B", "#E5E7EB") {
                currentMultiplier = v
                seek.progress = ((v - 1.00f) * 100f).toInt().coerceIn(0, 60)
                updatePreview()
            }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (idx > 0) leftMargin = dp(6)
            }
            presetsRow.addView(b, lp)
        }
        card.addView(presetsRow)

        // Adjustments subpanel (Sharpen / Contrast)
        val ajustesBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#161922"))
                cornerRadius = dp(10).toFloat()
            }
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        val sharpLabel = TextView(this).apply {
            text = String.format(Locale.US, "Nitidez / Contraste: %.2fx", currentSharp)
            setTextColor(Color.parseColor("#D1D5DB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
        }
        val sharpSeek = SeekBar(this).apply {
            max = 35 // 1.00 .. 1.35
            progress = ((currentSharp - 1.00f) * 100f).toInt().coerceIn(0, 35)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    currentSharp = 1.00f + (p / 100f)
                    sharpLabel.text = String.format(Locale.US, "Nitidez / Contraste: %.2fx", currentSharp)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {
                    Thread { Engine.applyStretchSharpness(this@StretchOverlayService, currentSharp) }.start()
                }
            })
        }
        val exitSvcBtn = chipBtn("ENCERRAR OVERLAY", "#2F1215", "#EF4444") {
            stopSelf()
        }
        ajustesBox.addView(sharpLabel)
        ajustesBox.addView(sharpSeek)
        ajustesBox.addView(exitSvcBtn)
        card.addView(ajustesBox)

        // Main action buttons
        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, 0)
        }
        val btnApply = chipBtn("APLICAR", "#231542", "#A78BFA") {
            Thread {
                Engine.applyStretchResolution(this, currentMultiplier)
            }.start()
            Toast.makeText(this, String.format(Locale.US, "Aplicado %.2fx", currentMultiplier), Toast.LENGTH_SHORT).show()
        }
        val btnRestore = chipBtn("RESTAURAR", "#2F1215", "#EF4444") {
            currentMultiplier = 1.00f
            currentSharp = 1.00f
            seek.progress = 0
            sharpSeek.progress = 0
            updatePreview()
            Thread { Engine.restoreStretchResolution(this) }.start()
            Toast.makeText(this, "Resolução restaurada", Toast.LENGTH_SHORT).show()
        }
        val btnAjustes = chipBtn("AJUSTES", "#1C1F2B", "#9CA3AF") {
            ajustesBox.visibility = if (ajustesBox.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        actionsRow.addView(btnApply, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        actionsRow.addView(btnRestore, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(6) })
        actionsRow.addView(btnAjustes, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = dp(6) })
        card.addView(actionsRow)

        val lp = WindowManager.LayoutParams(
            dp(290),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }
        panelView = card
        panelParams = lp
        wm.addView(card, lp)
    }

    private fun removePanel() {
        panelView?.let {
            try { wm.removeView(it) } catch (_: Throwable) {}
        }
        panelView = null
    }

    private fun chipBtn(label: String, bgHex: String, fgHex: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        setTextColor(Color.parseColor(fgHex))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = dp(8).toFloat()
        }
        setPadding(dp(10), dp(8), dp(10), dp(8))
        setOnClickListener { onClick() }
    }

    private fun dp(v: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    override fun onDestroy() {
        running = false
        removePanel()
        bubbleView?.let {
            try { wm.removeView(it) } catch (_: Throwable) {}
        }
        bubbleView = null
        super.onDestroy()
    }
}

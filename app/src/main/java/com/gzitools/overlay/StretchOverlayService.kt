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
import android.widget.FrameLayout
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
    private var bubbleParams: WindowManager.LayoutParams? = null

    private var currentMultiplier = 1.25f
    private var currentMode = 0
    private var currentSharp = 1.00f
    private var hideBubbleWhenClosed = false
    private var nativeDims = Engine.DisplayDims(1080, 2400, 420)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val st = Store(this)
        currentMultiplier = st.stretchScale.coerceIn(1.00f, 1.65f)
        currentMode = st.stretchMode.coerceIn(0, 2)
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
                Thread { Engine.restoreStretchResolution(this) }.start()
                currentMultiplier = 1.00f
                currentSharp = 1.00f
                Toast.makeText(this, "Tela restaurada para o padrão", Toast.LENGTH_SHORT).show()
            }
            ACTION_STOP -> stopSelf()
        }
        return START_STICKY
    }

    private fun startForegroundCompat() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Tela Esticada (Beta)", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val piRestore = PendingIntent.getService(
            this, 1,
            Intent(this, StretchOverlayService::class.java).apply { action = ACTION_RESTORE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val piStop = PendingIntent.getService(
            this, 2,
            Intent(this, StretchOverlayService::class.java).apply { action = ACTION_STOP },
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
            .setContentText("Toque em Restaurar para voltar ao padrão")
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
            text = "GZI"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#E6141124"))
                setStroke(dp(2), Color.parseColor("#8B5CF6"))
            }
            layoutParams = FrameLayout.LayoutParams(dp(44), dp(44))
        }
        val lp = WindowManager.LayoutParams(
            dp(44), dp(44),
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(110)
        }

        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false

        pill.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.rawX; downY = ev.rawY
                    startX = lp.x; startY = lp.y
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

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        // Radial Hub Container (Anel flutuante estilo o video)
        val hub = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(250), dp(196))
        }

        // Center Multiplier Ring
        val centerValue = TextView(this).apply {
            text = String.format(Locale.US, "%.2fx", currentMultiplier).replace(".", ",")
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#F0131122"))
                setStroke(dp(3), Color.parseColor("#8B5CF6"))
            }
        }
        hub.addView(centerValue, FrameLayout.LayoutParams(dp(84), dp(84)).apply {
            gravity = Gravity.CENTER
        })

        // Top: APLICAR
        val btnApply = roundActionBtn("APLICAR", "#6D28D9", "#FFFFFF") {
            Thread { Engine.applyStretchResolution(this, currentMultiplier, currentMode) }.start()
            Toast.makeText(
                this,
                String.format(Locale.US, "Tela esticada %.2fx aplicada", currentMultiplier),
                Toast.LENGTH_SHORT
            ).show()
        }
        hub.addView(btnApply, FrameLayout.LayoutParams(dp(74), dp(46)).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            topMargin = dp(4)
        })

        // Left: FECHAR
        val btnClose = roundActionBtn("FECHAR", "#F0181A24", "#F87171") {
            removePanel()
        }
        hub.addView(btnClose, FrameLayout.LayoutParams(dp(70), dp(46)).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            leftMargin = dp(6)
        })

        // Right: RESTAURAR
        val btnRestore = roundActionBtn("RESTAURAR", "#F0181A24", "#E5E7EB") {
            currentMultiplier = 1.00f
            currentSharp = 1.00f
            centerValue.text = "1,00x"
            Thread { Engine.restoreStretchResolution(this) }.start()
            Toast.makeText(this, "Resolução restaurada", Toast.LENGTH_SHORT).show()
        }
        hub.addView(btnRestore, FrameLayout.LayoutParams(dp(76), dp(46)).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            rightMargin = dp(4)
        })

        // Bottom-Right of hub: AJUSTES
        lateinit var ajustesCard: LinearLayout
        val btnAjustes = roundActionBtn("AJUSTES", "#F01F2433", "#A78BFA") {
            ajustesCard.visibility = if (ajustesCard.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        hub.addView(btnAjustes, FrameLayout.LayoutParams(dp(70), dp(40)).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            rightMargin = dp(10)
            bottomMargin = dp(2)
        })

        root.addView(hub)

        // Bottom Card: Resolution readout + Slider + 3 Presets (1,10x / 1,25x / 1,50x)
        val bottomCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F211131C"))
                setStroke(dp(1), Color.parseColor("#353945"))
                cornerRadius = dp(14).toFloat()
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(dp(270), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(6)
            }
        }

        val resReadout = TextView(this).apply {
            setTextColor(Color.parseColor("#C4B5FD"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.DEFAULT_BOLD
        }
        fun refreshReadout() {
            val (nw, nh) = Engine.calcStretchDims(nativeDims, currentMultiplier, currentMode)
            centerValue.text = String.format(Locale.US, "%.2fx", currentMultiplier).replace(".", ",")
            resReadout.text = String.format(
                Locale.US,
                "%d x %d  ->  %d x %d",
                nativeDims.longPx, nativeDims.shortPx, nh, nw
            )
        }
        refreshReadout()
        bottomCard.addView(resReadout)

        val seek = SeekBar(this).apply {
            max = 65 // 1.00 .. 1.65
            progress = ((currentMultiplier - 1.00f) * 100f).toInt().coerceIn(0, 65)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(4)
                bottomMargin = dp(6)
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    currentMultiplier = 1.00f + (p / 100f)
                    refreshReadout()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        bottomCard.addView(seek)

        val presetsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        listOf(1.10f, 1.25f, 1.50f).forEachIndexed { i, pVal ->
            val pBtn = TextView(this).apply {
                text = String.format(Locale.US, "%.2fx", pVal).replace(".", ",")
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#1E2230"))
                    setStroke(dp(1), Color.parseColor("#6D28D9"))
                    cornerRadius = dp(8).toFloat()
                }
                setPadding(dp(8), dp(7), dp(8), dp(7))
                setOnClickListener {
                    currentMultiplier = pVal
                    seek.progress = ((pVal - 1.00f) * 100f).toInt().coerceIn(0, 65)
                    refreshReadout()
                }
            }
            presetsRow.addView(pBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (i > 0) leftMargin = dp(6)
            })
        }
        bottomCard.addView(presetsRow)
        root.addView(bottomCard)

        // Ajustes Card (Sharpen / Nitidez + Hide bubble + Stop service)
        ajustesCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F5141620"))
                setStroke(dp(1), Color.parseColor("#8B5CF6"))
                cornerRadius = dp(14).toFloat()
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(dp(270), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(6)
            }
        }
        val sharpTitle = TextView(this).apply {
            text = String.format(Locale.US, "MODO SHARPEN (NITIDEZ): %.2fx", currentSharp)
            setTextColor(Color.parseColor("#E5E7EB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val sharpSeek = SeekBar(this).apply {
            max = 35
            progress = ((currentSharp - 1.00f) * 100f).toInt().coerceIn(0, 35)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    currentSharp = 1.00f + (p / 100f)
                    sharpTitle.text = String.format(Locale.US, "MODO SHARPEN (NITIDEZ): %.2fx", currentSharp)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {
                    Thread { Engine.applyStretchSharpness(this@StretchOverlayService, currentSharp) }.start()
                }
            })
        }
        fun modeName(m: Int) = when (m) {
            0 -> "MODO: LARGURA (SHORT/M)"
            2 -> "MODO: UNIFORME (SEM TARJA)"
            else -> "MODO: LONGO (LONG*M)"
        }
        lateinit var btnMode: TextView
        btnMode = roundActionBtn(modeName(currentMode), "#231542", "#C4B5FD") {
            currentMode = (currentMode + 1) % 3
            Store(this).stretchMode = currentMode
            btnMode.text = modeName(currentMode)
            refreshReadout()
        }
        val btnHideBubble = roundActionBtn("OCULTAR BOLINHA", "#1F2433", "#D1D5DB") {
            hideBubbleWhenClosed = !hideBubbleWhenClosed
            bubbleView?.visibility = if (hideBubbleWhenClosed) View.GONE else View.VISIBLE
            Toast.makeText(
                this,
                if (hideBubbleWhenClosed) "Bolinha oculta (use a notificação para voltar)" else "Bolinha visível",
                Toast.LENGTH_SHORT
            ).show()
        }
        val btnStopAll = roundActionBtn("RESTAURAR E SAIR", "#2F1215", "#EF4444") {
            Thread { Engine.restoreStretchResolution(this) }.start()
            stopSelf()
        }
        ajustesCard.addView(sharpTitle)
        ajustesCard.addView(sharpSeek)
        ajustesCard.addView(btnMode, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(36)).apply { topMargin = dp(6) })
        ajustesCard.addView(btnHideBubble, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(36)).apply { topMargin = dp(6) })
        ajustesCard.addView(btnStopAll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(36)).apply { topMargin = dp(6) })
        root.addView(ajustesCard)

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(24)
            y = dp(24)
        }

        // Permite arrastar o HUD inteiro para qualquer canto da tela, mantendo o restante da tela 100% tocavel
        var pDownX = 0f
        var pDownY = 0f
        var pStartX = 0
        var pStartY = 0
        root.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    pDownX = ev.rawX; pDownY = ev.rawY
                    pStartX = lp.x; pStartY = lp.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = pStartX + (ev.rawX - pDownX).toInt()
                    lp.y = pStartY + (ev.rawY - pDownY).toInt()
                    wm.updateViewLayout(root, lp)
                    true
                }
                else -> false
            }
        }

        panelView = root
        wm.addView(root, lp)
    }

    private fun removePanel() {
        panelView?.let {
            try { wm.removeView(it) } catch (_: Throwable) {}
        }
        panelView = null
    }

    private fun roundActionBtn(label: String, bgHex: String, fgHex: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        setTextColor(Color.parseColor(fgHex))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            setStroke(dp(1), Color.parseColor("#4C1D95"))
            cornerRadius = dp(24).toFloat()
        }
        setPadding(dp(8), dp(6), dp(8), dp(6))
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

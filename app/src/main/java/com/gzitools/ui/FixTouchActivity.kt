package com.gzitools.ui

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.gzitools.core.ShizukuShell
import kotlin.random.Random

/**
 * Game Lab: interactive 3x4 touch reaction test + touch-lag diagnostics & 1-tap fix.
 */
class FixTouchActivity : Activity() {
    private val ui = Handler(Looper.getMainLooper())
    private val cells = mutableListOf<TextView>()
    private lateinit var statusTv: TextView
    private lateinit var resultTv: TextView
    private lateinit var diagTv: TextView
    private lateinit var startBtn: TextView
    private lateinit var fixBtn: TextView

    private var runningTest = false
    private var step = 0
    private val totalSteps = 12
    private var activeCell = -1
    private var litAtMs = 0L
    private val latencies = mutableListOf<Long>()
    private var missed = 0
    private val timeoutRun = Runnable { onCellTimeout() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Pal.BG)
            setPadding(dp(20), dp(18), dp(20), dp(18))
        }

        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        top.add(btn("←  Voltar", primary = false) { finish() }.apply { textSize = 12f }, w = WRAP)
        top.add(tx("  GAME LAB · FIX TOUCH", 15f, Pal.GREEN, true).apply {
            letterSpacing = 0.14f
        }, w = 0, weight = 1f)
        root.add(top)

        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        statusTv = tx("3 rodadas x 4 toques. Toque na célula verde o mais rápido possível.", 13f, Pal.MUTED)
        body.add(statusTv, t = 12)

        val grid = GridLayout(this).apply {
            columnCount = 2
            rowCount = 2
        }
        repeat(4) { idx ->
            val cell = TextView(this).apply {
                text = ""
                gravity = Gravity.CENTER
                textSize = 15f
                setTextColor(Pal.TEXT)
                background = shape(Pal.CARD, dp(12).toFloat(), Pal.MUTED, dp(1))
                setOnClickListener { onCellTap(idx) }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(96)
                columnSpec = GridLayout.spec(idx % 2, 1f)
                rowSpec = GridLayout.spec(idx / 2)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
            cells.add(cell)
            grid.addView(cell, lp)
        }
        body.add(grid, t = 12)

        resultTv = tx("Resposta média: -- ms  ·  Perdidos: 0", 14f, Pal.TEXT, true)
        body.add(resultTv, t = 10)

        startBtn = btn("INICIAR TESTE DE TOQUE", primary = true) { startTest() }
        body.add(startBtn, t = 12)

        val diagCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(Pal.CARD, dp(12).toFloat(), Pal.MUTED, dp(1))
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        diagCard.add(tx("DIAGNÓSTICO DO SISTEMA", 11f, Pal.GREEN, true))
        diagTv = tx("Verificando configurações de toque...", 12f, Pal.MUTED)
        diagCard.add(diagTv, t = 6)
        fixBtn = btn("CORRIGIR ATRASOS DE TOQUE AGORA", primary = false) { applyFix() }
        diagCard.add(fixBtn, t = 10)
        body.add(diagCard, t = 14)

        val sc = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(body)
        }
        root.add(sc, w = MATCH, h = 0, weight = 1f)
        setContentView(root)
        runDiagnostics()
    }

    override fun onDestroy() {
        ui.removeCallbacks(timeoutRun)
        super.onDestroy()
    }

    private fun startTest() {
        if (runningTest) return
        runningTest = true
        step = 0
        latencies.clear()
        missed = 0
        startBtn.isEnabled = false
        startBtn.alpha = 0.5f
        statusTv.text = "Toque na célula verde assim que acender!"
        nextStep()
    }

    private fun nextStep() {
        clearCells()
        if (step >= totalSteps) {
            runningTest = false
            startBtn.isEnabled = true
            startBtn.alpha = 1f
            val avg = if (latencies.isNotEmpty()) latencies.average().toInt() else 0
            resultTv.text = "Resposta média: $avg ms  ·  Perdidos: $missed"
            statusTv.text = "Teste concluído. Se estiver acima de 280 ms, rode o Fix Touch abaixo."
            return
        }
        val delay = Random.nextLong(250L, 650L)
        ui.postDelayed({
            if (!runningTest) return@postDelayed
            activeCell = Random.nextInt(4)
            litAtMs = System.currentTimeMillis()
            cells[activeCell].apply {
                background = shape(Pal.GREEN, dp(12).toFloat(), Pal.GREEN, dp(2))
                setTextColor(Color.BLACK)
                text = "TOQUE"
            }
            ui.postDelayed(timeoutRun, 1400L)
        }, delay)
    }

    private fun onCellTap(idx: Int) {
        if (!runningTest) return
        if (idx == activeCell) {
            ui.removeCallbacks(timeoutRun)
            val dt = (System.currentTimeMillis() - litAtMs).coerceAtLeast(1L)
            latencies.add(dt)
            step++
            activeCell = -1
            val avg = latencies.average().toInt()
            resultTv.text = "Resposta média: $avg ms  ·  Perdidos: $missed  ($step/$totalSteps)"
            nextStep()
        } else if (activeCell != -1) {
            missed++
        }
    }

    private fun onCellTimeout() {
        if (!runningTest) return
        missed++
        step++
        activeCell = -1
        nextStep()
    }

    private fun clearCells() {
        activeCell = -1
        cells.forEach {
            it.background = shape(Pal.CARD, dp(12).toFloat(), Pal.MUTED, dp(1))
            it.text = ""
        }
    }

    private fun runDiagnostics() {
        Thread {
            val batt = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val plugged = batt?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            val charging = plugged != 0
            if (!ShizukuShell.ready(this)) {
                ui.post {
                    diagTv.text = (if (charging) "• Carregador conectado (pode causar toque fantasma)\n" else "• Sem carregador conectado\n") +
                        "• Shizuku inativo: ative o Shizuku para checar Show Touches e tempos de toque."
                }
                return@Thread
            }
            val showTouches = ShizukuShell.sh("settings get system show_touches").trim()
            val longPress = ShizukuShell.sh("settings get secure long_press_timeout").trim().toIntOrNull() ?: 400
            val multiPress = ShizukuShell.sh("settings get secure multi_press_timeout").trim().toIntOrNull() ?: 300
            val sb = StringBuilder()
            sb.append(if (charging) "• Carregador conectado (risco de toque fantasma)\n" else "• Carregador desconectado (OK)\n")
            sb.append(if (showTouches == "1") "• Mostrar toques: LIGADO (recomendado desligar)\n" else "• Mostrar toques: desligado (OK)\n")
            sb.append("• Toque longo: ${longPress}ms  ·  Toque duplo: ${multiPress}ms")
            ui.post { diagTv.text = sb.toString() }
        }.start()
    }

    private fun applyFix() {
        if (!ShizukuShell.ready(this)) {
            Toast.makeText(this, "Ative o Shizuku primeiro", Toast.LENGTH_SHORT).show()
            return
        }
        Thread {
            ShizukuShell.sh(
                "settings put system show_touches 0; " +
                    "settings put secure long_press_timeout 400; " +
                    "settings put secure multi_press_timeout 300"
            )
            runDiagnostics()
            ui.post {
                Toast.makeText(this, "Configurações de toque normalizadas!", Toast.LENGTH_SHORT).show()
            }
        }.start()
    }
}

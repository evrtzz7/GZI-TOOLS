package com.gzitools.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.gzitools.core.Engine
import com.gzitools.core.GameCmdCfg
import com.gzitools.core.ShizukuShell
import com.gzitools.core.Store
import com.gzitools.core.TexCfg
import com.gzitools.overlay.OverlayService
import com.gzitools.overlay.StretchOverlayService
import android.provider.Settings
import android.net.Uri
import android.os.Build
import android.widget.Toast

/**
 * Per-game configuration Arena: Filtro de Textura, Escala Gráfica (Lite Mode), Sensitivity, and Overlay Panel.
 */
class GameSpaceActivity : Activity() {
    private lateinit var store: Store
    private lateinit var pkg: String
    private var gameName: String = ""

    private lateinit var rootFl: FrameLayout
    private lateinit var menuPane: View
    private lateinit var texPane: View
    private lateinit var burikPane: View
    private lateinit var sensiPane: View

    // Filtro de Textura controls
    private lateinit var cfg: TexCfg
    private lateinit var sample: SampleView
    private lateinit var seek: SeekBar
    private lateinit var swEnable: Switch
    private lateinit var swSharp: Switch
    private lateinit var swHard: Switch
    private lateinit var swDrv: Switch
    private lateinit var swPrewarm: Switch
    private lateinit var swGpuQueue: Switch
    private lateinit var levelName: TextView
    private val chips = mutableListOf<TextView>()
    private var upd = false

    // Downscale & cmd game controls
    private var bOn = false
    private var bDsPct = 100
    private var bMode = 0
    private var bFps = -1
    private var bBoost = false
    private var bAngle = false
    private lateinit var bSample: SampleView
    private lateinit var bSeek: SeekBar
    private lateinit var bEnable: Switch
    private lateinit var bSwBoost: Switch
    private lateinit var bSwAngle: Switch
    private lateinit var bName: TextView
    private val bChips = mutableListOf<TextView>()
    private val bModeChips = mutableListOf<TextView>()
    private val bFpsChips = mutableListOf<TextView>()
    private var bUpd = false

    // Sensitivity controls
    private var sOn = false
    private var sX = 5
    private var sY = 5
    private lateinit var sEnable: Switch
    private lateinit var sSeekX: SeekBar
    private lateinit var sSeekY: SeekBar
    private lateinit var sValLabel: TextView
    private var sUpd = false

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        @Suppress("DEPRECATION")
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

        val extraPkg = intent.getStringExtra("pkg")
        if (extraPkg == null) {
            finish()
            return
        }
        pkg = extraPkg
        store = Store(this)
        cfg = if (store.has(pkg)) store.cfg(pkg) else store.cfg(pkg).copy(enabled = true)
        bOn = store.burikOn(pkg)
        bDsPct = store.gameDownscale(pkg)
        bMode = store.gameMode(pkg)
        bFps = store.gameFpsCap(pkg)
        bBoost = store.gameLoadingBoost(pkg)
        bAngle = store.gameUseAngle(pkg)
        sOn = store.sensiOn
        sX = store.sensiX
        sY = store.sensiY

        gameName = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        } catch (_: Exception) {
            pkg
        }

        menuPane = buildMenu()
        texPane = buildTexture()
        burikPane = buildBurik()
        sensiPane = buildSensi()

        rootFl = FrameLayout(this).apply {
            setBackgroundColor(Pal.BG)
            addView(GridBg(this@GameSpaceActivity), FrameLayout.LayoutParams(MATCH, MATCH))
            addView(menuPane, FrameLayout.LayoutParams(MATCH, MATCH))
            addView(texPane, FrameLayout.LayoutParams(MATCH, MATCH))
            addView(burikPane, FrameLayout.LayoutParams(MATCH, MATCH))
            addView(sensiPane, FrameLayout.LayoutParams(MATCH, MATCH))
        }
        setContentView(rootFl)

        showPane(menuPane)
        renderTexture()
        renderBurik()
        renderSensi()

        // Lightweight cyber entry flash instead of heavy MP4 video
        val flash = View(this).apply {
            setBackgroundColor(Pal.GREEN)
            alpha = 0.45f
        }
        rootFl.addView(flash, FrameLayout.LayoutParams(MATCH, MATCH))
        flash.animate().alpha(0f).setDuration(260L).withEndAction {
            rootFl.removeView(flash)
        }.start()
    }

    private fun buildMenu(): View {
        val row = LinearLayout(this).apply {
            setPadding(dp(24), dp(18), dp(24), dp(18))
        }

        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.add(btn("←  Voltar", primary = false) { finish() }.apply {
            textSize = 12f
        }, w = WRAP)

        val icon = try {
            drawableToBitmap(packageManager.getApplicationIcon(pkg))
        } catch (_: Exception) {
            null
        }
        if (icon != null) {
            val iv = ImageView(this).apply {
                setImageBitmap(icon)
                clipToOutline = true
                background = shape(Pal.CARD, dp(20).toFloat(), Pal.GREEN, dp(2))
            }
            left.add(iv, w = dp(82), h = dp(82), t = 18)
        }
        left.add(tx("ARENA GZI  ·  OPEN SOURCE", 10f, Pal.GREEN, true).apply {
            letterSpacing = 0.22f
        }, t = 12)
        left.add(tx(gameName, 21f, Pal.TEXT, true), t = 2)
        left.add(tx(pkg, 10f, Pal.MUTED), t = 2)
        row.add(left, w = dp(225), h = MATCH)

        val rightCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val playBtn = btn("▶   JOGAR  $gameName", primary = true) { play() }.apply {
            textSize = 17f
            setPadding(dp(20), dp(16), dp(20), dp(16))
        }
        rightCol.add(playBtn)

        val cTex = card(accent = Engine.supported).apply {
            alpha = if (Engine.supported) 1f else 0.55f
            setOnClickListener {
                if (Engine.supported) showPane(texPane)
                else toast("Filtro de Textura requer Android 15 ou superior")
            }
        }
        cTex.add(tx("Filtro de Textura (Texturas ANGLE)", 16f, Pal.TEXT, true))
        cTex.add(
            tx(
                if (Engine.supported) "5 níveis de pixel · Bordas Serrilhadas · Salto de LOD"
                else "Indisponível: requer Android 15+ (seu aparelho: Android ${Build.VERSION.RELEASE})",
                12f,
                if (Engine.supported) Pal.MUTED else Pal.WARN
            ),
            t = 4
        )
        rightCol.add(cTex, t = 12)

        val cBurik = card(accent = Engine.burikSupported).apply {
            alpha = if (Engine.burikSupported) 1f else 0.55f
            setOnClickListener {
                if (Engine.burikSupported) showPane(burikPane)
                else toast("Escala Gráfica requer Android 11 ou superior")
            }
        }
        cBurik.add(tx("Downscale & cmd game", 16f, Pal.TEXT, true))
        cBurik.add(
            tx(
                if (Engine.burikSupported) "Escala 30%–100%, modo GameManager, trava de FPS, boost de carregamento e ANGLE"
                else "Indisponível: requer Android 11+ (seu aparelho: Android ${Build.VERSION.RELEASE})",
                12f,
                if (Engine.burikSupported) Pal.MUTED else Pal.WARN
            ),
            t = 4
        )
        rightCol.add(cBurik, t = 10)

        val cFixTouch = card(accent = true).apply {
            setOnClickListener { startActivity(Intent(this@GameSpaceActivity, FixTouchActivity::class.java)) }
        }
        cFixTouch.add(tx("Game Lab · Fix Touch", 16f, Pal.TEXT, true))
        cFixTouch.add(
            tx("Teste de resposta em ms, diagnóstico de toque fantasma e correção rápida", 12f, Pal.MUTED),
            t = 4
        )
        rightCol.add(cFixTouch, t = 10)

                val cSensi = card(accent = true).apply {
            setOnClickListener { showPane(sensiPane) }
        }
        cSensi.add(tx("Toque & Sensibilidade", 16f, Pal.TEXT, true))
        cSensi.add(
            tx("Ajuste fino de sensibilidade X / Y do sistema com restauração automática", 12f, Pal.MUTED),
            t = 4
        )
        rightCol.add(cSensi, t = 10)

        val cPanel = card(accent = true)
        val panelRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val panelTxt = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panelTxt.add(tx("Painel Flutuante em Jogo", 16f, Pal.TEXT, true))
        panelTxt.add(
            tx("Alça lateral com FPS, CPU, Temp, Áudio, Brilho, Mira, Resolução, Toque e Refresh Rate", 11f, Pal.MUTED),
            t = 3
        )
        panelRow.add(panelTxt, w = 0, weight = 1f, r = 10)
        panelRow.add(styledSwitch(store.overlayOn) { store.overlayOn = it }, w = WRAP)
        cPanel.add(panelRow)
        rightCol.add(cPanel, t = 10)

        val cMini = card(accent = false)
        val miniRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val miniTxt = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        miniTxt.add(tx("Mini HUD Compacto", 15f, Pal.TEXT, true))
        miniTxt.add(
            tx("Mostra FPS, temperatura e RAM em uma barra discreta no topo (ligue ou desligue quando quiser)", 11f, Pal.MUTED),
            t = 3
        )
        miniRow.add(miniTxt, w = 0, weight = 1f, r = 10)
        miniRow.add(styledSwitch(store.miniHudOn) { store.miniHudOn = it }, w = WRAP)
        cMini.add(miniRow)
        rightCol.add(cMini, t = 10)

        rightCol.add(tx("SESSÃO", 11f, Pal.MUTED, true), t = 14)

        val swDnd = styledSwitch(store.gameDnd(pkg)) { on ->
            store.setGameDnd(pkg, on)
        }
        rightCol.add(
            toggleCard("Não Perturbe", "Sem notificações atrapalhando durante a partida", swDnd),
            t = 8
        )

        val swHoldBg = styledSwitch(store.gameHoldBg(pkg)) { on ->
            store.setGameHoldBg(pkg, on)
        }
        rightCol.add(
            toggleCard("Segurar Apps em Segundo Plano", "Impede outros apps de rodarem em fundo enquanto você joga", swHoldBg),
            t = 8
        )

        val fixedOk = Build.VERSION.SDK_INT >= 31
        val swFixedPerf = styledSwitch(store.gameFixedPerf(pkg)) { on ->
            if (!fixedOk) {
                toast("Modo Desempenho Fixo requer Android 12+")
            } else {
                store.setGameFixedPerf(pkg, on)
            }
        }
        rightCol.add(
            toggleCard(
                "Modo Desempenho Fixo",
                if (fixedOk) "Trava clocks da CPU/GPU para evitar quedas de FPS" else "Indisponível: requer Android 12+",
                swFixedPerf
            ).apply { alpha = if (fixedOk) 1f else 0.55f },
            t = 8
        )

        val swAnimFast = styledSwitch(store.gameAnimFast(pkg)) { on ->
            store.setGameAnimFast(pkg, on)
        }
        rightCol.add(
            toggleCard("Animações Rápidas (0.5x)", "Acelera transições do sistema durante o jogo e restaura ao sair", swAnimFast),
            t = 8
        )

        val swVivid = styledSwitch(store.gameColorVivid(pkg)) { on ->
            store.setGameColorVivid(pkg, on)
        }
        rightCol.add(
            toggleCard("Cores Vívidas (1.25x)", "Realça contraste e saturação na partida e restaura ao sair", swVivid),
            t = 8
        )

        val swSound = styledSwitch(store.gameSound(pkg)) { on ->
            store.setGameSound(pkg, on)
        }
        rightCol.add(
            toggleCard("Game Sound (Passos + Graves)", "Reforça graves e nitidez de áudio durante a partida", swSound),
            t = 8
        )

        val swBatt = styledSwitch(store.gameBattSaver(pkg)) { on ->
            store.setGameBattSaver(pkg, on)
        }
        rightCol.add(
            toggleCard("Economia de Bateria Gamer", "Reduz brilho e trava em 60Hz para economizar bateria", swBatt),
            t = 8
        )

                lateinit var stretchBtn: TextView
        fun stretchLabel(): String = if (StretchOverlayService.running) "TELA ESTICADA (BETA): ATIVA" else "ABRIR TELA ESTICADA (BETA)"
        stretchBtn = btn(stretchLabel(), primary = true) {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Autorize a sobreposição de tela para o controle flutuante", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else if (StretchOverlayService.running) {
                stopService(Intent(this, StretchOverlayService::class.java))
                stretchBtn.text = "ABRIR TELA ESTICADA (BETA)"
            } else {
                val i = Intent(this, StretchOverlayService::class.java).apply {
                    action = StretchOverlayService.ACTION_START
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                stretchBtn.text = "TELA ESTICADA (BETA): ATIVA"
            }
        }
        rightCol.add(stretchBtn, t = 8)

        val emergencyResetBtn = btn("RESTAURAR TELA (EMERGÊNCIA)", primary = false) {
            Thread { Engine.restoreStretchResolution(this) }.start()
            Toast.makeText(this, "Resolução e nitidez restauradas para o padrão", Toast.LENGTH_SHORT).show()
        }
        rightCol.add(emergencyResetBtn, t = 6)

        val heatSteps = listOf(0, 40, 42, 44)
        lateinit var heatBtn: TextView
        fun heatLabel(): String = if (store.heatLimitC == 0) "ALERTA DE CALOR: DESLIGADO" else "ALERTA DE CALOR: ${store.heatLimitC}°C (AUTO-RAM)"
        heatBtn = btn(heatLabel(), primary = false) {
            val next = heatSteps[(heatSteps.indexOf(store.heatLimitC) + 1) % heatSteps.size]
            store.heatLimitC = next
            heatBtn.text = heatLabel()
        }
        rightCol.add(heatBtn, t = 8)

        val playSteps = listOf(0, 30, 60, 90, 120)
        lateinit var limitBtn: TextView
        fun limitLabel(): String = if (store.playLimitMin == 0) "LIMITE DE TEMPO: DESLIGADO" else "LIMITE DE TEMPO: ${store.playLimitMin} MIN"
        limitBtn = btn(limitLabel(), primary = false) {
            val next = playSteps[(playSteps.indexOf(store.playLimitMin) + 1) % playSteps.size]
            store.playLimitMin = next
            limitBtn.text = limitLabel()
        }
        rightCol.add(limitBtn, t = 8)

        val cleanBtn = btn("LIMPAR RAM E CACHE AGORA", primary = false) {
            Thread {
                val mb = Engine.cleanRam(this)
                runOnUiThread {
                    if (mb > 0) toast("RAM limpa · ${mb}MB livres")
                    else toast("Limpeza concluída")
                }
            }.start()
        }
        rightCol.add(cleanBtn, t = 10)

        val sc = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(rightCol)
        }
        row.add(sc, w = 0, h = MATCH, weight = 1f, l = 20)
        return row
    }

    private fun subHeader(title: String, onBack: () -> Unit): LinearLayout {
        val hd = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        hd.add(btn("←", primary = false) { onBack() }.apply {
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }, w = WRAP)
        val ht = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        ht.add(tx("ARENA GZI", 9f, Pal.GREEN, true).apply { letterSpacing = 0.2f })
        ht.add(tx(title, 18f, Pal.TEXT, true))
        hd.add(ht, w = WRAP, l = 12)
        return hd
    }

    private fun toggleCard(title: String, desc: String, sw: Switch): View {
        val box = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = shape(Pal.CARD, dp(14).toFloat(), Pal.LINE, dp(1))
            setPadding(dp(12), dp(9), dp(12), dp(9))
        }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.add(tx(title, 13f, Pal.TEXT, true))
        col.add(tx(desc, 10f, Pal.MUTED), t = 2)
        box.add(col, w = 0, weight = 1f, r = 8)
        box.add(sw, w = WRAP)
        return box
    }

    private fun buildTexture(): View {
        val root = LinearLayout(this).apply {
            setPadding(dp(20), dp(14), dp(20), dp(14))
        }

        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.add(subHeader("Filtro de Textura") { showPane(menuPane) })
        sample = SampleView(this)
        left.add(sample, w = MATCH, h = 0, weight = 1f, t = 10, b = 10)

        swEnable = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(enabled = on)
                renderTexture()
            }
        }
        left.add(toggleCard(gameName, "Ativar Filtro de Textura em $gameName", swEnable))
        root.add(left, w = 0, h = MATCH, weight = 0.42f)

        val rightCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        // Preset pills
        val presetBar = LinearLayout(this).apply {
            background = shape(Pal.CARD, dp(20).toFloat(), Pal.LINE, dp(1))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        listOf("Suave", "Arcade", "Bloco Máximo", "Manual").forEachIndexed { idx, label ->
            val chip = tx(label, 12f, Pal.TEXT, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(8), 0, dp(8))
                setOnClickListener {
                    if (idx < 3) preset(idx)
                }
            }
            chips.add(chip)
            presetBar.add(chip, w = 0, weight = 1f)
        }
        rightCol.add(presetBar)

        val lvRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        lvRow.add(tx("Nível de Pixel", 13f, Pal.TEXT, true), w = 0, weight = 1f)
        levelName = tx("", 13f, Pal.GREEN, true)
        lvRow.add(levelName, w = WRAP)
        rightCol.add(lvRow, t = 12)

        seek = SeekBar(this).apply {
            max = 4
            tintSeek(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    if (!upd && user) {
                        cfg = cfg.copy(level = p)
                        renderTexture()
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        rightCol.add(seek, t = 4)

        val labels = LinearLayout(this)
        Engine.LEVELS.forEachIndexed { i, n ->
            val tv = tx(n, 10f, Pal.MUTED).apply {
                gravity = when (i) {
                    0 -> Gravity.START
                    4 -> Gravity.END
                    else -> Gravity.CENTER
                }
            }
            labels.add(tv, w = 0, weight = 1f)
        }
        rightCol.add(labels, l = 4, r = 4)

        swSharp = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(sharp = on)
                renderTexture()
            }
        }
        swHard = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(hard = on)
                renderTexture()
            }
        }
        val tgRow = LinearLayout(this)
        tgRow.add(toggleCard("Bordas Serrilhadas", "Desativa filtro bilinear", swSharp), w = 0, weight = 1f, r = 6)
        tgRow.add(toggleCard("Salto de LOD", "Troca brusca de detalhe", swHard), w = 0, weight = 1f, l = 6)
        rightCol.add(tgRow, t = 10)

        swDrv = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(drv = on)
                renderTexture()
            }
        }
        rightCol.add(
            toggleCard("Driver ANGLE", "Forçar seleção do driver ANGLE para este jogo", swDrv),
            t = 8
        )

        swPrewarm = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(prewarm = on)
                renderTexture()
            }
        }
        rightCol.add(
            toggleCard(
                "Menos Travadinhas",
                "Prepara efeitos e shaders no carregamento (pode carregar um pouco mais lento)",
                swPrewarm
            ),
            t = 8
        )

        swGpuQueue = styledSwitch { on ->
            if (!upd) {
                cfg = cfg.copy(gpuQueue = on)
                renderTexture()
            }
        }
        rightCol.add(
            toggleCard(
                "Fila de GPU Separada",
                "Envia o trabalho da GPU por outra linha. Pode dar FPS se a CPU for o limite; se piorar, desligue",
                swGpuQueue
            ),
            t = 8
        )

        rightCol.add(tx("• As alterações têm efeito após reabrir o jogo (o botão JOGAR reinicia automaticamente).", 11f, Pal.MUTED), t = 8)

        val btRow = LinearLayout(this)
        btRow.add(btn("Normal", primary = false) { resetAllTexture() }, w = WRAP, r = 10)
        btRow.add(btn("Aplicar", primary = true) { saveTexture() }, w = 0, weight = 1f)
        rightCol.add(btRow, t = 14)

        val sc = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(rightCol)
        }
        root.add(sc, w = 0, h = MATCH, weight = 0.58f, l = 18)
        return root
    }

    private fun buildBurik(): View {
        val root = LinearLayout(this).apply {
            setPadding(dp(20), dp(14), dp(20), dp(14))
        }

        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.add(subHeader("Downscale & cmd game") { showPane(menuPane) })
        bSample = SampleView(this)
        left.add(bSample, w = MATCH, h = 0, weight = 1f, t = 10, b = 10)

        bEnable = styledSwitch { on ->
            if (!bUpd) {
                bOn = on
                renderBurik()
            }
        }
        left.add(toggleCard(gameName, "Ativar Downscale / cmd game em $gameName", bEnable))
        root.add(left, w = 0, h = MATCH, weight = 0.42f)

        val rightCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        // 1. GameManager Mode
        rightCol.add(tx("MODO DO GAMEMANAGER (cmd game mode)", 10f, Pal.GREEN, true).apply {
            letterSpacing = 0.14f
        })
        val modeBar = LinearLayout(this).apply {
            background = shape(Pal.CARD, dp(16).toFloat(), Pal.LINE, dp(1))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        bModeChips.clear()
        Engine.GAME_MODES.forEachIndexed { idx, label ->
            val chip = tx(label, 11f, Pal.TEXT, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(7), 0, dp(7))
                setOnClickListener {
                    bMode = idx
                    renderBurik()
                }
            }
            bModeChips.add(chip)
            modeBar.add(chip, w = 0, weight = 1f)
        }
        rightCol.add(modeBar, t = 6)

        // 2. Downscale quick chips + slider
        val quickPcts = listOf(100, 85, 75, 65, 50)
        val chipBar = LinearLayout(this).apply {
            background = shape(Pal.CARD, dp(16).toFloat(), Pal.LINE, dp(1))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        bChips.clear()
        quickPcts.forEach { pct ->
            val chip = tx(if (pct == 100) "100%" else "$pct%", 11.5f, Pal.TEXT, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(7), 0, dp(7))
                setOnClickListener {
                    bDsPct = pct
                    renderBurik()
                }
            }
            bChips.add(chip)
            chipBar.add(chip, w = 0, weight = 1f)
        }
        rightCol.add(chipBar, t = 10)

        val lvRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        lvRow.add(tx("Escala Downscale (--downscale)", 13f, Pal.TEXT, true), w = 0, weight = 1f)
        val minusBtn = btn("-", primary = false) {
            bDsPct = (bDsPct - 1).coerceIn(30, 100)
            renderBurik()
        }.apply { setPadding(dp(12), dp(4), dp(12), dp(4)) }
        val plusBtn = btn("+", primary = false) {
            bDsPct = (bDsPct + 1).coerceIn(30, 100)
            renderBurik()
        }.apply { setPadding(dp(12), dp(4), dp(12), dp(4)) }
        bName = tx("", 13f, Pal.GREEN, true).apply {
            gravity = Gravity.CENTER
            minWidth = dp(58)
        }
        lvRow.add(minusBtn, w = WRAP, r = 6)
        lvRow.add(bName, w = WRAP, r = 6)
        lvRow.add(plusBtn, w = WRAP)
        rightCol.add(lvRow, t = 10)

        bSeek = SeekBar(this).apply {
            max = 70
            tintSeek(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    if (!bUpd && user) {
                        bDsPct = (100 - p).coerceIn(30, 100)
                        renderBurik()
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        rightCol.add(bSeek, t = 4)

        val labels = LinearLayout(this)
        listOf("100% (Original)", "65% (Leve)", "30% (Extremo)").forEachIndexed { i, n ->
            val tv = tx(n, 10f, Pal.MUTED).apply {
                gravity = when (i) {
                    0 -> Gravity.START
                    2 -> Gravity.END
                    else -> Gravity.CENTER
                }
            }
            labels.add(tv, w = 0, weight = 1f)
        }
        rightCol.add(labels, l = 4, r = 4)

        // 3. FPS Cap
        rightCol.add(tx("TRAVA DE FPS (--fps)", 10f, Pal.GREEN, true).apply {
            letterSpacing = 0.14f
        }, t = 12)
        val fpsBar = LinearLayout(this).apply {
            background = shape(Pal.CARD, dp(16).toFloat(), Pal.LINE, dp(1))
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        bFpsChips.clear()
        Engine.FPS_OPTIONS.forEach { fpsVal ->
            val lbl = when (fpsVal) {
                -1 -> "Máx Tela"
                0 -> "Sem Trava"
                else -> "$fpsVal"
            }
            val chip = tx(lbl, 11f, Pal.TEXT, true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(7), 0, dp(7))
                setOnClickListener {
                    bFps = fpsVal
                    renderBurik()
                }
            }
            bFpsChips.add(chip)
            fpsBar.add(chip, w = 0, weight = 1f)
        }
        rightCol.add(fpsBar, t = 6)

        // 4. Optional cmd game flags
        bSwBoost = styledSwitch { on -> if (!bUpd) bBoost = on }
        bSwAngle = styledSwitch { on -> if (!bUpd) bAngle = on }
        val optRow = LinearLayout(this)
        optRow.add(toggleCard("Boost Carregamento", "--loading-boost 3000ms", bSwBoost), w = 0, weight = 1f, r = 6)
        optRow.add(toggleCard("ANGLE (GameManager)", "--use-angle true", bSwAngle), w = 0, weight = 1f, l = 6)
        rightCol.add(optRow, t = 10)

        val btRow = LinearLayout(this)
        btRow.add(btn("Resetar", primary = false) { resetBurik() }, w = WRAP, r = 10)
        btRow.add(btn("Aplicar", primary = true) { saveBurik() }, w = 0, weight = 1f)
        rightCol.add(btRow, t = 14)

        val sc = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(rightCol)
        }
        root.add(sc, w = 0, h = MATCH, weight = 0.58f, l = 18)
        return root
    }

    private fun buildSensi(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(14), dp(20), dp(14))
        }
        root.add(subHeader("Toque & Sensibilidade") { showPane(menuPane) })

        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        sEnable = styledSwitch { on ->
            if (!sUpd) {
                sOn = on
                renderSensi()
            }
        }
        col.add(toggleCard("Ativar Sensibilidade Customizada", "Aplica automaticamente ao abrir o jogo via JOGAR", sEnable), t = 12)

        val slidersCard = card().apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
        sValLabel = tx("", 13f, Pal.GREEN, true)
        slidersCard.add(sValLabel, b = 10)

        slidersCard.add(tx("Eixo X (Horizontal)", 12f, Pal.TEXT, true))
        sSeekX = SeekBar(this).apply {
            max = 9
            tintSeek(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    if (!sUpd && user) {
                        sX = p + 1
                        renderSensi()
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        slidersCard.add(sSeekX, t = 4, b = 12)

        slidersCard.add(tx("Eixo Y (Vertical)", 12f, Pal.TEXT, true))
        sSeekY = SeekBar(this).apply {
            max = 9
            tintSeek(this)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    if (!sUpd && user) {
                        sY = p + 1
                        renderSensi()
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        slidersCard.add(sSeekY, t = 4)
        col.add(slidersCard, t = 12)

        val btRow = LinearLayout(this)
        btRow.add(btn("↺  Restaurar Original", primary = false) {
            sOn = false
            sX = 5
            sY = 5
            store.sensiOn = false
            store.sensiX = 5
            store.sensiY = 5
            renderSensi()
            Thread {
                Engine.resetSensi(this)
                runOnUiThread { rootFl.banner("Sensibilidade restaurada") }
            }.start()
        }, w = WRAP, r = 10)
        btRow.add(btn("Aplicar Agora", primary = true) {
            store.sensiOn = sOn
            store.sensiX = sX
            store.sensiY = sY
            Thread {
                val ok = if (sOn) Engine.applySensi(this, sX, sY) else {
                    Engine.resetSensi(this)
                    true
                }
                runOnUiThread {
                    if (ok) {
                        rootFl.banner(if (sOn) "Sensibilidade aplicada (nível ${Engine.sensiValue(sX, sY)})" else "Sensibilidade desativada")
                    } else {
                        toast("Permissão WRITE_SETTINGS necessária")
                    }
                }
            }.start()
        }, w = 0, weight = 1f)
        col.add(btRow, t = 14)

        val sc = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(col)
        }
        root.add(sc, w = MATCH, h = 0, weight = 1f)
        return root
    }

    private fun preset(i: Int) {
        cfg = when (i) {
            0 -> cfg.copy(level = 1, sharp = false, hard = false)
            1 -> cfg.copy(level = 2, sharp = true, hard = true)
            2 -> cfg.copy(level = 3, sharp = true, hard = true)
            else -> cfg
        }
        renderTexture()
    }

    private fun presetIndex(): Int = when {
        cfg.level == 1 && !cfg.sharp && !cfg.hard -> 0
        cfg.level == 2 && cfg.sharp && cfg.hard -> 1
        cfg.level == 3 && cfg.sharp && cfg.hard -> 2
        else -> 3
    }

    private fun renderTexture() {
        upd = true
        sample.update(cfg.level, cfg.sharp)
        seek.progress = cfg.level
        swSharp.isChecked = cfg.sharp
        swHard.isChecked = cfg.hard
        swEnable.isChecked = cfg.enabled
        swDrv.isChecked = cfg.drv
        swPrewarm.isChecked = cfg.prewarm
        swGpuQueue.isChecked = cfg.gpuQueue
        levelName.text = Engine.LEVELS[cfg.level]

        val pi = presetIndex()
        chips.forEachIndexed { idx, tv ->
            val on = idx == pi
            tv.background = if (on) shape(Pal.GREEN, dp(16).toFloat()) else null
            tv.setTextColor(if (on) Pal.ON_GREEN else Pal.TEXT)
        }
        upd = false
    }

    private fun renderBurik() {
        bUpd = true
        bSample.updateScale(bDsPct / 100f)
        bSeek.progress = (100 - bDsPct).coerceIn(0, 70)
        bEnable.isChecked = bOn
        bSwBoost.isChecked = bBoost
        bSwAngle.isChecked = bAngle
        bName.text = if (bDsPct == 100) "100% (Original)" else "$bDsPct%"

        val quickPcts = listOf(100, 85, 75, 65, 50)
        bChips.forEachIndexed { i, tv ->
            val on = quickPcts[i] == bDsPct
            tv.background = if (on) shape(Pal.GREEN, dp(12).toFloat()) else null
            tv.setTextColor(if (on) Pal.ON_GREEN else Pal.TEXT)
        }
        bModeChips.forEachIndexed { i, tv ->
            val on = i == bMode
            tv.background = if (on) shape(Pal.GREEN, dp(12).toFloat()) else null
            tv.setTextColor(if (on) Pal.ON_GREEN else Pal.TEXT)
        }
        bFpsChips.forEachIndexed { i, tv ->
            val on = Engine.FPS_OPTIONS[i] == bFps
            tv.background = if (on) shape(Pal.GREEN, dp(12).toFloat()) else null
            tv.setTextColor(if (on) Pal.ON_GREEN else Pal.TEXT)
        }
        bUpd = false
    }

    private fun renderSensi() {
        sUpd = true
        sEnable.isChecked = sOn
        sSeekX.progress = sX - 1
        sSeekY.progress = sY - 1
        val ptrVal = Engine.sensiValue(sX, sY)
        sValLabel.text = "X: $sX/10  ·  Y: $sY/10  ·  pointer_speed = ${if (ptrVal > 0) "+$ptrVal" else ptrVal}"
        sUpd = false
    }

    private fun saveTexture() {
        store.save(pkg, cfg)
        Thread {
            val res = Engine.apply(this, pkg, cfg)
            if (!res.startsWith("ERROR") && cfg.enabled && cfg.prewarm) {
                Engine.prewarmGame(pkg)
            }
            runOnUiThread {
                if (res.startsWith("ERROR")) {
                    toast("Falha ao aplicar. Verifique se o Shizuku está ativo.")
                } else {
                    rootFl.banner(
                        if (cfg.enabled) "Filtro de Textura ${Engine.LEVELS[cfg.level]} salvo"
                        else "Filtro de Textura desativado"
                    )
                }
            }
        }.start()
    }

    private fun resetAllTexture() {
        cfg = cfg.copy(enabled = false, level = 0, sharp = false, hard = false, prewarm = false, gpuQueue = false)
        store.save(pkg, cfg)
        renderTexture()
        Thread {
            val res = Engine.apply(this, pkg, cfg)
            runOnUiThread {
                if (res.startsWith("ERROR")) toast("Falha. Verifique o Shizuku.")
                else rootFl.banner("Filtro de Textura restaurado para Normal")
            }
        }.start()
    }

    private fun saveBurik() {
        store.setBurikOn(pkg, bOn)
        store.setGameDownscale(pkg, bDsPct)
        store.setGameMode(pkg, bMode)
        store.setGameFpsCap(pkg, bFps)
        store.setGameLoadingBoost(pkg, bBoost)
        store.setGameUseAngle(pkg, bAngle)
        val cmdCfg = GameCmdCfg(bOn, bDsPct, bMode, bFps, bBoost, bAngle)
        Thread {
            val ok = Engine.applyGameCmd(this, pkg, cmdCfg)
            runOnUiThread {
                if (!ok) {
                    toast("Falha. Verifique Shizuku e Android 11+.")
                } else {
                    rootFl.banner(
                        if (!bOn) "Downscale / cmd game desativado"
                        else "cmd game salvo (${Engine.GAME_MODES[bMode]} · $bDsPct%)"
                    )
                }
            }
        }.start()
    }

    private fun resetBurik() {
        bOn = false
        bDsPct = 100
        bMode = 0
        bFps = -1
        bBoost = false
        bAngle = false
        store.setBurikOn(pkg, false)
        store.setGameDownscale(pkg, 100)
        store.setGameMode(pkg, 0)
        store.setGameFpsCap(pkg, -1)
        store.setGameLoadingBoost(pkg, false)
        store.setGameUseAngle(pkg, false)
        renderBurik()
        Thread {
            Engine.resetBurik(listOf(pkg))
            runOnUiThread { rootFl.banner("cmd game restaurado para o padrão") }
        }.start()
    }

    private fun showPane(target: View) {
        menuPane.visibility = if (target === menuPane) View.VISIBLE else View.GONE
        texPane.visibility = if (target === texPane) View.VISIBLE else View.GONE
        burikPane.visibility = if (target === burikPane) View.VISIBLE else View.GONE
        sensiPane.visibility = if (target === sensiPane) View.VISIBLE else View.GONE
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (menuPane.visibility != View.VISIBLE) {
            showPane(menuPane)
        } else {
            super.onBackPressed()
        }
    }

    private fun play() {
        if (!ShizukuShell.ready(this)) {
            toast("Ative o Shizuku primeiro")
            finish()
            return
        }
        rootFl.banner("Preparando $gameName...")
        val tex = store.cfg(pkg)
        val cmdCfg = GameCmdCfg(
            enabled = store.burikOn(pkg) || (tex.enabled && tex.prewarm),
            downscalePct = store.gameDownscale(pkg),
            modeIdx = store.gameMode(pkg),
            fpsCap = store.gameFpsCap(pkg),
            loadingBoost = store.gameLoadingBoost(pkg) || (tex.enabled && tex.prewarm),
            useAngle = store.gameUseAngle(pkg)
        )
        val useSensi = store.sensiOn
        val sx = store.sensiX
        val sy = store.sensiY
        val useDnd = store.gameDnd(pkg)
        val useHoldBg = store.gameHoldBg(pkg)
        val useFixedPerf = store.gameFixedPerf(pkg)
        val useAnimFast = store.gameAnimFast(pkg)
        val useVivid = store.gameColorVivid(pkg)
        val useSound = store.gameSound(pkg)
        val useBatt = store.gameBattSaver(pkg)

        try {
            val intent = Intent(this, OverlayService::class.java)
                .putExtra("pkg", pkg)
                .putExtra("ov", store.overlayOn)
            startForegroundService(intent)
        } catch (_: Exception) {
        }

        Thread {
            Engine.apply(this, pkg, tex)
            if (Engine.burikSupported) {
                Engine.applyGameCmd(this, pkg, cmdCfg)
            }
            if (useSensi) {
                Engine.applySensi(this, sx, sy)
            }
            if (useDnd) {
                Engine.applyDnd(this, true)
            }
            if (useHoldBg) {
                Engine.applyHoldBg(this, true)
            }
            if (useFixedPerf) {
                Engine.applyFixedPerf(this, true)
            }
            if (useAnimFast) {
                Engine.applyAnimFast(this, true)
            }
            if (useVivid) {
                Engine.applyColorVivid(this, true)
            }
            if (useSound) {
                Engine.applyGameSound(true)
            }
            if (useBatt) {
                Engine.applyBatterySaver(this, true)
            }
            Engine.forceStop(pkg)
            try {
                Thread.sleep(550L)
            } catch (_: InterruptedException) {
            }
            runOnUiThread {
                val launch = packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    startActivity(launch)
                } else {
                    toast("Não foi possível abrir o jogo")
                }
            }
        }.start()
    }

    private fun toast(s: String) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    }
}

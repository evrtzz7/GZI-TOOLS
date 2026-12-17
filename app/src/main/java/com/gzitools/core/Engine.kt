package com.gzitools.core

import android.content.Context
import android.hardware.display.DisplayManager
import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import android.provider.Settings
import java.util.Locale

data class GameCmdCfg(
    val enabled: Boolean,
    val downscalePct: Int,
    val modeIdx: Int,
    val fpsCap: Int,
    val loadingBoost: Boolean,
    val useAngle: Boolean
)

/**
 * Core system engine for Texture Filter (ANGLE), Downscale / cmd game,
 * display resolution/DPI, pointer sensitivity, and game DND.
 */
object Engine {
    val LEVELS = listOf("Normal", "Suave", "8-Bit", "Bloco", "Mosaico")
    val BURIK = listOf("Original", "Leve", "Máximo")
    val BURIK_F = floatArrayOf(1.0f, 0.65f, 0.5f)

    val GAME_MODES = listOf("Personalizado", "Padrão", "Desempenho", "Bateria")
    val GAME_MODE_ARGS = listOf("custom", "standard", "performance", "battery")
    val GAME_MODE_NUMS = listOf("custom", "1", "2", "3")
    val DOWNSCALE_STEPS = listOf(100, 90, 85, 80, 75, 70, 65, 60, 50, 40, 30)
    val FPS_OPTIONS = listOf(-1, 0, 60, 90, 120)

    private const val ANGLE_PKGS_KEY = "angle_gl_driver_selection_pkgs"
    private const val ANGLE_VALS_KEY = "angle_gl_driver_selection_values"
    private const val ANGLE_DRV_VAL = "angle"
    private const val ANGLE_EGL_FEATURES_KEY = "angle_egl_features"
    private const val ANGLE_PROP_OVERRIDES = "debug.angle.feature_overrides_enabled"

    private const val FEAT_NEAREST = "forceNearestFiltering"
    private const val FEAT_NEAREST_MIP = "forceNearestMipFiltering"
    private const val FEAT_LOD_OFFSET = "forceTextureLodOffset"
    private const val FEAT_PIPELINE_CACHE = "enablePipelineCache"
    private const val FEAT_GPU_QUEUE = "asyncCommandBuffer"

    private val COMPAT_DOWNSCALE_IDS = arrayOf(
        "DOWNSCALE_80",
        "DOWNSCALE_60",
        "DOWNSCALE_50",
        "DOWNSCALE_40",
        "DOWNSCALE_30"
    )

    val supported: Boolean
        get() = Build.VERSION.SDK_INT >= 35

    val burikSupported: Boolean
        get() = Build.VERSION.SDK_INT >= 30

    private fun features(c: TexCfg): String {
        val list = mutableListOf<String>()
        if (c.sharp) list.add(FEAT_NEAREST)
        if (c.hard) list.add(FEAT_NEAREST_MIP)
        if (c.level in 1..4) list.add("$FEAT_LOD_OFFSET${c.level}")
        if (c.prewarm) list.add(FEAT_PIPELINE_CACHE)
        if (c.gpuQueue) list.add(FEAT_GPU_QUEUE)
        return list.joinToString(":")
    }

    fun prewarmGame(pkg: String): String =
        ShizukuShell.sh("cmd package compile -m speed-profile $pkg")

    private fun featureCmd(f: String): String =
        if (f.isEmpty()) {
            "settings delete global $ANGLE_EGL_FEATURES_KEY\nsetprop $ANGLE_PROP_OVERRIDES ''\n"
        } else {
            "settings put global $ANGLE_EGL_FEATURES_KEY '$f'\nsetprop $ANGLE_PROP_OVERRIDES '$f'\n"
        }

    fun apply(ctx: Context, pkg: String, c: TexCfg): String {
        if (!supported) return ""
        val store = Store(ctx)
        val sb = StringBuilder()

        if (c.enabled) {
            val activePkgs = if (c.drv) {
                (store.games.filter { store.cfg(it).enabled && store.cfg(it).drv } + pkg).distinct()
            } else {
                store.games.filter { it != pkg && store.cfg(it).enabled && store.cfg(it).drv }.distinct()
            }
            if (activePkgs.isEmpty()) {
                sb.append("settings delete global $ANGLE_PKGS_KEY\n")
                sb.append("settings delete global $ANGLE_VALS_KEY\n")
            } else {
                sb.append("settings put global $ANGLE_PKGS_KEY ${activePkgs.joinToString(",")}\n")
                sb.append("settings put global $ANGLE_VALS_KEY ${activePkgs.joinToString(",") { ANGLE_DRV_VAL }}\n")
            }
            sb.append(featureCmd(features(c)))
        } else {
            val remainingPkgs = store.games
                .filter { it != pkg && store.cfg(it).enabled && store.cfg(it).drv }
                .distinct()
            if (remainingPkgs.isEmpty()) {
                sb.append("settings delete global $ANGLE_PKGS_KEY\n")
                sb.append("settings delete global $ANGLE_VALS_KEY\n")
                sb.append(featureCmd(""))
            } else {
                sb.append("settings put global $ANGLE_PKGS_KEY ${remainingPkgs.joinToString(",")}\n")
                sb.append("settings put global $ANGLE_VALS_KEY ${remainingPkgs.joinToString(",") { ANGLE_DRV_VAL }}\n")
            }
        }
        return ShizukuShell.sh(sb.toString())
    }

    fun reset(ctx: Context? = null): String {
        if (!supported) return ""
        val sb = StringBuilder()
        sb.append("settings delete global $ANGLE_PKGS_KEY\n")
        sb.append("settings delete global $ANGLE_VALS_KEY\n")
        sb.append(featureCmd(""))
        if (ctx != null) {
            val st = Store(ctx)
            st.games.forEach { pkg ->
                val cur = st.cfg(pkg)
                if (cur.enabled) st.save(pkg, cur.copy(enabled = false, level = 0))
            }
        }
        return ShizukuShell.sh(sb.toString())
    }

    fun maxFps(ctx: Context): Int {
        return try {
            val dm = ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val modes = dm.getDisplay(0).supportedModes
            val max = modes.maxOfOrNull { Math.round(it.refreshRate) } ?: 60
            listOf(144, 120, 90, 60, 45, 30).firstOrNull { it <= max + 1 } ?: 60
        } catch (_: Throwable) {
            60
        }
    }

    private fun bad(out: String): Boolean =
        out.startsWith("ERROR") ||
            Regex("error|exception|unknown|usage|invalid|not found|denied|unsupported", RegexOption.IGNORE_CASE)
                .containsMatchIn(out)

    fun applyGameCmd(ctx: Context, pkg: String, cfg: GameCmdCfg): Boolean {
        if (!burikSupported) return false
        if (!cfg.enabled) {
            resetBurik(listOf(pkg))
            return true
        }
        val modeIdx = cfg.modeIdx.coerceIn(0, GAME_MODE_ARGS.lastIndex)
        val modeArg = GAME_MODE_ARGS[modeIdx]
        val modeNum = GAME_MODE_NUMS[modeIdx]
        val dsPct = cfg.downscalePct.coerceIn(30, 100)
        val factorStr = String.format(Locale.US, "%.2f", dsPct / 100f)
        val fpsVal = when (cfg.fpsCap) {
            -1 -> maxFps(ctx)
            0 -> 0
            else -> cfg.fpsCap.coerceIn(30, 144)
        }

        ShizukuShell.sh("cmd game reset $pkg")

        if (modeIdx == 1 && dsPct == 100 && fpsVal == 0 && !cfg.loadingBoost && !cfg.useAngle) {
            val out = ShizukuShell.sh("cmd game mode standard $pkg")
            return !bad(out)
        }

        val flags = mutableListOf<String>()
        if (modeArg != "custom") flags.add("--mode $modeArg")
        if (dsPct < 100) flags.add("--downscale $factorStr")
        if (fpsVal > 0) flags.add("--fps $fpsVal")
        if (cfg.loadingBoost) flags.add("--loading-boost 3000")
        if (cfg.useAngle) flags.add("--use-angle true")

        if (flags.isNotEmpty()) {
            var out = ShizukuShell.sh("cmd game set ${flags.joinToString(" ")} $pkg")
            if (!bad(out)) {
                ShizukuShell.sh("cmd game mode $modeArg $pkg")
                return true
            }
            val coreFlags = mutableListOf<String>()
            if (dsPct < 100) coreFlags.add("--downscale $factorStr")
            if (fpsVal > 0) coreFlags.add("--fps $fpsVal")
            if (coreFlags.isNotEmpty()) {
                out = ShizukuShell.sh("cmd game set ${coreFlags.joinToString(" ")} $pkg")
                if (!bad(out)) {
                    ShizukuShell.sh("cmd game mode $modeArg $pkg")
                    return true
                }
                if (modeNum != "custom") {
                    out = ShizukuShell.sh("cmd game set --mode $modeNum ${coreFlags.joinToString(" ")} $pkg")
                    if (!bad(out)) {
                        ShizukuShell.sh("cmd game mode $modeNum $pkg")
                        return true
                    }
                }
            }
        } else {
            val out = ShizukuShell.sh("cmd game mode $modeArg $pkg")
            if (!bad(out)) return true
        }

        if (dsPct < 100) {
            val compatId = when {
                dsPct >= 75 -> "DOWNSCALE_80"
                dsPct >= 55 -> "DOWNSCALE_60"
                dsPct >= 45 -> "DOWNSCALE_50"
                dsPct >= 35 -> "DOWNSCALE_40"
                else -> "DOWNSCALE_30"
            }
            val sb = StringBuilder()
            for (id in COMPAT_DOWNSCALE_IDS) {
                sb.append("am compat reset $id $pkg\n")
            }
            sb.append("am compat enable $compatId $pkg\n")
            return ShizukuShell.sh(sb.toString()).contains("Enabled", ignoreCase = true)
        }
        return false
    }

    fun applyBurik(ctx: Context, pkg: String, level: Int): Boolean {
        val ds = when (level) {
            1 -> 65
            2 -> 50
            else -> 100
        }
        return applyGameCmd(
            ctx,
            pkg,
            GameCmdCfg(
                enabled = level in 1..2,
                downscalePct = ds,
                modeIdx = 0,
                fpsCap = -1,
                loadingBoost = false,
                useAngle = false
            )
        )
    }

    fun resetBurik(pkgs: List<String>) {
        if (!burikSupported || pkgs.isEmpty()) return
        val cmd = pkgs.distinct().joinToString("\n") { p ->
            "cmd game reset $p\n" + COMPAT_DOWNSCALE_IDS.joinToString("\n") { "am compat reset $it $p" }
        }
        ShizukuShell.sh(cmd)
    }

    fun sensiValue(x: Int, y: Int): Int {
        val avg = (x + y) / 2.0f
        return Math.round(((avg - 5.0f) / 5.0f) * 7.0f).coerceIn(-7, 7)
    }

    fun applySensi(ctx: Context, x: Int, y: Int): Boolean {
        return try {
            val st = Store(ctx)
            val cr = ctx.contentResolver
            if (st.sensiOrig.isEmpty()) {
                st.sensiOrig = Settings.System.getInt(cr, "pointer_speed", 0).toString()
            }
            val v = sensiValue(x, y)
            Settings.System.putInt(cr, "pointer_speed", v)
            Settings.System.getInt(cr, "pointer_speed", 99) == v
        } catch (_: Throwable) {
            false
        }
    }

    fun resetSensi(ctx: Context) {
        try {
            val st = Store(ctx)
            val orig = st.sensiOrig.toIntOrNull() ?: return
            Settings.System.putInt(ctx.contentResolver, "pointer_speed", orig)
            st.sensiOrig = ""
        } catch (_: Throwable) {
        }
    }

    private fun physSize(): Pair<Int, Int>? {
        val out = ShizukuShell.sh("wm size")
        val m = Regex("Physical size: (\\d+)x(\\d+)").find(out) ?: return null
        return m.groupValues[1].toInt() to m.groupValues[2].toInt()
    }

    fun setReso(pct: Int): String? {
        if (pct >= 100) {
            resetReso()
            return "Original"
        }
        val (w, h) = physSize() ?: return null
        val nw = ((w * pct) / 100 / 2) * 2
        val nh = ((h * pct) / 100 / 2) * 2
        ShizukuShell.sh("wm size ${nw}x$nh")
        return if (ShizukuShell.sh("wm size").contains("${nw}x$nh")) "${nw}x$nh" else null
    }

    fun resetReso() {
        ShizukuShell.sh("wm size reset\nwm density reset")
    }

    fun readDisplay(): List<String>? {
        val out = ShizukuShell.sh("wm size; wm density")
        val sz = Regex("Override size: (\\d+)x(\\d+)").find(out)
            ?: Regex("Physical size: (\\d+)x(\\d+)").find(out)
            ?: return null
        val dn = Regex("Override density: (\\d+)").find(out)
            ?: Regex("Physical density: (\\d+)").find(out)
        return listOf(
            sz.groupValues[1],
            sz.groupValues[2],
            dn?.groupValues?.getOrNull(1) ?: ""
        )
    }

    fun restoreBase(ctx: Context): String? {
        val st = Store(ctx)
        val parts = st.resoBase.split(",")
        if (parts.size < 3 || parts[0].isEmpty()) return null
        val w = parts[0].toIntOrNull() ?: return null
        val h = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: 0
        val ok = restoreDisplay(w, h, d)
        if (ok) st.resoBase = ""
        return if (ok) "${parts[0]}x${parts[1]}${if (parts[2].isNotEmpty()) " · ${parts[2]} dpi" else ""}" else null
    }

    fun restoreDisplay(w: Int, h: Int, d: Int): Boolean {
        val cmd = buildString {
            append("wm size ${w}x$h")
            if (d > 0) append("\nwm density $d")
        }
        ShizukuShell.sh(cmd)
        val out = ShizukuShell.sh("wm size; wm density")
        return out.contains("${w}x$h") && (d <= 0 || out.contains("density: $d"))
    }

    fun setCustom(w0: Int, h0: Int, d: Int): Pair<Boolean, String> {
        val (pw, ph) = physSize()
            ?: return false to "Falha ao ler tela. Verifique se o Shizuku está ativo."
        var w = w0
        var h = h0
        if ((pw < ph) != (w < h)) {
            val tmp = w
            w = h
            h = tmp
        }
        if (w < 240 || h < 240) {
            return false to "Resolução muito baixa (mínimo 240)"
        }
        if (w > pw || h > ph) {
            return false to "Máximo ${pw}x$ph (resolução nativa)"
        }
        if (d != 0 && (d < 120 || d > 900)) {
            return false to "DPI deve ficar entre 120 e 900"
        }
        ShizukuShell.sh("wm size ${w}x$h")
        if (d > 0) {
            ShizukuShell.sh("wm density $d")
        }
        val out = ShizukuShell.sh("wm size; wm density")
        val ok = out.contains("${w}x$h") && (d <= 0 || out.contains("density: $d"))
        return if (ok) {
            true to "${w}x$h${if (d > 0) " · $d dpi" else ""}"
        } else {
            false to "Alteração recusada pelo sistema"
        }
    }

    fun applyDnd(ctx: Context, enable: Boolean) {
        val st = Store(ctx)
        if (!enable) {
            restoreDnd(ctx)
            return
        }
        if (st.dndOrig.isEmpty()) {
            val cur = ShizukuShell.sh("settings get global zen_mode").trim()
            st.dndOrig = if (cur.isEmpty() || cur == "null" || cur.startsWith("ERROR")) "0" else cur
        }
        ShizukuShell.sh("cmd notification set_dnd on")
    }

    fun restoreDnd(ctx: Context) {
        val st = Store(ctx)
        val orig = st.dndOrig
        if (orig.isEmpty()) return
        if (orig == "0") {
            ShizukuShell.sh("cmd notification set_dnd off")
        } else {
            ShizukuShell.sh("settings put global zen_mode $orig")
        }
        st.dndOrig = ""
    }

    fun applyHoldBg(ctx: Context, enable: Boolean) {
        val st = Store(ctx)
        if (!enable) {
            restoreHoldBg(ctx)
            return
        }
        if (st.bgOrig.isEmpty()) {
            val cur = ShizukuShell.sh("cmd device_config get activity_manager max_cached_processes").trim()
            st.bgOrig = if (cur.isEmpty() || cur == "null" || cur.startsWith("ERROR")) "__EMPTY__" else cur
        }
        ShizukuShell.sh(
            "am kill-all; cmd activity compact system; pm trim-caches 512M; " +
                "cmd device_config put activity_manager max_cached_processes 4"
        )
    }

    fun restoreHoldBg(ctx: Context) {
        val st = Store(ctx)
        val orig = st.bgOrig
        if (orig.isEmpty()) return
        if (orig == "__EMPTY__") {
            ShizukuShell.sh("cmd device_config delete activity_manager max_cached_processes")
        } else {
            ShizukuShell.sh("cmd device_config put activity_manager max_cached_processes $orig")
        }
        st.bgOrig = ""
    }

    fun applyFixedPerf(ctx: Context, enable: Boolean) {
        if (Build.VERSION.SDK_INT < 31) return
        val st = Store(ctx)
        if (!enable) {
            restoreFixedPerf(ctx)
            return
        }
        ShizukuShell.sh("cmd power set-fixed-performance-mode-enabled true")
        st.fixedPerfActive = true
    }

    fun restoreFixedPerf(ctx: Context) {
        if (Build.VERSION.SDK_INT < 31) return
        val st = Store(ctx)
        if (!st.fixedPerfActive) return
        ShizukuShell.sh("cmd power set-fixed-performance-mode-enabled false")
        st.fixedPerfActive = false
    }

    fun applyAnimFast(ctx: Context, enable: Boolean) {
        val st = Store(ctx)
        if (!enable) {
            restoreAnim(ctx)
            return
        }
        if (st.animOrig.isEmpty()) {
            val w = ShizukuShell.sh("settings get global window_animation_scale").trim().ifEmpty { "1.0" }
            val t = ShizukuShell.sh("settings get global transition_animation_scale").trim().ifEmpty { "1.0" }
            val a = ShizukuShell.sh("settings get global animator_duration_scale").trim().ifEmpty { "1.0" }
            val clean = listOf(w, t, a).map { if (it == "null" || it.startsWith("ERROR")) "1.0" else it }
            st.animOrig = clean.joinToString(",")
        }
        ShizukuShell.sh(
            "settings put global window_animation_scale 0.5; " +
                "settings put global transition_animation_scale 0.5; " +
                "settings put global animator_duration_scale 0.5"
        )
    }

    fun restoreAnim(ctx: Context) {
        val st = Store(ctx)
        val orig = st.animOrig
        if (orig.isEmpty()) return
        val parts = orig.split(",")
        val w = parts.getOrNull(0) ?: "1.0"
        val t = parts.getOrNull(1) ?: "1.0"
        val a = parts.getOrNull(2) ?: "1.0"
        ShizukuShell.sh(
            "settings put global window_animation_scale $w; " +
                "settings put global transition_animation_scale $t; " +
                "settings put global animator_duration_scale $a"
        )
        st.animOrig = ""
    }

    fun applyColorVivid(ctx: Context, enable: Boolean) {
        val st = Store(ctx)
        if (!enable) {
            restoreColorVivid(ctx)
            return
        }
        ShizukuShell.sh("service call SurfaceFlinger 1022 f 1.25")
        st.vividActive = true
    }

    fun restoreColorVivid(ctx: Context) {
        val st = Store(ctx)
        if (!st.vividActive) return
        ShizukuShell.sh("service call SurfaceFlinger 1022 f 1.0")
        st.vividActive = false
    }

    private var bassFx: BassBoost? = null
    private var loudFx: LoudnessEnhancer? = null

    fun applyGameSound(enable: Boolean) {
        releaseGameSound()
        if (!enable) return
        try {
            bassFx = BassBoost(0, 0).apply {
                if (strengthSupported) setStrength(450.toShort())
                enabled = true
            }
        } catch (_: Throwable) {
        }
        try {
            loudFx = LoudnessEnhancer(0).apply {
                setTargetGain(350)
                enabled = true
            }
        } catch (_: Throwable) {
        }
    }

    fun releaseGameSound() {
        try { bassFx?.release() } catch (_: Throwable) {}
        try { loudFx?.release() } catch (_: Throwable) {}
        bassFx = null
        loudFx = null
    }

    fun applyBatterySaver(ctx: Context, enable: Boolean) {
        val st = Store(ctx)
        if (!enable) {
            restoreBatterySaver(ctx)
            return
        }
        if (st.brightOrig.isEmpty()) {
            val mode = ShizukuShell.sh("settings get system screen_brightness_mode").trim().ifEmpty { "1" }
            val valB = ShizukuShell.sh("settings get system screen_brightness").trim().ifEmpty { "140" }
            val m = if (mode == "null" || mode.startsWith("ERROR")) "1" else mode
            val b = if (valB == "null" || valB.startsWith("ERROR")) "140" else valB
            st.brightOrig = "$m,$b"
        }
        ShizukuShell.sh(
            "settings put system screen_brightness_mode 0; " +
                "settings put system screen_brightness 90; " +
                "settings put system min_refresh_rate 60.0; " +
                "settings put system peak_refresh_rate 60.0"
        )
    }

    fun restoreBatterySaver(ctx: Context) {
        val st = Store(ctx)
        val orig = st.brightOrig
        if (orig.isEmpty()) return
        val parts = orig.split(",")
        val m = parts.getOrNull(0) ?: "1"
        val b = parts.getOrNull(1) ?: "140"
        ShizukuShell.sh(
            "settings put system screen_brightness_mode $m; " +
                "settings put system screen_brightness $b; " +
                "settings delete system min_refresh_rate; " +
                "settings delete system peak_refresh_rate"
        )
        st.brightOrig = ""
    }

    fun restoreSession(ctx: Context) {
        restoreDnd(ctx)
        restoreHoldBg(ctx)
        restoreAnim(ctx)
        restoreFixedPerf(ctx)
        restoreColorVivid(ctx)
        restoreBatterySaver(ctx)
        releaseGameSound()
    }

    fun revertAll(ctx: Context, pkg: String) {
        val st = Store(ctx)
        reset(ctx)
        resetBurik(st.games + pkg)
        restoreBase(ctx)
        resetSensi(ctx)
        restoreSession(ctx)
        st.resoPct = 100
    }

    fun forceStop(pkg: String): String = ShizukuShell.sh("am force-stop $pkg")

    fun cleanRam(ctx: Context): Long {
        ShizukuShell.sh("am kill-all; pm trim-caches 512M")
        return try {
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val mi = android.app.ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            mi.availMem / (1024L * 1024L)
        } catch (_: Throwable) {
            -1L
        }
    }

    data class DisplayDims(val shortPx: Int, val longPx: Int, val dpi: Int)

    fun readNativeDims(ctx: Context): DisplayDims {
        val dm = android.util.DisplayMetrics()
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRealMetrics(dm)
        var shortPx = minOf(dm.widthPixels, dm.heightPixels)
        var longPx = maxOf(dm.widthPixels, dm.heightPixels)
        var dpi = dm.densityDpi

        val sizeOut = ShizukuShell.sh("wm size")
        val mSize = Regex("Physical size:\\s*(\\d+)x(\\d+)").find(sizeOut)
        if (mSize != null) {
            val a = mSize.groupValues[1].toIntOrNull() ?: shortPx
            val b = mSize.groupValues[2].toIntOrNull() ?: longPx
            shortPx = minOf(a, b)
            longPx = maxOf(a, b)
        }
        val dpiOut = ShizukuShell.sh("wm density")
        val mDpi = Regex("Physical density:\\s*(\\d+)").find(dpiOut)
        if (mDpi != null) {
            dpi = mDpi.groupValues[1].toIntOrNull() ?: dpi
        }
        return DisplayDims(shortPx, longPx, dpi)
    }

    fun calcStretchDims(native: DisplayDims, multiplier: Float): Pair<Int, Int> {
        val m = multiplier.coerceIn(1.00f, 1.65f)
        if (m <= 1.01f) return native.shortPx to native.longPx
        val newShort = (native.shortPx * m).toInt().coerceAtMost(native.longPx - 80)
        return newShort to native.longPx
    }

    fun applyStretchResolution(ctx: Context, multiplier: Float): Boolean {
        val native = readNativeDims(ctx)
        val (w, h) = calcStretchDims(native, multiplier)
        val newDpi = (native.dpi * (w.toFloat() / native.shortPx.toFloat())).toInt().coerceIn(160, 720)
        val st = Store(ctx)
        if (multiplier <= 1.01f) {
            restoreStretchResolution(ctx)
            return true
        }
        ShizukuShell.sh("wm size ${w}x${h}; wm density $newDpi")
        st.stretchActive = true
        st.stretchScale = multiplier
        return true
    }

    fun applyStretchSharpness(ctx: Context, factor: Float) {
        val f = factor.coerceIn(1.00f, 1.35f)
        val formatted = String.format(java.util.Locale.US, "%.2f", f)
        ShizukuShell.sh("service call SurfaceFlinger 1022 f $formatted")
        Store(ctx).stretchSharp = f
    }

    fun restoreStretchResolution(ctx: Context) {
        ShizukuShell.sh("wm size reset; wm density reset; service call SurfaceFlinger 1022 f 1.0")
        val st = Store(ctx)
        st.stretchActive = false
        st.stretchScale = 1.00f
        st.stretchSharp = 1.00f
    }

    fun launchFreeform(ctx: Context, pkg: String): Boolean {
        if (!ShizukuShell.ready(ctx)) return false
        val launch = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        val comp = launch.component ?: return false
        val target = "${comp.packageName}/${comp.className}"
        ShizukuShell.sh(
            "settings put global enable_freeform_support 1; " +
                "settings put global force_resizable_activities 1; " +
                "am force-stop $pkg; " +
                "am start --windowingMode 5 -n $target"
        )
        return true
    }

    fun disableFreeform(ctx: Context) {
        if (!ShizukuShell.ready(ctx)) return
        ShizukuShell.sh(
            "settings put global enable_freeform_support 0; " +
                "settings put global force_resizable_activities 0"
        )
    }
}

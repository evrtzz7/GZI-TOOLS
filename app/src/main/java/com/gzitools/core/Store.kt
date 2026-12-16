package com.gzitools.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Persistent SharedPreferences store for GZI TOOLS settings and per-game profiles.
 */
class Store(ctx: Context) {
    private val p: SharedPreferences = ctx.getSharedPreferences("gzi", Context.MODE_PRIVATE)

    var games: List<String>
        get() = (p.getString("games", "") ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        set(v) {
            p.edit().putString("games", v.distinct().joinToString(",")).apply()
        }

    var overlayOn: Boolean
        get() = p.getBoolean("ov", true)
        set(v) = p.edit().putBoolean("ov", v).apply()

    var miniHudOn: Boolean
        get() = p.getBoolean("minihud", false)
        set(v) = p.edit().putBoolean("minihud", v).apply()

    var hy: Int
        get() = p.getInt("hy", -1)
        set(v) = p.edit().putInt("hy", v).apply()

    /** 0 = left edge, 1 = right edge */
    var handleSide: Int
        get() = p.getInt("hside", 0).coerceIn(0, 1)
        set(v) = p.edit().putInt("hside", v.coerceIn(0, 1)).apply()

    var autoRevert: Boolean
        get() = p.getBoolean("auto_rev", true)
        set(v) = p.edit().putBoolean("auto_rev", v).apply()

    var xhOn: Boolean
        get() = p.getBoolean("xh.on", false)
        set(v) = p.edit().putBoolean("xh.on", v).apply()

    var xhStyle: Int
        get() = p.getInt("xh.st", 0)
        set(v) = p.edit().putInt("xh.st", v).apply()

    var xhSize: Int
        get() = p.getInt("xh.sz", 60)
        set(v) = p.edit().putInt("xh.sz", v).apply()

    var xhColor: Int
        get() = p.getInt("xh.co", 0)
        set(v) = p.edit().putInt("xh.co", v).apply()

    var xhAlpha: Int
        get() = p.getInt("xh.al", 100).coerceIn(25, 100)
        set(v) = p.edit().putInt("xh.al", v.coerceIn(25, 100)).apply()

    var xhOffX: Int
        get() = p.getInt("xh.ox", 0).coerceIn(-60, 60)
        set(v) = p.edit().putInt("xh.ox", v.coerceIn(-60, 60)).apply()

    var xhOffY: Int
        get() = p.getInt("xh.oy", 0).coerceIn(-60, 60)
        set(v) = p.edit().putInt("xh.oy", v.coerceIn(-60, 60)).apply()

    // Per-game Downscale & cmd game settings (with fallback to legacy keys)
    fun burikOn(pkg: String): Boolean =
        if (p.contains("$pkg.bk.on")) p.getBoolean("$pkg.bk.on", false)
        else p.getBoolean("bk.on", false)

    fun setBurikOn(pkg: String, v: Boolean) {
        p.edit().putBoolean("$pkg.bk.on", v).putBoolean("bk.on", v).apply()
    }

    fun burikLv(pkg: String): Int =
        if (p.contains("$pkg.bk.lv")) p.getInt("$pkg.bk.lv", 1)
        else p.getInt("bk.lv", 1)

    fun setBurikLv(pkg: String, v: Int) {
        p.edit().putInt("$pkg.bk.lv", v).putInt("bk.lv", v).apply()
    }

    fun gameDownscale(pkg: String): Int =
        p.getInt("$pkg.gm.ds", 100).coerceIn(30, 100)

    fun setGameDownscale(pkg: String, pct: Int) {
        p.edit().putInt("$pkg.gm.ds", pct.coerceIn(30, 100)).apply()
    }

    fun gameMode(pkg: String): Int = p.getInt("$pkg.gm.mode", 0).coerceIn(0, 3)

    fun setGameMode(pkg: String, mode: Int) {
        p.edit().putInt("$pkg.gm.mode", mode.coerceIn(0, 3)).apply()
    }

    fun gameFpsCap(pkg: String): Int = p.getInt("$pkg.gm.fps", -1)

    fun setGameFpsCap(pkg: String, fps: Int) {
        p.edit().putInt("$pkg.gm.fps", fps).apply()
    }

    fun gameLoadingBoost(pkg: String): Boolean = p.getBoolean("$pkg.gm.boost", false)

    fun setGameLoadingBoost(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.gm.boost", on).apply()
    }

    fun gameUseAngle(pkg: String): Boolean = p.getBoolean("$pkg.gm.angle", false)

    fun setGameUseAngle(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.gm.angle", on).apply()
    }

    var sensiOn: Boolean
        get() = p.getBoolean("sn.on", false)
        set(v) = p.edit().putBoolean("sn.on", v).apply()

    var sensiX: Int
        get() = p.getInt("sn.x", 5).coerceIn(1, 10)
        set(v) = p.edit().putInt("sn.x", v.coerceIn(1, 10)).apply()

    var sensiY: Int
        get() = p.getInt("sn.y", 5).coerceIn(1, 10)
        set(v) = p.edit().putInt("sn.y", v.coerceIn(1, 10)).apply()

    var sensiOrig: String
        get() = p.getString("sn.o", "") ?: ""
        set(v) = p.edit().putString("sn.o", v).apply()

    var resoPct: Int
        get() = p.getInt("rs.pct", 100)
        set(v) = p.edit().putInt("rs.pct", v).apply()

    var resoBase: String
        get() = p.getString("rs.base", "") ?: ""
        set(v) = p.edit().putString("rs.base", v).apply()

    fun has(pkg: String): Boolean = p.contains("$pkg.lvl")

    fun gameDnd(pkg: String): Boolean = p.getBoolean("$pkg.dnd", false)

    fun setGameDnd(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.dnd", on).apply()
    }

    fun gameHoldBg(pkg: String): Boolean = p.getBoolean("$pkg.hbg", false)

    fun setGameHoldBg(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.hbg", on).apply()
    }

    var dndOrig: String
        get() = p.getString("sess.dnd.orig", "") ?: ""
        set(v) = p.edit().putString("sess.dnd.orig", v).apply()

    var bgOrig: String
        get() = p.getString("sess.bg.orig", "") ?: ""
        set(v) = p.edit().putString("sess.bg.orig", v).apply()

    fun gameFixedPerf(pkg: String): Boolean = p.getBoolean("$pkg.fperf", false)

    fun setGameFixedPerf(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.fperf", on).apply()
    }

    fun gameAnimFast(pkg: String): Boolean = p.getBoolean("$pkg.anim", false)

    fun setGameAnimFast(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.anim", on).apply()
    }

    fun gameColorVivid(pkg: String): Boolean = p.getBoolean("$pkg.vivid", false)

    fun setGameColorVivid(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.vivid", on).apply()
    }

    var animOrig: String
        get() = p.getString("sess.anim.orig", "") ?: ""
        set(v) = p.edit().putString("sess.anim.orig", v).apply()

    var fixedPerfActive: Boolean
        get() = p.getBoolean("sess.fperf.active", false)
        set(v) = p.edit().putBoolean("sess.fperf.active", v).apply()

    var vividActive: Boolean
        get() = p.getBoolean("sess.vivid.active", false)
        set(v) = p.edit().putBoolean("sess.vivid.active", v).apply()

    fun gameSound(pkg: String): Boolean = p.getBoolean("$pkg.gsound", false)

    fun setGameSound(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.gsound", on).apply()
    }

    fun gameBattSaver(pkg: String): Boolean = p.getBoolean("$pkg.bsaver", false)

    fun setGameBattSaver(pkg: String, on: Boolean) {
        p.edit().putBoolean("$pkg.bsaver", on).apply()
    }

    var heatLimitC: Int
        get() = p.getInt("sess.heat.limit", 42)
        set(v) = p.edit().putInt("sess.heat.limit", v).apply()

    var playLimitMin: Int
        get() = p.getInt("sess.play.limit", 0)
        set(v) = p.edit().putInt("sess.play.limit", v).apply()

    var brightOrig: String
        get() = p.getString("sess.bright.orig", "") ?: ""
        set(v) = p.edit().putString("sess.bright.orig", v).apply()

    fun cfg(pkg: String): TexCfg = TexCfg(
        enabled = p.getBoolean("$pkg.en", false),
        level = p.getInt("$pkg.lvl", 2),
        sharp = p.getBoolean("$pkg.sh", true),
        hard = p.getBoolean("$pkg.hd", true),
        drv = p.getBoolean("$pkg.an", true),
        prewarm = p.getBoolean("$pkg.pw", false),
        gpuQueue = p.getBoolean("$pkg.gq", false)
    )

    fun save(pkg: String, c: TexCfg) {
        p.edit()
            .putBoolean("$pkg.en", c.enabled)
            .putInt("$pkg.lvl", c.level)
            .putBoolean("$pkg.sh", c.sharp)
            .putBoolean("$pkg.hd", c.hard)
            .putBoolean("$pkg.an", c.drv)
            .putBoolean("$pkg.pw", c.prewarm)
            .putBoolean("$pkg.gq", c.gpuQueue)
            .apply()
    }

    var stretchActive: Boolean
        get() = p.getBoolean("sess.stretch.active", false)
        set(v) = p.edit().putBoolean("sess.stretch.active", v).apply()

    var stretchScale: Float
        get() = p.getFloat("sess.stretch.scale", 1.20f)
        set(v) = p.edit().putFloat("sess.stretch.scale", v).apply()

    var stretchSharp: Float
        get() = p.getFloat("sess.stretch.sharp", 1.00f)
        set(v) = p.edit().putFloat("sess.stretch.sharp", v).apply()

}

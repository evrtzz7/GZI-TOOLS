package com.gzitools.core

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider

/**
 * Helper for Root (su) / Shizuku binder status, Android system permissions, and privileged shell execution.
 */
object ShizukuShell {
    @Volatile
    private var rootCached: Boolean? = null
    @Volatile
    private var rootCheckedAt: Long = 0L

    fun hasRoot(forceRefresh: Boolean = false): Boolean {
        val now = System.currentTimeMillis()
        val cached = rootCached
        if (!forceRefresh && cached != null && now - rootCheckedAt < 15_000L) {
            return cached
        }
        val ok = try {
            val proc = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            proc.waitFor() == 0 && out.contains("uid=0")
        } catch (_: Throwable) {
            false
        }
        rootCached = ok
        rootCheckedAt = now
        return ok
    }

    fun alive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    fun granted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    fun installed(ctx: Context): Boolean = try {
        ctx.packageManager.getPackageInfo(ShizukuProvider.MANAGER_APPLICATION_ID, 0)
        true
    } catch (_: Throwable) {
        false
    }

    fun perms(ctx: Context): Boolean =
        Settings.System.canWrite(ctx) && Settings.canDrawOverlays(ctx)

    fun ready(ctx: Context): Boolean =
        perms(ctx) && (hasRoot() || (alive() && granted()))

    fun sh(cmd: String): String {
        if (hasRoot()) {
            return try {
                val proc = ProcessBuilder("su", "-c", "($cmd) 2>&1")
                    .redirectErrorStream(true)
                    .start()
                val out = proc.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                proc.waitFor()
                out.trim()
            } catch (e: Throwable) {
                "ERROR: ${e.message ?: "root failed"}"
            }
        }
        return try {
            val m = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            m.isAccessible = true
            val proc = m.invoke(null, arrayOf("sh", "-c", "($cmd) 2>&1"), null, null) as Process
            val out = proc.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            proc.waitFor()
            out.trim()
        } catch (e: Throwable) {
            val msg = e.cause?.message ?: e.message ?: "unknown"
            "ERROR: $msg"
        }
    }
}

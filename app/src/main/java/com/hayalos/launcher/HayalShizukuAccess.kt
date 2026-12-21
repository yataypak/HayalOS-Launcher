package com.hayalos.launcher

import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import rikka.shizuku.Shizuku
import java.util.concurrent.TimeUnit

/**
 * İsteğe bağlı Shizuku köprüsü. Yalnızca kullanıcı uygulama kapatma isteği verdikten
 * sonra sabit bir `am force-stop <package>` komutu çalıştırır; root ve serbest shell yoktur.
 */
object HayalShizukuAccess {
    const val REQUEST_CODE = 8421
    private val packagePattern = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

    fun managerInstalled(context: Context): Boolean = isPackageInstalledSafe(context, "moe.shizuku.privileged.api")

    fun binderAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun permissionGranted(): Boolean = runCatching {
        binderAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission(): Boolean = runCatching {
        if (!binderAvailable() || permissionGranted()) return@runCatching false
        Shizuku.requestPermission(REQUEST_CODE)
        true
    }.getOrDefault(false)

    /**
     * Executes a single whitelisted package action via Shizuku and requires shell/root UID.
     * Returns true only when the command exits successfully and PackageManager confirms STOPPED.
     */
    fun forceStop(context: Context, packageName: String): Boolean {
        if (!packagePattern.matches(packageName) || packageName == context.packageName ||
            packageName == "moe.shizuku.privileged.api"
        ) return false
        val target = runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.getOrNull() ?: return false
        if (target.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0) return false
        if (isProtectedSystemApp(context, packageName) || !permissionGranted()) return false
        val uid = runCatching { Shizuku.getUid() }.getOrDefault(-1)
        if (uid != Process.ROOT_UID && uid != 2000) return false
        return runCatching {
            @Suppress("DEPRECATION")
            val process = Shizuku.newProcess(arrayOf("am", "force-stop", packageName), null, null)
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroy()
                return@runCatching false
            }
            if (process.exitValue() != 0) return@runCatching false
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3)
            while (System.nanoTime() < deadline) {
                val stopped = context.packageManager.getApplicationInfo(packageName, 0).flags and
                    android.content.pm.ApplicationInfo.FLAG_STOPPED != 0
                if (stopped) return@runCatching true
                Thread.sleep(100)
            }
            false
        }.getOrDefault(false)
    }
}

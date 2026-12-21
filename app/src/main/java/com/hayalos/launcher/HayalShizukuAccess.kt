package com.hayalos.launcher

import android.content.Context
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.Process
import rikka.shizuku.Shizuku
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * İsteğe bağlı Shizuku köprüsü. Yalnızca kullanıcı uygulama kapatma isteği verdikten
 * sonra sabit bir `am force-stop <package>` komutu çalıştırır; root ve serbest shell yoktur.
 */
object HayalShizukuAccess {
    const val REQUEST_CODE = 8421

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

    /** Executes one fixed Shizuku UserService operation and verifies STOPPED in the app process. */
    fun forceStop(context: Context, packageName: String): Boolean {
        if (!ShizukuCommandPolicy.acceptsPackageName(packageName) || packageName == context.packageName ||
            packageName == "moe.shizuku.privileged.api"
        ) return false
        val target = runCatching { context.packageManager.getApplicationInfo(packageName, 0) }.getOrNull() ?: return false
        if (target.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0) return false
        if (isProtectedSystemApp(context, packageName) || !permissionGranted()) return false
        val uid = runCatching { Shizuku.getUid() }.getOrDefault(-1)
        if (uid != Process.ROOT_UID && uid != 2000) return false
        val args = Shizuku.UserServiceArgs(ComponentName(context, HayalShizukuUserService::class.java))
            .tag("hayalos-force-stop-v1")
            .version(1)
            .daemon(false)
        val connected = CountDownLatch(1)
        var remote: IHayalShizukuUserService? = null
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                remote = IHayalShizukuUserService.Stub.asInterface(service)
                connected.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                remote = null
                connected.countDown()
            }
        }
        return try {
            Shizuku.bindUserService(args, connection)
            if (!connected.await(8, TimeUnit.SECONDS)) return false
            if (remote?.forceStopPackage(packageName) != true) return false
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3)
            while (System.nanoTime() < deadline) {
                val stopped = runCatching {
                    context.packageManager.getApplicationInfo(packageName, 0).flags and
                        android.content.pm.ApplicationInfo.FLAG_STOPPED != 0
                }.getOrDefault(false)
                if (stopped) return true
                Thread.sleep(100)
            }
            false
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            false
        } catch (_: Exception) {
            false
        } finally {
            runCatching { Shizuku.unbindUserService(args, connection, true) }
        }
    }
}

package com.hayalos.launcher

import android.os.Parcel
import android.os.Process
import java.io.File
import java.util.concurrent.TimeUnit

internal object ShizukuCommandPolicy {
    private val packagePattern = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

    fun acceptsPackageName(packageName: String): Boolean = packagePattern.matches(packageName)
}

/** The Shizuku UserService exposes only one validated, fixed system action. */
class HayalShizukuUserService : IHayalShizukuUserService.Stub() {
    override fun forceStopPackage(packageName: String): Boolean {
        if (!ShizukuCommandPolicy.acceptsPackageName(packageName)) return false
        val uid = Process.myUid()
        if (uid != Process.ROOT_UID && uid != 2000) return false

        val process = try {
            ProcessBuilder("/system/bin/am", "force-stop", packageName)
                .redirectOutput(File("/dev/null"))
                .redirectError(File("/dev/null"))
                .start()
        } catch (_: Exception) {
            return false
        }
        return try {
            if (!process.waitFor(10, TimeUnit.SECONDS)) {
                process.destroy()
                false
            } else {
                process.exitValue() == 0
            }
        } catch (_: InterruptedException) {
            process.destroy()
            Thread.currentThread().interrupt()
            false
        }
    }

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
        if (code == DESTROY_TRANSACTION) {
            Thread({ System.exit(0) }, "hayalos-shizuku-service-stop").start()
            return true
        }
        return super.onTransact(code, data, reply, flags)
    }

    private companion object {
        const val DESTROY_TRANSACTION = 16777115
    }
}

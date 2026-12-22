package com.hayalos.launcher

import android.os.Parcel
import android.os.Process
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.FutureTask
import android.view.KeyEvent

internal object ShizukuCommandPolicy {
    private val packagePattern = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

    fun acceptsPackageName(packageName: String): Boolean = packageName.length <= 255 && packagePattern.matches(packageName)
    val remoteKeys = setOf(4, 19, 20, 21, 22, 23, 61, 66, 67, 82, 85, 86, 87, 88, 89, 90, 92, 93, 96, 97, 99, 100, 102, 103, 104, 105, 106, 107, 108, 109, 166, 167) + (7..16)
    fun acceptsRemoteKey(code: Int) = code in remoteKeys
}

/** The Shizuku UserService exposes only one validated, fixed system action. */
class HayalShizukuUserService : IHayalShizukuUserService.Stub() {
    override fun forceStopPackage(packageName: String): Boolean {
        if (!safePackage(packageName)) return false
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

    private fun shellUid(): Boolean = Process.myUid() == Process.ROOT_UID || Process.myUid() == 2000

    private fun safePackage(pkg:String):Boolean = ShizukuCommandPolicy.acceptsPackageName(pkg) &&
        pkg !in setOf("com.hayalos.launcher","com.android.systemui","com.android.settings","moe.shizuku.privileged.api")

    private fun runFixed(vararg args:String):Boolean {
        if(!shellUid()) return false
        val process=runCatching {
            ProcessBuilder(*args).redirectOutput(File("/dev/null")).redirectError(File("/dev/null")).start()
        }.getOrNull() ?: return false
        return try {
            process.waitFor(5,TimeUnit.SECONDS) && process.exitValue()==0
        } catch(_:InterruptedException) {
            Thread.currentThread().interrupt();false
        } catch(_:Exception) { false }
        finally { if(process.isAlive) process.destroyForcibly() }
    }

    override fun sendRemoteKey(keyCode:Int):Boolean {
        if(!ShizukuCommandPolicy.acceptsRemoteKey(keyCode))return false
        return runFixed("/system/bin/input","keyevent",keyCode.toString())
    }

    override fun setPackageEnabled(packageName:String,enabled:Boolean):Boolean {
        if(!safePackage(packageName))return false
        return runFixed("/system/bin/pm",if(enabled)"enable" else "disable-user","--user","current",packageName)
    }

    override fun runningProcesses():String {
        if(!shellUid())return ""
        val process=runCatching { ProcessBuilder("/system/bin/ps","-A","-o","PID,NAME").redirectError(File("/dev/null")).start() }.getOrNull()?:return ""
        val read=FutureTask<String>{
            process.inputStream.bufferedReader().use{reader->
                val header=reader.readLine()?.trim().orEmpty()
                if(!header.contains("PID")||!header.contains("NAME"))return@FutureTask ""
                val out=StringBuilder("PID NAME\n")
                repeat(4096){
                    val line=reader.readLine()?:return@FutureTask out.toString()
                    val fields=line.trim().split(Regex("\\s+"),limit=2)
                    if(fields.size==2&&fields[0].toIntOrNull()?.let{it>0}==true){
                        val name=fields[1].substringBefore(':')
                        if(ShizukuCommandPolicy.acceptsPackageName(name)&&out.length<100000)out.append(fields[0]).append(' ').append(name).append('\n')
                    }
                }
                out.toString()
            }
        }
        Thread(read,"hayalos-process-snapshot").apply{isDaemon=true;start()}
        return try {
            val result=read.get(3,TimeUnit.SECONDS)
            if(process.waitFor(1,TimeUnit.SECONDS)&&process.exitValue()==0)result else ""
        }catch(_:Exception){""}
        finally{read.cancel(true);if(process.isAlive)process.destroyForcibly()}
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

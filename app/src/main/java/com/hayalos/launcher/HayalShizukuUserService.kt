package com.hayalos.launcher

import android.os.Parcel
import android.os.Process
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.FutureTask

internal object ShizukuCommandPolicy {
    private val packagePattern = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

    fun acceptsPackageName(packageName: String): Boolean = packageName.length <= 255 && packagePattern.matches(packageName)
    val remoteKeys = setOf(4, 19, 20, 21, 22, 23, 61, 66, 67, 82, 85, 86, 87, 88, 89, 90, 92, 93, 96, 97, 99, 100, 102, 103, 104, 105, 106, 107, 108, 109, 166, 167) + (7..16)
    fun acceptsRemoteKey(code: Int) = code in remoteKeys
}

/** Fixed, validated system operations only; no arbitrary shell. */
class HayalShizukuUserService : IHayalShizukuUserService.Stub() {
    override fun forceStopPackage(packageName: String): Boolean {
        if (!safePackage(packageName)) return false
        val uid = Process.myUid()
        if (uid != ROOT_UID && uid != 2000) return false

        val process = try {
            ProcessBuilder("/system/bin/am", "force-stop", "--user", "current", packageName)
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

    private fun shellUid(): Boolean = Process.myUid() == ROOT_UID || Process.myUid() == 2000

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
        val process=runCatching { ProcessBuilder("/system/bin/ps","-A","-o","PID,UID,NAME").redirectError(File("/dev/null")).start() }.getOrNull()?:return ""
        val read=FutureTask<String>{
            process.inputStream.bufferedReader().use{reader->
                val header=reader.readLine()?.trim().orEmpty()
                if(header.split(Regex("\\s+")) != listOf("PID","UID","NAME"))return@FutureTask ""
                val out=StringBuilder("PID UID NAME\n")
                var numericRows=0
                repeat(4096){
                    val line=reader.readLine()?:return@FutureTask if(numericRows>0)out.toString() else ""
                    val fields=line.trim().split(Regex("\\s+"),limit=3)
                    if(fields.size==3&&fields[0].toIntOrNull()?.let{it>0}==true&&fields[1].toIntOrNull()?.let{it>=0}==true){
                        numericRows++
                        val name=fields[2].substringBefore(':')
                        if(ShizukuCommandPolicy.acceptsPackageName(name)&&out.length<100000)
                            out.append(fields[0]).append(' ').append(fields[1]).append(' ').append(name).append('\n')
                    }
                }
                if(numericRows>0)out.toString() else ""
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
        const val ROOT_UID = 0
        const val DESTROY_TRANSACTION = 16777115
    }
}

package com.hayalos.launcher

import android.content.Context
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.Looper
import android.os.Process
import rikka.shizuku.Shizuku
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture

/** Local, explicitly authorized bridge. No arbitrary shell command API or remote package mutation. */
object HayalShizukuAccess {
    const val REQUEST_CODE=8421
    fun managerInstalled(context:Context)=isPackageInstalledSafe(context,"moe.shizuku.privileged.api")
    fun binderAvailable()=runCatching{Shizuku.pingBinder()}.getOrDefault(false)
    fun permissionGranted()=runCatching{binderAvailable()&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED}.getOrDefault(false)
    fun requestPermission()=runCatching{
        if(!binderAvailable()||permissionGranted())return@runCatching false
        Shizuku.requestPermission(REQUEST_CODE);true
    }.getOrDefault(false)

    private val lock=Any()
    private val idle=Executors.newSingleThreadScheduledExecutor{r->Thread(r,"hayal-bridge-idle").apply{isDaemon=true}}
    private var idleTask:ScheduledFuture<*>?=null
    private var session:Session?=null
    private class Session(val args:Shizuku.UserServiceArgs):ServiceConnection {
        val ready=CountDownLatch(1)
        @Volatile var remote:IHayalShizukuUserService?=null
        override fun onServiceConnected(name:ComponentName,service:IBinder){
            remote=IHayalShizukuUserService.Stub.asInterface(service);ready.countDown()
        }
        override fun onServiceDisconnected(name:ComponentName){remote=null;ready.countDown()}
    }
    private fun closeLocked(){
        idleTask?.cancel(false);idleTask=null
        val old=session;session=null
        if(old!=null)runCatching{Shizuku.unbindUserService(old.args,old,true)}
    }
    private fun <T> useBridge(context:Context,failure:T,action:(IHayalShizukuUserService)->T):T {
        if(Looper.myLooper()==Looper.getMainLooper())return failure
        if(!permissionGranted()){synchronized(lock){closeLocked()};return failure}
        val uid=runCatching{Shizuku.getUid()}.getOrDefault(-1)
        if(uid!=Process.ROOT_UID&&uid!=2000)return failure
        return synchronized(lock){
            idleTask?.cancel(false)
            try{
                if(!permissionGranted()){closeLocked();return@synchronized failure}
                if(session?.remote?.asBinder()?.isBinderAlive!=true){
                    closeLocked()
                    val args=Shizuku.UserServiceArgs(ComponentName(context.applicationContext,HayalShizukuUserService::class.java))
                        .tag("hayalos-system-bridge-v2").version(2).daemon(false)
                    val next=Session(args);session=next
                    Shizuku.bindUserService(args,next)
                    if(!next.ready.await(8,TimeUnit.SECONDS)){closeLocked();return@synchronized failure}
                }
                val remote=session?.remote?:return@synchronized failure
                action(remote)
            }catch(_:InterruptedException){Thread.currentThread().interrupt();closeLocked();failure}
            catch(_:Exception){closeLocked();failure}
            finally{
                if(session!=null)idleTask=idle.schedule({synchronized(lock){closeLocked()}},15,TimeUnit.SECONDS)
            }
        }
    }
    private fun safeTarget(context:Context,pkg:String):Boolean{
        if(!ShizukuCommandPolicy.acceptsPackageName(pkg)||pkg==context.packageName||pkg=="moe.shizuku.privileged.api")return false
        val target=runCatching{context.packageManager.getApplicationInfo(pkg,0)}.getOrNull()?:return false
        return (target.flags and ApplicationInfo.FLAG_SYSTEM)==0&&!isProtectedSystemApp(context,pkg)
    }
    private fun stopped(context:Context,pkg:String)=runCatching{
        context.packageManager.getApplicationInfo(pkg,0).flags and ApplicationInfo.FLAG_STOPPED!=0
    }.getOrDefault(false)
    fun forceStop(context:Context,packageName:String):Boolean=forceStopBatch(context,listOf(packageName))[packageName]==true
    fun forceStopBatch(context:Context,packages:List<String>):Map<String,Boolean>{
        val targets=packages.distinct().take(100)
        val failure=targets.associateWith{false}
        return useBridge(context,failure){remote->
            targets.associateWith{pkg->
                if(!permissionGranted()||!safeTarget(context,pkg))false
                else if(stopped(context,pkg))true
                else if(!runCatching{remote.forceStopPackage(pkg)}.getOrDefault(false))false
                else {
                    val deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(3)
                    while(!stopped(context,pkg)&&System.nanoTime()<deadline)Thread.sleep(100)
                    stopped(context,pkg)
                }
            }
        }
    }
    fun runningPids(context:Context):Map<String,Set<Int>>?=useBridge<Map<String,Set<Int>>?>(context,null){remote->
        val raw=remote.runningProcesses()
        if(!raw.startsWith("PID NAME\n"))null else raw.lineSequence().drop(1).mapNotNull{line->
            val parts=line.trim().split(' ',limit=2)
            val pid=parts.firstOrNull()?.toIntOrNull()
            if(parts.size!=2||pid==null||pid<=0||!ShizukuCommandPolicy.acceptsPackageName(parts[1]))null else parts[1] to pid
        }.groupBy({it.first},{it.second}).mapValues{it.value.toSet()}
    }
    fun externalKeysEnabled(context:Context)=context.getSharedPreferences("hayal_system_bridge",Context.MODE_PRIVATE).getBoolean("remote_keys",false)
    fun setExternalKeysEnabled(context:Context,enabled:Boolean){
        context.getSharedPreferences("hayal_system_bridge",Context.MODE_PRIVATE).edit().putBoolean("remote_keys",enabled).apply()
    }
    fun keyCode(action:String):Int?=when(action){
        "back","b"->4;"up"->19;"down"->20;"left"->21;"right"->22;"ok","select","a"->23
        "menu","start"->82;"play_pause"->85;"stop"->86;"next","item_next"->87;"prev","item_prev"->88
        "seek_back"->89;"seek_forward"->90;"page_prev"->92;"page_next"->93
        "gamepad_a"->96;"gamepad_b"->97;"gamepad_x","x"->99;"gamepad_y","y"->100
        "gamepad_l1"->102;"gamepad_r1"->103;"gamepad_l2"->104;"gamepad_r2"->105
        "gamepad_l3"->106;"gamepad_r3"->107;"gamepad_start"->108;"gamepad_select"->109
        "gamepad_up"->19;"gamepad_down"->20;"gamepad_left"->21;"gamepad_right"->22
        "channel_next"->166;"channel_prev"->167
        else->if(action.length==7&&action.startsWith("digit_")&&action.last() in '0'..'9')7+action.last().digitToInt() else null
    }
    fun sendExternalKey(context:Context,action:String):Boolean{
        if(!externalKeysEnabled(context))return false
        val code=keyCode(action)?:return false
        return useBridge(context,false){it.sendRemoteKey(code)}
    }
    fun setPackageEnabled(context:Context,pkg:String,enabled:Boolean):Boolean{
        if(!safeTarget(context,pkg))return false
        return useBridge(context,false){remote->
            if(!safeTarget(context,pkg)||!remote.setPackageEnabled(pkg,enabled))false
            else runCatching{context.packageManager.getApplicationInfo(pkg,0).enabled==enabled}.getOrDefault(false)
        }
    }
}

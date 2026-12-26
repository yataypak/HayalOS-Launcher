package com.hayalos.launcher

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.*
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

internal data class HayTvRecordPlan(val id:String,val title:String,val start:Long,val end:Long,val status:String,val active:Boolean,val sourceId:String="",val itemId:String="")

/** Independent persistent jobs, with bounded overlapping recordings. */
internal object HayTvScheduledRecording {
    private const val NAME="haytv_scheduled_recording_v1"
    private fun prefs(ctx:Context)=ctx.getSharedPreferences(NAME,Context.MODE_PRIVATE)
    fun plans(ctx:Context):List<HayTvRecordPlan>{
        val p=prefs(ctx)
        val current=p.all.mapNotNull{(key,value)->
            if(!key.startsWith("plan.")||value !is String)null else runCatching{
                val j=org.json.JSONObject(value)
                HayTvRecordPlan(key.removePrefix("plan."),j.optString("title"),j.optLong("start"),j.optLong("end"),j.optString("status"),j.optBoolean("active"),j.optString("source"),j.optString("item"))
            }.getOrNull()
        }
        val legacy=p.getString("id","").orEmpty().takeIf{it.isNotBlank()&&p.getBoolean("active",false)}
            ?.let{HayTvRecordPlan(it,"Eski kayıt planı",0L,p.getLong("end",0),p.getString("status","").orEmpty(),true)}
        return (current+listOfNotNull(legacy)).sortedWith(compareByDescending<HayTvRecordPlan>{it.active}.thenByDescending{it.start})
    }
    fun status(ctx:Context):String{
        val all=plans(ctx);val count=all.count{it.active}
        return if(count>0)"$count etkin kayıt / plan" else all.firstOrNull()?.status?:"Planlanmış kayıt yok"
    }
    fun active(ctx:Context)=plans(ctx).any{it.active&&it.end>System.currentTimeMillis()}
    @Synchronized fun schedule(ctx:Context,sourceId:String,itemId:String,title:String,start:Long,end:Long,
        meta:HayRecordingMeta=HayRecordingMeta(),seriesId:String="",target:String="",targetLabel:String="Cihaz"):Boolean {
        val now=System.currentTimeMillis()
        if(sourceId.isBlank()||itemId.isBlank()||end-start !in 60000L..7200000L||end<=now)return false
        val all=plans(ctx);val active=all.filter{it.active&&it.end>now}
        if(active.size>=20||active.count{it.start<end&&it.end>start}>=4)return false
        if(active.any{it.sourceId==sourceId&&it.itemId==itemId&&it.end==end&&kotlin.math.abs(it.start-start)<60_000L})return false
        val request=OneTimeWorkRequestBuilder<HayTvScheduledRecordingWorker>()
            .setInitialDelay((start-now).coerceAtLeast(0L),TimeUnit.MILLISECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInputData(workDataOf("source" to sourceId,"item" to itemId,"start" to start,"end" to end,
                "title" to title.take(180),"meta" to meta.json().toString(),"seriesId" to seriesId.take(512),
                "target" to target,"targetLabel" to targetLabel)).build()
        val id=request.id.toString()
        val json=org.json.JSONObject().put("title",title.take(180)).put("start",start).put("end",end)
            .put("source",sourceId).put("item",itemId)
            .put("active",true).put("status","Planlandı • "+java.text.DateFormat.getDateTimeInstance().format(java.util.Date(start))+" • "+targetLabel)
        val editor=prefs(ctx).edit()
        all.filter{!it.active}.drop(30).forEach{editor.remove("plan."+it.id)}
        if(!editor.putString("plan."+id,json.toString()).commit())return false
        return try{
            WorkManager.getInstance(ctx).enqueueUniqueWork(NAME+"-"+id,ExistingWorkPolicy.KEEP,request)
            true
        }catch(_:Exception){finish(ctx,id,"Kayıt planı oluşturulamadı");false}
    }
    @Synchronized fun cancel(ctx:Context,id:String){
        val uuid=runCatching{java.util.UUID.fromString(id)}.getOrNull()?:return
        finish(ctx,id,"Kayıt iptal edildi");WorkManager.getInstance(ctx).cancelWorkById(uuid)
    }
    @Synchronized fun cancel(ctx:Context){plans(ctx).filter{it.active}.forEach{cancel(ctx,it.id)}}
    @Synchronized private fun change(ctx:Context,id:String,message:String,done:Boolean){
        val p=prefs(ctx);val key="plan."+id;val raw=p.getString(key,null)
        if(raw!=null){
            val j=org.json.JSONObject(raw)
            if(!j.optBoolean("active"))return
            j.put("status",message);if(done)j.put("active",false)
            p.edit().putString(key,j.toString()).apply()
        }else if(p.getString("id","")==id){
            val editor=p.edit().putString("status",message);if(done)editor.putBoolean("active",false);editor.apply()
        }
    }
    fun update(ctx:Context,id:String,message:String)=change(ctx,id,message,false)
    fun finish(ctx:Context,id:String,message:String)=change(ctx,id,message,true)
    fun owns(ctx:Context,id:String)=plans(ctx).any{it.id==id&&it.active}
}

class HayTvScheduledRecordingWorker(ctx:Context,params:WorkerParameters):CoroutineWorker(ctx,params){
    private fun foreground(title:String):ForegroundInfo{
        val manager=applicationContext.getSystemService(NotificationManager::class.java)
        val channel="haytv_recording"
        manager.createNotificationChannel(NotificationChannel(channel,"HayPlayer kayıtları",NotificationManager.IMPORTANCE_LOW))
        val cancel=WorkManager.getInstance(applicationContext).createCancelPendingIntent(id)
        val notification=Notification.Builder(applicationContext,channel)
            .setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("HayPlayer • Zamanlı kayıt")
            .setContentText(title.take(120)).setOngoing(true)
            .addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(applicationContext,android.R.drawable.ic_menu_close_clear_cancel),"Kaydı iptal et",cancel).build()).build()
        return if(Build.VERSION.SDK_INT>=29)ForegroundInfo(10000+(id.hashCode() and 0x3fffffff),notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)else ForegroundInfo(10000+(id.hashCode() and 0x3fffffff),notification)
    }
    override suspend fun doWork():Result=withContext(Dispatchers.IO){
        val ctx=applicationContext;val plan=id.toString()
        if(!HayTvScheduledRecording.owns(ctx,plan))return@withContext Result.failure()
        val sourceId=inputData.getString("source").orEmpty()
        val itemId=inputData.getString("item").orEmpty()
        val end=inputData.getLong("end",0L)
        var message="Kayıt tamamlandı; Kayıtlarım bölümünü kontrol et."
        try {
            require(end-System.currentTimeMillis()>=1000L){"Kayıt zamanı geçti."}
            val source=(IptvVault.load(ctx)+HAYALOS_BUILTIN_IPTV_SOURCES+HAYALOS_OPEN_FILMS).firstOrNull{it.id==sourceId}?:error("Kayıt kaynağı artık mevcut değil.")
            require(source.type !in setOf("stalker","stremio")){"Oturum gerektiren portal kaydı arka planda desteklenmiyor."}
            if(source.id in HAYALOS_BUILTIN_IPTV_SOURCES.map{it.id}){
                require(HayTvSourceConsent.builtInAllowed(ctx,source)){"Bu hazır kaynak için önce yayın ve telif onayı gerekli."}
            }
            require(sourceId+"|"+itemId !in ctx.getSharedPreferences("haytv_player",Context.MODE_PRIVATE).getStringSet("locked_channels",emptySet()).orEmpty()){"Kanal ebeveyn kilidiyle korunuyor."}
            setForeground(foreground("Yayın kaynağı hazırlanıyor"))
            val catalog=loadHayTvEntries(ctx,source,preferCache=false)
            val seriesId=inputData.getString("seriesId").orEmpty()
            val entry=catalog.firstOrNull{it.id==itemId}?:if(seriesId.isNotBlank()&&source.type=="xtream"){
                catalog.firstOrNull{it.kind=="series"&&it.seriesId==seriesId}?.let{loadHayTvEpisodes(source,it).firstOrNull{ep->ep.id==itemId}}
            }else null
            require(entry!=null&&entry.kind in setOf("live","movie","episode")&&!hayRadioKind(entry.kind,entry.group,sourceId,source.type,entry.streamUrl)){"Kaydedilebilir içerik bulunamadı."}
            val vod=entry.kind!="live"
            val direct=vod&&HayTvRecordings.directExtension(entry.streamUrl)!=null
            val url=entry.streamUrl
            require(url.startsWith("https://",true)||(!vod&&url.startsWith("http://",true))){"Uygun HTTP(S) yayın gerekli."}
            require(direct||source.type=="hls"||entry.versionLabel.equals("HLS",true)||url.substringBefore('?').endsWith(".m3u8",true)){"Yalnızca şifresiz HLS kaydı desteklenir."}
            require(HayTvScheduledRecording.owns(ctx,plan))
            val remaining=end-System.currentTimeMillis()
            require(remaining>=1000L){"Kayıt zamanı geçti."}
            val limit=((remaining+999L)/1000L).toInt().coerceIn(1,7200)
            setForeground(foreground(entry.name))
            HayTvScheduledRecording.update(ctx,plan,"Kayıt devam ediyor: "+entry.name.take(100))
            val recordId="haytv-dvr-"+plan
            val j=runCatching{org.json.JSONObject(inputData.getString("meta").orEmpty())}.getOrDefault(org.json.JSONObject())
            val meta=HayRecordingMeta(entry.kind,j.optString("series"),j.optString("season"),j.optString("episode",entry.name),j.optString("year",entry.releaseYear),j.optString("date",entry.releaseDate),j.optString("channel",entry.name))
            val title=inputData.getString("title").orEmpty().ifBlank{entry.name}
            val control=HayTvRecordingControl()
            coroutineScope{
                val timer=launch{delay(remaining);control.stopRequested=true}
                try{
                    if(direct)HayTvRecordings.saveDirect(ctx,url,source,title,meta,control,recordId)
                    else HayTvLocalTimeshift(ctx,url,source,maxWindowSeconds=limit,maxBytes=2L*1024*1024*1024,recordingTitle=title,recordingControl=control,recordingMeta=meta,vod=vod,recordingId=recordId).record{}
                }
                finally{control.stopRequested=true;timer.cancel()}
            }
            require(HayTvRecordings.list(ctx).any{it.id==recordId}){"Kaydedilebilen yayın bölümü bulunamadı."}
            val target=inputData.getString("target").orEmpty()
            if(target.isNotBlank()){
                HayTvScheduledRecording.update(ctx,plan,"Kayıt tamamlandı; hedefe aktarılıyor.")
                try{HayTvRecordingStorage.copyToTree(ctx,target,recordId)}
                catch(cancel:CancellationException){throw cancel}
                catch(_:Exception){
                    if(target.startsWith(HayTvDriveRecording.PREFIX)){
                        val account=target.removePrefix(HayTvDriveRecording.PREFIX)
                        return@withContext runCatching{HayTvDriveRecording.enqueue(ctx,account,recordId)}
                            .fold(
                                onSuccess={
                                    message="Kayıt tamamlandı; Drive aktarımı yeniden denenecek."
                                    Result.success()
                                },
                                onFailure={
                                    message="Kayıt tamamlandı; Drive kuyruğuna eklenemedi. Yerel kayıt korundu."
                                    Result.failure()
                                }
                            )
                    }
                    message="Hedefe aktarım başarısız; yerel kayıt korundu.";return@withContext Result.failure()
                }
            }
            message="Kayıt tamamlandı • "+(inputData.getString("targetLabel")?:"Cihaz")
            Result.success()
        }catch(cancel:CancellationException){message="Kayıt iptal edildi; varsa kaydedilen bölümler korunur.";throw cancel}
        catch(e:Exception){message="Kayıt durdu: "+(e.message?.takeIf{!it.contains("http",true)}?.take(140)?:"Yayın veya cihaz hatası");Result.failure()}
        finally{HayTvScheduledRecording.finish(ctx,plan,message)}
    }
}

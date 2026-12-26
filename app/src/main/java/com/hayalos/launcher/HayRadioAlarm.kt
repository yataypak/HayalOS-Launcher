package com.hayalos.launcher

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Locale
import java.util.UUID

/** A daily system alarm notification, not hidden background stream playback.
 * Tap opens the selected station via the normal consent and lock gates. */
internal object HayRadioAlarm {
    private const val FILE="hayradio_daily_alarm"
    private const val ACTION="com.hayalos.launcher.RADIO_ALARM"
    private const val CLICK="com.hayalos.launcher.RADIO_ALARM_CLICK"
    private const val CHANNEL="hayradio_alarm"
    private const val ID=7286
    private fun prefs(context:Context)=context.getSharedPreferences(FILE,Context.MODE_PRIVATE)
    private fun alarms(context:Context)=context.getSystemService(AlarmManager::class.java)
    private fun notifications(context:Context)=context.getSystemService(NotificationManager::class.java)
    private fun alarmIntent(context:Context)=PendingIntent.getBroadcast(context,ID,
        Intent(context,HayRadioAlarmReceiver::class.java).setAction(ACTION),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun set(context:Context,item:IptvEntry,hour:Int,minute:Int):String {
        require(hour in 0..23&&minute in 0..59)
        if(!HayalSections.enabled(context,"player")||AdvancedPrefs.get(context).profile!=HayalProfile.MAIN)return "Bu profilde radyo alarmı kapalı"
        if(notifications(context)?.areNotificationsEnabled()!=true)return "Bildirim izni veya kanal ayarı gerekli"
        prefs(context).edit().putString("source",item.sourceId).putString("entry",item.id)
            .putInt("hour",hour).putInt("minute",minute).putBoolean("enabled",true).remove("click_token").apply()
        return if(restore(context))description(context) else {cancel(context);"Alarm planlanamadı"}
    }
    fun description(context:Context):String {
        val p=prefs(context)
        if(!p.getBoolean("enabled",false))return "Günlük radyo alarmı kapalı"
        val timing=if(Build.VERSION.SDK_INT<31||alarms(context)?.canScheduleExactAlarms()==true)"kesin saat izni var" else "yaklaşık saat • sistem kısıtı"
        return String.format(Locale.ROOT,"Her gün %02d:%02d • bildirimle aç • %s",p.getInt("hour",7),p.getInt("minute",0),timing)
    }
    fun restore(context:Context):Boolean {
        val p=prefs(context);if(!p.getBoolean("enabled",false))return false
        val manager=alarms(context)?:return false
        val next=HayRadioMiniPolicy.nextAlarm(System.currentTimeMillis(),p.getInt("hour",7).coerceIn(0,23),p.getInt("minute",0).coerceIn(0,59))
        return runCatching{
            if(Build.VERSION.SDK_INT<31||manager.canScheduleExactAlarms())manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,alarmIntent(context))
            else manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,alarmIntent(context))
        }.isSuccess
    }
    fun cancel(context:Context){
        prefs(context).edit().clear().apply()
        alarms(context)?.cancel(alarmIntent(context));notifications(context)?.cancel(ID)
    }
    fun receive(context:Context,intent:Intent?){
        if(intent?.action!=ACTION){restore(context);return}
        val p=prefs(context)
        if(!p.getBoolean("enabled",false))return
        restore(context)
        // No automatic audio start or disclosure of station information in lock-screen notifications.
        if(!HayalSections.enabled(context,"player")||AdvancedPrefs.get(context).profile!=HayalProfile.MAIN)return
        val manager=notifications(context)?:return
        if(!manager.areNotificationsEnabled())return
        if(Build.VERSION.SDK_INT>=33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return
        manager.createNotificationChannel(NotificationChannel(CHANNEL,"HayRadio alarmı",NotificationManager.IMPORTANCE_HIGH))
        if(manager.getNotificationChannel(CHANNEL)?.importance==NotificationManager.IMPORTANCE_NONE)return
        val token=UUID.randomUUID().toString()
        p.edit().putString("click_token",token).apply()
        val click=PendingIntent.getActivity(context,ID,Intent(context,MainActivity::class.java).setAction(CLICK)
            .putExtra("radio_alarm_token",token).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification=Notification.Builder(context,CHANNEL).setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("HayRadio • Günlük alarm").setContentText("Seçtiğin radyoyu açmak için dokun.")
            .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(click).setAutoCancel(true).build()
        runCatching{manager.notify(ID,notification)}
    }
    fun consumeClick(context:Context,intent:Intent?):Boolean {
        if(intent?.action!=CLICK)return false
        val p=prefs(context);val token=intent.getStringExtra("radio_alarm_token").orEmpty()
        if(token.isBlank()||token!=p.getString("click_token","")||!p.getBoolean("enabled",false))return false
        p.edit().remove("click_token").apply()
        if(!HayalSections.enabled(context,"player")||AdvancedPrefs.get(context).profile!=HayalProfile.MAIN)return false
        val source=p.getString("source","").orEmpty();val entry=p.getString("entry","").orEmpty()
        if(source.isBlank()||entry.isBlank())return false
        val known=HAYALOS_BUILTIN_IPTV_SOURCES.firstOrNull { it.id==source }
        if(known!=null && !HayTvSourceConsent.builtInAllowed(context,known))return false
        if(known==null&&IptvVault.load(context).none { it.id==source })return false
        if(source+"|"+entry in context.getSharedPreferences("haytv_player",Context.MODE_PRIVATE).getStringSet("locked_channels",emptySet()).orEmpty())return false
        IptvHomeContentRepository.requestOpen(context,source,entry)
        return true
    }
}

class HayRadioAlarmReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent?){runCatching{HayRadioAlarm.receive(context,intent)}}
}

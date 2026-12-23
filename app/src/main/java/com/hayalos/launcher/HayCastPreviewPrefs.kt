package com.hayalos.launcher

import android.content.Context

internal data class HayCastPreviewSettings(val enabled:Boolean=true,val quality:Int=62,val intervalSeconds:Int=2)

/** TV-side preferences for authorized JPEG screenshots and automatic fallback preview. */
internal object HayCastPreviewPrefs {
    private fun prefs(context:Context)=context.getSharedPreferences("haycast_preview",Context.MODE_PRIVATE)
    fun read(context:Context?):HayCastPreviewSettings {
        if(context==null)return HayCastPreviewSettings()
        val p=prefs(context)
        return HayCastPreviewSettings(p.getBoolean("enabled",true),p.getInt("quality",62).coerceIn(35,85),p.getInt("interval",2).coerceIn(1,8))
    }
    fun setEnabled(context:Context,value:Boolean){prefs(context).edit().putBoolean("enabled",value).apply()}
    fun setQuality(context:Context,value:Int){prefs(context).edit().putInt("quality",value.coerceIn(35,85)).apply()}
    fun setInterval(context:Context,value:Int){prefs(context).edit().putInt("interval",value.coerceIn(1,8)).apply()}
}

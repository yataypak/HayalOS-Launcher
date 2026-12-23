package com.hayalos.launcher

import android.view.KeyEvent

/**
 * Aktivite düzeyindeki MENU / APP_SWITCH yakalama politikası.
 * Alt ekranlar (HayPlayer, HayBook, Ayarlar, Kurulum, diyaloglar) açıkken
 * fiziksel MENU tuşu önce Compose/oynatıcıya bırakılır; yalnızca üst katman
 * açıkken veya ana/uygulama/açık-uygulama köklerinde aktivite düzeyinde yakalanır.
 */
object LauncherMenuRoutingPolicy {
    private val activityMenuPages = setOf("home", "apps", "recent")

    /** Call only after recognizing a real MENU alias or APP_SWITCH. */
    fun normalizedMenuCode(keyCode:Int):Int =
        if(keyCode==KeyEvent.KEYCODE_APP_SWITCH)keyCode else KeyEvent.KEYCODE_MENU

    fun shouldInterceptMenuAtActivity(
        page: String,
        overlayOpen: Boolean,
        capturingKey: Boolean,
        keyCode: Int
    ): Boolean {
        if (page == "keytest" || capturingKey) return false
        if (keyCode == KeyEvent.KEYCODE_APP_SWITCH) return true
        return overlayOpen || page in activityMenuPages
    }
}

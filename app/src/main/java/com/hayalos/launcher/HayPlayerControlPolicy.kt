package com.hayalos.launcher

/** The media surface and its controls have independent lifetimes. A catalog,
 * buffering or paused item must not disappear into a blank full-screen view. */
internal object HayPlayerControlPolicy {
    fun canAutoHide(hasPlayable:Boolean,isPlaying:Boolean,browsing:Boolean,panelOpen:Boolean,timeoutSeconds:Int):Boolean =
        hasPlayable && isPlaying && !browsing && !panelOpen && timeoutSeconds > 0

    fun onVideoTap(visible:Boolean,locked:Boolean,hasPlayable:Boolean):Boolean =
        locked || !hasPlayable || !visible
}

package com.hayalos.launcher

import android.view.KeyEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherMenuRoutingPolicyTest {
    @Test
    fun interceptsMenuOnLauncherRootAndOverlaysOnly() {
        assertTrue(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "home",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertTrue(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "apps",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertTrue(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "recent",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertTrue(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "haytv",
                overlayOpen = true,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
    }

    @Test
    fun delegatesMenuToActiveSubpagesAndKeyTests() {
        assertFalse(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "haytv",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertFalse(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "haybook",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertFalse(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "settings",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertFalse(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "keytest",
                overlayOpen = true,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertFalse(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "haytv",
                overlayOpen = true,
                capturingKey = true,
                keyCode = KeyEvent.KEYCODE_MENU
            )
        )
        assertTrue(
            LauncherMenuRoutingPolicy.shouldInterceptMenuAtActivity(
                page = "haytv",
                overlayOpen = false,
                capturingKey = false,
                keyCode = KeyEvent.KEYCODE_APP_SWITCH
            )
        )
    }
}

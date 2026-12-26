package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayRadioMiniPolicyTest {
    @Test fun positionAndNightVolumeAreBounded() {
        assertEquals("bottom", HayRadioMiniPolicy.position("invalid"))
        assertEquals("left", HayRadioMiniPolicy.position("left"))
        assertEquals(.25f, HayRadioMiniPolicy.effectiveVolume(.8f, false, true, 1f))
        assertEquals(0f, HayRadioMiniPolicy.effectiveVolume(.8f, true, false, 1f))
        assertEquals(.125f, HayRadioMiniPolicy.effectiveVolume(.5f, false, false, .25f))
    }
    @Test fun onlyExplicitRadioControlsAndNoLiveSeek() {
        assertEquals("next", HayRadioMiniPolicy.command("media_next"))
        assertEquals("pause", HayRadioMiniPolicy.turkishCommand("Radyoyu duraklat"))
        assertEquals("previous", HayRadioMiniPolicy.turkishCommand("Önceki istasyon"))
        assertNull(HayRadioMiniPolicy.command("seek_back"))
        assertNull(HayRadioMiniPolicy.turkishCommand("rastgele duraklat"))
    }
    @Test fun dailyAlarmRollsPastTimeToNextDay() {
        val now=java.util.Calendar.getInstance().apply {
            set(2026,java.util.Calendar.DECEMBER,26,14,30,0);set(java.util.Calendar.MILLISECOND,0)
        }
        val next=java.util.Calendar.getInstance().apply { timeInMillis=HayRadioMiniPolicy.nextAlarm(now.timeInMillis,14,0) }
        assertEquals(27,next.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(14,next.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(0,next.get(java.util.Calendar.MINUTE))
    }
    @Test fun skippingWrapsWithoutEmptyList() {
        assertEquals(2, HayRadioMiniPolicy.step(0,-1,3))
        assertEquals(0, HayRadioMiniPolicy.step(2,1,3))
        assertEquals(-1, HayRadioMiniPolicy.step(0,1,0))
    }
    @Test fun presentationFitsScreenWithoutLosingControls() {
        assertEquals(HayRadioMiniLayout.HORIZONTAL_WIDE, HayRadioMiniPolicy.layout("top", 960, 540))
        assertEquals(HayRadioMiniLayout.HORIZONTAL_WIDE, HayRadioMiniPolicy.layout("bottom", 1280, 720))
        assertEquals(HayRadioMiniLayout.HORIZONTAL_COMPACT, HayRadioMiniPolicy.layout("top", 600, 320))
        assertEquals(HayRadioMiniLayout.SIDE_PANEL, HayRadioMiniPolicy.layout("right", 960, 540))
        assertEquals(HayRadioMiniLayout.SIDE_PANEL, HayRadioMiniPolicy.layout("left", 360, 640))
        assertEquals(HayRadioMiniLayout.HORIZONTAL_COMPACT, HayRadioMiniPolicy.layout("right", 600, 250))
    }
    @Test fun automaticCollapseCannotInterruptInteraction() {
        fun canCollapse(enabled:Boolean=true, playing:Boolean=true, focused:Boolean=false, settings:Boolean=false, microphone:Boolean=false, collapsed:Boolean=false) =
            HayRadioMiniPolicy.canAutoCollapse(enabled, playing, focused, settings, microphone, collapsed)
        assertTrue(canCollapse())
        assertFalse(canCollapse(enabled=false))
        assertFalse(canCollapse(playing=false))
        assertFalse(canCollapse(focused=true))
        assertFalse(canCollapse(settings=true))
        assertFalse(canCollapse(microphone=true))
        assertFalse(canCollapse(collapsed=true))
    }
    @Test fun statusReflectsPlaybackNotDecorativeContent() {
        assertEquals("Canlı • Radyo", HayRadioMiniPolicy.statusLabel(true, true, ""))
        assertEquals("Bağlanıyor", HayRadioMiniPolicy.statusLabel(false, true, ""))
        assertEquals("Duraklatıldı", HayRadioMiniPolicy.statusLabel(false, false, "Bağlanıyor"))
        assertEquals("Radyo oynatılamadı • yeniden dene", HayRadioMiniPolicy.statusLabel(false, false, "Radyo oynatılamadı • yeniden dene"))
    }
    @Test fun themePlacementHonorsAnExplicitUserChoice() {
        assertEquals("top", HayRadioMiniPolicy.preferredPosition(null, "skin-aurora-tv"))
        assertEquals("right", HayRadioMiniPolicy.preferredPosition(null, "skin-gold-vista"))
        assertEquals("bottom", HayRadioMiniPolicy.preferredPosition(null, "midnight"))
        assertEquals("left", HayRadioMiniPolicy.preferredPosition("left", "skin-gold-vista"))
        assertEquals("bottom", HayRadioMiniPolicy.preferredPosition("bottom", "skin-aurora-tv"))
    }
}

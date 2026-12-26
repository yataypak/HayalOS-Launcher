package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class ApprovedHtmlThemeTest {
    @Test fun sixReferenceThemesHaveIndependentNativeStructuresAndNames() {
        val layouts=PremiumHomeLayout.entries.filter{it.htmlReference}
        assertEquals(6,layouts.size)
        assertEquals(6,layouts.map{it.htmlMetrics()}.distinct().size)
        assertEquals(20,Themes.size)
        assertEquals(20,Themes.map{it.id}.distinct().size)
        assertTrue(layouts.all{PremiumHomeLayout.forWindow(it.themeId,960f,540f)==it})
        assertTrue(layouts.all{PremiumHomeLayout.forWindow(it.themeId,360f,780f)==PremiumHomeLayout.CLASSIC})
        layouts.forEach{l->
            assertNotEquals(HayBookLayout.LEGACY,HayBookLayout.forTheme(l.themeId))
            assertNotNull(HayCastApprovedLayout.forTheme(l.themeId))
            assertNotEquals(ReferenceSettingsLayout.CATALOG,ReferenceSettingsLayout.forTheme(l.themeId,true))
            assertNotEquals("classic",HayTvApprovedPlayerPolicy.defaultStyle(l.themeId))
        }
    }
    @Test fun theaterUsesThreeIndependentColumnsAndRightLayoutsNeverOverlap() {
        val r=HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.HTML_RIGHT,HayTvAdaptiveKind.TV,960f)
        val t=HayTvReferenceGeometry.resolve(HayTvAdaptiveLayout.HTML_THEATER,HayTvAdaptiveKind.TV,960f)
        assertEquals(HayTvReferencePanelMode.HTML_RIGHT,r.mode)
        assertEquals(HayTvReferencePanelMode.HTML_THEATER,t.mode)
        assertTrue(t.categoryFraction>0f)
        assertTrue(t.videoFraction+t.listFraction+t.categoryFraction<=1f)
        assertTrue(r.videoFraction+r.listFraction<=1f)
    }
}

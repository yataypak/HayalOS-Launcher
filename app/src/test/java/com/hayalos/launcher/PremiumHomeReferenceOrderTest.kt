package com.hayalos.launcher
import org.junit.Assert.*
import org.junit.Test
class PremiumHomeReferenceOrderTest {
    @Test fun webAuroraHasSixModuleOrderFromWebsite() {
        assertEquals(listOf("apps","tv","cast","book","radio","settings"),PremiumHomeLayout.WEB_AURORA.referenceShortcutOrder())
        assertFalse(PremiumHomeLayout.WEB_AURORA.doubleHeader())
    }
    @Test fun signatureHasScenicBannerAndWideMediaBeforeDock() {
        assertTrue(PremiumHomeLayout.WEB_SIGNATURE.scenicBanner())
        assertEquals(1.72f,PremiumHomeLayout.WEB_SIGNATURE.referencePosterAspectRatio(),.01f)
        assertFalse(PremiumHomeLayout.WEB_SIGNATURE.continueBeforeDock())
        assertTrue(PremiumHomeLayout.AURORA_TV.continueBeforeDock())
    }
    @Test fun showcaseAndMosaicKeepTheirIndependentStructure() {
        assertTrue(PremiumHomeLayout.AURORA_GLASS.doubleHeader())
        assertEquals(listOf("tv","book"),PremiumHomeLayout.MOSAIC_PRO.referenceShortcutOrder())
        assertEquals(listOf("tv","book"),PremiumHomeLayout.IVORY_LOUNGE.referenceShortcutOrder())
    }
}

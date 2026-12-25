package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class LauncherHomePolicyTest {
    @Test fun gamesAndStoreAliasesOpenTheCorrectAppCategory() {
        assertEquals(LauncherHomePolicy.Destination("apps", "Oyun"), LauncherHomePolicy.destination("games"))
        assertEquals(LauncherHomePolicy.Destination("apps", "Tümü"), LauncherHomePolicy.destination("store"))
        assertEquals(LauncherHomePolicy.Destination("apps", "Tümü"), LauncherHomePolicy.destination("apps"))
        assertEquals(LauncherHomePolicy.Destination("haycast"), LauncherHomePolicy.destination("haycast"))
        assertEquals(LauncherHomePolicy.Destination("settings"), LauncherHomePolicy.destination("settings"))
    }

    @Test fun emptyAndSingleItemCarouselDoesNotExposeNoOpControls() {
        assertFalse(LauncherHomePolicy.hasCarouselNavigation(0))
        assertFalse(LauncherHomePolicy.hasCarouselNavigation(1))
        assertTrue(LauncherHomePolicy.hasCarouselNavigation(2))
        assertEquals(0, LauncherHomePolicy.carouselIndex(7, 0))
        assertEquals(0, LauncherHomePolicy.carouselIndex(-9, 3))
        assertEquals(1, LauncherHomePolicy.carouselIndex(8, 2))
        assertEquals(1, LauncherHomePolicy.carouselIndex(1, 3))
    }

    @Test fun emptyHeroInvitesToOpenRealSourcePageRatherThanPretendingToPlay() {
        assertEquals("Film ve dizi kaynakları", LauncherHomePolicy.heroTitle(null))
        assertEquals("Film ve dizi kaynakları", LauncherHomePolicy.heroTitle(" "))
        assertEquals("Bir film", LauncherHomePolicy.heroTitle("Bir film"))
        assertEquals("HayPlayer’ı aç", LauncherHomePolicy.heroActionLabel(false))
        assertEquals("İzle", LauncherHomePolicy.heroActionLabel(true))
    }

    @Test fun touchSettingsRowsHaveAMinimumTargetWithoutChangingTvDensity() {
        assertEquals(48, LauncherHomePolicy.settingsRowMinimumDp(true))
        assertEquals(0, LauncherHomePolicy.settingsRowMinimumDp(false))
    }
}

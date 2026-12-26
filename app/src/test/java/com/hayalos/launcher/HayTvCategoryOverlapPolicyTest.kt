package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvCategoryOverlapPolicyTest {
    @Test fun compositeNationalGroupsBecomeOneSpecificCategory() {
        assertEquals(listOf("Haber"),HayTvLiveCategoryPolicy.catalogKeys("Ulusal • Haber"))
        assertEquals(listOf("Ekonomi"),HayTvLiveCategoryPolicy.catalogKeys("Ulusal • Ekonomi"))
        assertEquals(listOf("Belgesel"),HayTvLiveCategoryPolicy.catalogKeys("Ulusal • Belgesel"))
        assertEquals(listOf("Ulusal"),HayTvLiveCategoryPolicy.catalogKeys("Ulusal"))
        assertEquals(listOf("Film"),HayTvLiveCategoryPolicy.catalogKeys("ULUSAL • FILM"))
        assertTrue(HayTvLiveCategoryPolicy.matches("Ulusal • Haber","Haber"))
        assertFalse(HayTvLiveCategoryPolicy.matches("Ulusal • Haber","Ulusal"))
        assertEquals(listOf("Diğer","Özel Koleksiyon"),HayTvLiveCategoryPolicy.catalogKeys("Özel Koleksiyon"))
    }
    @Test fun widePhoneAndTvNeverOverlapPrismCategoryAndModePanels() {
        for (height in listOf(350f,393f,405f,540f,720f)) {
            val top=64f
            val side=HayTvPrismGeometry.sideHeight(height,top)
            val bottom=HayTvPrismGeometry.bottomReserve(height)
            assertTrue("height=$height",top+side<=height-bottom+.01f)
            assertTrue(side>0f)
        }
        assertTrue(HayTvPrismGeometry.CATEGORY_HEIGHT>28f)
        assertTrue(HayTvPrismGeometry.railHeight(540f)<540f*.135f)
    }
}

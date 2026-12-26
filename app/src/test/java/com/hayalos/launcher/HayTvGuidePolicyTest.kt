package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvGuidePolicyTest {
    @Test fun ownerLegacyKeysAndChildKeysAreDisjoint() {
        assertEquals("favorites", HayTvGuidePolicy.profileKey("favorites", "MAIN"))
        assertEquals("favorites.child", HayTvGuidePolicy.profileKey("favorites", "CHILD"))
        assertNull(HayTvGuidePolicy.profileKey("favorites", "GUEST"))
        assertNull(HayTvGuidePolicy.profileKey("favorites", "unknown"))
        assertEquals("favorite_order.child", HayTvGuidePolicy.profileKey("favorite_order", "CHILD"))
    }

    @Test fun reminderIdentityIncludesSourceItemAndStartTime() {
        val key = HayTvGuidePolicy.reminderId("s", "i", 12)
        assertEquals(key, HayTvGuidePolicy.reminderId("s", "i", 12))
        assertNotEquals(key, HayTvGuidePolicy.reminderId("s2", "i", 12))
        assertNotEquals(key, HayTvGuidePolicy.reminderId("s", "i", 13))
        assertNotEquals(HayTvGuidePolicy.reminderId("a|b", "c", 12),
            HayTvGuidePolicy.reminderId("a", "b|c", 12))
        assertTrue(key.matches(Regex("[a-f0-9]{64}")))
    }

    @Test fun reminderSchedulingValidatesFutureAndLead() {
        val now = 10_000_000L
        assertEquals(now + 300_000, HayTvGuidePolicy.reminderAt(now + 600_000, now + 900_000, now, 5))
        assertEquals(now, HayTvGuidePolicy.reminderAt(now + 60_000, now + 900_000, now, 15))
        assertNull(HayTvGuidePolicy.reminderAt(now, now + 900_000, now, 5))
        assertNull(HayTvGuidePolicy.reminderAt(now + 60_000, now + 10_000, now, 5))
        assertNull(HayTvGuidePolicy.reminderAt(now + 60_000, now + 900_000, now, 4))
        assertNull(HayTvGuidePolicy.reminderAt(Long.MAX_VALUE, Long.MAX_VALUE, now, 5))
        assertNull(HayTvGuidePolicy.reminderAt(now + 9 * 86_400_000L, now + 10 * 86_400_000L, now, 5))
    }

    @Test fun notificationsCannotLeakInOtherProfilesOrAfterProgramEnds() {
        assertTrue(HayTvGuidePolicy.canDeliver("MAIN", true, false, 100, 300, 150))
        assertFalse(HayTvGuidePolicy.canDeliver("CHILD", true, false, 100, 300, 150))
        assertFalse(HayTvGuidePolicy.canDeliver("GUEST", true, false, 100, 300, 150))
        assertFalse(HayTvGuidePolicy.canDeliver("MAIN", false, false, 100, 300, 150))
        assertFalse(HayTvGuidePolicy.canDeliver("MAIN", true, true, 100, 300, 150))
        assertFalse(HayTvGuidePolicy.canDeliver("MAIN", true, false, 100, 300, 300))
        assertFalse(HayTvGuidePolicy.canDeliver("MAIN", true, false, 100, 300, 99))
    }

    @Test fun mosaicRankRespectsSavedOrderAndDeduplicates() {
        assertEquals(listOf("c", "b", "a"), HayTvGuidePolicy.orderFavoriteKeys(listOf("a", "b", "c", "b"), listOf("missing", "c", "b")))
    }
}

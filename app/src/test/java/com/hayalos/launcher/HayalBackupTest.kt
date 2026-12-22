package com.hayalos.launcher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HayalBackupTest {
    @Test
    fun appearancePreferenceFilesIncludeExtendedPersonalizationAndExcludeSecrets() {
        val included = HayalBackup.appearancePreferenceFiles.toSet()
        assertTrue(
            listOf(
                "hayalos_control_room_profile",
                "hayal_physical_keys",
                "haybook_appearance",
                "hayalos_clock_appearance",
                "hayalos_card_previews",
                "hayalos_continue_shelf",
                "hayalos_iptv_display",
                "hayalos_profile",
                "hayalos_app_center_layout",
                "hayalos_backup_options",
                "hayal_section_switches",
                "hayal_media_detail_lists"
            ).all { it in included }
        )
        assertFalse("tmdb_read_token" in included)
        assertFalse("haytv_source_consent_v2" in included)
        assertFalse("hayalos_advanced" in included)
    }

    @Test
    fun sensitiveKeyFilteringExcludesPinsTokensAndSecrets() {
        val sensitiveKeys = listOf(
            "pin_hash",
            "pin_salt",
            "pin_failed_attempts",
            "pin_lock_until",
            "pin_max_attempts",
            "pin_lock_seconds",
            "parental_pin_hash",
            "parental_pin_salt",
            "tmdb_read_token",
            "device_secret",
            "pairing_key",
            "pairing_token",
            "auth_token",
            "refresh_token",
            "access_token",
            "session_token",
            "client_secret",
            "oauth_state",
            "api_key",
            "youtube_api_key",
            "private_key",
            "password",
            "iptv_password"
        )
        sensitiveKeys.forEach { key ->
            assertTrue("Expected sensitive key to be excluded: $key", HayalBackup.isSensitiveKey(key))
        }

        val safeKeys = listOf(
            "theme_id",
            "dock_rows",
            "clock_size",
            "player_aspect_mode",
            "subtitle_text_size",
            "nav_haybook_iconStyle",
            "fav",
            "opened_book123"
        )
        safeKeys.forEach { key ->
            assertFalse("Expected normal setting to be preserved: $key", HayalBackup.isSensitiveKey(key))
        }
    }

    @Test
    fun restoreRemovalPreservesExistingSensitiveAndSkippedKeys() {
        val existing = setOf(
            "theme_id",
            "dock_rows",
            "pin_hash",
            "pin_salt",
            "parental_pin_hash",
            "pairing_token",
            "device_secret",
            "tmdb_read_token",
            "iptv_password",
            "books"
        )
        val removed = HayalBackup.keysToRemoveForRestore(existing, skipKeys = setOf("books")).toSet()
        assertTrue("theme_id" in removed)
        assertTrue("dock_rows" in removed)
        assertFalse("books" in removed)
        assertFalse("pin_hash" in removed)
        assertFalse("pin_salt" in removed)
        assertFalse("parental_pin_hash" in removed)
        assertFalse("pairing_token" in removed)
        assertFalse("device_secret" in removed)
        assertFalse("tmdb_read_token" in removed)
        assertFalse("iptv_password" in removed)
    }

    @Test
    fun deletedFavoriteDoesNotResurrectWhenMergedWithOlderBackup() {
        val current = mapOf<String, Any>(
            "favorites" to setOf("book_b"),
            "fav_ts_book_a" to 2000L,
            "fav_del_book_a" to true,
            "fav_ts_book_b" to 1500L,
            "fav_del_book_b" to false
        )
        val incomingOlder = mapOf<String, Any>(
            "favorites" to setOf("book_a", "book_c"),
            "fav_ts_book_a" to 1000L,
            "fav_del_book_a" to false,
            "fav_ts_book_c" to 1200L,
            "fav_del_book_c" to false
        )
        val (merged, _, _) = HayalBackup.mergeFavoritesWithTombstones(current, incomingOlder)
        assertFalse("Deleted favorite must not resurrect", "book_a" in merged)
        assertTrue("book_b" in merged)
        assertTrue("book_c" in merged)
    }

    @Test
    fun notesUnionMergeKeepsBothDevicesAndRespectsDeletions() {
        val keyA = HayalBackup.itemIdentityKey(1, 10, "Note from A")
        val keyB = HayalBackup.itemIdentityKey(2, 20, "Note from B")
        val keyDeleted = HayalBackup.itemIdentityKey(3, 30, "Deleted note")

        val (mergedItems, mergedDels) = HayalBackup.mergeTombstonedItems(
            localItems = listOf(keyA to "{\"p\":1,\"o\":10,\"t\":\"Note from A\"}"),
            incomingItems = listOf(
                keyB to "{\"p\":2,\"o\":20,\"t\":\"Note from B\"}",
                keyDeleted to "{\"p\":3,\"o\":30,\"t\":\"Deleted note\"}"
            ),
            localDel = setOf("$keyDeleted|5000"),
            incomingDel = emptySet()
        )
        assertTrue(mergedItems.any { it.contains("Note from A") })
        assertTrue(mergedItems.any { it.contains("Note from B") })
        assertFalse(mergedItems.any { it.contains("Deleted note") })
        assertTrue(mergedDels.any { it.startsWith("$keyDeleted|") })
    }
}

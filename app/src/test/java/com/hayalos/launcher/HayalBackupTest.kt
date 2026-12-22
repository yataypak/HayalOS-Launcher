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

    @Test
    fun readdedNoteAndBookmarkSurviveStaleTombstoneAndCanBeDeletedAgain() {
        val keyNote = HayalBackup.itemIdentityKey(4, 12, "Re-added note")
        val rawNote = "{\"p\":4,\"o\":12,\"t\":\"Re-added note\"}"

        // Device A deleted at 2000, Device B re-added at 3000 -> re-added item must survive and drop stale tombstone.
        val readded = HayalBackup.mergeTombstonedItems(
            localItems = listOf(keyNote to rawNote),
            incomingItems = emptyList(),
            localDel = emptySet(),
            incomingDel = setOf("$keyNote|2000"),
            localTs = setOf("$keyNote|3000"),
            incomingTs = emptySet()
        )
        assertTrue("Re-added note must survive older tombstone", keyNote.isNotBlank() && readded.items.contains(rawNote))
        assertFalse("Stale tombstone must be dropped after re-add", readded.deleted.any { it.startsWith("$keyNote|") })
        assertTrue(readded.added.contains("$keyNote|3000"))

        // Later deleted again at 4000 -> newer tombstone must win over older add timestamp.
        val deletedAgain = HayalBackup.mergeTombstonedItems(
            localItems = emptyList(),
            incomingItems = listOf(keyNote to rawNote),
            localDel = setOf("$keyNote|4000"),
            incomingDel = emptySet(),
            localTs = emptySet(),
            incomingTs = setOf("$keyNote|3000")
        )
        assertFalse("Re-deleted note must not resurrect", deletedAgain.items.contains(rawNote))
        assertTrue(deletedAgain.deleted.contains("$keyNote|4000"))
        assertFalse(deletedAgain.added.any { it.startsWith("$keyNote|") })
    }

    @Test
    fun hayBookMergeSeparatesPositionTagsAndOpensAndNeverWritesAfterFailedPull() {
        val local = mapOf<String, Any>(
            "page_b1" to 50,
            "offset_b1" to 120,
            "pos_updated_b1" to 2000L,
            "updated_b1" to 2000L,
            "opens_b1" to 7,
            "opened_b1" to 2500L,
            "language_b1" to "Türkçe",
            "tags_updated_b1" to 1000L
        )
        val incomingNoteEdit = mapOf<String, Any>(
            "page_b1" to 2,
            "offset_b1" to 0,
            "pos_updated_b1" to 1500L,
            "updated_b1" to 3000L,
            "opens_b1" to 3,
            "opened_b1" to 2900L,
            "language_b1" to "İngilizce",
            "tags_updated_b1" to 3000L
        )
        val merged = HayalBackup.mergeHayBookSync(local, incomingNoteEdit)
        assertTrue("Reading position must stay at newer pos_updated_b1", merged["page_b1"] == 50)
        assertTrue("Tag edit with newer tags_updated_b1 must win", merged["language_b1"] == "İngilizce")
        assertTrue("Open count must be monotonic max", merged["opens_b1"] == 7)
        assertTrue("Opened timestamp must be latest", merged["opened_b1"] == 2900L)

        // Worker must never report success when pullAndMergeLatest fails.
        assertTrue(
            HayalCloudBackup.nextBackupWorkerAction(pullSucceeded = false, writeSucceeded = false, runAttemptCount = 0) ==
                HayalCloudBackup.BackupWorkerAction.RETRY
        )
        assertTrue(
            HayalCloudBackup.nextBackupWorkerAction(pullSucceeded = false, writeSucceeded = false, runAttemptCount = 3) ==
                HayalCloudBackup.BackupWorkerAction.FAILURE
        )
        assertTrue(
            HayalCloudBackup.nextBackupWorkerAction(pullSucceeded = true, writeSucceeded = true, runAttemptCount = 0) ==
                HayalCloudBackup.BackupWorkerAction.SUCCESS
        )
    }

    @Test
    fun turkishVoicePacksPinSignerAndPerAbiSha256() {
        val hex64 = Regex("^[0-9a-f]{64}$")
        val expectedAbis = listOf("arm64-v8a", "armeabi-v7a", "x86")
        assertTrue(HayBookVoiceDownload.catalog.size == 3)
        HayBookVoiceDownload.catalog.forEach { pack ->
            val signer = pack.expectedSignerSha256.orEmpty()
            assertTrue("Missing valid signer SHA-256 for ${pack.id}", hex64.matches(signer))
            expectedAbis.forEach { abi ->
                val sha = pack.expectedSha256For(abi).orEmpty()
                assertTrue("Missing valid SHA-256 for ${pack.id}/$abi", hex64.matches(sha))
            }
        }
    }
}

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
}

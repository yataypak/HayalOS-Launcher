package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayalInformationContentTest {
    @Test fun searchUsesTurkishLocaleAndEveryCategoryHasRealContent() {
        val info = HayalInformationContent
        assertEquals(info.sections, info.filter("", "Tümü"))
        info.categories.filterNot { it == "Tümü" }.forEach { assertTrue(it, info.filter("", it).isNotEmpty()) }
        assertTrue(info.filter("cocuk", "İzinler").any { it.id == "privacy" })
        assertEquals(listOf("player"), info.filter("zaman kaydirma", "HayPlayer").map { it.id })
        assertTrue(info.filter("olmayan1234", "Tümü").isEmpty())
        assertFalse(info.sections.flatMap { it.steps }.any { it.contains("Haber ve spor kartlarını") || it.contains("döviz gibi") })
    }

    @Test fun pwaVersionIsReadFromPackagedServiceWorker() {
        assertEquals("v75", HayalInformationContent.parsePwaCacheVersion("""const CACHE = PREFIX + "v75";"""))
        assertEquals("v76", HayalInformationContent.parsePwaCacheVersion("""const CACHE=PREFIX+"v76";"""))
        assertNull(HayalInformationContent.parsePwaCacheVersion("Unrelated string v999"))
        assertNull(HayalInformationContent.parsePwaCacheVersion("""const CACHE=PREFIX+"something";"""))
    }

    @Test fun supportExportMasksAccessDataYetLeavesUsefulTechnicalDetails() {
        val source = """
            Sürüm: 4.4.0-ci.101
            Java.lang.IllegalStateException
            URL https://user:private@example.invalid/get?token=abc
            Authorization: Bearer test-secret
            password=pass123
            api_key: apiMarker
            test-person@example.invalid
            local 192.168.1.12
            address aa:bb:cc:dd:ee:ff
            file /storage/emulated/0/private-name.txt
            UUID=01234567-89ab-cdef-0123-456789abcdef
            vless://external-secret@example.invalid
        """.trimIndent()
        val masked = HayalInformationContent.redactSupportExport(source)
        listOf("private@example", "token=abc", "test-secret", "pass123", "apiMarker", "test-person@example",
            "192.168.1.12", "aa:bb:cc", "private-name.txt", "01234567-89ab", "external-secret").forEach {
            assertFalse("Sensitive value remains: $it", masked.contains(it))
        }
        assertTrue(masked.contains("4.4.0-ci.101"))
        assertTrue(masked.contains("Java.lang.IllegalStateException"))
        assertEquals(masked, HayalInformationContent.redactSupportExport(masked))
    }

    @Test fun allCanonicalProjectDestinationsMatchTheOfficialRepository() {
        assertEquals("https://github.com/yataypak/HayalOS-Launcher/releases", HayalInformationContent.RELEASES)
        assertEquals("https://github.com/yataypak/HayalOS-Launcher/issues/new", HayalInformationContent.NEW_ISSUE)
        assertEquals("info@hayalos.tech", HayalInformationContent.EMAIL)
    }
}

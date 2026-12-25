package com.hayalos.launcher

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TurkiyeCatalogTest {
    private fun isolatedContext(): Context {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val prefix = "sourceSecurity_" + java.util.UUID.randomUUID().toString()
        return object : ContextWrapper(target) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences =
                target.getSharedPreferences(prefix + "_" + name, mode)
        }
    }

    @Test
    fun bundledTvAndRadioOpenWithoutDownloadingADirectory() = runBlocking {
        val context = isolatedContext()
        for (source in HAYALOS_BUILTIN_IPTV_SOURCES) {
            assertTrue(TurkiyeCatalog.includes(source))
            assertFalse(TurkiyeCatalog.includes(source.copy(address = "https://example.invalid")))
            // Metadata remains discoverable without adding the source to playback.
            assertTrue(TurkiyeCatalog.read(context, source).isNotEmpty())
            assertFalse(HayTvSourceConsent.builtInAllowed(context, source))
            assertTrue(runCatching { IptvRepository.load(context, source) }.isFailure)
            HayTvSourceConsent.accept(context, source.address, source.type)
            assertTrue(HayTvSourceConsent.builtInAllowed(context, source))
            val entries = IptvRepository.load(context, source)
            val radio = source.type == "radio-browser"
            assertTrue(entries.size >= if (radio) 600 else 120)
            assertEquals(entries.size, entries.distinctBy { it.id }.size)
            assertTrue(entries.all { item ->
                item.sourceId == source.id && item.name.isNotBlank() &&
                    item.kind == (if (radio) "radio" else "live") &&
                    item.streamUrl.startsWith("http") && item.streamUrl !in item.alternateUrls
            })
            if (!radio) {
                assertTrue(entries.any { it.group.startsWith("Ulusal") })
                assertTrue(entries.any { it.group.startsWith("Yerel") })
                assertTrue(entries.any { it.id == "TRT1.tr" && it.id == it.epgId })
            }
        }
    }

    @Test
    fun legacyConsentMigratesWithoutRetainingTheRawUrl() {
        val context = isolatedContext()
        val preferences = context.getSharedPreferences("haytv_source_consent_v2", Context.MODE_PRIVATE)
        val url = "https://example.invalid/test?token=local-test-marker"
        val legacy = "m3u|" + url
        assertTrue(preferences.edit().putBoolean(legacy, true).commit())
        assertTrue(HayTvSourceConsent.accepted(context, url, "m3u"))
        assertFalse(preferences.contains(legacy))
        assertTrue(preferences.all.keys.single().matches(Regex("sha256:[0-9a-f]{64}")))
        assertFalse(HayTvSourceConsent.accepted(context, url, "json"))
        HayTvSourceConsent.accept(context, url, "json")
        assertTrue(HayTvSourceConsent.accepted(context, url, "json"))
        assertEquals(2, preferences.all.size)
        assertTrue(preferences.all.keys.all { it.matches(Regex("sha256:[0-9a-f]{64}")) })
    }

    @Test
    fun unreadableVaultIsNeverOverwrittenAsAnEmptyVault() {
        val context = isolatedContext()
        val prefs = context.getSharedPreferences("hayalos_iptv_secure", Context.MODE_PRIVATE)
        val unreadable = "AA=="
        assertTrue(prefs.edit().putString("sources_enc", unreadable).commit())
        val source = IptvSource("personal", "Personal source", "m3u", "https://example.invalid/personal.m3u")
        assertTrue(IptvVault.load(context).isEmpty())
        assertTrue(runCatching { IptvVault.add(context, emptyList(), source) }.isFailure)
        assertTrue(runCatching { IptvVault.save(context, listOf(source)) }.isFailure)
        assertTrue(runCatching { IptvVault.exportBackup(context, "test-passphrase") }.isFailure)
        assertEquals(unreadable, prefs.getString("sources_enc", null))
        // A genuinely new/empty isolated store remains writable.
        assertTrue(prefs.edit().remove("sources_enc").commit())
        assertTrue(IptvVault.loadForWrite(context).isEmpty())
        IptvVault.save(context, listOf(source))
        assertEquals(listOf(source), IptvVault.loadForWrite(context))
    }

    @Test
    fun refreshKeepsFavoritesAndAddsFallbacks() {
        val entry = IptvEntry("id","Channel","https://example.org/main.m3u8")
        val update = entry.copy(streamUrl = "https://example.org/other.m3u8")
        val extra = entry.copy(id = "new", streamUrl = "https://example.org/new.m3u8")
        val result = TurkiyeCatalog.merge(listOf(entry), listOf(update, extra))
        assertEquals(listOf("id", "new"), result.map { it.id })
        assertEquals(entry.streamUrl, result.first().streamUrl)
        assertEquals(listOf(update.streamUrl), result.first().alternateUrls)
    }
}

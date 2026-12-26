package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class HayTvSourceHealthPolicyTest {
    @Test fun distinguishesCatalogAccessFromPlaybackVerification() {
        assertEquals("Henüz kontrol edilmedi", HayTvSourceHealthPolicy.statusLabel(null))
        assertEquals("Sunucuya erişildi", HayTvSourceHealthPolicy.statusLabel(SourceProbeResult.Reachable(23)))
        assertEquals("Sunucuya ulaşılamadı", HayTvSourceHealthPolicy.statusLabel(SourceProbeResult.Unreachable))
        assertEquals("Yerel / bağlantı testi uygulanmaz", HayTvSourceHealthPolicy.statusLabel(SourceProbeResult.NotApplicable))
        assertFalse(HayTvSourceHealthPolicy.statusLabel(SourceProbeResult.Reachable(23)).contains("yayın çalışıyor", true))
    }

    @Test fun onlyExtractsHostAndPortForExplicitProbe() {
        assertEquals(SourceEndpoint("example.org",443), HayTvSourceHealthPolicy.endpoint("https://user:secret@example.org/media?token=secret"))
        assertEquals(SourceEndpoint("192.168.1.4",9981), HayTvSourceHealthPolicy.endpoint("http://192.168.1.4:9981/playlist"))
        assertEquals(SourceEndpoint("camera.local",554), HayTvSourceHealthPolicy.endpoint("rtsp://camera.local/feed"))
        assertNull(HayTvSourceHealthPolicy.endpoint("content://provider/file"))
        assertNull(HayTvSourceHealthPolicy.endpoint("#EXTM3U\nhttps://example.org/live"))
        assertNull(HayTvSourceHealthPolicy.endpoint("file:///private/path"))
        assertNull(HayTvSourceHealthPolicy.endpoint("https://example.org:99999/path"))
    }

    @Test fun classifiesReadySeparatelyFromPersonalAndFiltersByNameOrType() {
        assertTrue(HayTvSourceHealthPolicy.isReady("hayalos-builtin-radio-tr", "radio-browser"))
        assertTrue(HayTvSourceHealthPolicy.isReady("open", "open-films"))
        assertFalse(HayTvSourceHealthPolicy.isReady("haytv-test", "xtream"))
        assertTrue(HayTvSourceHealthPolicy.matches("Türkçe Radyo","radio-browser", "radyo"))
        assertTrue(HayTvSourceHealthPolicy.matches("Kişisel","xtream", "XTREAM"))
        assertFalse(HayTvSourceHealthPolicy.matches("Kişisel","xtream", "nexus"))
    }
}

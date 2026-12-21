package com.hayalos.launcher

import org.junit.Assert.*
import org.junit.Test

class GeminiReleaseTest {
    private val api = "https://api.github.com/repos/yataypak/HayalOS-Launcher/releases"

    @Test fun privateAssetIsBoundToTheExactRepository() {
        val asset = "$api/assets/123"
        assertTrue(GeminiRelease.isAssetApi(asset))
        listOf(
            asset.replace("https:", "http:"), asset.replace(".com/", ".com:8443/"),
            asset.replace(".com/", ".com.example.org/"), asset.replace(".com/", ".com@evil.org/"),
            asset.replace("HayalOS-Launcher", "HayalOSLauncher"),
            asset.replace("HayalOS-Launcher", "HayalOS-Gemini-V2"),
            asset.replace("api.github.com", "release-assets.githubusercontent.com"),
            "$asset?token=value", "$asset#x", "$asset/../456", "$api/assets/%31", "$api/assets/"
        ).forEach { assertFalse(it, GeminiRelease.isAssetApi(it)) }
    }

    @Test fun publicAssetsUseOnlyOfficialRepositoryAndSafePaths() {
        assertEquals("https://github.com/yataypak/HayalOS-Launcher/releases/download/v4.4.0-ci.26/HayalOS-4.4.0-ci.26.apk",
            GeminiRelease.publicAssetUrl("v4.4.0-ci.26", "HayalOS-4.4.0-ci.26.apk"))
        assertThrows(IllegalArgumentException::class.java) { GeminiRelease.publicAssetUrl("v4.4.0-ci.26", "../evil") }
        assertThrows(IllegalArgumentException::class.java) { GeminiRelease.publicAssetUrl("latest", "a?token=b") }
        assertThrows(IllegalArgumentException::class.java) { GeminiRelease.publicAssetUrl("../other", "a.apk") }
    }

    @Test fun bothChannelsUseVersionedAssets() {
        assertEquals("HayalOS-4.4.0-ci.20.apk", GeminiRelease.assetName("4.4.0-ci.20"))
        assertEquals("HayalOS-debug-4.4.0-ci.21.apk", GeminiRelease.assetName("4.4.0-debug.21"))
        assertEquals("HayalOS-4.5.1-ci.22.apk", GeminiRelease.assetName("4.5.1-ci.22"))
        assertEquals("$api/tags/latest-debug", GeminiRelease.tagUrl("latest-debug"))
        assertThrows(IllegalArgumentException::class.java) { GeminiRelease.tagUrl("../other") }
        assertThrows(IllegalArgumentException::class.java) { GeminiRelease.assetName("4.4.0-dev.20") }
    }

    @Test fun abiSelectionPreservesDeviceOrderAndUniversalFallback() {
        val prefix = "HayalOS-4.4.0-ci.26"
        for (abis in listOf(listOf("arm64-v8a", "armeabi-v7a"), listOf("x86_64", "x86"))) {
            assertEquals(abis.map { "$prefix-$it.apk" } + "$prefix.apk",
                GeminiRelease.assetNames("4.4.0-ci.26", abis + abis))
        }
        assertEquals(listOf("$prefix.apk"), GeminiRelease.assetNames("4.4.0-ci.26", listOf("mips", "../x86")))
        assertEquals(listOf("HayalOS-debug-4.4.0-ci.26.apk"),
            GeminiRelease.assetNames("4.4.0-debug.26", listOf("arm64-v8a")))
    }
}

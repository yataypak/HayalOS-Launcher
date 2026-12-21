package com.hayalos.launcher

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

internal object GeminiRelease {
    const val OWNER = "yataypak"
    const val REPO = "HayalOS-Launcher"
    const val WEB = "https://github.com/$OWNER/$REPO/releases"
    private const val API = "https://api.github.com/repos/$OWNER/$REPO/releases"
    private val versionPattern = Regex("""([0-9]+(?:\.[0-9]+){1,3})-(debug|ci)\.([0-9]+)""")
    private val assetPattern = Regex("""${Regex.escape(API)}/assets/[0-9]+""")

    fun tagUrl(tag: String): String {
        require(tag in setOf("latest", "latest-debug", "hayalos-components-v1", "haybook-editions-v1") ||
            (tag.startsWith("v") && versionPattern.matches(tag.drop(1))))
        return "$API/tags/$tag"
    }

    fun isAssetApi(raw: String) = assetPattern.matches(raw)

    fun publicAssetUrl(tag: String, name: String): String {
        tagUrl(tag)
        require(name.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,199}")) && !name.contains(".."))
        return "$WEB/download/$tag/$name"
    }

    private val abis = setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")

    fun assetNames(version: String, supported: List<String>): List<String> {
        val universal = assetName(version)
        if (version.contains("-debug.")) return listOf(universal)
        val prefix = universal.removeSuffix(".apk")
        return supported.distinct().filter { it in abis }.map { "$prefix-$it.apk" } + universal
    }

    fun assetName(version: String): String {
        val (base, channel, run) = requireNotNull(versionPattern.matchEntire(version)).destructured
        val prefix = if (channel == "debug") "HayalOS-debug" else "HayalOS"
        return "$prefix-$base-ci.$run.apk"
    }
}

internal class GeminiReleaseAccess(
    private val context: Context,
    private val store: String = "gemini_release_access"
) {
    private val preferences = EncryptedSharedPreferences.create(
        context, store,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun configured() = preferences.contains("access")

    // Public releases require no credential. An optional device-local token raises API limits.
    fun optionalToken(): String = preferences.getString("access", null).orEmpty()

    fun token(): String = checkNotNull(preferences.getString("access", null)) {
        "Güncelleme Merkezi → Ayarlar bölümünde HayalOS okuma anahtarını tanımla."
    }

    fun save(value: String) {
        require(value.isEmpty() || value.matches(Regex("github_pat_[A-Za-z0-9_]{20,240}"))) {
            "Yalnızca HayalOS-Launcher için oluşturduğun fine-grained erişim anahtarını gir."
        }
        val edit = preferences.edit()
        if (value.isEmpty()) edit.remove("access") else edit.putString("access", value)
        check(edit.commit()) { "Erişim anahtarı kaydedilemedi." }
        context.getSharedPreferences("hayalos_update", Context.MODE_PRIVATE).edit()
            .remove("hayalos_release_catalog").remove("hayalos_release_catalog_saved_at")
            .remove("hayalos_release_catalog_channel").apply()
    }
}

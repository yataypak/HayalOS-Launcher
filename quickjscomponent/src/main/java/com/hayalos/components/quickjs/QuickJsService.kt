package com.hayalos.components.quickjs

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Binder
import com.google.gson.Gson
import com.hayalos.components.api.IQuickJs
import kotlinx.coroutines.runBlocking

class QuickJsService : Service() {
    private val gson = Gson()

    private fun verifyCaller() {
        check(
            packageManager.checkSignatures(
                Binder.getCallingUid(),
                applicationInfo.uid
            ) == PackageManager.SIGNATURE_MATCH
        ) { "İmza doğrulaması başarısız." }
    }

    private val api = object : IQuickJs.Stub() {
        override fun engineVersion(): String {
            verifyCaller()
            return "quickjs-1.0.0-alpha13"
        }

        override fun executePlugin(
            pluginCode: String,
            tmdbId: String,
            mediaType: String,
            season: Int,
            episode: Int,
            tmdbApiKey: String
        ): String {
            verifyCaller()
            require(pluginCode.isNotBlank() && pluginCode.length <= 512_000) { "Geçersiz eklenti kodu." }
            val normalizedType = mediaType.trim().lowercase()
            require(normalizedType in setOf("movie", "series", "tv")) { "Geçersiz medya türü: $mediaType" }
            val cleanId = tmdbId.trim()
            require(cleanId.isNotBlank() && cleanId.length <= 64) { "Geçersiz TMDB/IMDb kimliği." }
            val runtime = NuvioJsPluginRuntime(tmdbApiKey = tmdbApiKey.take(256))
            val streams = runBlocking {
                runtime.executePlugin(
                    code = pluginCode,
                    tmdbId = cleanId,
                    mediaType = normalizedType,
                    season = season.takeIf { it > 0 },
                    episode = episode.takeIf { it > 0 },
                    scraperId = cleanId.ifBlank { "nuvio" }
                )
            }
            var encoded = gson.toJson(streams)
            if (encoded.length > 512_000) {
                encoded = gson.toJson(streams.take(20))
            }
            return encoded
        }
    }

    override fun onBind(intent: Intent) = api
}

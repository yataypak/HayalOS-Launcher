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
            require(pluginCode.isNotBlank() && pluginCode.length <= 128 * 1024) { "Geçersiz eklenti kodu." }
            val runtime = NuvioJsPluginRuntime(tmdbApiKey = tmdbApiKey)
            val streams = runBlocking {
                runtime.executePlugin(
                    code = pluginCode,
                    tmdbId = tmdbId,
                    mediaType = mediaType,
                    season = season.takeIf { it > 0 },
                    episode = episode.takeIf { it > 0 },
                    scraperId = tmdbId.ifBlank { "nuvio" }
                )
            }
            val result = gson.toJson(streams.take(50))
            require(result.length <= 200_000) { "Eklenti yanıtı IPC boyut sınırını aşıyor." }
            return result
        }
    }

    override fun onBind(intent: Intent) = api
}

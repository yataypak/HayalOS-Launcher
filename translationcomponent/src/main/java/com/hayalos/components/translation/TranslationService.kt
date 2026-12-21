package com.hayalos.components.translation

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Binder
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.hayalos.components.api.ITranslation
import java.util.concurrent.TimeUnit

class TranslationService : Service() {
    private fun checkCaller() {
        check(packageManager.checkSignatures(Binder.getCallingUid(), applicationInfo.uid) == PackageManager.SIGNATURE_MATCH)
    }

    // Keep the last model warm across pages. All model access runs on Binder threads.
    private var current: Pair<String, String>? = null
    private var client: Translator? = null

    private fun translator(source: String, target: String): Translator {
        val pair = source to target
        if (current == pair) return checkNotNull(client)
        val options = TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build()
        val next = Translation.getClient(options)
        client?.close()
        client = next
        current = pair
        return next
    }

    private val api = object : ITranslation.Stub() {
        override fun languages(): Array<String> {
            checkCaller()
            return TranslateLanguage.getAllLanguages().toTypedArray()
        }

        @Synchronized override fun prepare(source: String, target: String, wifiOnly: Boolean) {
            checkCaller()
            val conditions = DownloadConditions.Builder().apply { if (wifiOnly) requireWifi() }.build()
            Tasks.await(translator(source, target).downloadModelIfNeeded(conditions), 5, TimeUnit.MINUTES)
        }

        @Synchronized override fun translate(source: String, target: String, text: String): String {
            checkCaller()
            require(text.length <= 100_000)
            return Tasks.await(translator(source, target).translate(text), 60, TimeUnit.SECONDS)
                .also { require(it.length <= 200_000) }
        }
    }

    override fun onBind(intent: Intent) = api
    override fun onDestroy() {
        client?.close()
        super.onDestroy()
    }
}

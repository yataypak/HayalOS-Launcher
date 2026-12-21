package com.hayalos.launcher

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.hayalos.components.api.SpeechEngine
import com.hayalos.components.api.ITranslation
import java.util.concurrent.Executors

/**
 * Offline Turkish speech captions captured through the device microphone.
 * This listens to nearby speaker audio; it does not capture protected player audio internally.
 */
internal class HayTvLiveCaptionEngine(context: Context) {
    private val appContext = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var speech: SpeechEngine? = null
    @Volatile private var running = false
    @Volatile private var translator: HayalBinding<ITranslation>? = null
    @Volatile private var activeTarget = "en"

    fun start(
        targetLanguageTag: String,
        onPartial: (String) -> Unit,
        onCaption: (String) -> Unit,
        onTranslation: (String) -> Unit,
        onStatus: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        stop()
        running = true
        val requested = java.util.Locale.forLanguageTag(targetLanguageTag).language
        worker.execute {
            try {
                main.post { onStatus("Türkçe konuşma modeli hazırlanıyor…") }
                val engine = HayalComponents.speech(appContext)
                speech = engine
                engine.prepare(appContext) { percent ->
                    main.post { if (running) onStatus("Türkçe ses modeli indiriliyor: %$percent") }
                }
                if (!running) return@execute
                val client = HayalBinding.translation(appContext)
                translator = client
                if (!running) { client.close(); translator = null; return@execute }
                activeTarget = requested.takeIf { it in client.api.languages() } ?: "en"
                client.api.prepare("tr", activeTarget, false)
                main.post {
                    if (running && translator === client) {
                        onStatus("Canlı altyazı açık • Türkçe → ${targetLanguageTag.uppercase()}")
                        listen(onPartial, onCaption, onTranslation, onStatus, onError)
                    }
                }
            } catch (error: Throwable) {
                if (running) main.post { onError(error.message ?: "Ses modeli hazırlanamadı.") }
            }
        }
    }

    private fun listen(
        onPartial: (String) -> Unit,
        onCaption: (String) -> Unit,
        onTranslation: (String) -> Unit,
        onStatus: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!running) return
        try {
            val engine = speech ?: error("Ses tanıma bileşeni kurulmadı.")
            engine.start(
                onPartialText = { text -> main.post { if (running) onPartial(text) } },
                onRecognized = { text ->
                    main.post {
                        if (!running) return@post
                        onCaption(text)
                        val client = translator ?: return@post
                        worker.execute {
                            if (!running || translator !== client) return@execute
                            try {
                                val translated = client.api.translate("tr", activeTarget, text)
                                main.post { if (running && translator === client && translated.isNotBlank()) onTranslation(translated) }
                            } catch (error: Exception) {
                                main.post { if (running && translator === client) onStatus("Altyazı hazır; çeviri yapılamadı: ${error.message ?: "ağ/model hatası"}") }
                            }
                        }
                        main.postDelayed({
                            if (running) listen(onPartial, onCaption, onTranslation, onStatus, onError)
                        }, 250L)
                    }
                },
                onFailure = { message ->
                    main.post {
                        if (running) {
                            onStatus(message)
                            main.postDelayed({
                                if (running) listen(onPartial, onCaption, onTranslation, onStatus, onError)
                            }, 700L)
                        }
                    }
                }
            )
        } catch (error: Throwable) {
            if (running) onError(error.message ?: "Mikrofon dinlemesi başlatılamadı.")
        }
    }

    fun stop() {
        running = false
        main.removeCallbacksAndMessages(null)
        runCatching { speech?.stop() }
        speech = null
        runCatching { translator?.close() }
        translator = null
    }
}

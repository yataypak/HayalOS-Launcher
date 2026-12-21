package com.hayalos.components.ocr

import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Binder
import android.os.ParcelFileDescriptor
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.hayalos.components.api.IOcr
import java.util.concurrent.TimeUnit

class OcrService : Service() {
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val api = object : IOcr.Stub() {
        override fun recognize(image: ParcelFileDescriptor): String = image.use {
            check(packageManager.checkSignatures(Binder.getCallingUid(), applicationInfo.uid) == PackageManager.SIGNATURE_MATCH)
            require(it.statSize in 1L..40_000_000L)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFileDescriptor(it.fileDescriptor, null, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0 && bounds.outWidth.toLong() * bounds.outHeight <= 16_000_000L)
            val bitmap = requireNotNull(BitmapFactory.decodeFileDescriptor(it.fileDescriptor))
            try {
                Tasks.await(recognizer.process(InputImage.fromBitmap(bitmap, 0)), 60, TimeUnit.SECONDS)
                    .text.also { text -> require(text.length <= 200_000) }
            } finally {
                bitmap.recycle()
            }
        }
    }
    override fun onBind(intent: Intent) = api
    override fun onDestroy() {
        recognizer.close()
        super.onDestroy()
    }
}

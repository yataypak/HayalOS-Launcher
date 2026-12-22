package com.hayalos.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import com.hayalos.components.api.IOcr
import com.hayalos.components.api.IPdfText
import com.hayalos.components.api.IQuickJs
import com.hayalos.components.api.ITranslation
import java.io.Closeable
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** One binding per reading / caption / plugin session. Never wait for ServiceConnection on the main thread. */
internal class HayalBinding<T> private constructor(val api: T, private val unbind: () -> Unit) : Closeable {
    override fun close() = unbind()

    companion object {
        fun translation(ctx: Context) = bind(ctx, HayalComponent.TRANSLATION, ITranslation.Stub::asInterface)
        fun ocr(ctx: Context) = bind(ctx, HayalComponent.OCR, IOcr.Stub::asInterface)
        fun pdfText(ctx: Context) = bind(ctx, HayalComponent.PDF, IPdfText.Stub::asInterface)
        fun quickJs(ctx: Context) = bind(ctx, HayalComponent.QUICKJS, IQuickJs.Stub::asInterface)

        private fun <T> bind(ctx: Context, component: HayalComponent, convert: (IBinder) -> T): HayalBinding<T> {
            check(Looper.myLooper() != Looper.getMainLooper())
            val app = ctx.applicationContext
            check(HayalComponents.isInstalled(app, component)) { component.title + " bileşeni gerekli." }
            val intent = Intent().setComponent(ComponentName(component.pkg, component.entry))
            val ready = CountDownLatch(1)
            var binder: IBinder? = null
            val connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName, service: IBinder) {
                    binder = service
                    ready.countDown()
                }
                override fun onServiceDisconnected(name: ComponentName) = ready.countDown()
                override fun onNullBinding(name: ComponentName) = ready.countDown()
                override fun onBindingDied(name: ComponentName) = ready.countDown()
            }
            check(app.bindService(intent, connection, Context.BIND_AUTO_CREATE)) { "Bileşen başlatılamadı." }
            try {
                check(ready.await(15, TimeUnit.SECONDS) && binder != null) { "Bileşen yanıt vermedi." }
                return HayalBinding(convert(checkNotNull(binder))) { app.unbindService(connection) }
            } catch (e: Throwable) {
                app.unbindService(connection)
                throw e
            }
        }
    }
}

// A page can exceed Binder's transaction limit. Pass a read-only descriptor without a public URI.
internal fun IOcr.readPage(ctx: Context, page: Bitmap): String {
    val file = File.createTempFile("page-", ".png", ctx.cacheDir)
    try {
        file.outputStream().use { check(page.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use {
            check(file.delete())
            recognize(it)
        }
    } finally {
        file.delete()
    }
}

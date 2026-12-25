package com.hayalos.launcher

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.service.dreams.DreamService
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.*
import org.json.JSONArray
import java.text.DateFormat
import java.util.Date
import kotlin.math.*

internal object AmbientGalleryPrefs {
    private fun prefs(context: Context) = context.getSharedPreferences("hayalos_ambient_gallery", Context.MODE_PRIVATE)
    private inline fun <reified T : Enum<T>> choice(raw: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: fallback
    fun load(context: Context): GalleryOptions = prefs(context).let { p ->
        AmbientGalleryPolicy.normalize(GalleryOptions(
            mode = choice(p.getString("mode", null), GalleryMode.ART),
            frame = choice(p.getString("frame", null), GalleryFrame.MAT),
            palette = choice(p.getString("palette", null), GalleryPalette.THEME),
            art = choice(p.getString("art", null), GalleryArt.ALL),
            slideSeconds = p.getInt("slide", 60), blackoutMinutes = p.getInt("blackout", 30),
            exitMinutes = p.getInt("exit", 0), brightness = p.getInt("brightness", 45),
            clock = p.getBoolean("clock", false), date = p.getBoolean("date", false),
            shift = p.getBoolean("shift", true), lowMemory = p.getBoolean("lowMemory", true),
            reduceMotion = p.getBoolean("reduceMotion", false)
        ))
    }
    fun save(context: Context, options: GalleryOptions) {
        val o = AmbientGalleryPolicy.normalize(options)
        prefs(context).edit().putString("mode", o.mode.name).putString("frame", o.frame.name)
            .putString("palette", o.palette.name).putString("art", o.art.name).putInt("slide", o.slideSeconds)
            .putInt("blackout", o.blackoutMinutes).putInt("exit", o.exitMinutes).putInt("brightness", o.brightness)
            .putBoolean("clock", o.clock).putBoolean("date", o.date).putBoolean("shift", o.shift)
            .putBoolean("lowMemory", o.lowMemory).putBoolean("reduceMotion", o.reduceMotion).apply()
    }
    fun photos(context: Context): List<String> = runCatching {
        val array = JSONArray(prefs(context).getString("photos", "[]"))
        (0 until array.length()).map { array.optString(it) }.filter { it.startsWith("content://") }.distinct().take(AmbientGalleryPolicy.MAX_PHOTOS)
    }.getOrDefault(emptyList())
    fun addPhotos(context: Context, uris: List<Uri>): Int {
        val current = photos(context).toMutableList()
        val before = current.size
        uris.distinct().forEach { uri ->
            if (current.size < AmbientGalleryPolicy.MAX_PHOTOS && uri.scheme == "content" && uri.toString() !in current) {
                val allowed = runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    true
                }.getOrDefault(false)
                if (allowed) current.add(uri.toString())
            }
        }
        prefs(context).edit().putString("photos", JSONArray(current).toString()).apply()
        return current.size - before
    }
    fun removePhoto(context: Context, value: String) {
        prefs(context).edit().putString("photos", JSONArray(photos(context).filterNot { it == value }).toString()).apply()
        // SAF grants may be shared with Wallpaper, HayBook, or other features. Do not revoke a shared grant.
    }
    fun theme(context: Context): AppTheme {
        val p = context.getSharedPreferences("hayalos_v2", Context.MODE_PRIVATE)
        return Themes[unifiedThemeIndex(p.getInt("theme", 0), p.getBoolean("signatureSkinCatalogV1", false), p.all[ThemeSelectionPolicy.KEY] as? String)]
    }
}

internal object GalleryArtRenderer {
    private fun color(value: String) = Color.parseColor(value)
    private fun paletteColors(p: GalleryPalette, theme: AppTheme): IntArray = when (p) {
        GalleryPalette.THEME -> intArrayOf(theme.hues.b.toArgb(), theme.panelFill.toArgb(), theme.hues.a.toArgb(), theme.hues.c.toArgb())
        GalleryPalette.DUSK -> intArrayOf(color("#281C3A"), color("#874C57"), color("#E3A463"), color("#B38280"))
        GalleryPalette.FOREST -> intArrayOf(color("#152E26"), color("#315B48"), color("#9FAE70"), color("#D7BE80"))
        GalleryPalette.OCEAN -> intArrayOf(color("#101D36"), color("#234F6F"), color("#66AAB4"), color("#BAD0C4"))
        GalleryPalette.MONO -> intArrayOf(color("#141414"), color("#454545"), color("#A5A5A5"), color("#DEDEDE"))
    }
    fun draw(canvas: Canvas, rect: RectF, art: GalleryArt, palette: GalleryPalette, theme: AppTheme, slide: Int) {
        val colors = paletteColors(palette, theme)
        val variant = if (art == GalleryArt.ALL) GalleryArt.entries[slide.mod(GalleryArt.entries.size - 1)] else art
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        canvas.clipRect(rect)
        canvas.translate(rect.left, rect.top)
        canvas.scale(rect.width() / 1000f, rect.height() / 600f)
        p.shader = LinearGradient(0f, 0f, 900f, 600f, colors[0], colors[1], Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, 1000f, 600f, p)
        p.shader = null
        fun wave(base: Float, amplitude: Float, phase: Float, fill: Int) {
            p.color = fill
            val path = Path().apply {
                moveTo(0f, 600f)
                lineTo(0f, base)
                for (x in 0..1000 step 20) lineTo(x.toFloat(), base + sin(x / 145f + phase) * amplitude + cos(x / 52f + phase) * amplitude / 3)
                lineTo(1000f, 600f); close()
            }
            canvas.drawPath(path, p)
        }
        when (variant) {
            GalleryArt.HORIZON -> {
                p.color = colors[3]; canvas.drawCircle(712f, 192f, 102f, p)
                wave(350f, 82f, 0f, colors[2]); wave(430f, 45f, 1.6f, colors[1]); wave(530f, 50f, .5f, colors[0])
            }
            GalleryArt.ORBIT -> {
                p.color = colors[3]; canvas.drawCircle(490f, 290f, 96f, p)
                canvas.save(); canvas.rotate(-24f, 500f, 300f)
                p.style = Paint.Style.STROKE; p.strokeWidth = 5f; p.color = colors[2]
                repeat(5) { n -> val r = 130f + n * 48; canvas.drawOval(500-r, 300-r*.47f, 500+r, 300+r*.47f, p) }
                p.style = Paint.Style.FILL; canvas.restore()
                p.color = colors[3]; repeat(40) { i -> canvas.drawCircle((i*193%991).toFloat(), (i*103%595).toFloat(), 1f + i%3, p) }
            }
            GalleryArt.PAPER -> {
                repeat(7) { n ->
                    p.color = colors[n % colors.size]
                    canvas.drawPath(Path().apply { moveTo(0f, n*95f); lineTo(1000f, n*95f-220); lineTo(1000f, n*95f+84); lineTo(0f, n*95f+230); close() }, p)
                }
            }
            GalleryArt.ARCH -> {
                repeat(5) { n -> p.color = colors[n%4]; canvas.drawRoundRect(120f+n*110f, 70f+n*30f, 480f+n*100f, 690f, 170f, 170f, p) }
            }
            GalleryArt.TIDE -> {
                repeat(7) { n -> wave(160f+n*66, 30f+n*8, n*.66f, colors[n%4]) }
            }
            GalleryArt.ALL -> Unit
        }
        canvas.restore()
    }
    fun bitmap(context: Context, art: GalleryArt, palette: GalleryPalette, theme: AppTheme = AmbientGalleryPrefs.theme(context)): Bitmap =
        Bitmap.createBitmap(1280, 720, Bitmap.Config.RGB_565).also {
            draw(Canvas(it), RectF(0f, 0f, it.width.toFloat(), it.height.toFloat()), art, palette, theme, 0)
        }
}

internal fun decodeGalleryPhoto(context: Context, uri: Uri, limit: Int): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    if (android.os.Build.VERSION.SDK_INT >= 28) {
        return android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            val factor = minOf(1f, limit.toFloat() / maxOf(info.size.width, info.size.height).coerceAtLeast(1))
            decoder.setTargetSize((info.size.width * factor).toInt().coerceAtLeast(1), (info.size.height * factor).toInt().coerceAtLeast(1))
            decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.memorySizePolicy = android.graphics.ImageDecoder.MEMORY_POLICY_LOW_RAM
        }
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = AmbientGalleryPolicy.sampleSize(bounds.outWidth, bounds.outHeight, limit)
        inPreferredConfig = Bitmap.Config.RGB_565
    }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}.getOrNull()

internal class AmbientGalleryView(
    context: Context, private val options: GalleryOptions,
    private val onExit: () -> Unit
) : View(context) {
    private val theme = AmbientGalleryPrefs.theme(context)
    private val photos = AmbientGalleryPrefs.photos(context)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val lowMemory = options.lowMemory || (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var start = 0L
    private var elapsed = 0L
    private var running = false
    private var photo: Bitmap? = null
    private var requested: String? = null
    private var loadJob: Job? = null
    private var photoFailed = false
    private var fadeStart = 0L
    private var slide = -1
    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            elapsed = (SystemClock.elapsedRealtime() - start).coerceAtLeast(0L)
            if (AmbientGalleryPolicy.elapsedMinutesReached(elapsed, options.exitMinutes)) {
                stop(); onExit(); return
            }
            if (!blackout()) updateSlide()
            else if (photo != null || loadJob != null) clearPhoto()
            invalidate()
            postDelayed(this, 1000L)
        }
    }
    private fun blackout() = options.mode == GalleryMode.BLACK || AmbientGalleryPolicy.elapsedMinutesReached(elapsed, options.blackoutMinutes)
    fun start() {
        if (running) return
        running = true; start = SystemClock.elapsedRealtime(); elapsed = 0L; slide = -1
        removeCallbacks(tick); post(tick)
    }
    fun stop() {
        running = false; removeCallbacks(tick); clearPhoto()
    }
    private fun clearPhoto() {
        loadJob?.cancel(); loadJob = null; requested = null
        photo?.recycle(); photo = null; photoFailed = false
    }
    override fun onDetachedFromWindow() { stop(); scope.cancel(); super.onDetachedFromWindow() }
    private fun updateSlide() {
        val next = AmbientGalleryPolicy.slideIndex(elapsed, options.slideSeconds, AmbientGalleryPolicy.slideCount(options.mode, photos.size, options.art))
        if (next == slide) return
        slide = next
        fadeStart = SystemClock.uptimeMillis()
        val path = AmbientGalleryPolicy.photoIndex(options.mode, slide, photos.size)?.let { photos.getOrNull(it) }
        if (path == requested) return
        clearPhoto()
        requested = path
        if (path != null) loadJob = scope.launch {
            val loaded = withContext(Dispatchers.IO) { decodeGalleryPhoto(context, Uri.parse(path), if (lowMemory) 1280 else 1920) }
            if (requested == path && running && !blackout()) {
                photo = loaded; photoFailed = loaded == null; invalidate()
            } else loaded?.recycle()
        }
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        if (blackout() || width <= 0 || height <= 0) return
        val w = width.toFloat(); val h = height.toFloat(); val short = min(w, h)
        val inset = if (options.frame == GalleryFrame.NONE) short*.025f else short*.07f
        val center = AmbientGalleryPolicy.shift(elapsed)
        val dx = if (options.shift) center.first*short*.016f else 0f
        val dy = if (options.shift) center.second*short*.016f else 0f
        val outer = RectF(inset+dx, inset+dy, w-inset+dx, h-inset+dy)
        val frameSize = if (options.frame == GalleryFrame.NONE) 0f else short*.012f
        paint.color = when (options.frame) {
            GalleryFrame.WOOD -> Color.rgb(95, 69, 47)
            GalleryFrame.GOLD -> Color.rgb(153, 117, 65)
            GalleryFrame.MAT -> Color.rgb(100, 91, 79)
            else -> Color.BLACK
        }
        canvas.drawRect(outer, paint)
        outer.inset(frameSize, frameSize)
        if (options.frame == GalleryFrame.MAT) {
            paint.color = Color.rgb(222, 213, 194); canvas.drawRect(outer, paint); outer.inset(short*.043f, short*.043f)
        }
        val bmp = photo
        if (bmp != null && !bmp.isRecycled) {
            val scale = min(outer.width()/bmp.width, outer.height()/bmp.height)
            val rw = bmp.width*scale; val rh = bmp.height*scale
            paint.color = Color.BLACK; canvas.drawRect(outer, paint)
            canvas.drawBitmap(bmp, null, RectF(outer.centerX()-rw/2, outer.centerY()-rh/2, outer.centerX()+rw/2, outer.centerY()+rh/2), paint)
        } else {
            val artSlide = if (options.mode == GalleryMode.MIX && photos.isNotEmpty()) slide.coerceAtLeast(0)/2 else slide.coerceAtLeast(0)
            GalleryArtRenderer.draw(canvas, outer, options.art, options.palette, theme, artSlide)
        }
        if (options.clock || options.date || photoFailed || (options.mode == GalleryMode.PHOTOS && photos.isEmpty()) || (requested != null && photo == null)) {
            val lines = mutableListOf<String>()
            if (options.clock) lines.add(DateFormat.getTimeInstance(DateFormat.SHORT).format(Date()))
            if (options.date) lines.add(DateFormat.getDateInstance(DateFormat.LONG).format(Date()))
            if (photoFailed) lines.add("Fotoğraf açılamadı • yerel sanat gösteriliyor")
            else if (requested != null && photo == null) lines.add("Fotoğraf yükleniyor")
            if (options.mode == GalleryMode.PHOTOS && photos.isEmpty()) lines.add("Fotoğraf seçilmedi • yerel sanat gösteriliyor")
            val size = short*.027f
            paint.textSize = size; paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            val tw = min(outer.width()*.96f, lines.maxOf { paint.measureText(it) } + size*2)
            val bottom = outer.bottom - size
            paint.color = 0xB0000000.toInt()
            canvas.drawRoundRect(outer.centerX()-tw/2, bottom-(lines.size+1)*size*1.34f, outer.centerX()+tw/2, bottom, size*.4f, size*.4f, paint)
            paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER
            lines.forEachIndexed { n, line -> canvas.drawText(line, outer.centerX(), bottom-(lines.size-n)*size*1.34f + size*.35f, paint) }
        }
        // Dim pixels even when a TV ignores the Activity window's display brightness setting.
        val fade = if (!options.reduceMotion && !lowMemory) (1f - (SystemClock.uptimeMillis()-fadeStart)/300f).coerceIn(0f,1f) else 0f
        val alpha = maxOf((100-options.brightness)/100f, fade)
        canvas.drawColor(Color.argb((alpha*255).toInt(), 0, 0, 0))
        if (fade > 0f && running) postInvalidateOnAnimation()
    }
}

class AmbientGalleryActivity : Activity() {
    private lateinit var gallery: AmbientGalleryView
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        val options = AmbientGalleryPrefs.load(this)
        gallery = AmbientGalleryView(this, options) { finish() }
        setContentView(gallery)
    }
    override fun onResume() { super.onResume(); gallery.start() }
    override fun onPause() { gallery.stop(); super.onPause() }
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val exitKeys = setOf(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B)
        if (event.keyCode in exitKeys) {
            if (event.action == KeyEvent.ACTION_UP) finish()
            return true
        }
        return super.dispatchKeyEvent(event)
    }
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) finish()
        return true
    }
}

class HayalGalleryDreamService : DreamService() {
    private var gallery: AmbientGalleryView? = null
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false
        val view = AmbientGalleryView(this, AmbientGalleryPrefs.load(this)) { finish() }
        gallery = view
        setContentView(view)
    }
    override fun onDreamingStarted() { super.onDreamingStarted(); gallery?.start() }
    override fun onDreamingStopped() { gallery?.stop(); super.onDreamingStopped() }
    override fun onDetachedFromWindow() { gallery?.stop(); gallery = null; super.onDetachedFromWindow() }
}

package com.hayalos.launcher

internal enum class GalleryMode(val label: String) { ART("Sanat"), PHOTOS("Fotoğraflarım"), MIX("Karma"), BLACK("Siyah ekran") }
internal enum class GalleryFrame(val label: String) { NONE("Çerçevesiz"), WOOD("Ceviz"), GOLD("Antik altın"), MAT("Müze paspartusu") }
internal enum class GalleryPalette(val label: String) { THEME("Aktif tema"), DUSK("Gün batımı"), FOREST("Orman"), OCEAN("Okyanus"), MONO("Monokrom") }
internal enum class GalleryArt(val label: String) { HORIZON("Ufuk"), ORBIT("Yörünge"), PAPER("Kâğıt katmanları"), ARCH("Mimari"), TIDE("Gelgit"), ALL("Dönüşümlü") }

internal data class GalleryOptions(
    val mode: GalleryMode = GalleryMode.ART,
    val frame: GalleryFrame = GalleryFrame.MAT,
    val palette: GalleryPalette = GalleryPalette.THEME,
    val art: GalleryArt = GalleryArt.ALL,
    val slideSeconds: Int = 60,
    val blackoutMinutes: Int = 30,
    val exitMinutes: Int = 0,
    val brightness: Int = 45,
    val clock: Boolean = false,
    val date: Boolean = false,
    val shift: Boolean = true,
    val lowMemory: Boolean = true,
    val reduceMotion: Boolean = false
)

internal object AmbientGalleryPolicy {
    const val MAX_PHOTOS = 30
    val slideSeconds = listOf(15, 30, 60, 120, 300)
    val timeoutMinutes = listOf(0, 5, 15, 30, 60)
    val brightness = listOf(20, 35, 45, 65, 85)
    fun normalize(value: GalleryOptions) = value.copy(
        slideSeconds = value.slideSeconds.takeIf { it in slideSeconds } ?: 60,
        blackoutMinutes = value.blackoutMinutes.takeIf { it in timeoutMinutes } ?: 30,
        exitMinutes = value.exitMinutes.takeIf { it in timeoutMinutes } ?: 0,
        brightness = value.brightness.takeIf { it in brightness } ?: 45
    )
    fun elapsedMinutesReached(elapsedMs: Long, minutes: Int) = minutes > 0 && elapsedMs >= minutes * 60_000L
    fun slideIndex(elapsedMs: Long, seconds: Int, count: Int): Int =
        if (count <= 1) 0 else ((elapsedMs.coerceAtLeast(0) / (seconds.coerceAtLeast(1) * 1000L)) % count).toInt()
    fun photoIndex(mode: GalleryMode, slide: Int, photos: Int): Int? {
        if (photos <= 0 || slide < 0) return null
        return when (mode) {
            GalleryMode.PHOTOS -> slide % photos
            GalleryMode.MIX -> if (slide % 2 == 1) (slide / 2) % photos else null
            else -> null
        }
    }
    fun slideCount(mode: GalleryMode, photos: Int, art: GalleryArt): Int {
        val artCount = if (art == GalleryArt.ALL) GalleryArt.entries.size - 1 else 1
        return when (mode) {
            GalleryMode.PHOTOS -> photos.coerceAtLeast(1)
            GalleryMode.MIX -> if (photos > 0) 2 * maxOf(photos, artCount) else artCount
            GalleryMode.ART -> artCount
            GalleryMode.BLACK -> 1
        }
    }
    /** Minute-sized jumps; reduced motion disables optional animation, not OLED protection. */
    fun shift(elapsedMs: Long): Pair<Float, Float> {
        val offsets = listOf(0f to 0f, -1f to .5f, .75f to -1f, 1f to .75f, -.5f to -1f)
        return offsets[((elapsedMs.coerceAtLeast(0) / 60_000L) % offsets.size).toInt()]
    }
    fun sampleSize(width: Int, height: Int, limit: Int): Int {
        var sample = 1
        while (maxOf(width, height).toLong() > limit.coerceAtLeast(1).toLong() * sample && sample < 32768) sample *= 2
        return sample
    }
}

package com.hayalos.launcher

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun <T> GalleryChoice(label: String, choices: List<T>, selected: T, title: (T) -> String, choose: (T) -> Unit) {
    val theme = LocalTheme.current
    Text(label, color = homeMuted(theme), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        choices.forEach { option ->
            GlassButton(title(option), Icons.Rounded.Image, selected = option == selected, contentId = "gallery.$label.${title(option)}") { choose(option) }
        }
    }
}

@Composable
internal fun AmbientGallerySettingsPage(ui: UiCtx, onBack: () -> Unit) {
    val theme = LocalTheme.current
    val context = LocalContext.current
    var options by remember { mutableStateOf(AmbientGalleryPrefs.load(context)) }
    var photos by remember { mutableStateOf(AmbientGalleryPrefs.photos(context)) }
    var message by remember { mutableStateOf("") }
    fun update(next: GalleryOptions) { options = next; AmbientGalleryPrefs.save(context, next) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { selected ->
        if (selected.isNotEmpty()) {
            val count = AmbientGalleryPrefs.addPhotos(context, selected)
            photos = AmbientGalleryPrefs.photos(context)
            message = if (count == 0) "Yeni fotoğraf eklenemedi: izin, tekrar veya 30 fotoğraf sınırını kontrol et." else "${count} fotoğraf eklendi. Yalnızca cihazda saklanır."
        }
    }
    val artBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, options.art, options.palette, theme.id) {
        value = withContext(Dispatchers.Default) { GalleryArtRenderer.bitmap(context, options.art, options.palette, theme).asImageBitmap() }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageHeader("Hayal Galeri & Uyku", "TV'ni özgün bir dijital tabloya dönüştür • çevrimdışı, kişisel, ayarlanabilir", onBack)
        Panel(Modifier.fillMaxWidth(), "Galeri önizleme") {
            artBitmap?.let { Image(it, "Özgün sanat eserinin önizlemesi", Modifier.fillMaxWidth().heightIn(max = 240.dp).aspectRatio(16f/9f), contentScale = ContentScale.Fit) }
            Text("Tam ekran önizlemede çerçeve, seçili fotoğraflar, parlaklık ve saat de uygulanır. D-pad, Geri veya dokunarak çık.", color = homeMuted(theme), fontSize = 12.sp)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Galeriyi başlat", Icons.Rounded.PlayArrow) {
                    runCatching { context.startActivity(Intent(context, AmbientGalleryActivity::class.java)) }.onFailure { message = "Galeri açılmadı." }
                }
                GlassButton("Ana ekran arka planı yap", Icons.Rounded.Image) {
                    WallpaperState.set(context, Uri.parse("hayal-art://gallery/${options.art.name}/${options.palette.name}"))
                    message = "Yerel sanat arka planı seçildi."
                }
                GlassButton("Android ekran koruyucu", Icons.Rounded.Settings) { ui.system(Settings.ACTION_DREAM_SETTINGS) }
            }
            if (message.isNotBlank()) Text(message, color = homeInk(theme), fontSize = 12.sp)
            Text("Sistem ayarlarında Hayal Galeri'yi seçerek Android'in otomatik ekran koruyucusu olarak kullan. Üretici yazılımı bu seçeneği sunmayabilir. HayalOS sistem uyku zamanını değiştirmez.", color = homeMuted(theme), fontSize = 12.sp)
        }
        Panel(Modifier.fillMaxWidth(), "Eser ve çerçeve") {
            GalleryChoice("Görünüm", GalleryMode.entries.toList(), options.mode, { it.label }) { update(options.copy(mode = it)) }
            GalleryChoice("Sanat koleksiyonu", GalleryArt.entries.toList(), options.art, { it.label }) { update(options.copy(art = it)) }
            GalleryChoice("Palet", GalleryPalette.entries.toList(), options.palette, { it.label }) { update(options.copy(palette = it)) }
            GalleryChoice("Çerçeve", GalleryFrame.entries.toList(), options.frame, { it.label }) { update(options.copy(frame = it)) }
            GalleryChoice("Slayt süresi", AmbientGalleryPolicy.slideSeconds, options.slideSeconds, { "$it sn" }) { update(options.copy(slideSeconds = it)) }
        }
        Panel(Modifier.fillMaxWidth(), "Kişisel fotoğraflar • ${photos.size}/${AmbientGalleryPolicy.MAX_PHOTOS}") {
            Text("İzin verdiğin fotoğraflar okunur; dosyalar kopyalanmaz veya yüklenmez. Silinen veya izni kaldırılan görseller yerine yerel sanat gösterilir.", color = homeMuted(theme), fontSize = 12.sp)
            GlassButton("Fotoğraf ekle", Icons.Rounded.PhotoLibrary, enabled = photos.size < AmbientGalleryPolicy.MAX_PHOTOS) { picker.launch(arrayOf("image/*")) }
            if (photos.isEmpty()) Text("Henüz fotoğraf yok. Fotoğraf görünümünde özgün sanat gösterilir.", color = homeMuted(theme), fontSize = 12.sp)
            photos.forEach { value ->
                val name by produceState("Fotoğraf", value) {
                    this.value = withContext(Dispatchers.IO) {
                        runCatching { context.contentResolver.query(Uri.parse(value), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } }.getOrNull() ?: "Fotoğraf • erişilemiyor olabilir"
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(name, Modifier.weight(1f), color = homeInk(theme), fontSize = 12.sp, maxLines = 2)
                    GlassButton("Listeden çıkar", Icons.Rounded.Delete, contentId = "gallery.photo.${value.hashCode()}") {
                        AmbientGalleryPrefs.removePhoto(context, value); photos = AmbientGalleryPrefs.photos(context)
                    }
                }
            }
        }
        Panel(Modifier.fillMaxWidth(), "OLED ve enerji") {
            GalleryChoice("Görüntü parlaklığı", AmbientGalleryPolicy.brightness, options.brightness, { "%$it" }) { update(options.copy(brightness = it)) }
            GalleryChoice("Siyah ekrana geç", AmbientGalleryPolicy.timeoutMinutes, options.blackoutMinutes, { if (it == 0) "Kapalı" else "$it dk" }) { update(options.copy(blackoutMinutes = it)) }
            GalleryChoice("Galeriyi kapat", AmbientGalleryPolicy.timeoutMinutes, options.exitMinutes, { if (it == 0) "Elle" else "$it dk" }) { update(options.copy(exitMinutes = it)) }
            GalleryChoice("OLED piksel kaydırma", listOf(false, true), options.shift, { if (it) "Açık" else "Kapalı" }) { update(options.copy(shift = it)) }
            GalleryChoice("Düşük bellek", listOf(false, true), options.lowMemory, { if (it) "Açık" else "Kapalı" }) { update(options.copy(lowMemory = it)) }
            GalleryChoice("Az hareket", listOf(false, true), options.reduceMotion, { if (it) "Açık" else "Kapalı" }) { update(options.copy(reduceMotion = it)) }
            Text("Karartma, zamanlanmış slayt ve piksel kaydırma sabit görüntü riskini azaltır; OLED yanmasını garantiyle önlemez. Siyah ekran TV'yi fiziksel olarak kapatmaz.", color = homeMuted(theme), fontSize = 12.sp)
        }
        Panel(Modifier.fillMaxWidth(), "Bilgi katmanı") {
            GalleryChoice("Saat", listOf(false, true), options.clock, { if (it) "Göster" else "Gizle" }) { update(options.copy(clock = it)) }
            GalleryChoice("Tarih", listOf(false, true), options.date, { if (it) "Göster" else "Gizle" }) { update(options.copy(date = it)) }
        }
    }
}

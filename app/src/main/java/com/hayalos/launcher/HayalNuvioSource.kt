package com.hayalos.launcher

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URI

internal data class HayalNuvioStream(val title: String, val url: String, val headers: String, val series: Boolean)

private suspend fun readNuvioStreams(
    context: Context, uri: Uri, tmdbId: String, series: Boolean, season: Int, episode: Int
): List<HayalNuvioStream> = withContext(Dispatchers.IO) {
    require(uri.scheme == "content") { "Geçerli bir JavaScript dosyası seç." }
    require(tmdbId.matches(Regex("[0-9]{1,12}"))) { "Sayısal TMDB kimliği gerekli." }
    val code = context.contentResolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            require(out.size() + n <= 128 * 1024) { "JavaScript dosyası 128 KB sınırını aşıyor." }
            out.write(buffer, 0, n)
        }
        out.toString("UTF-8")
    } ?: error("JavaScript dosyası açılamadı.")
    val json = HayalBinding.quickJs(context).use { client ->
        client.api.executePlugin(code, tmdbId, if (series) "tv" else "movie", season, episode, "")
    }
    val array = JSONArray(json)
    buildList {
        for (i in 0 until minOf(array.length(), 50)) {
            val item = array.optJSONObject(i) ?: continue
            val url = item.optString("url").trim()
            val parsed = runCatching { URI(url) }.getOrNull() ?: continue
            if (parsed.scheme !in setOf("http", "https") || parsed.host.isNullOrBlank() || parsed.userInfo != null) continue
            if (item.optJSONObject("clearKeys")?.length()?.let { it > 0 } == true || item.optString("infoHash").isNotBlank() && item.optString("infoHash") != "null") continue
            val rawHeaders = item.optJSONObject("headers")
            val headers = mutableListOf<String>()
            var supported = true
            if (rawHeaders != null) for (key in rawHeaders.keys()) {
                val value = rawHeaders.optString(key)
                if (key.lowercase() !in setOf("referer", "origin", "user-agent", "accept", "accept-language") ||
                    value.length > 4096 || value.any { it == '\r' || it == '\n' }) {
                    supported = false
                    break
                }
                headers.add("$key: $value")
            }
            if (!supported) continue
            val title = item.optString("title").ifBlank { item.optString("name").ifBlank { "Nuvio yayını" } }.take(150)
            add(HayalNuvioStream(title, url, headers.joinToString("\n"), series))
        }
    }.distinctBy { it.url to it.headers }
}

@Composable
internal fun HayalNuvioSourcePanel(onPlay: (HayalNuvioStream) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var file by remember { mutableStateOf<Uri?>(null) }
    var tmdb by remember { mutableStateOf("") }
    var series by remember { mutableStateOf(false) }
    var season by remember { mutableStateOf("1") }
    var episode by remember { mutableStateOf("1") }
    var accepted by remember(file) { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var streams by remember { mutableStateOf(emptyList<HayalNuvioStream>()) }
    var revision by remember { mutableIntStateOf(0) }
    val installed = remember(revision) { HayalComponents.isInstalled(context, HayalComponent.QUICKJS) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { file = uri; streams = emptyList(); status = "Dosya seçildi." }
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Nuvio JavaScript", color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text("Yalnızca güvendiğin ve çalıştırmaya yetkili olduğun JavaScript sağlayıcısını seç. Eklenti ağ erişimi kullanabilir. HayalOS hesap veya TMDB API anahtarını eklentiye aktarmaz.", color = Color(0xFFB8BDCE))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { HayalComponents.openInstaller(context, HayalComponent.QUICKJS) }) { Text(if (installed) "Bileşeni yönet" else "QuickJS bileşenini kur") }
                OutlinedButton(onClick = { revision++ }) { Text("Kurulumu yenile") }
            }
            Text(if (installed) "QuickJS kurulu" else "QuickJS kurulmadan eklenti çalıştırılamaz.", color = Color.White)
        }
        item {
            Button(enabled = !busy, onClick = { runCatching { picker.launch(arrayOf("application/javascript", "text/*", "application/octet-stream")) }.onFailure { status = "Dosya seçici açılamadı." } }) { Text(if (file == null) "JavaScript dosyası seç" else "Dosyayı değiştir") }
            val (tmdbEditing, tmdbGate) = rememberTvKeyboardGate()
            OutlinedTextField(tmdb, { tmdb = it.filter(Char::isDigit).take(12) }, readOnly = !tmdbEditing, modifier = Modifier.fillMaxWidth().then(tmdbGate), label = { Text("TMDB kimliği") }, singleLine = true, enabled = !busy)
            TvTextEditActions(tmdb, onValueChange = { tmdb = it.filter(Char::isDigit).take(12) })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !series, onClick = { if (!busy) series = false }, label = { Text("Film") })
                FilterChip(selected = series, onClick = { if (!busy) series = true }, label = { Text("Dizi") })
            }
            if (series) {
                val (seasonEditing, seasonGate) = rememberTvKeyboardGate()
                val (episodeEditing, episodeGate) = rememberTvKeyboardGate()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(season, { season = it.filter(Char::isDigit).take(3) }, readOnly = !seasonEditing, modifier = Modifier.weight(1f).then(seasonGate), label = { Text("Sezon") }, singleLine = true, enabled = !busy)
                    OutlinedTextField(episode, { episode = it.filter(Char::isDigit).take(4) }, readOnly = !episodeEditing, modifier = Modifier.weight(1f).then(episodeGate), label = { Text("Bölüm") }, singleLine = true, enabled = !busy)
                }
            }
            Row {
                Checkbox(checked = accepted, onCheckedChange = { accepted = it }, enabled = !busy)
                Text("Eklentiye güveniyorum ve yalnızca izleme hakkım olan içerikleri açacağım.", color = Color.White, modifier = Modifier.padding(top = 12.dp))
            }
            Button(enabled = installed && file != null && accepted && tmdb.isNotBlank() && !busy && (!series || ((season.toIntOrNull() ?: 0) > 0 && (episode.toIntOrNull() ?: 0) > 0)), onClick = {
                val selected = file ?: return@Button
                val id = tmdb
                val isSeries = series
                val s = if (series) season.toIntOrNull() ?: 0 else 0
                val e = if (series) episode.toIntOrNull() ?: 0 else 0
                streams = emptyList(); busy = true; status = "Sağlayıcı çalıştırılıyor…"
                scope.launch {
                    try {
                        streams = readNuvioStreams(context, selected, id, isSeries, s, e)
                        status = if (streams.isEmpty()) "Desteklenen ve doğrudan oynatılabilir yayın bulunamadı." else "${streams.size} oynatılabilir aday bulundu."
                    } catch (cancel: CancellationException) { throw cancel }
                    catch (error: Exception) { status = error.message ?: "QuickJS sağlayıcısı çalıştırılamadı." }
                    finally { busy = false }
                }
            }) { Text(if (busy) "Aranıyor…" else "Yayınları bul") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(status, color = Color.White)
            Text("DRM anahtarları, torrent ve desteklenmeyen kimlik doğrulama başlıkları kullanan sonuçlar açılmaz. Bağlantılar geçici olabilir.", color = Color(0xFFB8BDCE))
        }
        items(streams) { stream ->
            OutlinedButton(onClick = { onPlay(stream) }, modifier = Modifier.fillMaxWidth()) { Text(stream.title) }
        }
    }
}

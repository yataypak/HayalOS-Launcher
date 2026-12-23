package com.hayalos.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun FeedAction(label: String, selected: Boolean = false, click: () -> Unit) {
    val theme = LocalTheme.current
    FocusBox(Modifier.height(46.dp), selected = selected, onClick = click) { focused ->
        Text(label, color = homeInk(theme), maxLines = 1, modifier = Modifier
            .background(hayalSurfaceBrush(theme, focused || selected), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp))
    }
}

@Composable
internal fun FeedScreen(onBack: () -> Unit, play: (String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("hayalos_reader", 0) }
    val theme = LocalTheme.current
    val ink = homeInk(theme)
    val groups = listOf("Haber", "Forum", "Video", "Sosyal medya")
    var group by remember { mutableStateOf(prefs.getString("category", null)?.takeIf { it in groups } ?: groups.first()) }
    var sources by remember(group) { mutableStateOf(prefs.getStringSet(group, null).orEmpty().sorted()) }
    var source by remember(group) { mutableStateOf(prefs.getString("source_$group", null)?.takeIf { it in sources } ?: sources.firstOrNull().orEmpty()) }
    var adding by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var query by remember(source) { mutableStateOf("") }
    var filter by remember(source) { mutableStateOf("Tümü") }
    var generation by remember { mutableIntStateOf(0) }
    var stories by remember(source) { mutableStateOf(emptyList<FeedStory>()) }
    var article by remember(source) { mutableStateOf<FeedStory?>(null) }
    var status by remember(source) { mutableStateOf("") }
    var favorites by remember { mutableStateOf(prefs.getStringSet("stars", null).orEmpty().toSet()) }
    var history by remember { mutableStateOf(prefs.getStringSet("read", null).orEmpty().toSet()) }
    val list = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(source, generation) {
        if (source.isEmpty()) return@LaunchedEffect
        prefs.edit().putString("source_$group", source).apply()
        status = "Kaynak okunuyor…"
        val result = withContext(Dispatchers.IO) { runCatching { FeedReader.read(source) } }
        result.onSuccess {
            stories = it
            status = if (it.isEmpty()) "Kaynakta okunabilecek bir içerik bulunamadı." else ""
        }.onFailure { status = "Kaynak okunamadı. Bağlantıyı ve RSS, Atom veya JSON Feed adresini kontrol edin." }
    }
    LaunchedEffect(source, query, filter) { list.scrollToItem(0) }
    fun back() {
        when {
            article != null -> article = null
            adding -> adding = false
            else -> onBack()
        }
    }
    BackHandler { back() }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            FeedAction("Geri") { back() }
            Text("HayFeed", color = ink, fontSize = 22.sp)
        }
        val story = article
        if (story != null) {
            val positionKey = "offset_" + story.key
            val scroll = rememberScrollState(prefs.getInt(positionKey, 0))
            DisposableEffect(story) {
                onDispose { prefs.edit().putInt(positionKey, scroll.value).apply() }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val saved = story.key in favorites
                FeedAction(if (saved) "Favorilerden çıkar" else "Favorilere ekle", saved) {
                    favorites = if (saved) favorites - story.key else favorites + story.key
                    prefs.edit().putStringSet("stars", favorites).apply()
                }
                if (story.video.isNotEmpty()) FeedAction("HayPlayer’da izle") { play(story.video) }
            }
            Column(Modifier.fillMaxSize().verticalScroll(scroll).focusable()) {
                Text(story.title, color = ink, fontSize = 22.sp)
                Text(story.body.ifBlank { "Yayıncı yalnızca başlık paylaşmış." }, color = ink,
                    fontSize = 18.sp, lineHeight = 27.sp, modifier = Modifier.padding(vertical = 12.dp))
                Text(story.link, color = homeMuted(theme))
            }
        } else if (adding) {
            val focus = remember { FocusRequester() }
            LaunchedEffect(Unit) { focus.requestFocus(); keyboard?.show() }
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("$group  •  RSS, Atom veya JSON Feed", color = ink)
                OutlinedTextField(draft, { draft = it.take(2048) }, singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = ink),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus), placeholder = { Text("https://…", color = homeMuted(theme)) })
                val url = FeedReader.address(draft)
                if (url == null) Text("Kullanıcı adı ve parola içermeyen bir HTTP veya HTTPS adresi girin.", color = ink)
                else FeedAction("Kaynağı ekle") {
                    source = url.toString()
                    sources = (sources + source).distinct().sorted()
                    prefs.edit().putStringSet(group, sources.toSet()).apply()
                    draft = ""
                    adding = false
                    generation++
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FeedAction("+ Kaynak") { adding = true } }
                items(groups) { category ->
                    FeedAction(category, category == group) {
                        group = category
                        prefs.edit().putString("category", group).apply()
                    }
                }
            }
            if (sources.isEmpty()) Text("Bu kategoride kaynak yok. İlk adresinizi + Kaynak ile ekleyin.", color = ink)
            else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sources) { url ->
                        FeedAction(url.substringAfter("://").substringBefore('?').take(52), url == source) { source = url }
                    }
                    item { FeedAction("Yenile") { generation++ } }
                    item { FeedAction("Kaynağı kaldır") {
                        sources = sources - source
                        prefs.edit().putStringSet(group, sources.toSet()).apply()
                        source = sources.firstOrNull().orEmpty()
                    } }
                }
                LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.width(180.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(color = ink), placeholder = { Text("İçerik ara", color = ink) })
                            listOf("Tümü", "Favoriler", "Geçmiş").forEach { mode -> FeedAction(mode, mode == filter) { filter = mode } }
                        }
                    }
                    if (status.isNotEmpty()) item { Text(status, color = ink) }
                    val visible = stories.filter {
                        (filter == "Tümü" || it.key in (if (filter == "Favoriler") favorites else history)) &&
                            (it.title.contains(query, true) || it.body.contains(query, true))
                    }
                    if (visible.isEmpty() && status.isEmpty()) item { Text("Bu filtreye uygun içerik yok.", color = ink) }
                    items(visible, key = { it.key }) { entry ->
                        FocusBox(Modifier.fillMaxWidth(), onClick = {
                            history = history + entry.key
                            prefs.edit().putStringSet("read", history).apply()
                            article = entry
                        }) { focused ->
                            Column(Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme, focused), RoundedCornerShape(12.dp)).padding(12.dp)) {
                                Text((if (entry.key in favorites) "★  " else "") + entry.title, color = ink, maxLines = 2)
                                if (entry.body.isNotBlank()) Text(entry.body, color = homeMuted(theme), maxLines = 2, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.hayalos.launcher

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

internal data class EditorComponentTarget(
    val id: String,
    val label: String,
    val shelfKey: String? = null,
    val supportedTabs: Set<Int>
)

internal val editorAllTabs = listOf(
    0 to "Genel",
    1 to "Boyut",
    2 to "Konum ve yerleşim",
    3 to "Renkler",
    4 to "Arka plan",
    5 to "İkonlar",
    6 to "Yazılar ve fontlar",
    7 to "Çerçeve",
    8 to "Gölge ve ışık",
    9 to "Animasyon",
    10 to "Kumanda odağı",
    11 to "İçerik ve kaynaklar",
    12 to "Hazır tasarımlar",
    13 to "Yönetim ve sıfırlama"
)

internal val editorComponentTargets = listOf(
    EditorComponentTarget("all", "Tüm ekran", null, (0..13).toSet()),
    EditorComponentTarget("top", "Üst menü", null, setOf(0, 1, 3, 4, 5, 6, 7, 8, 10, 13)),
    EditorComponentTarget("dock", "Alt menü / Dock", null, setOf(0, 1, 3, 4, 5, 6, 7, 10, 11, 13)),
    EditorComponentTarget("movies", "Film rafı", "movies", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("series", "Dizi rafı", "series", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("channels", "TV rafı", "channels", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("favorite_tv", "Favori TV", "favorite_tv", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("favorite_radio", "Favori Radyo", "favorite_radio", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("radio", "Radyo rafı", "radio", setOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 13)),
    EditorComponentTarget("continue", "İzlemeye devam et", "continue", setOf(0, 1, 2, 3, 4, 6, 7, 13)),
    EditorComponentTarget("poster", "Büyük poster", null, setOf(0, 1, 13)),
    EditorComponentTarget("widgets", "Widget rafı", "widgets", setOf(0, 13))
)

@Composable
internal fun UnifiedHomeEditor(ui: UiCtx, theme: AppTheme, sections: UnifiedHomeSections, initialTargetId: String = "all", onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = ui.cfg
    var selectedTargetId by rememberSaveable(initialTargetId) { mutableStateOf(initialTargetId) }
    val target = editorComponentTargets.firstOrNull { it.id == selectedTargetId } ?: editorComponentTargets.first()
    val visibleTabs = remember(target.id) { editorAllTabs.filter { it.first in target.supportedTabs } }
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(target.id) {
        if (activeTab !in target.supportedTabs) activeTab = visibleTabs.firstOrNull()?.first ?: 0
    }
    var appearanceTarget by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    val dockPrefs = remember(context) { context.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE) }
    val focusPrefs = remember(context) { context.getSharedPreferences("hayalos_remote_focus", Context.MODE_PRIVATE) }
    var revision by remember { mutableIntStateOf(0) }
    val undoStack = remember { SettingsUndoStack() }
    var undoCount by remember { mutableIntStateOf(0) }
    var confirmHomeReset by rememberSaveable { mutableStateOf(false) }

    val colorSwatches = remember {
        listOf(
            Color(0xFFFFD36F), Color(0xFF75D8FF), Color(0xFFC5A2FF), Color(0xFF72DDAA),
            Color(0xFFFF9288), Color(0xFFFF6EAA), Color(0xFF8FA8FF), Color(0xFF65D6C4),
            Color(0xFFFFB86B), Color(0xFFE6EDF7)
        )
    }
    val fontOptions = listOf("Varsayılan", "Sans", "Serif", "Mono", "El yazısı")
    val fontFamilies = listOf(FontFamily.Default, FontFamily.SansSerif, FontFamily.Serif, FontFamily.Monospace, FontFamily.Cursive)
    val frame = remember(revision) { TopMenuFramePrefs.get(context) }
    val shelfApp = target.shelfKey?.takeUnless { it == "continue" || it == "widgets" }
        ?.let { key -> remember(key, revision) { ShelfTitleAppearancePrefs.get(context, key) } }

    fun pushUndo(label: String, undo: () -> Unit) {
        undoStack.push(label, undo)
        undoCount = undoStack.size
        revision++
    }

    fun resetAllHomeAppearance() {
        sections.reset()
        TopMenuFramePrefs.reset(context)
        FocusAppearanceState.reset(context)
        dockPrefs.edit().clear().apply()
        HayalSettingsCatalog.shelfLabels.filterNot { it.first in setOf("continue", "widgets") }.forEach { (k, _) -> ShelfTitleAppearancePrefs.reset(context, k) }
        ContinueShelfPrefs.reset(context)
        HayalSettingsCatalog.topIconLabels.forEach { (k, _) -> TopIconAppearancePrefs.reset(context, HayalSettingsCatalog.appearanceKeyForTopIcon(k)) }
        listOf("nav_a_klar", "wifi", "sound", "notifications").forEach { TopIconAppearancePrefs.reset(context, it) }
        c.setBool("wContinue", c.wContinue, true)
        c.setBool("wDock", c.wDock, true)
        TopNavButtonPrefs.keys.forEach { TopNavButtonPrefs.setVisible(context, it, true) }
        TopMenuButtonPrefs.keys.forEach { TopMenuButtonPrefs.setVisible(context, it, true) }
        listOf("weather", "prayer", "clock").forEach { c.setWidgetEnabled(it, true) }
        undoStack.clear()
        undoCount = 0
        revision++
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("unified_home_editor")
        CompositionLocalProvider(LocalFocusSection provides "unified_home_editor") {
            Column(
                Modifier.fillMaxWidth(.94f).widthIn(max = 780.dp).heightIn(max = 600.dp)
                    .background(homePanel(theme), RoundedCornerShape(18.dp))
                    .border(1.dp, theme.border1, RoundedCornerShape(18.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("ANA EKRANI DÜZENLE • ${visibleTabs.size} KATEGORİ", color = homeInk(theme), fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Text("Hedef: ${target.label} • Tema: ${theme.title} • Ayarlar Merkezi ile birebir senkron", color = homeMuted(theme), fontSize = 10.sp)
                    }
                    if (undoCount > 0) {
                        FocusBox(Modifier.height(34.dp), RoundedCornerShape(8.dp), onClick = {
                            val label = undoStack.popAndUndo()
                            undoCount = undoStack.size
                            revision++
                            if (label != null) Toast.makeText(context, "Geri alındı: $label", Toast.LENGTH_SHORT).show()
                        }) { focused ->
                            Row(
                                Modifier.fillMaxHeight().background(theme.hues.a.copy(alpha = if (focused) .34f else .16f), RoundedCornerShape(8.dp))
                                    .border(1.dp, theme.hues.a, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Geri al ($undoCount)", color = homeInk(theme), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Component selector strip
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    editorComponentTargets.forEach { comp ->
                        val selected = comp.id == target.id
                        FocusBox(Modifier.height(42.dp), RoundedCornerShape(8.dp), selected = selected, onClick = { selectedTargetId = comp.id }) { focused ->
                            Box(
                                Modifier.fillMaxHeight().clip(RoundedCornerShape(8.dp))
                                    .background(if (selected || focused) theme.hues.a.copy(alpha = .28f) else Color.White.copy(alpha = .06f))
                                    .border(1.dp, if (selected || focused) theme.hues.c else theme.border1, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(comp.label, color = homeInk(theme), fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }

                // Live miniature component preview reflecting current prefs
                val previewBorder = when {
                    target.id == "top" && frame.outline -> colorSwatches.getOrElse((frame.outlineColor - 1).coerceAtLeast(0)) { theme.hues.c }
                    shelfApp?.outline == true -> colorSwatches.getOrElse(shelfApp.accent.coerceAtLeast(0)) { theme.hues.c }
                    dockPrefs.getBoolean("showBorder", true) -> theme.hues.c
                    else -> Color.Transparent
                }
                val previewRadius = when {
                    target.id == "top" -> (frame.radius * 4 + 4).dp
                    shelfApp != null -> (shelfApp.radius * 4 + 6).dp
                    else -> 12.dp
                }
                val previewBg = when {
                    target.id == "top" && frame.background -> colorSwatches.getOrElse((frame.backgroundColor - 1).coerceAtLeast(0)) { theme.hues.a }.copy(alpha = 0.22f + frame.opacity * 0.1f)
                    shelfApp?.background == true -> colorSwatches.getOrElse(shelfApp.accent.coerceAtLeast(0)) { theme.hues.a }.copy(alpha = 0.14f + shelfApp.opacity * 0.08f)
                    else -> theme.hues.a.copy(alpha = dockPrefs.getFloat("backgroundAlpha", 0.72f) * 0.35f)
                }
                val previewFont = shelfApp?.let { fontFamilies[it.fontFamily.coerceIn(0, 4)] } ?: FontFamily.Default
                val previewShape = RoundedCornerShape(previewRadius)
                val previewAccent = shelfApp?.let { colorSwatches.getOrElse(it.accent.coerceAtLeast(0)) { theme.hues.a } } ?: theme.hues.a
                Column(
                    Modifier.fillMaxWidth().clip(previewShape).background(previewBg)
                        .border(if (previewBorder == Color.Transparent) 0.dp else 1.5.dp, previewBorder, previewShape)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("CANLI ÖNİZLEME • ${target.label}", color = homeInk(theme), fontFamily = previewFont, fontSize = if (c.bigText.value) 12.sp else 10.sp, fontWeight = FontWeight.Bold)
                        Text("Şeffaflık: ${listOf("Düşük", "Orta", "Yüksek")[c.glass.intValue.coerceIn(0, 2)]} • ${visibleTabs.size} sekme", color = homeMuted(theme), fontSize = 9.sp)
                    }
                    when {
                        target.id == "top" -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf("Ana", "Player", "Book", "Cast", "Ara").forEach { itemLabel ->
                                Box(
                                    Modifier.clip(RoundedCornerShape((frame.radius * 2 + 4).dp))
                                        .background(previewAccent.copy(alpha = if (frame.background) 0.30f else 0.10f))
                                        .border(if (frame.outline) 1.dp else 0.dp, if (frame.outline) previewBorder else Color.Transparent, RoundedCornerShape((frame.radius * 2 + 4).dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) { Text(itemLabel, color = homeInk(theme), fontSize = 9.sp) }
                            }
                            Spacer(Modifier.weight(1f))
                            Text("12:45", color = homeInk(theme), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        target.id == "dock" -> {
                            val showRing = dockPrefs.getBoolean("showIconRing", true)
                            val showLabels = dockPrefs.getBoolean("showLabels", false)
                            val tileDp = (22f * dockPrefs.getFloat("iconScale", 1f).coerceIn(0.65f, 1.4f)).dp
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                                listOf("TV", "Film", "Dizi", "Ayar").forEach { itemLabel ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            Modifier.size(tileDp).clip(RoundedCornerShape(if (showRing) 8.dp else 4.dp))
                                                .background(if (showRing) theme.hues.a.copy(alpha = .32f) else Color.Transparent)
                                                .border(if (showRing) 1.dp else 0.dp, if (showRing) theme.hues.c else Color.Transparent, RoundedCornerShape(if (showRing) 8.dp else 4.dp)),
                                            contentAlignment = Alignment.Center
                                        ) { Text(itemLabel.take(1), color = homeInk(theme), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                                        if (showLabels) Text(itemLabel, color = homeMuted(theme), fontSize = 8.sp)
                                    }
                                }
                            }
                        }
                        shelfApp != null -> {
                            val miniW = (34 + shelfApp.cardWidth * 8).dp
                            val miniH = (20 + shelfApp.cardHeight * 4).dp
                            val miniRadius = RoundedCornerShape((shelfApp.cardRadius * 3 + 3).dp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(target.label, color = previewAccent, fontFamily = previewFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(max = 90.dp))
                                repeat(4) { idx ->
                                    Box(
                                        Modifier.width(miniW).height(miniH).clip(miniRadius)
                                            .background(previewAccent.copy(alpha = 0.18f + idx * 0.05f))
                                            .border(if (shelfApp.cardOutline) 1.dp else 0.dp, if (shelfApp.cardOutline) previewAccent else Color.Transparent, miniRadius)
                                    )
                                }
                            }
                        }
                        target.id == "poster" -> Box(
                            Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp))
                                .background(theme.hues.a.copy(alpha = 0.25f)).padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) { Text("Öne Çıkan Afiş Alanı • ${theme.title}", color = homeInk(theme), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        else -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Üst", "Afiş", "Raflar", "Dock").forEach { part ->
                                Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(5.dp)).background(theme.hues.a.copy(alpha = .20f)), contentAlignment = Alignment.Center) {
                                    Text(part, color = homeInk(theme), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }

                // 14 capability-filtered tabs
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    visibleTabs.forEach { (idx, label) ->
                        val selected = activeTab == idx
                        FocusBox(Modifier.height(42.dp), RoundedCornerShape(9.dp), selected = selected, onClick = { activeTab = idx }) { focused ->
                            Box(
                                Modifier.fillMaxHeight().clip(RoundedCornerShape(9.dp))
                                    .background(theme.hues.a.copy(alpha = if (focused) .34f else if (selected) .22f else .07f))
                                    .border(if (selected || focused) 1.5.dp else 1.dp, if (selected || focused) theme.hues.c else theme.border1, RoundedCornerShape(9.dp))
                                    .padding(horizontal = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = homeInk(theme), fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }

                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberHayalScrollState("unified_home_editor_${target.id}_tab_$activeTab")),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val detailRows = if (target.id == "top" && activeTab in 1..8) {
                        HayalSettingsCatalog.topMenuAndIconRows(context, ::pushUndo)
                            .filter { SettingsAppearanceScopes.editorTab(it.title) == activeTab }
                    } else if (target.shelfKey != null && target.id != "widgets" && activeTab in 1..8) {
                        HayalSettingsCatalog.shelvesAndCardRows(context, theme.id, ::pushUndo)
                            .filter {
                                SettingsAppearanceScopes.matches(HayalSettingsCatalog.TAB_SHELVES_CARDS, target.id, it.title) &&
                                    SettingsAppearanceScopes.editorTab(it.title) == activeTab
                            }
                    } else emptyList()
                    // Scoped controls come from exactly the same preference-backed catalog as SettingsPage.
                    if (detailRows.isNotEmpty() || (target.shelfKey != null && target.id != "widgets" && activeTab in 1..8) ||
                        (target.id == "top" && activeTab in 1..8)) {
                        Text("${target.label.uppercase(java.util.Locale.forLanguageTag("tr"))} • ${visibleTabs.firstOrNull { it.first == activeTab }?.second.orEmpty()}",
                            color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (activeTab == 1) {
                            val key = target.id
                            val previous = sections.sizePercent(key)
                            EditorToggleRow(theme, "Bölüm boyutu", "%$previous", true) {
                                val delta = if (previous >= 120) -40 else 10
                                sections.resize(key, delta)
                                pushUndo("Bölüm boyutu") { sections.resize(key, previous - sections.sizePercent(key)) }
                            }
                        }
                        if (activeTab == 2 && target.shelfKey != null && target.id != "continue") {
                            val order = sections.shelfOrder()
                            val index = order.indexOf(target.shelfKey)
                            if (index >= 0 && order.size > 1) {
                                EditorToggleRow(theme, "Raf sırası", "${index + 1}/${order.size}", true) {
                                    sections.moveShelf(target.shelfKey, (index + 1) % order.size - index)
                                    pushUndo("Raf sırası") { sections.setShelfOrder(order) }
                                }
                            }
                        }
                        detailRows.forEach { row ->
                            EditorToggleRow(theme, row.title, row.value, row.value != "Kapalı", row.onClick)
                        }
                    } else when (activeTab) {
                        0 -> { // Genel
                            Text("BÖLÜM GÖRÜNÜRLÜĞÜ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            HayalSettingsCatalog.homeSectionLabels.filter { target.id == "all" || it.first == target.id }.forEach { (key, label) ->
                                val visible = sections.visible(key) && when (key) { "continue" -> c.wContinue.value; "dock" -> c.wDock.value; else -> true }
                                EditorToggleRow(theme, label, if (visible) "GÖRÜNÜR" else "EKLE", visible) {
                                    pushUndo(label) {
                                        sections.set(key, visible)
                                        if (key == "continue") c.setBool("wContinue", c.wContinue, visible)
                                        if (key == "dock") c.setBool("wDock", c.wDock, visible)
                                    }
                                    sections.set(key, !visible)
                                    if (key == "continue") c.setBool("wContinue", c.wContinue, !visible)
                                    if (key == "dock") c.setBool("wDock", c.wDock, !visible)
                                }
                            }
                        }
                        1 -> { // Boyut
                            Text("BÖLÜM BOYUTLARI (%80–%120)", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            HayalSettingsCatalog.sizedSectionLabels.filter { target.id == "all" || it.first == target.id }.forEach { (key, label) ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(label, color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    FocusBox(Modifier.minimumInteractiveComponentSize().width(40.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                        val before = sections.sizePercent(key)
                                        if (before > 80) {
                                            sections.resize(key, -10)
                                            pushUndo(label) { sections.resize(key, before - sections.sizePercent(key)) }
                                        }
                                    }) { focused -> Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("−", color = homeInk(theme), fontSize = 18.sp) } }
                                    Text("%" + sections.sizePercent(key), color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.width(46.dp), textAlign = TextAlign.Center)
                                    FocusBox(Modifier.minimumInteractiveComponentSize().width(40.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                        val before = sections.sizePercent(key)
                                        if (before < 120) {
                                            sections.resize(key, 10)
                                            pushUndo(label) { sections.resize(key, before - sections.sizePercent(key)) }
                                        }
                                    }) { focused -> Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("+", color = homeInk(theme), fontSize = 18.sp) } }
                                }
                            }
                            target.shelfKey?.let { sk ->
                                val sa = shelfApp ?: return@let
                                EditorToggleRow(theme, "${target.label} kart genişliği", "${sa.cardWidth + 1}/5", true) {
                                    pushUndo("Kart genişliği") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(cardWidth = (sa.cardWidth + 1) % 5))
                                }
                                EditorToggleRow(theme, "${target.label} kart yüksekliği", "${sa.cardHeight + 1}/5", true) {
                                    pushUndo("Kart yüksekliği") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(cardHeight = (sa.cardHeight + 1) % 5))
                                }
                            }
                            if (target.id == "all" || target.id == "dock") {
                                EditorToggleRow(theme, "Dock simge aralığı", "${dockPrefs.getInt("itemGap", 4)} dp", true) {
                                    val old = dockPrefs.getInt("itemGap", 4)
                                    dockPrefs.edit().putInt("itemGap", if (old >= 16) 0 else old + 4).apply()
                                    pushUndo("Dock simge aralığı") { dockPrefs.edit().putInt("itemGap", old).apply() }
                                }
                                EditorToggleRow(theme, "Dock simge boyutu", "${(dockPrefs.getFloat("iconScale", 1f) * 100).toInt()}%", true) {
                                    val v = dockPrefs.getFloat("iconScale", 1f)
                                    pushUndo("Dock simge boyutu") { dockPrefs.edit().putFloat("iconScale", v).apply() }
                                    dockPrefs.edit().putFloat("iconScale", if (v >= 1.95f) .65f else (v + .15f).coerceAtMost(2f)).apply()
                                }
                            }
                        }
                        2 -> { // Konum ve yerleşim
                            Text("RAF SIRALAMASI VE YERLEŞİM", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            val labels = HayalSettingsCatalog.shelfLabels.toMap()
                            sections.shelfOrder().forEachIndexed { index, key ->
                                key(key) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("${index + 1}. ${labels[key] ?: key}", color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        run {
                                            FocusBox(Modifier.minimumInteractiveComponentSize().width(44.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                                if (index > 0) {
                                                    val before = sections.shelfOrder()
                                                    sections.moveShelf(key, -1)
                                                    pushUndo("${labels[key] ?: key} sırası") { sections.setShelfOrder(before) }
                                                }
                                            }) { focused ->
                                                Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("↑", color = homeInk(theme), fontSize = 18.sp) }
                                            }
                                            FocusBox(Modifier.minimumInteractiveComponentSize().width(44.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                                if (index < sections.shelfOrder().lastIndex) {
                                                    val before = sections.shelfOrder()
                                                    sections.moveShelf(key, 1)
                                                    pushUndo("${labels[key] ?: key} sırası") { sections.setShelfOrder(before) }
                                                }
                                            }) { focused ->
                                                Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("↓", color = homeInk(theme), fontSize = 18.sp) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        3 -> { // Renkler (with visual swatches)
                            Text("RENK PALETİ (CANLI ÖNİZLEMELİ)", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                colorSwatches.forEachIndexed { idx, col ->
                                    FocusBox(Modifier.minimumInteractiveComponentSize().size(36.dp), CircleShape, onClick = {
                                        if (target.id == "dock") {
                                            val previous = dockPrefs.getInt("customBackgroundColor", -1)
                                            dockPrefs.edit().putInt("customBackgroundColor", idx).apply()
                                            pushUndo("Dock zemin rengi") { dockPrefs.edit().putInt("customBackgroundColor", previous).apply() }
                                        } else {
                                            pushUndo("Üst menü rengi") { TopMenuFramePrefs.set(context, frame) }
                                            TopMenuFramePrefs.set(context, frame.copy(backgroundColor = idx + 1, outlineColor = idx + 1))
                                        }
                                    }) { focused ->
                                        Box(Modifier.fillMaxSize().clip(CircleShape).background(col).border(if (focused) 2.5.dp else 1.dp, if (focused) Color.White else Color.Black.copy(.4f), CircleShape))
                                    }
                                }
                            }
                            if (target.id == "all" || target.id == "dock") {
                                val dockStyles = listOf("Tema varsayılanı", "Cam", "Neon", "Minimal", "macOS Dock", "Aurora", "Gece", "Kontur", "Prizma", "Gece Camı", "Titanyum")
                                val curStyle = dockPrefs.getInt("visualStyle", 0).coerceIn(0, 10)
                                EditorToggleRow(theme, "Dock görünüm stili", dockStyles[curStyle], true) {
                                    pushUndo("Dock stili") { dockPrefs.edit().putInt("visualStyle", curStyle).apply() }
                                    dockPrefs.edit().putInt("visualStyle", (curStyle + 1) % 11).apply()
                                }
                            }
                            if (target.id == "dock") HayalSettingsCatalog.dockDetailedRows(context, ::pushUndo)
                                .filter { it.title.contains("rengi") }.forEach { row ->
                                    EditorToggleRow(theme, row.title, row.value, true, row.onClick)
                                }
                            if (target.id == "all") EditorToggleRow(theme, "Tema galerisi", theme.title, true) { onDismiss(); ui.go("theme_install") }
                            if (target.id == "all") EditorToggleRow(theme, "Arayüz yoğunluğu", listOf("Kompakt", "Dengeli", "Geniş")[c.interfaceScale.intValue.coerceIn(0, 2)], true) {
                                val prev = c.interfaceScale.intValue
                                pushUndo("Yoğunluk") { c.setInt("interfaceScale", c.interfaceScale, prev) }; c.cycle("interfaceScale", c.interfaceScale, 3)
                            }
                        }
                        4 -> { // Arka plan
                            val glassNames = listOf("Düşük", "Orta", "Yüksek")
                            Text("ARKA PLAN VE YÜZEY", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (target.id == "all") EditorToggleRow(theme, "Panel şeffaflığı", glassNames[c.glass.intValue.coerceIn(0, 2)], true) {
                                val prev = c.glass.intValue
                                pushUndo("Panel şeffaflığı") { c.setInt("glass", c.glass, prev) }; c.cycle("glass", c.glass, 3)
                            }
                            if (target.id == "all" || target.id == "top") {
                                EditorToggleRow(theme, "Üst menü zemini", if (frame.background) "Açık" else "Kapalı", frame.background) {
                                    pushUndo("Üst menü zemini") { TopMenuFramePrefs.set(context, frame) }
                                    TopMenuFramePrefs.set(context, frame.copy(background = !frame.background))
                                }
                            }
                            if (target.id == "all" || target.id == "dock") {
                                val alphaPct = (dockPrefs.getFloat("backgroundAlpha", .72f) * 100).toInt()
                                EditorToggleRow(theme, "Dock arka plan saydamlığı", "$alphaPct%", true) {
                                    val prev = dockPrefs.getFloat("backgroundAlpha", .72f)
                                    pushUndo("Dock saydamlığı") { dockPrefs.edit().putFloat("backgroundAlpha", prev).apply() }
                                    dockPrefs.edit().putFloat("backgroundAlpha", if (prev >= .95f) 0f else (prev + .2f).coerceAtMost(1f)).apply()
                                }
                            }
                            if (target.id == "dock") {
                                EditorToggleRow(theme, "Dock yüzeyi ayrıntıları", "Düzenle", true) { appearanceTarget = "dock.container" to "Dock yüzeyi" }
                            } else {
                                EditorToggleRow(theme, "Detaylı arka plan görünümü", "Aç", true) { appearanceTarget = "background.main" to "Ana sayfa arka planı" }
                                EditorToggleRow(theme, "Duvar kâğıdı merkezi", "Aç", true) { onDismiss(); ui.go("wallpaper") }
                            }
                        }
                        5 -> { // İkonlar
                            Text("İKONLAR VE ÜST MENÜ ÖĞELERİ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            val showRing = dockPrefs.getBoolean("showIconRing", true)
                            EditorToggleRow(theme, "Dock ikon çerçevesi", if (showRing) "Açık" else "Kapalı", showRing) {
                                pushUndo("Dock ikon halkası") { dockPrefs.edit().putBoolean("showIconRing", showRing).apply() }
                                dockPrefs.edit().putBoolean("showIconRing", !showRing).apply()
                            }
                            if (target.id == "dock" || target.id == "all") {
                                val shapes = listOf("Varsayılan", "Daire", "Kesik köşe", "Kare", "Yumuşak kare")
                                val old = dockPrefs.getInt("iconShape", 0).coerceIn(0, 4)
                                EditorToggleRow(theme, "Dock simge şekli", shapes[old], true) {
                                    dockPrefs.edit().putInt("iconShape", (old + 1) % shapes.size).apply()
                                    pushUndo("Dock simge şekli") { dockPrefs.edit().putInt("iconShape", old).apply() }
                                }
                                val allButton = dockPrefs.getBoolean("showAllButton", true)
                                EditorToggleRow(theme, "Tüm uygulamalar düğmesi", if (allButton) "Açık" else "Kapalı", allButton) {
                                    dockPrefs.edit().putBoolean("showAllButton", !allButton).apply()
                                    pushUndo("Dock Tümü düğmesi") { dockPrefs.edit().putBoolean("showAllButton", allButton).apply() }
                                }
                            }
                            if (target.id == "all") HayalSettingsCatalog.topIconLabels.forEach { (key, label) ->
                                val isNav = key in TopNavButtonPrefs.keys
                                val visible = if (isNav) TopNavButtonPrefs.visible(context, key) else TopMenuButtonPrefs.visible(context, key)
                                EditorToggleRow(theme, label, if (visible) "GÖRÜNÜR" else "EKLE", visible) {
                                    pushUndo("$label görünürlüğü") {
                                        if (isNav) TopNavButtonPrefs.setVisible(context, key, visible) else TopMenuButtonPrefs.setVisible(context, key, visible)
                                    }
                                    if (isNav) TopNavButtonPrefs.setVisible(context, key, !visible) else TopMenuButtonPrefs.setVisible(context, key, !visible)
                                }
                            }
                            EditorToggleRow(theme, "Icon Studio", "Aç", true) { onDismiss(); ui.go("icons") }
                        }
                        6 -> { // Yazılar ve fontlar (with live font previews)
                            Text("YAZI BOYUTU VE FONT AİLELERİ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (target.id == "all") EditorToggleRow(theme, "Büyük yazı boyutu", if (c.bigText.value) "Büyük" else "Standart", c.bigText.value) {
                                val prev = c.bigText.value
                                pushUndo("Yazı boyutu") { c.setBool("bigText", c.bigText, prev) }; c.flip("bigText", c.bigText)
                            }
                            val showLabels = dockPrefs.getBoolean("showLabels", false)
                            EditorToggleRow(theme, "Dock uygulama adları", if (showLabels) "Açık" else "Kapalı", showLabels) {
                                pushUndo("Dock adları") { dockPrefs.edit().putBoolean("showLabels", showLabels).apply() }
                                dockPrefs.edit().putBoolean("showLabels", !showLabels).apply()
                            }
                            if (target.id == "dock") HayalSettingsCatalog.dockDetailedRows(context, ::pushUndo)
                                .filter { it.title.contains("etiket") }.forEach { row ->
                                    EditorToggleRow(theme, row.title, row.value, true, row.onClick)
                                }
                            target.shelfKey?.let { sk ->
                                val sa = shelfApp ?: return@let
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    fontOptions.forEachIndexed { idx, fname ->
                                        val selected = sa.fontFamily == idx
                                        FocusBox(Modifier.height(34.dp), RoundedCornerShape(8.dp), selected = selected, onClick = {
                                            pushUndo("Yazı tipi") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                            ShelfTitleAppearancePrefs.set(context, sk, sa.copy(fontFamily = idx))
                                        }) { focused ->
                                            Box(Modifier.fillMaxHeight().background(theme.hues.a.copy(alpha = if (focused || selected) .26f else .08f)).border(1.dp, if (selected || focused) theme.hues.c else theme.border1, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                                                Text(fname, color = homeInk(theme), fontFamily = fontFamilies[idx], fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                                EditorToggleRow(theme, "${target.label} kategori noktaları", if (sa.showCategoryDots) "Açık" else "Kapalı", sa.showCategoryDots) {
                                    pushUndo("Kategori noktaları") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(showCategoryDots = !sa.showCategoryDots))
                                }
                                EditorToggleRow(theme, "${target.label} başlık yazı rengi", "${sa.titleTextColor + 1}/10", true) {
                                    pushUndo("Başlık rengi") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(titleTextColor = (sa.titleTextColor + 1) % 10))
                                }
                            }
                        }
                        7 -> { // Çerçeve
                            Text("ÇERÇEVE VE KÖŞE BİÇİMİ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (target.id == "all") EditorToggleRow(theme, "Üst menü çerçevesi", if (frame.outline) "Açık" else "Kapalı", frame.outline) {
                                pushUndo("Üst menü çerçevesi") { TopMenuFramePrefs.set(context, frame) }
                                TopMenuFramePrefs.set(context, frame.copy(outline = !frame.outline))
                            }
                            if (target.id == "all") EditorToggleRow(theme, "Üst menü köşe yarıçapı", "${frame.radius + 1}/5", true) {
                                pushUndo("Üst menü köşesi") { TopMenuFramePrefs.set(context, frame) }
                                TopMenuFramePrefs.set(context, frame.copy(radius = (frame.radius + 1) % 5))
                            }
                            val dockBorder = dockPrefs.getBoolean("showBorder", true)
                            EditorToggleRow(theme, "Dock kenarlığı", if (dockBorder) "Açık" else "Kapalı", dockBorder) {
                                pushUndo("Dock kenarlığı") { dockPrefs.edit().putBoolean("showBorder", dockBorder).apply() }
                                dockPrefs.edit().putBoolean("showBorder", !dockBorder).apply()
                            }
                            if (target.id == "all" || target.id == "dock") {
                                val round = dockPrefs.getInt("roundness", -1)
                                EditorToggleRow(theme, "Dock köşe yuvarlaklığı", if (round < 0) "Otomatik" else "$round dp", true) {
                                    val opts = listOf(-1, 8, 14, 20, 28, 36, 44)
                                    val next = opts[(opts.indexOf(round).coerceAtLeast(0) + 1) % opts.size]
                                    pushUndo("Dock köşesi") { dockPrefs.edit().putInt("roundness", round).apply() }
                                    dockPrefs.edit().putInt("roundness", next).apply()
                                }
                            }
                            if (target.id == "dock") HayalSettingsCatalog.dockDetailedRows(context, ::pushUndo)
                                .filter { it.title.contains("çerçeve") }.forEach { row ->
                                    EditorToggleRow(theme, row.title, row.value, true, row.onClick)
                                }
                            target.shelfKey?.let { sk ->
                                val sa = shelfApp ?: return@let
                                EditorToggleRow(theme, "${target.label} başlık çerçevesi", if (sa.outline) "Açık" else "Kapalı", sa.outline) {
                                    pushUndo("Başlık çerçevesi") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(outline = !sa.outline))
                                }
                                EditorToggleRow(theme, "${target.label} kart çerçevesi", if (sa.cardOutline) "Açık" else "Kapalı", sa.cardOutline) {
                                    pushUndo("Kart çerçevesi") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(cardOutline = !sa.cardOutline))
                                }
                                EditorToggleRow(theme, "${target.label} kart köşesi", "${sa.cardRadius + 1}/5", true) {
                                    pushUndo("Kart köşesi") { ShelfTitleAppearancePrefs.set(context, sk, sa) }
                                    ShelfTitleAppearancePrefs.set(context, sk, sa.copy(cardRadius = (sa.cardRadius + 1) % 5))
                                }
                            }
                        }
                        8 -> { // Gölge ve ışık
                            Text("GÖLGE, PARLAMA VE DERİNLİK", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Üst menü gölgesi", if (frame.shadow) "Açık" else "Kapalı", frame.shadow) {
                                pushUndo("Üst menü gölgesi") { TopMenuFramePrefs.set(context, frame) }
                                TopMenuFramePrefs.set(context, frame.copy(shadow = !frame.shadow))
                            }
                            EditorToggleRow(theme, "Üst menü parlaması", if (frame.glow) "Açık" else "Kapalı", frame.glow) {
                                pushUndo("Üst menü parlaması") { TopMenuFramePrefs.set(context, frame) }
                                TopMenuFramePrefs.set(context, frame.copy(glow = !frame.glow))
                            }
                            EditorToggleRow(theme, "Dock / Öğe gölge ve ışık (detaylı)", "Düzenle", true) {
                                appearanceTarget = (if (target.id == "top") "top.clock" else "dock.container") to target.label
                            }
                        }
                        9 -> { // Animasyon
                            val motionNames = listOf("Yavaş", "Dengeli", "Canlı")
                            Text("ANİMASYON VE HAREKET", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Arayüz animasyonları", if (c.anim.value) "Açık" else "Kapalı", c.anim.value) {
                                val prev = c.anim.value
                                pushUndo("Animasyonlar") { c.setBool("anim", c.anim, prev) }; c.flip("anim", c.anim)
                            }
                            EditorToggleRow(theme, "Arka plan hareket hızı", motionNames[c.motionSpeed.intValue.coerceIn(0, 2)], true) {
                                val prev = c.motionSpeed.intValue
                                pushUndo("Hareket hızı") { c.setInt("motionSpeed", c.motionSpeed, prev) }; c.cycle("motionSpeed", c.motionSpeed, 3)
                            }
                        }
                        10 -> { // Kumanda odağı
                            val focusStyles = listOf("İnce çerçeve", "Yumuşak dolgu", "Alt vurgu")
                            val focusScales = listOf("Büyüme yok", "Çok hafif", "Hafif")
                            val focusSpeeds = listOf("Hızlı", "Dengeli", "Yumuşak")
                            val focusColors = listOf("Tema rengi", "Beyaz", "Buz mavisi", "Altın", "Mor", "Yeşil")
                            Text("KUMANDA ODAK GÖRÜNÜMÜ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (target.id == "dock") {
                                val old = dockPrefs.getFloat("focusScale", 1.10f)
                                val options = listOf(1f, 1.05f, 1.10f, 1.15f, 1.20f, 1.25f, 1.30f)
                                val index = options.indexOfFirst { kotlin.math.abs(it - old) < .01f }.coerceAtLeast(0)
                                EditorToggleRow(theme, "Dock seçili simge ölçeği", "${(old * 100).toInt()}%", true) {
                                    dockPrefs.edit().putFloat("focusScale", options[(index + 1) % options.size]).apply()
                                    pushUndo("Dock odak ölçeği") { dockPrefs.edit().putFloat("focusScale", old).apply() }
                                }
                            } else {
                            val fStyle = focusPrefs.getInt("style", 0).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak vurgu biçimi", focusStyles[fStyle], true) {
                                pushUndo("Odak biçimi") { FocusAppearanceState.set(context, "style", fStyle) }
                                FocusAppearanceState.set(context, "style", (fStyle + 1) % 3)
                            }
                            val fColor = focusPrefs.getInt("color", 0).coerceIn(0, 5)
                            EditorToggleRow(theme, "Odak rengi", focusColors[fColor], true) {
                                pushUndo("Odak rengi") { FocusAppearanceState.set(context, "color", fColor) }
                                FocusAppearanceState.set(context, "color", (fColor + 1) % 6)
                            }
                            val fScale = focusPrefs.getInt("scale", 1).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak büyüme oranı", focusScales[fScale], true) {
                                pushUndo("Odak ölçeği") { FocusAppearanceState.set(context, "scale", fScale) }
                                FocusAppearanceState.set(context, "scale", (fScale + 1) % 3)
                            }
                            val fSpeed = focusPrefs.getInt("speed", 1).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak geçiş hızı", focusSpeeds[fSpeed], true) {
                                pushUndo("Odak hızı") { FocusAppearanceState.set(context, "speed", fSpeed) }
                                FocusAppearanceState.set(context, "speed", (fSpeed + 1) % 3)
                            }
                            }
                        }
                        11 -> { // İçerik ve kaynaklar
                            val dockSource = dockPrefs.getString("source", "smart") ?: "smart"
                            Text("İÇERİK VE KAYNAK AYARLARI", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Dock uygulama kaynağı", dockSource, true) {
                                val modes = listOf("smart", "favorites", "recent", "popular", "all")
                                val next = modes[(modes.indexOf(dockSource).coerceAtLeast(0) + 1) % modes.size]
                                pushUndo("Dock kaynağı") { dockPrefs.edit().putString("source", dockSource).apply() }
                                dockPrefs.edit().putString("source", next).apply()
                            }
                            EditorToggleRow(theme, "Dock uygulama sınırı", "${dockPrefs.getInt("maxItems", 9)} uygulama", true) {
                                val limits = listOf(4, 6, 8, 9, 10, 12, 16)
                                val cur = dockPrefs.getInt("maxItems", 9)
                                val next = limits[(limits.indexOf(cur).coerceAtLeast(0) + 1) % limits.size]
                                pushUndo("Dock sınırı") { dockPrefs.edit().putInt("maxItems", cur).apply() }
                                dockPrefs.edit().putInt("maxItems", next).apply()
                            }
                            EditorToggleRow(theme, "Ayarlar • Ana ekran kaynakları", "Aç", true) { onDismiss(); ui.go("settings") }
                        }
                        12 -> { // Hazır tasarımlar
                            Text("HAZIR SAHNE TASARIMLARI", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(
                                "default" to "Varsayılan sahne", "cinema" to "Sinema sahnesi", "game" to "Oyun sahnesi",
                                "night" to "Gece sahnesi", "minimal" to "Minimal sahne", "saver" to "Tasarruf sahnesi",
                                "family" to "Aile sahnesi", "focus" to "Odak sahnesi", "reading" to "Okuma sahnesi", "presentation" to "Sunum sahnesi"
                            ).forEach { (presetKey, label) ->
                                EditorToggleRow(theme, label, "Uygula", false) {
                                    c.applyPreset(presetKey)
                                    Toast.makeText(context, "$label uygulandı.", Toast.LENGTH_SHORT).show()
                                    revision++
                                }
                            }
                        }
                        else -> { // Yönetim ve sıfırlama
                            Text("DÜZENLEME VE SIFIRLAMA", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Widget Stüdyosu", "Aç", true) { onDismiss(); ui.go("studio") }
                            EditorToggleRow(theme, "Icon Studio", "Aç", true) { onDismiss(); ui.go("icons") }
                            EditorToggleRow(theme, "Ayarlar Merkezi", "Aç", true) { onDismiss(); ui.go("settings") }
                            EditorToggleRow(theme, "İzinler ve Sistem Erişimleri", "Aç", true) { onDismiss(); ui.go("permissions") }
                            EditorToggleRow(theme, "Tüm ana ekranı varsayılana döndür", "Sıfırla", false) {
                                confirmHomeReset = true
                            }
                        }
                    }
                }

                if (revision < 0) Spacer(Modifier.size(0.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassButton("Sıfırla", Icons.Rounded.Refresh, Modifier.weight(1f)) { confirmHomeReset = true }
                    GlassButton("Ayarlar", Icons.Rounded.Settings, Modifier.weight(1f)) { onDismiss(); ui.go("settings") }
                    GlassButton("Tamam", Icons.Rounded.CheckCircle, Modifier.weight(1f), onClick = onDismiss)
                }
            }
        }
    }

    if (confirmHomeReset) {
        HayalDialogFocusGuard("unified_home_reset")
        AlertDialog(onDismissRequest = { confirmHomeReset = false },
            title = { Text("Ana ekran görünümü sıfırlansın mı?") },
            text = { Text("Tüm ana ekranın düzeni, üst menü, dock ve raf görünüm tercihleri varsayılana döner. Kişisel uygulamalar, favoriler ve kaynaklar silinmez.") },
            confirmButton = { TextButton(onClick = {
                resetAllHomeAppearance()
                confirmHomeReset = false
                Toast.makeText(context, "Ana ekran düzeni varsayılana döndürüldü.", Toast.LENGTH_SHORT).show()
            }) { Text("Sıfırla") } },
            dismissButton = { TextButton(onClick = { confirmHomeReset = false }) { Text("Vazgeç") } })
    }
    appearanceTarget?.let { t ->
        ThemeElementAppearanceDialog(
            themeId = theme.id,
            elementId = t.first,
            title = t.second,
            onDismiss = { appearanceTarget = null }
        )
    }
}

@Composable
private fun EditorToggleRow(
    theme: AppTheme,
    label: String,
    value: String,
    active: Boolean,
    onClick: () -> Unit
) {
    FocusBox(Modifier.minimumInteractiveComponentSize().fillMaxWidth().heightIn(min = 38.dp), RoundedCornerShape(9.dp), onClick = onClick) { focused ->
        Row(
            Modifier.fillMaxWidth().background(theme.hues.a.copy(alpha = if (focused) .22f else .07f), RoundedCornerShape(9.dp))
                .padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(value, color = if (active) theme.hues.c else homeMuted(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

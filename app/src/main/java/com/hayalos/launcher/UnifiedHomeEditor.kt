package com.hayalos.launcher

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val editorTabs = listOf(
    "Genel",
    "Boyut ve yerleşim",
    "Renk ve stil",
    "İkon ve yazılar",
    "Efekt ve animasyon",
    "Hazır tasarımlar",
    "Yönetim"
)

@Composable
internal fun UnifiedHomeEditor(ui: UiCtx, theme: AppTheme, sections: UnifiedHomeSections, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val c = ui.cfg
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var appearanceTarget by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    val dockPrefs = remember(context) { context.getSharedPreferences("hayalos_dock_appearance", Context.MODE_PRIVATE) }
    val focusPrefs = remember(context) { context.getSharedPreferences("hayalos_remote_focus", Context.MODE_PRIVATE) }
    var revision by remember { mutableIntStateOf(0) }
    val undoStack = remember { SettingsUndoStack() }
    var undoCount by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("unified_home_editor")
        CompositionLocalProvider(LocalFocusSection provides "unified_home_editor") {
            Column(
                Modifier.fillMaxWidth(.92f).widthIn(max = 720.dp).heightIn(max = 560.dp)
                    .background(homePanel(theme), RoundedCornerShape(18.dp))
                    .border(1.dp, theme.border1, RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ANA EKRANI DÜZENLE", color = homeInk(theme), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("Seçili görünüm: ${theme.title} • Değişiklikler Ayarlar Merkezi ile senkron ve anında kaydedilir.", color = homeMuted(theme), fontSize = 11.sp)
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
                                Text("Geri al", color = homeInk(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Categorized tabs
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    editorTabs.forEachIndexed { idx, label ->
                        val selected = activeTab == idx
                        FocusBox(Modifier.height(34.dp), RoundedCornerShape(9.dp), selected = selected, onClick = { activeTab = idx }) { focused ->
                            Box(
                                Modifier.fillMaxHeight().clip(RoundedCornerShape(9.dp))
                                    .background(theme.hues.a.copy(alpha = if (focused) .34f else if (selected) .22f else .07f))
                                    .border(if (selected || focused) 1.5.dp else 1.dp, if (selected || focused) theme.hues.c else theme.border1, RoundedCornerShape(9.dp))
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = homeInk(theme), fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }

                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberHayalScrollState("unified_home_editor_tab_$activeTab")),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            Text("BÖLÜM GÖRÜNÜRLÜĞÜ", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(
                                "top" to "Üst menü", "poster" to "Büyük poster", "continue" to "İzlemeye devam et", "movies" to "Film İzle",
                                "series" to "Dizi İzle", "channels" to "TV İzle", "favorite_tv" to "Favori TV", "favorite_radio" to "Favori Radyo",
                                "radio" to "Radyo Dinle", "widgets" to "Ek widget rafı", "catalog_permission" to "İçerik erişimi hatırlatması", "dock" to "Dock"
                            ).forEach { (key, label) ->
                                val visible = sections.visible(key) && when (key) { "continue" -> c.wContinue.value; "dock" -> c.wDock.value; else -> true }
                                EditorToggleRow(theme, label, if (visible) "GÖRÜNÜR" else "EKLE", visible) {
                                    undoStack.push(label) {
                                        sections.set(key, visible)
                                        if (key == "continue") c.setBool("wContinue", c.wContinue, visible)
                                        if (key == "dock") c.setBool("wDock", c.wDock, visible)
                                    }
                                    undoCount = undoStack.size
                                    sections.set(key, !visible)
                                    if (key == "continue") c.setBool("wContinue", c.wContinue, !visible)
                                    if (key == "dock") c.setBool("wDock", c.wDock, !visible)
                                }
                            }
                        }
                        1 -> {
                            Text("BÖLÜM BOYUTLARI (%80–%120)", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(
                                "top" to "Üst menü yüksekliği", "poster" to "Büyük afiş boyutu",
                                "continue" to "İzlemeye devam et boyutu", "movies" to "Film rafı yüksekliği",
                                "series" to "Dizi rafı yüksekliği", "channels" to "Kanal rafı yüksekliği",
                                "favorite_tv" to "Favori TV rafı", "favorite_radio" to "Favori radyo rafı",
                                "radio" to "Radyo rafı", "dock" to "Dock boyutu"
                            ).forEach { (key, label) ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(label, color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    FocusBox(Modifier.minimumInteractiveComponentSize().width(40.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                        undoStack.push(label) { sections.resize(key, 10) }; undoCount = undoStack.size
                                        sections.resize(key, -10)
                                    }) { focused ->
                                        Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("−", color = homeInk(theme), fontSize = 18.sp) }
                                    }
                                    Text("%" + sections.sizePercent(key), color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.width(46.dp), textAlign = TextAlign.Center)
                                    FocusBox(Modifier.minimumInteractiveComponentSize().width(40.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = {
                                        undoStack.push(label) { sections.resize(key, -10) }; undoCount = undoStack.size
                                        sections.resize(key, 10)
                                    }) { focused ->
                                        Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("+", color = homeInk(theme), fontSize = 18.sp) }
                                    }
                                }
                            }
                            Text("RAF SIRALAMASI", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            val labels = mapOf(
                                "favorite_tv" to "Favori TV", "favorite_radio" to "Favori Radyo", "movies" to "Film İzle",
                                "series" to "Dizi İzle", "channels" to "TV İzle", "radio" to "Radyo Dinle", "widgets" to "Widget rafı"
                            )
                            sections.shelfOrder().forEachIndexed { index, key ->
                                key(key) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text("${index + 1}. ${labels[key] ?: key}", color = homeInk(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        if (index < 4) Text("Sabit sıra", color = homeMuted(theme), fontSize = 10.sp)
                                        else {
                                            FocusBox(Modifier.minimumInteractiveComponentSize().width(44.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = { sections.moveShelf(key, -1) }) { focused ->
                                                Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("↑", color = homeInk(theme), fontSize = 18.sp) }
                                            }
                                            FocusBox(Modifier.minimumInteractiveComponentSize().width(44.dp).height(32.dp), RoundedCornerShape(8.dp), onClick = { sections.moveShelf(key, 1) }) { focused ->
                                                Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .30f else .08f)), contentAlignment = Alignment.Center) { Text("↓", color = homeInk(theme), fontSize = 18.sp) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            val glassNames = listOf("Düşük", "Orta", "Yüksek")
                            val dockStyles = listOf("Tema varsayılanı", "Cam", "Neon", "Minimal", "macOS Dock", "Aurora", "Gece", "Kontur", "Prizma", "Gece Camı", "Titanyum")
                            Text("RENK, TEMA VE YÜZEY", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Tema galerisi", theme.title, true) { onDismiss(); ui.go("theme_install") }
                            EditorToggleRow(theme, "Panel şeffaflığı", glassNames[c.glass.intValue.coerceIn(0, 2)], true) {
                                val prev = c.glass.intValue
                                undoStack.push("Panel şeffaflığı") { c.setInt("glass", c.glass, prev) }; undoCount = undoStack.size
                                c.cycle("glass", c.glass, 3)
                            }
                            EditorToggleRow(theme, "Arayüz yoğunluğu", listOf("Kompakt", "Dengeli", "Geniş")[c.interfaceScale.intValue.coerceIn(0, 2)], true) {
                                val prev = c.interfaceScale.intValue
                                undoStack.push("Arayüz yoğunluğu") { c.setInt("interfaceScale", c.interfaceScale, prev) }; undoCount = undoStack.size
                                c.cycle("interfaceScale", c.interfaceScale, 3)
                            }
                            EditorToggleRow(theme, "Dock görünüm stili", dockStyles[dockPrefs.getInt("visualStyle", 0).coerceIn(0, dockStyles.lastIndex)], true) {
                                val prev = dockPrefs.getInt("visualStyle", 0)
                                undoStack.push("Dock stili") { dockPrefs.edit().putInt("visualStyle", prev).apply(); revision++ }; undoCount = undoStack.size
                                dockPrefs.edit().putInt("visualStyle", (prev + 1) % dockStyles.size).apply(); revision++
                            }
                            EditorToggleRow(theme, "Ana ekran arka planı (detaylı)", "Düzenle", true) { appearanceTarget = "background.main" to "Ana sayfa arka planı" }
                            EditorToggleRow(theme, "Dock çerçevesi ve stil (detaylı)", "Düzenle", true) { appearanceTarget = "dock.container" to "Dock menüsü" }
                            EditorToggleRow(theme, "Üst menü saati (detaylı)", "Düzenle", true) { appearanceTarget = "top.clock" to "Üst menü saati" }
                            EditorToggleRow(theme, "Duvar kâğıdı merkezi", "Aç", true) { onDismiss(); ui.go("wallpaper") }
                        }
                        3 -> {
                            Text("ÜST MENÜ ÖĞELERİ VE YAZILAR", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Büyük yazı boyutu", if (c.bigText.value) "Büyük" else "Standart", c.bigText.value) {
                                val prev = c.bigText.value
                                undoStack.push("Yazı boyutu") { c.setBool("bigText", c.bigText, prev) }; undoCount = undoStack.size
                                c.flip("bigText", c.bigText)
                            }
                            val showLabels = dockPrefs.getBoolean("showLabels", false)
                            EditorToggleRow(theme, "Dock uygulama adları", if (showLabels) "Açık" else "Kapalı", showLabels) {
                                dockPrefs.edit().putBoolean("showLabels", !showLabels).apply(); revision++
                            }
                            val showRing = dockPrefs.getBoolean("showIconRing", true)
                            EditorToggleRow(theme, "Dock ikon çerçevesi", if (showRing) "Açık" else "Kapalı", showRing) {
                                dockPrefs.edit().putBoolean("showIconRing", !showRing).apply(); revision++
                            }
                            listOf(
                                "home" to "Ana", "tv" to "HayPlayer", "haylife" to "HayLife", "haycast" to "HayCast", "search" to "Arama",
                                "weather" to "Hava durumu", "prayer" to "Namaz", "adhan" to "Ezan", "clock" to "Saat ve tarih", "qr" to "HayCast QR"
                            ).forEach { (key, label) ->
                                val isNav = key in TopNavButtonPrefs.keys
                                val visible = if (isNav) TopNavButtonPrefs.visible(context, key) else TopMenuButtonPrefs.visible(context, key) &&
                                    (key !in setOf("weather", "prayer", "clock") || widgetEnabled(c, key))
                                EditorToggleRow(theme, label, if (visible) "GÖRÜNÜR" else "EKLE", visible) {
                                    if (isNav) TopNavButtonPrefs.setVisible(context, key, !visible)
                                    else {
                                        TopMenuButtonPrefs.setVisible(context, key, !visible)
                                        if (key in setOf("weather", "prayer", "clock")) c.setWidgetEnabled(key, !visible)
                                    }
                                    revision++
                                }
                            }
                        }
                        4 -> {
                            val motionNames = listOf("Yavaş", "Dengeli", "Canlı")
                            val focusStyles = listOf("İnce çerçeve", "Yumuşak dolgu", "Alt vurgu")
                            val focusScales = listOf("Büyüme yok", "Çok hafif", "Hafif")
                            val focusSpeeds = listOf("Hızlı", "Dengeli", "Yumuşak")
                            Text("EFEKT VE ANİMASYON", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Arayüz animasyonları", if (c.anim.value) "Açık" else "Kapalı", c.anim.value) {
                                val prev = c.anim.value
                                undoStack.push("Animasyonlar") { c.setBool("anim", c.anim, prev) }; undoCount = undoStack.size
                                c.flip("anim", c.anim)
                            }
                            EditorToggleRow(theme, "Arka plan hareket hızı", motionNames[c.motionSpeed.intValue.coerceIn(0, 2)], true) {
                                val prev = c.motionSpeed.intValue
                                undoStack.push("Hareket hızı") { c.setInt("motionSpeed", c.motionSpeed, prev) }; undoCount = undoStack.size
                                c.cycle("motionSpeed", c.motionSpeed, 3)
                            }
                            val fStyle = focusPrefs.getInt("style", 0).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak vurgu biçimi", focusStyles[fStyle], true) {
                                FocusAppearanceState.set(context, "style", (fStyle + 1) % 3); revision++
                            }
                            val fScale = focusPrefs.getInt("scale", 1).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak büyüme oranı", focusScales[fScale], true) {
                                FocusAppearanceState.set(context, "scale", (fScale + 1) % 3); revision++
                            }
                            val fSpeed = focusPrefs.getInt("speed", 1).coerceIn(0, 2)
                            EditorToggleRow(theme, "Odak geçiş hızı", focusSpeeds[fSpeed], true) {
                                FocusAppearanceState.set(context, "speed", (fSpeed + 1) % 3); revision++
                            }
                        }
                        5 -> {
                            Text("HAZIR SAHNE TASARIMLARI", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            listOf(
                                "default" to "Varsayılan sahne",
                                "cinema" to "Sinema sahnesi",
                                "game" to "Oyun sahnesi",
                                "night" to "Gece sahnesi",
                                "minimal" to "Minimal sahne",
                                "saver" to "Tasarruf sahnesi",
                                "family" to "Aile sahnesi",
                                "focus" to "Odak sahnesi",
                                "reading" to "Okuma sahnesi",
                                "presentation" to "Sunum sahnesi"
                            ).forEach { (presetKey, label) ->
                                EditorToggleRow(theme, label, "Uygula", false) {
                                    c.applyPreset(presetKey)
                                    Toast.makeText(context, "$label uygulandı.", Toast.LENGTH_SHORT).show()
                                    revision++
                                }
                            }
                        }
                        else -> {
                            Text("DÜZENLEME VE HIZLI ERİŞİM", color = theme.hues.c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            EditorToggleRow(theme, "Widget Stüdyosu", "Aç", true) { onDismiss(); ui.go("studio") }
                            EditorToggleRow(theme, "Icon Studio", "Aç", true) { onDismiss(); ui.go("icons") }
                            EditorToggleRow(theme, "Ayarlar Merkezi", "Aç", true) { onDismiss(); ui.go("settings") }
                            EditorToggleRow(theme, "İzinler ve Sistem Erişimleri", "Aç", true) { onDismiss(); ui.go("permissions") }
                            EditorToggleRow(theme, "Tüm ana ekranı varsayılana döndür", "Sıfırla", false) {
                                sections.reset()
                                c.setBool("wContinue", c.wContinue, true)
                                c.setBool("wDock", c.wDock, true)
                                TopNavButtonPrefs.keys.forEach { TopNavButtonPrefs.setVisible(context, it, true) }
                                TopMenuButtonPrefs.keys.forEach { TopMenuButtonPrefs.setVisible(context, it, true) }
                                listOf("weather", "prayer", "clock").forEach { c.setWidgetEnabled(it, true) }
                                Toast.makeText(context, "Ana ekran düzeni varsayılana döndürüldü.", Toast.LENGTH_SHORT).show()
                                revision++
                            }
                        }
                    }
                }

                // Keep unused revision state read cleanly so prefs edits immediately reflect
                if (revision < 0) Spacer(Modifier.size(0.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassButton("Varsayılan", Icons.Rounded.Refresh, Modifier.weight(1f)) {
                        sections.reset()
                        c.setBool("wContinue", c.wContinue, true)
                        c.setBool("wDock", c.wDock, true)
                        TopNavButtonPrefs.keys.forEach { TopNavButtonPrefs.setVisible(context, it, true) }
                        TopMenuButtonPrefs.keys.forEach { TopMenuButtonPrefs.setVisible(context, it, true) }
                        listOf("weather", "prayer", "clock").forEach { c.setWidgetEnabled(it, true) }
                        revision++
                    }
                    GlassButton("Ayarlar", Icons.Rounded.Settings, Modifier.weight(1f)) { onDismiss(); ui.go("settings") }
                    GlassButton("Tamam", Icons.Rounded.CheckCircle, Modifier.weight(1f), onClick = onDismiss)
                }
            }
        }
    }

    appearanceTarget?.let { target ->
        ThemeElementAppearanceDialog(
            themeId = theme.id,
            elementId = target.first,
            title = target.second,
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
    FocusBox(Modifier.fillMaxWidth().heightIn(min = 38.dp), RoundedCornerShape(9.dp), onClick = onClick) { focused ->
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

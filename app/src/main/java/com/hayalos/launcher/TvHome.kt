@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
package com.hayalos.launcher

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Text
import androidx.compose.material3.Slider
import androidx.compose.material3.Icon
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import android.provider.Settings
import android.media.AudioManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hayalos.launcher.service.HayalNotificationListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WeatherAppearancePrefs {
    val enabled = androidx.compose.runtime.mutableStateOf(true)
    val style = mutableIntStateOf(1) // 0 soft, 1 vivid, 2 cinematic
    val color = mutableIntStateOf(0) // 0 automatic, 1 gold, 2 ice, 3 violet, 4 green, 5 coral
    val intensity = mutableIntStateOf(1)
    private var loaded = false
    fun load(context: android.content.Context) {
        if (loaded) return
        val p = context.getSharedPreferences("hayalos_weather_appearance", 0)
        enabled.value = p.getBoolean("enabled", true)
        style.intValue = p.getInt("style", 1).coerceIn(0, 2)
        color.intValue = p.getInt("color", 0).coerceIn(0, 5)
        intensity.intValue = p.getInt("intensity", 1).coerceIn(0, 2)
        loaded = true
    }
    fun set(context: android.content.Context, key: String, value: Int) {
        when (key) {
            "enabled" -> enabled.value = value != 0
            "style" -> style.intValue = value.coerceIn(0, 2)
            "color" -> color.intValue = value.coerceIn(0, 5)
            "intensity" -> intensity.intValue = value.coerceIn(0, 2)
        }
        val editor = context.getSharedPreferences("hayalos_weather_appearance", 0).edit()
        if (key == "enabled") editor.putBoolean("enabled", value != 0) else editor.putInt(key, value)
        editor.apply()
    }
    fun reset(context: android.content.Context) {
        enabled.value = true
        style.intValue = 1
        color.intValue = 0
        intensity.intValue = 1
        loaded = true
        context.getSharedPreferences("hayalos_weather_appearance", 0).edit().clear().apply()
    }
}

@Composable
private fun WeatherAtmosphereOverlay(code: Int?, wind: Int, modifier: Modifier = Modifier) {
    if (!WeatherAppearancePrefs.enabled.value || code == null) return
    val theme = LocalTheme.current
    val phase by rememberInfiniteTransition(label = "weather-atmosphere").animateFloat(
        0f, 1f,
        animationSpec = infiniteRepeatable(tween(if (WeatherAppearancePrefs.style.intValue == 2) 7200 else 9800), repeatMode = RepeatMode.Restart),
        label = "weather-atmosphere-phase"
    )
    val season = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
    val colorSet = when (WeatherAppearancePrefs.color.intValue) {
        1 -> listOf(Color(0xFFFFD36F), Color(0xFFFFA45B), Color(0xFFFFE6A6))
        2 -> listOf(Color(0xFF7EDBFF), Color(0xFF4E9FFF), Color(0xFFD7F5FF))
        3 -> listOf(Color(0xFFC8A6FF), Color(0xFF8D78FF), Color(0xFFE7D7FF))
        4 -> listOf(Color(0xFF79E0B0), Color(0xFF42B88C), Color(0xFFC4F5D8))
        5 -> listOf(Color(0xFFFF8D83), Color(0xFFFFB0A7), Color(0xFFFFD1C8))
        else -> when {
            code in setOf(71, 73, 75, 77, 85, 86) -> listOf(Color(0xFFD8F4FF), Color(0xFF8BCFFF), Color(0xFFFFFFFF))
            code in setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) -> listOf(Color(0xFF76CFFF), Color(0xFF4D9EFF), Color(0xFFB5E8FF))
            season in 2..4 -> listOf(Color(0xFFFFB7D2), Color(0xFFFFD1A8), Color(0xFFE5B5FF))
            season in 8..10 -> listOf(Color(0xFFFFB45E), Color(0xFFE77B43), Color(0xFFFFD36F))
            else -> listOf(theme.hues.a, theme.hues.b, theme.hues.c)
        }
    }
    val rain = code in setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
    val snow = code in setOf(71, 73, 75, 77, 85, 86)
    val hail = code in setOf(96, 99)
    val cloudy = code in setOf(2, 3, 45, 48)
    val sunny = code == 0 || code == 1
    val windy = wind >= 25 || code in setOf(45, 48)
    val strength = listOf(.09f, .15f, .23f)[WeatherAppearancePrefs.intensity.intValue]
    val particles = listOf(16, 26, 38)[WeatherAppearancePrefs.style.intValue]
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        if (sunny) {
            drawCircle(
                brush = Brush.radialGradient(listOf(colorSet[0].copy(alpha = strength * .65f), Color.Transparent), center = Offset(w * .82f, h * .12f), radius = w * .42f),
                radius = w * .42f, center = Offset(w * .82f, h * .12f)
            )
        }
        if (cloudy) {
            drawCircle(colorSet[1].copy(alpha = strength * .16f), w * .28f, Offset(w * .18f, h * .22f))
            drawCircle(colorSet[2].copy(alpha = strength * .12f), w * .78f, Offset(w * .68f, h * .34f))
        }
        for (i in 0 until particles) {
            val x = ((i * 47 + 13) % 97) / 97f * w
            val travel = (phase + i * .173f) % 1f
            val y = travel * h
            when {
                hail -> drawCircle(Color.White.copy(alpha = strength + .12f), 2.5f + (i % 2), Offset(x, y))
                rain -> {
                    val length = if (WeatherAppearancePrefs.style.intValue == 2) 18f else 11f
                    drawLine(colorSet[0].copy(alpha = strength * .9f), Offset(x, y), Offset(x - length, y + length * 1.8f), 1.5f, cap = StrokeCap.Round)
                }
                snow -> {
                    val r = (2.0f + (i % 3) * 1.1f) * (if (WeatherAppearancePrefs.style.intValue == 2) 1.25f else 1f)
                    drawCircle(colorSet[i % colorSet.size].copy(alpha = strength + .14f), r, Offset(x, y))
                }
                windy -> drawLine(colorSet[i % colorSet.size].copy(alpha = strength * .65f), Offset(x, y), Offset(x + 18f + (i % 4) * 7f, y - 2f), 1.4f, cap = StrokeCap.Round)
                season in 2..4 -> drawCircle(colorSet[i % colorSet.size].copy(alpha = strength), 2.2f + (i % 3), Offset(x, y))
                season in 8..10 -> {
                    val leafX = x + kotlin.math.sin((phase * 6.28f + i).toDouble()).toFloat() * 9f
                    drawLine(colorSet[i % colorSet.size].copy(alpha = strength), Offset(leafX, y), Offset(leafX + 5f, y + 7f), 2.4f, cap = StrokeCap.Round)
                }
                season in 5..7 -> drawCircle(colorSet[0].copy(alpha = strength * .4f), 1.8f + (i % 2), Offset(x, y))
                else -> drawCircle(colorSet[0].copy(alpha = strength * .6f), 2f + (i % 2), Offset(x, y))
            }
        }
    }
}

@Composable
private fun WeatherAppearanceDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    WeatherAppearancePrefs.load(context)
    val theme = LocalTheme.current
    val colorNames = listOf("Otomatik / Mevsim", "Altın", "Buz mavisi", "Mor", "Zümrüt", "Mercan")
    val colorValues = listOf(theme.hues.a, Color(0xFFFFD36F), Color(0xFF7EDBFF), Color(0xFFC8A6FF), Color(0xFF79E0B0), Color(0xFFFF8D83))
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("weather_appearance_dialog")
        Column(Modifier.fillMaxWidth(.88f).widthIn(max = 720.dp).clip(RoundedCornerShape(22.dp))
            .background(themeColor(Color(0xF0121A2E), theme)).border(1.dp, theme.hues.a.copy(alpha = .4f), RoundedCornerShape(22.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("HAVA DURUMU GÖRÜNÜMÜ", color = theme.hues.a, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    Text("Mevsime ve hava olayına göre hareketli tema efektleri", color = Ink.muted, fontSize = 9.sp)
                }
                FocusBox(Modifier.size(34.dp), RoundedCornerShape(9.dp), onClick = onDismiss) { focused ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, "Kapat", tint = if (focused) Color.White else theme.hues.a) }
                }
            }
            FocusBox(Modifier.fillMaxWidth().height(42.dp), RoundedCornerShape(10.dp), selected = WeatherAppearancePrefs.enabled.value,
                onClick = { WeatherAppearancePrefs.set(context, "enabled", if (WeatherAppearancePrefs.enabled.value) 0 else 1) }) { focused ->
                Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ana ekranda hava efektleri", color = if (focused) Color.White else Ink.text, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(if (WeatherAppearancePrefs.enabled.value) "AÇIK" else "KAPALI", color = if (WeatherAppearancePrefs.enabled.value) Color(0xFF55DDA2) else Color(0xFFFF8585), fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
            Text("ANİMASYON STİLİ", color = theme.hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Yumuşak", "Canlı", "Sinematik").forEachIndexed { index, name ->
                    FocusBox(Modifier.weight(1f).height(36.dp), RoundedCornerShape(9.dp), selected = WeatherAppearancePrefs.style.intValue == index,
                        onClick = { WeatherAppearancePrefs.set(context, "style", index) }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(name, color = if (focused || WeatherAppearancePrefs.style.intValue == index) Color.White else Ink.muted, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            Text("EFEKT RENGİ", color = theme.hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                colorValues.forEachIndexed { index, color ->
                    FocusBox(Modifier.weight(1f).height(38.dp), RoundedCornerShape(9.dp), selected = WeatherAppearancePrefs.color.intValue == index,
                        onClick = { WeatherAppearancePrefs.set(context, "color", index) }) { focused ->
                        Column(Modifier.fillMaxSize().padding(3.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Box(Modifier.size(15.dp).clip(RoundedCornerShape(50)).background(color).border(if (focused) 2.dp else 0.dp, Color.White, RoundedCornerShape(50)))
                            Text(if (index == 0) "Oto" else colorNames[index].take(5), color = if (focused) Color.White else Ink.muted, fontSize = 6.sp, maxLines = 1)
                        }
                    }
                }
            }
            Text("EFEKT YOĞUNLUĞU", color = theme.hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Hafif", "Dengeli", "Belirgin").forEachIndexed { index, name ->
                    FocusBox(Modifier.weight(1f).height(34.dp), RoundedCornerShape(9.dp), selected = WeatherAppearancePrefs.intensity.intValue == index,
                        onClick = { WeatherAppearancePrefs.set(context, "intensity", index) }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(name, color = if (focused || WeatherAppearancePrefs.intensity.intValue == index) Color.White else Ink.muted, fontSize = 9.sp) }
                    }
                }
            }
        }
    }
}

/**
 * One consistent 16:9 TV home, replacing the old collection of phone-like theme layouts.
 * Navigation, spotlight, app rails, widgets and dock follow the remote-first TV Launcher pattern.
 */
@Composable
fun ReferenceTvHome(ui: UiCtx, theme: AppTheme, showRadio: Boolean = false, onExpandRadio: () -> Unit = {}) {
    MosaicTvHome(ui, theme, showRadio, onExpandRadio)
}

@Composable
private fun CompactStatusChip(
    label: String,
    value: String,
    width: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    iconOnly: Boolean = false,
    leading: @Composable (Boolean) -> Unit
) {
    val hues = LocalTheme.current.hues
    val glassTheme = LocalTheme.current.id == "glass-label"
    FocusBox(Modifier.width(width).height(if (iconOnly) 18.dp else 38.dp), RoundedCornerShape(12.dp), showFocusBorder = !glassTheme, bareSurface = glassTheme, onClick = onClick) { focused ->
        Row(
            Modifier.fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                 .then(if (glassTheme) Modifier else Modifier.background(Brush.linearGradient(listOf(if (focused) hues.a.copy(alpha = .30f) else themeColor(Color(0xAA34465F), LocalTheme.current), themeColor(Color(0x66202B3D), LocalTheme.current), themeColor(Color(0x553D5270), LocalTheme.current)))))
                .padding(horizontal = if (iconOnly) 0.dp else 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            leading(focused)
            if (!iconOnly) Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(label, color = if (focused) hues.a else themeColor(Color(0xFF90A2B9), LocalTheme.current), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(value, color = homeInk(LocalTheme.current), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CompactFiveDayWeatherStrip(ui: UiCtx, width: androidx.compose.ui.unit.Dp, onClick: () -> Unit, onLongClick: () -> Unit = {}) {
    val weather = ui.live.weather
    val days = weather?.days.orEmpty().take(5)
    val artTheme = LocalTheme.current
    if(artTheme.isArtReferenceTheme()) {
        FocusBox(Modifier.width(width).height(38.dp),RoundedCornerShape(8.dp),bareSurface=true,showFocusBorder=false,onLongClick=onLongClick,onClick=onClick) { focused ->
            Row(Modifier.fillMaxSize().artUtilitySurface(artTheme,focused).padding(2.dp),horizontalArrangement=Arrangement.spacedBy(1.dp),verticalAlignment=Alignment.CenterVertically) {
                if(weather==null) Text(if(ui.live.weatherFailed) "Veri yok" else "Yükleniyor",color=homeMuted(artTheme),fontSize=8.sp)
                else if(days.isEmpty()) { ArtWeatherGlyph(artTheme,weather.code,Modifier.size(18.dp)); Text("${weather.temp}°",color=homeInk(artTheme),fontFamily=artTitleFont(artTheme),fontSize=13.sp) }
                else days.forEach { day -> Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) { ArtWeatherGlyph(artTheme,day.code,Modifier.size(12.dp)); Text("${day.max}°",color=homeInk(artTheme),fontFamily=artTitleFont(artTheme),fontSize=8.sp); Text(day.label.take(3),color=homeMuted(artTheme),fontSize=5.sp,maxLines=1) } }
            }
        }
        return
    }
    val glassTheme = LocalTheme.current.id == "glass-label"
    val hues = LocalTheme.current.hues
    val context = LocalContext.current
    val weatherAppearance = TopIconAppearancePrefs.get(context, "weather")
    val weatherAdvanced = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, "top.weather")
    FocusBox(Modifier.width(width * (0.85f + weatherAdvanced.width * 0.075f))
        .height(38.dp * (0.85f + weatherAdvanced.height * 0.075f)).then(themeElementMotion(weatherAdvanced)), TopIconAppearancePrefs.shape(context, "weather"), showFocusBorder = !glassTheme, bareSurface = glassTheme, onLongClick = onLongClick, onClick = onClick) { focused ->
        Row(
            Modifier.fillMaxSize().clip(TopIconAppearancePrefs.shape(context, "weather"))
                 .then(if (glassTheme || !TopIconAppearancePrefs.ring(context, "weather")) Modifier else Modifier.background(Brush.linearGradient(listOf(if (focused) LocalTheme.current.hues.a.copy(alpha = .30f) else themeColor(Color(0xAA34465F), LocalTheme.current), themeColor(Color(0x66202B3D), LocalTheme.current), themeColor(Color(0x553D5270), LocalTheme.current)))))
                .padding(horizontal = 3.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (days.isNotEmpty()) {
                if (weather != null && width >= 90.dp) {
                    Column(Modifier.weight(1.25f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${weather.temp}°", color = homeInk(LocalTheme.current), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(ui.city.name, color = homeMuted(LocalTheme.current), fontSize = 6.sp, maxLines = 1)
                    }
                }
                days.forEach { day ->
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(day.label.take(3).uppercase(Locale("tr")), color = if (glassTheme) hues.a else homeMuted(LocalTheme.current), fontSize = 5.sp, maxLines = 1)
                        if (weatherAppearance.customGlyph.isNotBlank()) Text(weatherAppearance.customGlyph, color = TopIconAppearancePrefs.tint(context, "weather", if (glassTheme) hues.c else Color(0xFFFFD36F)), fontSize = 13.sp * TopIconAppearancePrefs.scale(context, "weather"))
                        else AnimatedWeatherGlyph(day.code, TopIconAppearancePrefs.tint(context, "weather", if (glassTheme) hues.c else Color(0xFFFFD36F)), Modifier.size(13.dp * TopIconAppearancePrefs.scale(context, "weather")).rotate(weatherAppearance.rotation.toFloat()), windy = (weather?.wind ?: 0) >= 25)
                        Text("${day.max}°", color = homeInk(LocalTheme.current), fontSize = 6.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            } else {
                if (weather != null) {
                    if (weatherAppearance.customGlyph.isNotBlank()) Text(weatherAppearance.customGlyph, color = TopIconAppearancePrefs.tint(context, "weather", if (glassTheme) hues.c else Color(0xFFFFD36F)), fontSize = 17.sp * TopIconAppearancePrefs.scale(context, "weather"))
                    else AnimatedWeatherGlyph(weather.code, TopIconAppearancePrefs.tint(context, "weather", if (glassTheme) hues.c else Color(0xFFFFD36F)), Modifier.size(17.dp * TopIconAppearancePrefs.scale(context, "weather")).rotate(weatherAppearance.rotation.toFloat()), windy = (weather?.wind ?: 0) >= 25)
                    Column {
                        Text("HAVA", color = homeMuted(LocalTheme.current), fontSize = 6.sp)
                        Text("${weather.temp}°C", color = homeInk(LocalTheme.current), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(if (ui.live.weatherFailed) "Hava verisi yok" else "Hava yükleniyor", color = homeInk(LocalTheme.current), fontSize = 7.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CompactStatusStrip(ui: UiCtx, compact: Boolean, narrow: Boolean = false, ultraCompact: Boolean = false) {
    val context = LocalContext.current
    var showQuickSettings by remember { mutableStateOf(false) }
    var showProfilePanel by remember { mutableStateOf(false) }
    var hayCastPanelUrl by remember { mutableStateOf("") }
    var profileName by remember(context) { mutableStateOf(context.getSharedPreferences("hayalos_profile", 0).getString("name", "Profilim") ?: "Profilim") }
    var profileImage by remember(context) { mutableStateOf(context.getSharedPreferences("hayalos_profile", 0).getString("image", null)) }
    val profilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }; profileImage = uri.toString(); context.getSharedPreferences("hayalos_profile", 0).edit().putString("image", profileImage).apply() } }
    var showNotifications by remember { mutableStateOf(false) }
    var notificationItems by remember { mutableStateOf(HayalNotificationListener.items.toList().distinctBy { it.key }.take(8)) }
    val hues = LocalTheme.current.hues
    val glassTheme = LocalTheme.current.id == "glass-label"
    ClockAppearancePrefs.load(context)
    val now = rememberNow(1000L)
    val weather = ui.live.weather
    val prayerCity = remember(context) { Cities[PrayerPrefs.city(context)] }
    val nextPrayer = remember(now, prayerCity) { Prayer.next(prayerCity, now) }
    val prayerTimesToday = remember(now, prayerCity) { Prayer.times(prayerCity, java.util.Calendar.getInstance().apply { timeInMillis = now }) }
    val prayerAlert = prayerTimesToday.firstOrNull { it.name != "Güneş" && now >= it.millis - 60_000L && now <= it.millis }
    val weatherValue = weather?.let { "${it.temp}°C" } ?: if (ui.live.weatherFailed) "Veri yok" else "Bekleniyor"
    val prayerValue = nextPrayer?.let {
        if (narrow) Prayer.fmt(it.millis) else "${it.name} ${Prayer.fmt(it.millis)}"
    } ?: "Vakit bilgisi yok"
    val dayOfYear = remember(now) { java.util.Calendar.getInstance().apply { timeInMillis = now }.get(java.util.Calendar.DAY_OF_YEAR) }
    var dailyVerse by remember { mutableStateOf<QuranVerse?>(null) }
    LaunchedEffect(dayOfYear) {
        dailyVerse = withContext(Dispatchers.IO) {
            runCatching {
                val surahNumber = ((dayOfYear - 1) % 114) + 1
                val verses = QuranRepository.verses(surahNumber)
                verses.getOrNull((dayOfYear * 7) % verses.size)
            }.getOrNull()
        }
    }
    var showWeatherForecast by remember { mutableStateOf(false) }
    var showWeatherAppearance by remember { mutableStateOf(false) }
    var showClockAppearance by remember { mutableStateOf(false) }
    var editingTopIcon by remember { mutableStateOf<String?>(null) }
    var advancedTopElement by remember { mutableStateOf<String?>(null) }
    var topButtonConfigKey by remember { mutableStateOf<String?>(null) }
    var adhanPlaying by remember(context) { mutableStateOf(PrayerPrefs.adhanPlaying(context) || PrayerPrefs.testPlaying(context)) }
    var adhanEnabled by remember(context) { mutableStateOf(PrayerPrefs.enabled(context)) }
    val adhanPulse by rememberInfiniteTransition(label = "top-adhan-pulse").animateFloat(0.30f, 1f,
        animationSpec = infiniteRepeatable(tween(620), repeatMode = RepeatMode.Reverse), label = "top-adhan-alpha")
    WeatherAppearancePrefs.load(context)
    LaunchedEffect(context) {
        while (true) {
            adhanPlaying = PrayerPrefs.adhanPlaying(context) || PrayerPrefs.testPlaying(context)
            adhanEnabled = PrayerPrefs.enabled(context)
            delay(350L)
        }
    }
    var selectedWeatherDays by rememberSaveable { mutableIntStateOf(5) }
    val widths = when {
        ultraCompact -> listOf(23.dp, 28.dp, 25.dp, 42.dp)
        narrow -> listOf(43.dp, 58.dp, 54.dp, 58.dp)
        compact -> listOf(62.dp, 78.dp, 82.dp, 72.dp)
        else -> listOf(76.dp, 96.dp, 98.dp, 82.dp)
    }
    val clockWidth = if (ClockAppearancePrefs.style.intValue in 10..39) maxOf(widths[3], 56.dp) else widths[3]
    if (showQuickSettings) QuickSettingsDialog(ui) { showQuickSettings = false }
    if (showProfilePanel) ProfileControlPanel(profileName, profileImage, hayCastPanelUrl,
        onPickImage = { profilePicker.launch(arrayOf("image/*")) },
        onNameChange = { profileName = it; context.getSharedPreferences("hayalos_profile", 0).edit().putString("name", it).apply() },
        onQuickSettings = { showProfilePanel = false; showQuickSettings = true },
        onDisplay = { showProfilePanel = false; ui.system(Settings.ACTION_DISPLAY_SETTINGS) },
        onTheme = { showProfilePanel = false; ui.go("theme_install") },
        onRecent = { showProfilePanel = false; ui.go("recent") },
        onSettings = { showProfilePanel = false; ui.go("settings") },
        onNotifications = { showProfilePanel = false; showNotifications = true },
        onDismiss = { showProfilePanel = false })
    LaunchedEffect(showWeatherForecast) {
        if (showWeatherForecast && ui.live.weather == null) {
            val fresh = runCatching { withContext(Dispatchers.IO) { fetchWeather(Cities[ui.cfg.city.intValue.coerceIn(0, Cities.lastIndex)]) } }.getOrNull()
            if (fresh != null) {
                ui.live.weather = fresh
                ui.live.weatherFailed = false
            } else ui.live.weatherFailed = true
        }
    }
    LaunchedEffect(showNotifications) {
        if (showNotifications) {
            while (true) {
                notificationItems = HayalNotificationListener.items.toList().distinctBy { it.key }.take(8)
                delay(700L)
            }
        }
    }
    if (showNotifications) {
        Dialog(onDismissRequest = { showNotifications = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            HayalDialogFocusGuard("home_notifications_dialog")
            CompositionLocalProvider(LocalFocusSection provides "home_notifications_dialog") {
            BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x55000000))) {
                Column(
                    Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 12.dp)
                        .fillMaxWidth(.56f).widthIn(max = 320.dp)
                        .heightIn(max = ((maxHeight - 24.dp).coerceAtLeast(180.dp) * .56f).coerceAtLeast(180.dp))
                        .verticalScroll(rememberScrollState())
                        .clip(RoundedCornerShape(22.dp))
                        .background(themeColor(Color(0xF0121A2E), LocalTheme.current))
                        .border(1.dp, Brush.linearGradient(listOf(hues.a.copy(alpha = .65f), hues.b.copy(alpha = .35f))), RoundedCornerShape(22.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("BİLDİRİMLER", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("${notificationItems.size} son bildirim", color = themeColor(Color(0xFF9EACC0), LocalTheme.current), fontSize = 8.sp)
                        }
                        FocusBox(Modifier.size(28.dp), RoundedCornerShape(8.dp), focusKey = "notif_popup_close", onClick = { showNotifications = false }) { focused ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, "Kapat", tint = if (focused) Color.White else hues.a, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (notificationItems.isEmpty()) {
                        Text("Henüz bildirim yok.", color = themeColor(Color(0xFFCAD4E2), LocalTheme.current), fontSize = 10.sp)
                    } else notificationItems.forEachIndexed { idx, notice ->
                        FocusBox(Modifier.fillMaxWidth().heightIn(min = 48.dp), RoundedCornerShape(10.dp), focusKey = "notif_popup_item", contentId = notice.key, focusIndex = idx, onClick = {
                            val opened = HayalNotificationListener.openNotification(notice.key)
                            if (!opened) ui.apps.firstOrNull { it.pkg == notice.packageName }?.let { ui.open(it) }
                            showNotifications = false
                        }) { focused ->
                            Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(notice.title, color = if (focused) Color.White else themeColor(Color(0xFFE5ECF5), LocalTheme.current),
                                    fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(notice.body, color = themeColor(Color(0xFF9EACC0), LocalTheme.current),
                                    fontSize = 8.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    FocusBox(Modifier.fillMaxWidth().height(32.dp), RoundedCornerShape(9.dp), focusKey = "notif_popup_all", onClick = {
                        showNotifications = false
                        ui.go("notif")
                    }) { focused ->
                        Box(Modifier.fillMaxSize().background(if (focused) hues.a.copy(alpha = .18f) else Color.White.copy(alpha = .04f)),
                            contentAlignment = Alignment.Center) {
                            Text("TÜM BİLDİRİMLER", color = if (focused) Color.White else hues.a, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            }
        }
    }
    topButtonConfigKey?.let { key ->
        TopMenuButtonSettingsDialog(
            context = context,
            selectedKey = key,
            onDismiss = { topButtonConfigKey = null },
            onAppearance = { selected -> topButtonConfigKey = null; editingTopIcon = selected }
        )
    }
    if (showClockAppearance) ClockAppearanceDialog(ui) { showClockAppearance = false }
    if (showWeatherAppearance) WeatherAppearanceDialog { showWeatherAppearance = false }
    advancedTopElement?.let { key ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = "top.$key",
            title = when (key) {
                "wifi" -> "Wi-Fi"
                "sound" -> "Ses"
                "adhan" -> "Ezan"
                "notifications" -> "Bildirim"
                "prayer" -> "Namaz"
                "clock" -> "Saat"
                "weather" -> "Hava durumu"
                else -> key
            },
            onDismiss = { advancedTopElement = null }
        )
    }
    editingTopIcon?.let { key ->
        TopIconAppearanceDialog(
            iconKey = key,
            title = when (key) {
                "weather" -> "Hava durumu"
                "clock" -> "Saat"
                "prayer" -> "Namaz"
                "adhan" -> "Ezan"
                "wifi" -> "Wi-Fi"
                "sound" -> "Ses"
                "notifications" -> "Bildirim"
                else -> key.replaceFirstChar { it.uppercase(Locale("tr")) }
            },
            onDismiss = { editingTopIcon = null },
            onAdvanced = when (key) {
                "weather" -> ({ editingTopIcon = null; showWeatherAppearance = true })
                "clock" -> ({ editingTopIcon = null; showClockAppearance = true })
                else -> ({ editingTopIcon = null; advancedTopElement = key })
            }
        )
    }
    if (showWeatherForecast) {
        Dialog(onDismissRequest = { showWeatherForecast = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            HayalDialogFocusGuard("home_weather_forecast_dialog")
            CompositionLocalProvider(LocalFocusSection provides "home_weather_forecast_dialog") {
            Column(
                Modifier.fillMaxWidth(.90f).widthIn(max = 980.dp).clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(themeColor(Color(0xFF17283B), LocalTheme.current), themeColor(Color(0xFF101824), LocalTheme.current), themeColor(Color(0xFF172235), LocalTheme.current))))
                    .border(1.dp, themeColor(Color(0x66FFC857), LocalTheme.current), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("HAVA DURUMU", color = themeColor(Color(0xFFFFD36F), LocalTheme.current), fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Text("${ui.city.name} • Günlük tahmin", color = themeColor(Color(0xFF9FB0C5), LocalTheme.current), fontSize = 9.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    FocusBox(Modifier.size(34.dp), RoundedCornerShape(10.dp), focusKey = "weather_close", onClick = { showWeatherForecast = false }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, "Kapat", tint = if (focused) themeColor(Color(0xFFFFD36F), LocalTheme.current) else Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(5, 15, 30).forEach { days ->
                        FocusBox(Modifier.weight(1f).height(34.dp), RoundedCornerShape(10.dp),
                            selected = selectedWeatherDays == days,
                            focusKey = "weather_days_$days",
                            contentId = "$days",
                            onClick = { selectedWeatherDays = days }) { focused ->
                            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                .background(if (selectedWeatherDays == days) themeColor(Color(0x334FC7D8), LocalTheme.current) else Color.White.copy(alpha = .045f)),
                                contentAlignment = Alignment.Center) {
                                Text("$days GÜN", color = if (focused || selectedWeatherDays == days) themeColor(Color(0xFFFFD36F), LocalTheme.current) else themeColor(Color(0xFFD5E0ED), LocalTheme.current),
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                WeatherPanel(ui, Modifier.fillMaxWidth().height(if (selectedWeatherDays == 5) 188.dp else 218.dp),
                    forecast = true, forecastDays = selectedWeatherDays.coerceAtMost(15), editable = false)
                if (selectedWeatherDays == 30) {
                    Text("Bilgi: Ücretsiz hava durumu kaynağı günlük tahmini en fazla 15 gün için sağlıyor. 30 günlük görünümde yalnızca mevcut 15 günlük tahmin gösterilir; kalan günler için kesin veri üretilmez.",
                        color = themeColor(Color(0xFF9FB0C5), LocalTheme.current), fontSize = 9.sp)
                }
            }
            }
        }
    }
    val artTheme = LocalTheme.current
    if (artTheme.isSignatureTheme()) {
        val shape=RoundedCornerShape(8.dp)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            if(TopMenuButtonPrefs.visible(context,"weather") && widgetEnabled(ui.cfg,"weather")) {
                FocusBox(Modifier.width(if(ultraCompact) 44.dp else if(narrow) 115.dp else 160.dp).height(if(ultraCompact) 34.dp else 44.dp),shape,bareSurface=true,showFocusBorder=false,onClick={showWeatherForecast=true},onLongClick={topButtonConfigKey="weather"}) { focused ->
                    Row(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(artTheme,focused)).border(.7.dp,hayalOutline(artTheme,focused),shape).padding(3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)) {
                        Column(Modifier.weight(if(ultraCompact) 1f else 1.3f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)){
                                if(!ultraCompact)ArtWeatherGlyph(artTheme,weather?.code?:3,Modifier.size(17.dp))
                                Text(weather?.let{"${it.temp}°"} ?: "—",color=homeInk(artTheme),fontSize=if(ultraCompact) 12.sp else 15.sp,fontWeight=FontWeight.SemiBold,maxLines=1)
                            }
                            Text(ui.city.name,color=homeMuted(artTheme),fontSize=7.sp,maxLines=1)
                        }
                        if(!ultraCompact) weather?.days.orEmpty().take(5).forEach { day ->
                            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                                Text(day.label.take(3),color=homeMuted(artTheme),fontSize=6.sp,maxLines=1)
                                ArtWeatherGlyph(artTheme,day.code,Modifier.size(13.dp))
                                Text("${day.max}°",color=homeInk(artTheme),fontSize=7.sp,maxLines=1)
                            }
                        }
                    }
                }
            }
            if(TopMenuButtonPrefs.visible(context,"prayer") && widgetEnabled(ui.cfg,"prayer")) FocusBox(Modifier.width(if(ultraCompact) 24.dp else 62.dp).height(if(ultraCompact)30.dp else 40.dp),shape,bareSurface=true,onClick={ui.go("prayer_settings")},onLongClick={topButtonConfigKey="prayer"}) { focused ->
                Row(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(artTheme,focused)).padding(3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                    ArtPrayerGlyph(artTheme,Modifier.size(18.dp))
                    if(!ultraCompact)Column(Modifier.weight(1f)){Text(nextPrayer?.name?:"Namaz",color=homeInk(artTheme),fontSize=8.sp,maxLines=1);Text(nextPrayer?.let{Prayer.fmt(it.millis)}?:"—",color=homeMuted(artTheme),fontSize=9.sp)}
                }
            }
            if(TopMenuButtonPrefs.visible(context,"adhan") && widgetEnabled(ui.cfg,"prayer")) FocusBox(Modifier.size(24.dp),shape,bareSurface=true,onLongClick={topButtonConfigKey="adhan"},onClick={
                val enabled=!PrayerPrefs.enabled(context); PrayerPrefs.setEnabled(context,enabled); adhanEnabled=enabled
                if(!enabled && adhanPlaying) { val stop=Intent(context,AdhanPlaybackService::class.java).apply{action=AdhanPlaybackService.ACTION_STOP}; if(android.os.Build.VERSION.SDK_INT>=26) context.startForegroundService(stop) else context.startService(stop) }
            }) { _ -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { Icon(if(adhanEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,"Ezan",tint=homeInk(artTheme),modifier=Modifier.size(14.dp)) } }
            if(TopMenuButtonPrefs.visible(context,"qr")) FocusBox(Modifier.size(25.dp),shape,bareSurface=true,onClick={ui.go("haycast")},onLongClick={topButtonConfigKey="qr"}) { _ -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){ Text("QR",color=homeInk(artTheme),fontSize=9.sp) } }
            if(TopMenuButtonPrefs.visible(context,"clock") && widgetEnabled(ui.cfg,"clock")) FocusBox(Modifier.width(if(ultraCompact) 54.dp else 85.dp).height(if(ultraCompact) 34.dp else 44.dp),shape,bareSurface=true,showFocusBorder=false,onClick={hayCastPanelUrl=HayTvPhoneRemote.currentConnectionUrl();showProfilePanel=true},onLongClick={topButtonConfigKey="clock"}) { focused ->
                Column(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(artTheme,focused)).border(.7.dp,hayalOutline(artTheme,focused),shape),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Text(SimpleDateFormat(if(ui.cfg.clock24.value) "HH:mm" else "h:mm",Locale("tr")).format(Date(now)),color=homeInk(artTheme),fontSize=if(ultraCompact) 14.sp else 18.sp,fontWeight=FontWeight.SemiBold,maxLines=1)
                    if(ui.cfg.showDate.value) Text(SimpleDateFormat("EEE, d MMM",Locale("tr")).format(Date(now)),color=homeMuted(artTheme),fontSize=if(ultraCompact) 6.sp else 8.sp,maxLines=1)
                }
            }
            listOf(
                Triple("notifications",Icons.Rounded.Notifications,"Bildirimler"),
                Triple("wifi",Icons.Rounded.Wifi,"Wi-Fi"),
                Triple("sound",if(ui.live.muted)Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,"Ses")
            ).filter{TopMenuButtonPrefs.visible(context,it.first)}.forEach{(key,icon,label)->
                FocusBox(Modifier.size(if(ultraCompact)20.dp else 28.dp),shape,bareSurface=true,showFocusBorder=false,onLongClick={topButtonConfigKey=key},onClick={if(key=="notifications")showNotifications=true else showQuickSettings=true}){focused->
                    Box(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(artTheme,focused)),contentAlignment=Alignment.Center){
                        StyledTopIcon(icon=icon,contentDescription=label,tint=TopIconAppearancePrefs.tint(context,key,homeInk(artTheme)),style=TopIconAppearancePrefs.get(context,key).iconStyle,size=(if(ultraCompact)13.dp else 18.dp)*TopIconAppearancePrefs.scale(context,key),rotation=TopIconAppearancePrefs.get(context,key).rotation.toFloat())
                        if(key=="notifications"&&ui.live.notifCount>0)Box(Modifier.align(Alignment.TopEnd).padding(3.dp).size(5.dp).background(Color.Red,CircleShape))
                    }
                }
            }
        }
        return
    }
    if (artTheme.isArtReferenceTheme()) {
        val gold = artTheme.isParchmentTheme()
        val statusWidth = if (ultraCompact) 200.dp else 248.dp
        val timeText = SimpleDateFormat(if(ui.cfg.clock24.value) "HH:mm" else "h:mm", Locale("tr")).format(Date(now))
        val dateText = SimpleDateFormat("EEE, d MMM", Locale("tr")).format(Date(now))
        Column(Modifier.width(statusWidth).height(52.dp), verticalArrangement=Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth().height(27.dp).then(if(gold) Modifier.artUtilitySurface(artTheme) else Modifier),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)) {
                if(TopMenuButtonPrefs.visible(context,"clock") && widgetEnabled(ui.cfg,"clock")) {
                    FocusBox(Modifier.width(53.dp).fillMaxHeight(),RoundedCornerShape(6.dp),bareSurface=true,showFocusBorder=false,onClick={showClockAppearance=true},onLongClick={topButtonConfigKey="clock"}) { focused ->
                        ArtClockFace(artTheme,timeText,if(ui.cfg.showDate.value) dateText else null,false,Modifier.fillMaxSize().then(if(focused) Modifier.artUtilitySurface(artTheme,true) else Modifier))
                    }
                }
                if(TopMenuButtonPrefs.visible(context,"weather") && widgetEnabled(ui.cfg,"weather")) {
                    FocusBox(Modifier.width(43.dp).fillMaxHeight(),RoundedCornerShape(6.dp),bareSurface=true,showFocusBorder=false,onClick={showWeatherForecast=true},onLongClick={topButtonConfigKey="weather"}) { focused ->
                        Row(Modifier.fillMaxSize().then(if(focused) Modifier.artUtilitySurface(artTheme,true) else Modifier),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center) {
                            ArtWeatherGlyph(artTheme,weather?.code ?: 3,Modifier.size(16.dp),windy=(weather?.wind ?: 0)>=25)
                            Text(weather?.let{"${it.temp}°"} ?: "—",color=homeInk(artTheme),fontFamily=artTitleFont(artTheme),fontSize=11.sp,maxLines=1)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                FocusBox(Modifier.size(18.dp),RoundedCornerShape(6.dp),bareSurface=true,onClick={showQuickSettings=true},onLongClick={topButtonConfigKey="wifi"}) { _ -> Icon(Icons.Rounded.Wifi,"Wi-Fi",tint=homeInk(artTheme),modifier=Modifier.align(Alignment.Center).size(13.dp)) }
                FocusBox(Modifier.size(18.dp),RoundedCornerShape(6.dp),bareSurface=true,onClick={showQuickSettings=true},onLongClick={topButtonConfigKey="sound"}) { _ -> Icon(if(ui.live.muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,"Ses",tint=homeInk(artTheme),modifier=Modifier.align(Alignment.Center).size(13.dp)) }
                FocusBox(Modifier.size(19.dp),RoundedCornerShape(6.dp),bareSurface=true,onClick={showNotifications=true},onLongClick={topButtonConfigKey="notifications"}) { _ ->
                    Icon(Icons.Rounded.Notifications,"Bildirimler",tint=homeInk(artTheme),modifier=Modifier.align(Alignment.Center).size(14.dp))
                    if(ui.live.notifCount>0) Box(Modifier.align(Alignment.TopEnd).size(5.dp).clip(RoundedCornerShape(50)).background(Color(0xFFBD6D38)))
                }
                ProfileAvatarButton(profileImage,profileName,20.dp,0) { hayCastPanelUrl=HayTvPhoneRemote.currentConnectionUrl(); showProfilePanel=true }
            }
            Row(Modifier.fillMaxWidth().height(23.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                if(TopMenuButtonPrefs.visible(context,"prayer") && widgetEnabled(ui.cfg,"prayer")) {
                    FocusBox(Modifier.weight(1f).fillMaxHeight(),RoundedCornerShape(8.dp),bareSurface=true,showFocusBorder=false,onClick={ui.go("prayer_settings")},onLongClick={topButtonConfigKey="prayer"}) { focused ->
                        Row(Modifier.fillMaxSize().artUtilitySurface(artTheme,focused).padding(horizontal=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                            ArtPrayerGlyph(artTheme,Modifier.size(19.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Namaz • "+(nextPrayer?.name ?: "Vakit"),color=homeInk(artTheme),fontFamily=artTitleFont(artTheme),fontSize=8.sp,maxLines=1)
                                val imsak=prayerTimesToday.firstOrNull{it.name.equals("İmsak",true)}
                                Text((nextPrayer?.let{Prayer.fmt(it.millis)} ?: "—")+"  •  İmsak "+(imsak?.let{Prayer.fmt(it.millis)} ?: "—"),color=homeMuted(artTheme),fontSize=6.5.sp,maxLines=1)
                            }
                        }
                    }
                    if(TopMenuButtonPrefs.visible(context,"adhan")) FocusBox(Modifier.size(23.dp),RoundedCornerShape(50),bareSurface=true,onLongClick={topButtonConfigKey="adhan"},onClick={
                        val enabled=!PrayerPrefs.enabled(context); PrayerPrefs.setEnabled(context,enabled); adhanEnabled=enabled
                        if(!enabled && adhanPlaying) {
                            val stop=Intent(context,AdhanPlaybackService::class.java).apply{action=AdhanPlaybackService.ACTION_STOP}
                            if(android.os.Build.VERSION.SDK_INT>=26) context.startForegroundService(stop) else context.startService(stop)
                        }
                    }) { focused ->
                        Box(Modifier.fillMaxSize().artUtilitySurface(artTheme,focused),contentAlignment=Alignment.Center) {
                            Icon(if(adhanEnabled||adhanPlaying) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,if(adhanEnabled) "Ezanı kapat" else "Ezanı aç",tint=if(adhanEnabled) homeInk(artTheme) else homeMuted(artTheme),modifier=Modifier.size(12.dp))
                        }
                    }
                } else Spacer(Modifier.weight(1f))
                if(TopMenuButtonPrefs.visible(context,"qr")) FocusBox(Modifier.width(30.dp).fillMaxHeight(),RoundedCornerShape(6.dp),bareSurface=true,onLongClick={topButtonConfigKey="qr"},onClick={ui.go("haycast")}) { focused ->
                    Box(Modifier.fillMaxSize().artUtilitySurface(artTheme,focused),contentAlignment=Alignment.Center) { Text("QR",color=homeInk(artTheme),fontFamily=artTitleFont(artTheme),fontSize=9.sp) }
                }
            }
        }
        return
    }
    val topButtonKeys = listOf("weather", "prayer", "clock", "qr")
    val topButtonWidths = if (ultraCompact) mapOf("weather" to 27.dp, "prayer" to 100.dp, "clock" to 42.dp, "qr" to 27.dp)
        else if (narrow) mapOf("weather" to 94.dp, "prayer" to 120.dp, "clock" to 58.dp, "qr" to 30.dp)
        else if (compact) mapOf("weather" to 112.dp, "prayer" to 164.dp, "clock" to 82.dp, "qr" to 34.dp)
        else mapOf("weather" to 122.dp, "prayer" to 200.dp, "clock" to 96.dp, "qr" to 34.dp)
    val visibleTopButtons = topButtonKeys.filter { TopMenuButtonPrefs.visible(context, it) }
    val freedWidth = (topButtonKeys.sumOf { topButtonWidths.getValue(it).value.toDouble() } -
        visibleTopButtons.sumOf { topButtonWidths.getValue(it).value.toDouble() }).toFloat().dp
    val equalExpansion = if (visibleTopButtons.isEmpty()) 0.dp else freedWidth / visibleTopButtons.size
    fun topButtonWidth(key: String) = topButtonWidths.getValue(key) + equalExpansion
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (ultraCompact) 2.dp else 4.dp)) {
        if (TopMenuButtonPrefs.visible(context, "weather") && widgetEnabled(ui.cfg, "weather")) CompactFiveDayWeatherStrip(
            ui,
            width = topButtonWidth("weather"),
            onClick = { showWeatherForecast = true },
            onLongClick = { topButtonConfigKey = "weather" }
        )
        if (TopMenuButtonPrefs.visible(context, "prayer") && widgetEnabled(ui.cfg, "prayer")) {
        val prayerAdvanced = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, "top.prayer")
        val prayerAppearance = TopIconAppearancePrefs.get(context, "prayer")
        val prayerAdvancedShape = TopIconAppearancePrefs.shape(context, "prayer")
        val prayerNames = prayerTimesToday.filter { it.name != "Güneş" }
        val imsakTime = prayerNames.firstOrNull { it.name.equals("İmsak", true) }?.millis
        FocusBox(
            Modifier.width(topButtonWidth("prayer") * (0.85f + prayerAdvanced.width * 0.075f))
                .height((if (ultraCompact) 48.dp else if (narrow) 54.dp else 58.dp) * (0.85f + prayerAdvanced.height * 0.075f))
                .then(themeElementMotion(prayerAdvanced)),
            prayerAdvancedShape, showFocusBorder = !glassTheme, bareSurface = glassTheme,
            onLongClick = { topButtonConfigKey = "prayer" },
            onDoubleClick = { ui.go("prayer_settings") },
            onClick = {
                val nextEnabled = !PrayerPrefs.enabled(context)
                adhanEnabled = nextEnabled
                PrayerPrefs.setEnabled(context, nextEnabled)
                if (!nextEnabled && adhanPlaying) {
                    val stopIntent = Intent(context, AdhanPlaybackService::class.java).apply { action = AdhanPlaybackService.ACTION_STOP }
                    if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(stopIntent) else context.startService(stopIntent)
                } else if (nextEnabled && prayerAlert != null && now >= prayerAlert.millis && !adhanPlaying) {
                    val playIntent = Intent(context, AdhanPlaybackService::class.java).apply { action = AdhanPlaybackService.ACTION_PLAY_TEST }
                    if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(playIntent) else context.startService(playIntent)
                }
            }
        ) { focused ->
            Column(
                Modifier.fillMaxSize().clip(prayerAdvancedShape)
                    .background(
                        if (prayerAppearance.ring) {
                            if (prayerAdvanced.backgroundPack > 0) themeElementBackgroundBrush(prayerAdvanced, Color(prayerAdvanced.background), hues.a)
                            else Brush.linearGradient(listOf(
                                Color(prayerAdvanced.background).copy(alpha = listOf(.04f, .08f, .14f, .22f, .32f, .46f)[prayerAppearance.backgroundOpacity.coerceIn(0, 5)]),
                                Color(prayerAdvanced.background).copy(alpha = listOf(.04f, .08f, .14f, .22f, .32f, .46f)[prayerAppearance.backgroundOpacity.coerceIn(0, 5)])
                            ))
                        } else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        if (prayerAppearance.outline) (prayerAppearance.outlineWidth + 1).dp else 0.dp,
                        if (prayerAppearance.outline) TopIconAppearancePrefs.outlineColor(context, "prayer", hues.a) else Color.Transparent,
                        prayerAdvancedShape
                    )
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(if (ultraCompact) 15.dp else 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(if (ultraCompact) 13.dp else 16.dp)
                            .clip(TopIconAppearancePrefs.shape(context, "prayer"))
                            .background(
                                if (prayerAppearance.iconBackground)
                                    TopIconAppearancePrefs.background(context, "prayer", hues.a, focused)
                                else Color.Transparent
                            )
                            .border(
                                if (prayerAppearance.outline && prayerAppearance.iconBackground) (prayerAppearance.outlineWidth + 1).dp else 0.dp,
                                if (prayerAppearance.outline && prayerAppearance.iconBackground) TopIconAppearancePrefs.outlineColor(context, "prayer", hues.a) else Color.Transparent,
                                TopIconAppearancePrefs.shape(context, "prayer")
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            prayerAppearance.customGlyph.ifBlank { "☪" },
                            color = themeElementIconTint(prayerAdvanced, TopIconAppearancePrefs.tint(context, "prayer", hues.a), hues.a),
                            fontSize = (if (ultraCompact) 9.sp else 11.sp) * TopIconAppearancePrefs.scale(context, "prayer"),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.rotate(prayerAppearance.rotation.toFloat())
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    val adhanAdvanced = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, "top.adhan")
                    val alertNow = prayerAlert != null || adhanPlaying
                    val pulseAlpha = if (alertNow) adhanPulse else 1f
                    if (TopMenuButtonPrefs.visible(context, "adhan")) FocusBox(
                        Modifier.weight(.18f).height(if (ultraCompact) 15.dp else 18.dp).then(themeElementMotion(adhanAdvanced)),
                        RoundedCornerShape(5.dp),
                        selected = adhanPlaying || adhanEnabled,
                        onLongClick = { topButtonConfigKey = "adhan" },
                        showFocusBorder = !glassTheme,
                        bareSurface = glassTheme,
                        onClick = {
                            val nextEnabled = !adhanEnabled
                            adhanEnabled = nextEnabled
                            PrayerPrefs.setEnabled(context, nextEnabled)
                            if (!nextEnabled && adhanPlaying) {
                                val intent = Intent(context, AdhanPlaybackService::class.java).apply { action = AdhanPlaybackService.ACTION_STOP }
                                if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent)
                            } else if (nextEnabled && prayerAlert != null && now >= prayerAlert.millis && !adhanPlaying) {
                                val intent = Intent(context, AdhanPlaybackService::class.java).apply { action = AdhanPlaybackService.ACTION_PLAY_TEST }
                                if (android.os.Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent)
                            }
                        }
                    ) { toggleFocused ->
                        Row(
                            Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (toggleFocused) Color(0x554A9DFF)
                                    else if (alertNow) Color(0x55FF7A83).copy(alpha = pulseAlpha)
                                    else if (adhanEnabled || adhanPlaying) Color(0x3355DDA2)
                                    else Color(0x222FCB83)
                                )
                                .border(if (toggleFocused) 1.dp else 0.dp, if (toggleFocused) Color.White else Color.Transparent, RoundedCornerShape(5.dp))
                                .padding(horizontal = 3.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (adhanEnabled || adhanPlaying) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (adhanEnabled) "Ezan sesini kapat" else "Ezan sesini aç",
                                tint = if (toggleFocused) Color.White else if (alertNow) Color(0xFFFFA3AA) else if (adhanEnabled) Color(0xFF65DDA8) else Color(0xFFB8C5D6),
                                modifier = Modifier.size(if (ultraCompact) 7.dp else 8.dp)
                            )
                            if (!ultraCompact) {
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    when {
                                        alertNow -> "EZAN DİNLE"
                                        adhanEnabled -> "EZAN SESİ KAPAT"
                                        else -> "EZAN SESİ AÇ"
                                    },
                                    color = Color.White.copy(alpha = if (alertNow) pulseAlpha else 1f),
                                    fontSize = 4.4.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    prayerNames.take(4).forEach { prayer ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text(prayer.name, color = (if (prayerAdvanced.foreground == 0xFFFFFFFF.toInt()) homeInk(LocalTheme.current) else Color(prayerAdvanced.foreground)).copy(alpha = .82f),
                                fontSize = if (ultraCompact) 3.6.sp else if (narrow) 4.2.sp else 5.sp,
                                fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
                            Text(Prayer.fmt(prayer.millis), color = Color(prayerAdvanced.foreground),
                                fontSize = if (ultraCompact) 4.3.sp else if (narrow) 5.sp else 5.8.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
                        }
                    }
                }
                Text(
                    dailyVerse?.let { "Günün ayeti • ${it.translation}  (${it.numberInSurah})" } ?: "Günün ayeti yükleniyor…",
                    Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE, velocity = 2.5.dp),
                    color = Color(prayerAdvanced.foreground).copy(alpha = .82f),
                    fontSize = if (ultraCompact) 4.1.sp else if (narrow) 4.8.sp else 5.6.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = themeElementFontFamily(prayerAdvanced),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        }
        val clockAdvanced = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, "top.clock")
        if (TopMenuButtonPrefs.visible(context, "clock") && widgetEnabled(ui.cfg, "clock")) FocusBox(Modifier.width(topButtonWidth("clock") * (0.85f + clockAdvanced.width * 0.075f))
            .height((if (ultraCompact && ClockAppearancePrefs.style.intValue in 10..39) 36.dp else if (ultraCompact) 23.dp else 38.dp) * (0.85f + clockAdvanced.height * 0.075f)).then(themeElementMotion(clockAdvanced)), TopIconAppearancePrefs.shape(context, "clock"), showFocusBorder = !glassTheme, bareSurface = glassTheme,
            onLongClick = { topButtonConfigKey = "clock" }, onClick = { }) { focused ->
            Box(Modifier.fillMaxSize().clip(TopIconAppearancePrefs.shape(context, "clock"))
                .then(if (glassTheme) Modifier else Modifier.background(Brush.linearGradient(listOf(if (focused) LocalTheme.current.hues.a.copy(alpha = .30f) else themeColor(Color(0xAA34465F), LocalTheme.current), themeColor(Color(0x66202B3D), LocalTheme.current), themeColor(Color(0x553D5270), LocalTheme.current))))),
                contentAlignment = Alignment.Center
            ) {
                ClockBlock(
                    ui,
                    size = (if (ultraCompact) 9.sp else if (narrow) 10.sp else 13.sp) * TopIconAppearancePrefs.scale(context, "clock"),
                    dateSize = (if (ultraCompact) 4.5.sp else if (narrow) 5.5.sp else 7.sp) * TopIconAppearancePrefs.scale(context, "clock"),
                    editable = false,
                    forceDate = !ultraCompact,
                    compactDate = true
                )
            }
        }
        if (TopMenuButtonPrefs.visible(context, "qr")) HayCastHomeQrButton(
            ui, topButtonWidth("qr"), if (ultraCompact) 23.dp else if (narrow) 26.dp else 30.dp,
            notificationCount = HayalNotificationListener.unreadCount(),
            onLongClick = { topButtonConfigKey = "qr" }, onOpenNotifications = { showNotifications = true }) { url ->
            hayCastPanelUrl = url
            showProfilePanel = true
        }
    }
}

@Composable
private fun HayCastHomeQrButton(
    ui: UiCtx,
    tileWidth: androidx.compose.ui.unit.Dp,
    size: androidx.compose.ui.unit.Dp,
    notificationCount: Int = 0,
    onLongClick: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenPanel: (String) -> Unit
) {
    val context = LocalContext.current
    var connectionUrl by remember { mutableStateOf(HayTvPhoneRemote.currentConnectionUrl()) }
    LaunchedEffect(Unit) {
        while (true) {
            val latestUrl = HayCastRelayClient.currentPairingUrl().ifBlank { HayTvPhoneRemote.currentConnectionUrl() }
            if (latestUrl != connectionUrl) connectionUrl = latestUrl
            delay(1000L)
        }
    }
    var connectedDevice by remember { mutableStateOf(HayTvPhoneRemote.pairedDevices().isNotEmpty()) }
    LaunchedEffect(Unit) {
        while (true) {
            connectedDevice = HayTvPhoneRemote.pairedDevices().isNotEmpty()
            delay(1200L)
        }
    }
    val styledConnectionUrl = HayCastApprovedLayout.pairingUrl(connectionUrl, LocalTheme.current.id)
    val qrBitmap = remember(styledConnectionUrl) {
        if (styledConnectionUrl.isBlank()) null else runCatching {
            HayTvPhoneRemote.qrCode(styledConnectionUrl, 320).asImageBitmap()
        }.getOrNull()
    }
    FocusBox(
        Modifier.width(tileWidth).height(38.dp),
        RoundedCornerShape(9.dp),
        onLongClick = onLongClick,
        onClick = {
            runCatching {
                HayTvPhoneRemote.configureTransferStore(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir)
                connectionUrl = HayTvPhoneRemote.currentConnectionUrl().ifBlank {
                    HayTvPhoneRemote.start(context).first
                }
                onOpenPanel(HayCastRelayClient.currentPairingUrl().ifBlank{connectionUrl})
            }.onFailure {
                android.widget.Toast.makeText(
                    context,
                    it.message ?: "HayCast bağlantısı başlatılamadı.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    ) { focused ->
        Box(
            Modifier.fillMaxSize()
                .clip(RoundedCornerShape(9.dp))
                .background(if (focused) LocalTheme.current.hues.a.copy(alpha = .24f) else Color(0xAA18263A))
                 .border(2.dp, if (connectedDevice) Color(0xFF36D98A) else Color(0xFFFF5C69), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (qrBitmap != null) {
                Image(qrBitmap, contentDescription = "HayCast QR bağlantısı", modifier = Modifier.size((size - 8.dp).coerceAtLeast(14.dp)))
            } else {
                Text("QR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
            }
            if (notificationCount > 0) Box(
                Modifier.align(Alignment.TopEnd).padding(2.dp).clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFFFF5268)).clickable(onClick = onOpenNotifications)
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                Text(notificationCount.coerceAtMost(99).toString(), color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

internal object TopNavButtonPrefs {
    private const val PREFS = "hayalos_top_nav_buttons"
    val keys = listOf("home", "tv", "haybook", "haycast", "apps", "search")
    private val revision = mutableIntStateOf(0)
    fun visible(context: android.content.Context, key: String): Boolean {
        revision.intValue
        return ThemeAppearanceScope.preferences(context,PREFS).getBoolean(ThemeAppearanceScope.key(key),true)
    }
    fun setVisible(context: android.content.Context, key: String, visible: Boolean) {
        ThemeAppearanceScope.preferences(context,PREFS).edit().putBoolean(ThemeAppearanceScope.key(key),visible).apply()
        revision.intValue++
    }
}

@Composable
private fun TopNavButtonSettingsDialog(
    context: android.content.Context,
    selectedIcon: String,
    onDismiss: () -> Unit,
    onFrame: () -> Unit,
    onHomeIcon: () -> Unit,
    onIcon: (String) -> Unit
) {
    val labels = mapOf("home" to "Ana sayfa", "tv" to "HayPlayer", "haybook" to "HayBook", "haycast" to "HayCast", "apps" to "Uygulamalar", "search" to "Ara")
    var revision by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("topnav_button_settings_dialog")
        Column(Modifier.fillMaxWidth(.88f).widthIn(max = 420.dp).clip(RoundedCornerShape(16.dp))
            .background(Color(0xF0141D2C)).border(1.dp, LocalTheme.current.hues.a.copy(alpha = .65f), RoundedCornerShape(16.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("ÜST MENÜ BUTONLARI", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
            Text("Göstermek veya kaldırmak istediğin butonları seç. Kalan butonlar eşit genişlikte alanı doldurur.",
                color = Color(0xFF9FB2C8), fontSize = 9.sp)
            TopNavButtonPrefs.keys.forEach { key ->
                val visible = TopNavButtonPrefs.visible(context, key)
                FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(8.dp),
                    onClick = { TopNavButtonPrefs.setVisible(context, key, !visible); revision++ }) { focused ->
                    Row(Modifier.fillMaxSize().padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (revision >= 0) labels[key].orEmpty() else labels[key].orEmpty(), color = if (focused) Color.White else Color(0xFFE0E8F2),
                            fontSize = 10.sp, modifier = Modifier.weight(1f))
                        Text(if (visible) "GÖRÜNÜYOR" else "EKLE", color = if (visible) Color(0xFF65DDA8) else LocalTheme.current.hues.a,
                            fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(8.dp), onClick = { onIcon(selectedIcon) }) {
                Text("SEÇİLİ BUTONUN İKONUNU DÜZENLE", color = LocalTheme.current.hues.a, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            }
            FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(8.dp), onClick = onFrame) {
                Text("MENÜ ÇERÇEVESİNİ DÜZENLE", color = LocalTheme.current.hues.a, fontWeight = FontWeight.Bold, fontSize = 9.sp)
            }
            FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(8.dp), onClick = onHomeIcon) {
                Text("ANA SAYFA İKONUNU DÜZENLE", color = Color.White, fontSize = 9.sp)
            }
            FocusBox(Modifier.fillMaxWidth().height(32.dp), RoundedCornerShape(8.dp), onClick = onDismiss) {
                Text("KAPAT", color = Color(0xFFB8C7D9), fontSize = 9.sp)
            }
        }
    }
}

internal object TopMenuButtonPrefs {
    val keys = listOf("weather", "prayer", "adhan", "clock", "qr", "wifi", "sound", "notifications")
    private const val PREFS = "hayalos_top_menu_buttons"
    private val revision = mutableIntStateOf(0)
    fun visible(context: android.content.Context, key: String): Boolean {
        revision.intValue
        val default=key in setOf("weather","clock","wifi","sound","notifications") || key=="prayer"&&ThemeAppearanceScope.currentId()!="midnight"
        return ThemeAppearanceScope.preferences(context,PREFS).getBoolean(ThemeAppearanceScope.key(key),default)
    }
    fun setVisible(context: android.content.Context, key: String, visible: Boolean) {
        ThemeAppearanceScope.preferences(context,PREFS).edit().putBoolean(ThemeAppearanceScope.key(key),visible).apply()
        revision.intValue++
    }
}

@Composable
private fun TopMenuButtonSettingsDialog(
    context: android.content.Context,
    selectedKey: String,
    onDismiss: () -> Unit,
    onAppearance: (String) -> Unit
) {
    val labels = mapOf("weather" to "Hava durumu", "prayer" to "Namaz", "adhan" to "Ezan sesi", "clock" to "Saat", "qr" to "HayCast QR", "wifi" to "Wi-Fi", "sound" to "Ses", "notifications" to "Bildirimler")
    var revision by remember { mutableIntStateOf(0) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("topmenu_button_settings_dialog")
        Column(
            Modifier.fillMaxWidth(.88f).widthIn(max = 420.dp).clip(RoundedCornerShape(18.dp))
                .background(Color(0xF51A2638)).border(1.dp, LocalTheme.current.hues.a.copy(alpha = .65f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("ÜST MENÜ DÜZENİ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
            Text("Butonları göster veya kaldır. Kaldırılan alan diğer butonlara eşit olarak dağıtılır.", color = Color(0xFFB8C6D8), fontSize = 9.sp)
            TopMenuButtonPrefs.keys.forEach { key ->
                val visible = TopMenuButtonPrefs.visible(context, key)
                FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(9.dp), selected = key == selectedKey,
                    onClick = { TopMenuButtonPrefs.setVisible(context, key, !visible); revision++ }) { focused ->
                    Row(Modifier.fillMaxSize().padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(labels[key] ?: key, color = if (focused) Color.White else Color(0xFFE0E8F2), fontSize = 10.sp, modifier = Modifier.weight(1f))
                        Text(if (visible) "GÖRÜNÜYOR" else "EKLE", color = if (visible) Color(0xFF65DDA8) else LocalTheme.current.hues.a,
                            fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                FocusBox(Modifier.weight(1f).height(34.dp), RoundedCornerShape(9.dp), onClick = { onAppearance(selectedKey) }) { focused ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("GÖRÜNÜM AYARLARI", color = if (focused) Color.White else LocalTheme.current.hues.a, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
                FocusBox(Modifier.weight(1f).height(34.dp), RoundedCornerShape(9.dp), onClick = onDismiss) { focused ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("KAPAT", color = if (focused) Color.White else Color(0xFFD1DCEB), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatarButton(imageUri: String?, name: String, size: androidx.compose.ui.unit.Dp, count: Int, onClick: () -> Unit) {
    val theme = LocalTheme.current
    if(theme.isArtReferenceTheme()) {
        FocusBox(Modifier.size(size+4.dp),RoundedCornerShape(50),bareSurface=true,showFocusBorder=false,onClick=onClick) { focused ->
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(50)).background(if(theme.isParchmentTheme()) Brush.linearGradient(listOf(Color(0xFFFFE6AC),Color(0xFF9A682A),Color(0xFFF4D18B))) else Brush.linearGradient(listOf(Color(0xFF4C8C9C),Color(0xFFF7E6CB),Color(0xFFC48955)))).padding(1.5.dp),contentAlignment=Alignment.Center) {
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(50)).background(homePanel(theme)).border(if(focused) 1.5.dp else .5.dp,homeFocus(theme),RoundedCornerShape(50)),contentAlignment=Alignment.Center) {
                    if(!imageUri.isNullOrBlank()) AsyncImage(model=imageUri,contentDescription="Profil fotoğrafı",modifier=Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
                    else Icon(Icons.Rounded.Person,"Profil",tint=homeInk(theme),modifier=Modifier.size(size*.65f))
                }
                if(count>0) Box(Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(50)).background(Color(0xFFBD6D38)).padding(2.dp)) { Text(count.coerceAtMost(99).toString(),color=Color.White,fontSize=6.sp) }
            }
        }
        return
    }
    val angle by rememberInfiniteTransition(label = "profile-ring").animateFloat(0f, 360f,
        animationSpec = infiniteRepeatable(tween(4600, easing = androidx.compose.animation.core.LinearEasing)), label = "profile-angle")
    FocusBox(Modifier.size(size + 4.dp), androidx.compose.foundation.shape.CircleShape, onClick = onClick) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawArc(Brush.sweepGradient(listOf(Color.Transparent, theme.hues.a, theme.hues.b, theme.hues.c, Color.Transparent)),
                    angle, 295f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx(), cap = StrokeCap.Round))
            }
            Box(Modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF1C2A3D))
                .border(1.dp, theme.hues.a.copy(alpha = .75f), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                if (!imageUri.isNullOrBlank()) AsyncImage(model = imageUri, contentDescription = "Profil fotoğrafı",
                    modifier = Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                else Text(name.firstOrNull()?.uppercaseChar()?.toString() ?: "H", color = Color.White, fontSize = (size.value * .42f).sp, fontWeight = FontWeight.Black)
            }
            if (count > 0) Box(Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(7.dp)).background(Color(0xFFFF5268)).padding(horizontal = 3.dp, vertical = 1.dp)) {
                Text(count.coerceAtMost(99).toString(), color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun ProfileControlPanel(
    name: String, imageUri: String?, hayCastUrl: String, onPickImage: () -> Unit, onNameChange: (String) -> Unit,
    onQuickSettings: () -> Unit, onDisplay: () -> Unit, onTheme: () -> Unit, onRecent: () -> Unit,
    onSettings: () -> Unit, onNotifications: () -> Unit, onDismiss: () -> Unit
) {
    val theme = LocalTheme.current
    val context = LocalContext.current
    val audio = remember { context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volume by remember { mutableStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }
    var editedName by remember(name) { mutableStateOf(name) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("profile_control_panel_dialog")
        BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x66000000)), contentAlignment = Alignment.Center) {
            val compact = maxWidth < 600.dp
            val pad = if (compact) 4.dp else 12.dp
            Column(
                Modifier.fillMaxWidth(if (compact) .97f else .72f).widthIn(max = 470.dp)
                    .heightIn(max = maxHeight * .92f)
                    .clip(RoundedCornerShape(if (compact) 13.dp else 19.dp))
                    .background(if(theme.isArtReferenceTheme()) hayalSurfaceBrush(theme) else Brush.linearGradient(listOf(Color(0xF51C293D), Color(0xF5101828)))).artFrame(theme)
                    .border(1.dp, Brush.linearGradient(listOf(theme.hues.a, theme.hues.b.copy(alpha = .5f))), RoundedCornerShape(if (compact) 13.dp else 19.dp))
                    .padding(pad).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 8.dp)
            ) {
                Row(Modifier.fillMaxWidth().height(if (compact) 23.dp else 42.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(if (compact) 27.dp else 38.dp).clip(androidx.compose.foundation.shape.CircleShape).background(if(theme.isArtReferenceTheme()) homePanel(theme) else Color(0xFF26364D)), contentAlignment = Alignment.Center) {
                        if (!imageUri.isNullOrBlank()) AsyncImage(model = imageUri, contentDescription = "Profil", modifier = Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        else Icon(Icons.Rounded.Person, null, tint = if(theme.isArtReferenceTheme()) homeInk(theme) else Color.White, modifier = Modifier.size(if (compact) 17.dp else 23.dp))
                    }
                    androidx.compose.foundation.text.BasicTextField(
                        value = editedName, onValueChange = { editedName = it },
                        modifier = Modifier.weight(1f).height(if (compact) 26.dp else 34.dp)
                            .clip(RoundedCornerShape(7.dp)).background(Color.White.copy(alpha = .06f))
                            .border(1.dp, theme.hues.a.copy(alpha = .35f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 7.dp, vertical = if (compact) 6.dp else 9.dp),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = if(theme.isArtReferenceTheme()) homeInk(theme) else Color.White, fontSize = if (compact) 9.sp else 11.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(theme.hues.a),
                        decorationBox = { inner -> Box(contentAlignment = Alignment.CenterStart) { if (editedName.isBlank()) Text("Profil adı", color = if(theme.isArtReferenceTheme()) homeMuted(theme) else Color(0xFF9EACC0), fontSize = 9.sp); inner() } }
                    )
                    ProfilePanelButton("Fotoğraf", Icons.Rounded.Person, Modifier.width(if (compact) 57.dp else 86.dp), onPickImage, compact)
                    FocusBox(Modifier.size(if (compact) 25.dp else 31.dp), RoundedCornerShape(7.dp), onClick = onDismiss) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, "Kapat", tint = if (focused) Color.White else theme.hues.a, modifier = Modifier.size(if (compact) 14.dp else 18.dp)) }
                    }
                }
                if (hayCastUrl.isNotBlank()) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = .055f))
                            .padding(if (compact) 5.dp else 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val styledUrl = HayCastApprovedLayout.pairingUrl(hayCastUrl, theme.id)
                        val qr = remember(styledUrl) { runCatching { HayTvPhoneRemote.qrCode(styledUrl, 320).asImageBitmap() }.getOrNull() }
                        Box(
                            Modifier.size(if (compact) 76.dp else 112.dp)
                                .clip(RoundedCornerShape(7.dp)).background(Color.White).padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (qr != null) Image(qr, contentDescription = "HayCast bağlantı QR kodu", modifier = Modifier.fillMaxSize())
                            else Text("QR", color = Color.DarkGray, fontWeight = FontWeight.Black)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("HAYCAST • TV BAĞLANTISI", color = theme.hues.a, fontSize = if (compact) 7.sp else 9.sp, fontWeight = FontWeight.Black)
                            Text("Telefon kamerasıyla QR kodu okut. Eşleştirme isteğini TV'de onayla.", color = Color(0xFFD1DCEB), fontSize = if (compact) 6.sp else 8.sp, lineHeight = if (compact) 9.sp else 12.sp)
                            Text("Aynı ağda olman önerilir. QR, bu TV'nin bağlantı adresidir.", color = if(theme.isArtReferenceTheme()) homeMuted(theme) else Color(0xFF9EACC0), fontSize = if (compact) 5.sp else 7.sp)
                        }
                    }
                }
                if (!compact) Text("HIZLI KONTROLLER", color = theme.hues.a, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
                    ProfilePanelButton("Wi-Fi / Bluetooth", Icons.Rounded.Bluetooth, Modifier.weight(1f), onQuickSettings, compact)
                    ProfilePanelButton("Ekran", Icons.Rounded.Tune, Modifier.weight(1f), onDisplay, compact)
                    ProfilePanelButton("Görünüm", Icons.Rounded.Palette, Modifier.weight(1f), onTheme, compact)
                }
                Row(Modifier.fillMaxWidth().height(if (compact) 10.dp else 17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.VolumeUp, null, tint = theme.hues.a, modifier = Modifier.size(if (compact) 9.dp else 17.dp))
                    Text("SES", color = if(theme.isArtReferenceTheme()) homeInk(theme) else Color.White, fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                    Text("${(volume.toInt() * 100 / maxVolume)}%", color = theme.hues.a, fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.Bold)
                }
                Slider(value = volume.coerceIn(0f, maxVolume.toFloat()), onValueChange = {
                    volume = it
                    runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt().coerceIn(0, maxVolume), 0) }
                }, valueRange = 0f..maxVolume.toFloat(), modifier = Modifier.fillMaxWidth().height(if (compact) 14.dp else 30.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
                    ProfilePanelButton("Arka plan uygulamaları", Icons.Rounded.Apps, Modifier.weight(1f), onRecent, compact)
                    ProfilePanelButton("Bildirimler", Icons.Rounded.Notifications, Modifier.weight(1f), onNotifications, compact)
                    ProfilePanelButton("Ayarlar", Icons.Rounded.Settings, Modifier.weight(1f), onSettings, compact)
                }
                FocusBox(Modifier.fillMaxWidth().height(if (compact) 18.dp else 30.dp), RoundedCornerShape(7.dp),
                    onClick = { onNameChange(editedName.ifBlank { "Profilim" }); onDismiss() }) { focused ->
                    Box(Modifier.fillMaxSize().background(theme.hues.a.copy(alpha = if (focused) .35f else .18f), RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
                        Text("PROFİLİ KAYDET", color = if(theme.isArtReferenceTheme()) homeInk(theme) else Color.White, fontSize = if (compact) 7.sp else 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePanelButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit, compact: Boolean = false) {
    FocusBox(modifier.height(if (compact) 21.dp else 44.dp), RoundedCornerShape(if (compact) 7.dp else 10.dp), onClick = onClick) { focused ->
        Row(Modifier.fillMaxSize().background(if (focused) LocalTheme.current.hues.a.copy(alpha = .24f) else Color.White.copy(alpha = .055f), RoundedCornerShape(if (compact) 7.dp else 10.dp)).padding(horizontal = if (compact) 4.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)) {
            Icon(icon, null, tint = if (focused) Color.White else LocalTheme.current.hues.a, modifier = Modifier.size(if (compact) 11.dp else 15.dp))
            Text(label, color = Color.White, fontSize = if (compact) 6.sp else 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
        }
    }
}

@Composable
private fun DeviceQuickChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, compact: Boolean = false, ultraCompact: Boolean = false, tiny: Boolean = false, onLongClick: () -> Unit = {}, onClick: () -> Unit) {
    val context = LocalContext.current
    val iconKey = if (label == "Wi-Fi") "wifi" else "sound"
    val hues = LocalTheme.current.hues
    val glassTheme = LocalTheme.current.id == "glass-label"
    val appearance = TopIconAppearancePrefs.get(context, iconKey)
    val elementAppearance = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, "top.$iconKey")
    val quickChipWidthScale = 0.85f + elementAppearance.width * 0.075f
    val quickChipHeightScale = 0.85f + elementAppearance.height * 0.075f
    val iconTint = when (LocalTheme.current.id) {
        "midnight" -> when (label) {
            "Wi-Fi" -> HayalMainDockPalette[2]
            "Ses" -> HayalMainDockPalette[4]
            else -> HayalMainDockPalette[8]
        }
        "glass-label" -> when (label) {
            "Wi-Fi" -> HayalDockAccentPalette[2]
            "Ses" -> HayalDockAccentPalette[4]
            else -> HayalDockAccentPalette[8]
        }
        else -> hues.a
    }
    FocusBox(Modifier.size(
        (if (tiny) 22.dp else if (ultraCompact) 23.dp else if (compact) 27.dp else 34.dp) * quickChipWidthScale,
        (if (tiny) 19.dp else if (ultraCompact) 23.dp else if (compact) 27.dp else 34.dp) * quickChipHeightScale
    ).then(themeElementMotion(elementAppearance)), TopIconAppearancePrefs.shape(context, iconKey), showFocusBorder = !glassTheme, bareSurface = glassTheme, onLongClick = onLongClick, onClick = onClick) { focused ->
        Box(Modifier.fillMaxSize().clip(TopIconAppearancePrefs.shape(context, iconKey))
            .then(if (appearance.shadow || elementAppearance.shadow > 1 || elementAppearance.glow > 0) Modifier.shadow((if (appearance.shadow) 6 else elementAppearance.shadow * 3 + elementAppearance.glow * 2).dp, TopIconAppearancePrefs.shape(context, iconKey)) else Modifier)
            .then(if (elementAppearance.backgroundPack > 0) Modifier.background(themeElementBackgroundBrush(elementAppearance, if (elementAppearance.background != 0x332A3548) Color(elementAppearance.background) else TopIconAppearancePrefs.background(context, iconKey, iconTint, focused), iconTint)) else if (elementAppearance.background != 0x332A3548) Modifier.background(Color(elementAppearance.background)) else if (appearance.iconBackground || appearance.ring) Modifier.background(TopIconAppearancePrefs.background(context, iconKey, iconTint, focused)) else Modifier)
            .then(if (appearance.outline && appearance.outlineWidth > 0) Modifier.border((appearance.outlineWidth * .6f).dp,
                TopIconAppearancePrefs.outlineColor(context, iconKey, iconTint), TopIconAppearancePrefs.shape(context, iconKey)) else Modifier),
            contentAlignment = Alignment.Center) {
            if (appearance.customGlyph.isNotBlank()) Text(appearance.customGlyph, color = TopIconAppearancePrefs.tint(context, iconKey, iconTint),
                fontSize = (if (tiny) 18 else if (ultraCompact) 17 else if (compact) 19 else 21).sp * TopIconAppearancePrefs.scale(context, iconKey),
                fontFamily = themeElementFontFamily(elementAppearance))
            else StyledTopIcon(
                icon = icon,
                contentDescription = label,
                tint = if (focused) Color.White else themeElementIconTint(elementAppearance, if (elementAppearance.foreground != 0xFFFFFFFF.toInt()) Color(elementAppearance.foreground) else TopIconAppearancePrefs.tint(context, iconKey, iconTint), iconTint),
                style = appearance.iconStyle,
                size = (if (tiny) 18.dp else if (ultraCompact) 17.dp else if (compact) 19.dp else 21.dp) * TopIconAppearancePrefs.scale(context, iconKey),
                rotation = appearance.rotation.toFloat()
            )
            if (focused) Box(Modifier.align(Alignment.BottomCenter).width(10.dp).height(2.dp)
                .clip(RoundedCornerShape(2.dp)).background(hues.a))
        }
    }
}

@Composable
private fun ActiveMediaRail(ui: UiCtx, mediaItems: List<MobileMediaContent>, compact: Boolean) {
    val context = LocalContext.current
    val previewPrefs = remember(context) { CardPreviewPrefs(context) }
    val lowDataPreviewMode = previewPrefs.lowDataMode()
    val trailersEnabled = previewPrefs.trailersEnabled() && !lowDataPreviewMode
    val livePreviewEnabled = previewPrefs.liveEnabled() && !lowDataPreviewMode
    val previewDelayMs = previewPrefs.delayMs()
    val mobilePreviewInput = !context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    var touchPreviewItemId by remember { mutableStateOf<String?>(null) }
    var appearanceTarget by remember { mutableStateOf<String?>(null) }
    var appearancePreviewModel by remember { mutableStateOf<Any?>(null) }
    // Farklı medya uygulamaları aynı içerik kimliğini kullanabilir.
    // Kart kimliğini paket + içerik kimliğiyle oluştur ve listeyi tekilleştir.
    val uniqueMediaItems = mediaItems.distinctBy { it.packageName + "|" + it.id }
    if (uniqueMediaItems.isEmpty()) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text("ŞU AN İZLENENLER VE SON OYNATILANLAR", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            items(uniqueMediaItems, key = { "active-${it.packageName}-${it.id}" }) { item ->
                val app = ui.apps.firstOrNull { it.pkg == item.packageName }
                val elementId = "media.${item.packageName}.${item.id}"
                val appearance = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, elementId)
                val backgroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "background")
                val backgroundPackCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "backgroundPack")
                val foregroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "foreground")
                val borderCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "border")
                val borderWidthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "borderWidth")
                val widthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "width")
                val heightCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "height")
                val overlayCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "overlay")
                val shape = RoundedCornerShape(listOf(0, 6, 12, 20, 28, 50)[appearance.radius.coerceIn(0, 5)].dp)
                val baseWidth = if (compact) 104.dp else 124.dp
                val baseHeight = if (compact) 132.dp else 150.dp
                val width = baseWidth * (if (widthCustomized) 0.70f + appearance.width * 0.15f else 1f)
                val height = baseHeight * (if (heightCustomized) 0.70f + appearance.height * 0.15f else 1f)
                FocusBox(
                    Modifier.width(width).height(height).then(themeElementMotion(appearance))
                        .then(if (appearance.shadow > 0) Modifier.shadow((appearance.shadow * 2).dp, shape, ambientColor = Color(appearance.shadowColor), spotColor = Color(appearance.shadowColor)) else Modifier)
                        .then(if (appearance.glow > 0) Modifier.shadow((appearance.glow * 4).dp, shape, clip = false,
                            ambientColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "glowColor")) Color(appearance.glowColor) else if (borderCustomized) Color(appearance.border) else LocalTheme.current.hues.a).copy(alpha = .58f),
                            spotColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "glowColor")) Color(appearance.glowColor) else if (borderCustomized) Color(appearance.border) else LocalTheme.current.hues.a).copy(alpha = .72f)) else Modifier),
                    shape,
                    onLongClick = {
                        appearancePreviewModel = item.artBitmap ?: item.artUri.takeIf { it.isNotBlank() }
                        appearanceTarget = elementId
                    },
                    onClick = {
                        if (mobilePreviewInput && !item.playing && touchPreviewItemId != item.id) {
                            touchPreviewItemId = item.id
                        } else {
                            touchPreviewItemId = null
                            if (app != null) ui.open(app) else runCatching { launchPkg(context, item.packageName) }
                        }
                    }
                ) { focused ->
                    val previewFocused = focused || (mobilePreviewInput && !item.playing && touchPreviewItemId == item.id)
                    var trailerVideoId by remember(item.id) { mutableStateOf<String?>(null) }
                    LaunchedEffect(previewFocused, item.id, app?.kind, trailersEnabled, previewDelayMs) {
                        trailerVideoId = null
                        if (previewFocused && trailersEnabled && app?.kind == Kind.VIDEO) {
                            delay(previewDelayMs)
                            trailerVideoId = withContext(Dispatchers.IO) {
                                HayalTrailerRepository.findLatestTrailer(context, item.title, "movie")
                            }
                        }
                    }
                    val fallbackBackground = if (focused) LocalTheme.current.hues.a.copy(alpha = .38f) else themeColor(Color(0xAA34465F), LocalTheme.current)
                    val customBackground = Color(appearance.background)
                    val cardBackground = if (backgroundCustomized) customBackground else fallbackBackground
                    val borderColor = if (borderCustomized) Color(appearance.border) else if (focused) themeColor(Color(0xFFB7C8FF), LocalTheme.current) else themeColor(Color(0x557B9CC4), LocalTheme.current)
                    val borderBrush = when (appearance.borderStyle.coerceIn(0, 3)) {
                        1 -> Brush.horizontalGradient(listOf(borderColor, LocalTheme.current.hues.a, borderColor))
                        2 -> Brush.linearGradient(listOf(borderColor.copy(alpha = .55f), Color.White.copy(alpha = .28f), borderColor.copy(alpha = .55f)))
                        3 -> Brush.sweepGradient(listOf(borderColor, LocalTheme.current.hues.a, LocalTheme.current.hues.b, borderColor))
                        else -> Brush.linearGradient(listOf(borderColor, borderColor))
                    }
                    Box(Modifier.fillMaxSize().clip(shape)
                        .background(if (backgroundPackCustomized && appearance.backgroundPack > 0) themeElementBackgroundBrush(appearance, cardBackground, LocalTheme.current.hues.a) else Brush.linearGradient(listOf(cardBackground, themeColor(Color(0x66202B3D), LocalTheme.current), themeColor(Color(0x553D5270), LocalTheme.current))))
                        .border(
                            if (borderWidthCustomized) appearance.borderWidth.coerceIn(0, 4).dp
                            else if (focused) (1.5f + appearance.glow * .25f).dp else 1.dp,
                            borderBrush, shape)) {
                        if (app != null) Image(app.icon, app.label, Modifier.align(Alignment.Center).size(38.dp))
                        val artwork: Any? = item.artBitmap ?: item.artUri.takeIf { it.isNotBlank() }
                        if (artwork != null) AsyncImage(model = artwork, contentDescription = item.title, modifier = Modifier.fillMaxSize().graphicsLayer { val zoom = 0.8f + appearance.artworkZoom.coerceIn(0, 4) * 0.1f; scaleX = zoom; scaleY = zoom }, alignment = androidx.compose.ui.BiasAlignment((appearance.artworkPositionX.coerceIn(0, 4) - 2) * 0.5f, (appearance.artworkPositionY.coerceIn(0, 4) - 2) * 0.5f), contentScale = when (appearance.artworkFit) {
                            2 -> androidx.compose.ui.layout.ContentScale.Fit
                            3 -> androidx.compose.ui.layout.ContentScale.FillBounds
                            else -> androidx.compose.ui.layout.ContentScale.Crop
                        })
                        if (previewFocused && trailerVideoId != null) SilentYouTubeTrailerPreview(trailerVideoId!!, Modifier.fillMaxSize())
                        if (overlayCustomized && appearance.overlay > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .10f, .18f, .28f, .40f)[appearance.overlay.coerceIn(0, 4)])))
                        if (!overlayCustomized) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, themeColor(Color(0xF0000000), LocalTheme.current)))))
                        Column(Modifier.align(when (appearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth().padding(listOf(3, 5, 7, 9, 12)[appearance.textPadding.coerceIn(0, 4)].dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (item.playing) Text("ŞİMDİ OYNATIYOR", color = themeColor(Color(0xFFFFD36F), LocalTheme.current), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            Text(item.title, color = if (foregroundCustomized) Color(appearance.foreground) else Color.White, fontSize = listOf(7, 8, 9, 10, 11)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "titleTextSize")) appearance.titleTextSize else appearance.textSize).coerceIn(0, 4)].sp, fontWeight = FontWeight.Bold, fontFamily = themeElementFontFamily(appearance), modifier = Modifier.fillMaxWidth().offset(y = ((appearance.titlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "titleAlignment")) appearance.titleAlignment else appearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(item.appName, color = if (foregroundCustomized) Color(appearance.foreground).copy(alpha = .82f) else themeColor(Color(0xFFCAD6E8), LocalTheme.current), fontSize = listOf(6, 7, 7, 8, 9)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "subtitleTextSize")) appearance.subtitleTextSize else appearance.textSize).coerceIn(0, 4)].sp, fontFamily = themeElementFontFamily(appearance), modifier = Modifier.fillMaxWidth().offset(y = ((appearance.subtitlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "subtitleAlignment")) appearance.subtitleAlignment else appearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
    appearanceTarget?.let { elementId ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = elementId,
            title = "Medya kartı görünümü",
            previewModel = appearancePreviewModel,
            onDismiss = { appearanceTarget = null; appearancePreviewModel = null }
        )
    }
}

/**
 * HayalOS TV — tek, kumanda odaklı ana ekran mimarisi.
 * Eski tema ekranlarından bağımsız yeni yerleşim: geniş spotlight,
 * sağ hızlı erişim paneli ve altta uygulama rafı.
 */
@Composable
private fun IptvCatalogRail(
    ui: UiCtx,
    catalog: List<IptvHomeItem>,
    kind: String,
    heading: String,
    compact: Boolean
) {
    val context = LocalContext.current
    val previewPrefs = remember(context) { CardPreviewPrefs(context) }
    val lowDataPreviewMode = previewPrefs.lowDataMode()
    val trailersEnabled = previewPrefs.trailersEnabled() && !lowDataPreviewMode
    val livePreviewEnabled = previewPrefs.liveEnabled() && !lowDataPreviewMode
    val previewDelayMs = previewPrefs.delayMs()
    val mobilePreviewInput = !context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    var touchPreviewEntryId by remember(kind) { mutableStateOf<String?>(null) }
    var appearanceTarget by remember { mutableStateOf<String?>(null) }
    var appearancePreviewModel by remember { mutableStateOf<Any?>(null) }
    // Bazı IPTV listeleri aynı kanal/film kimliğini birden fazla kez yayınlayabilir.
    // LazyRow anahtarları benzersiz olmalı; aksi halde Compose çalışma anında çöker.
    val entries = catalog.asSequence()
        .filter { it.kind == kind }
        .distinctBy { it.sourceId + "|" + it.id }
        .take(15)
        .toList()
    if (entries.isEmpty()) return
    val poster = kind == "movie" || kind == "series"
    val oceanTheme = LocalTheme.current.id == "ember"
    val hues = LocalTheme.current.hues
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(heading, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            items(entries, key = { "iptv-${it.sourceId}-${it.id}" }) { entry ->
                val elementId = "iptv.$kind.${entry.sourceId}.${entry.id}"
                val appearance = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, elementId)
                val backgroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "background")
                val backgroundPackCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "backgroundPack")
                val foregroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "foreground")
                val borderCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "border")
                val borderWidthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "borderWidth")
                val widthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "width")
                val heightCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "height")
                val overlayCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "overlay")
                val shape = RoundedCornerShape(listOf(0, 6, 12, 20, 28, 50)[appearance.radius.coerceIn(0, 5)].dp)
                val baseWidth = if (poster) if (compact) 76.dp else 88.dp else if (compact) 94.dp else 108.dp
                val baseHeight = if (poster) if (compact) 92.dp else 106.dp else if (compact) 66.dp else 76.dp
                FocusBox(
                    Modifier.width(baseWidth * (if (widthCustomized) 0.70f + appearance.width * 0.15f else 1f))
                        .height(baseHeight * (if (heightCustomized) 0.70f + appearance.height * 0.15f else 1f))
                        .then(themeElementMotion(appearance))
                        .then(if (appearance.shadow > 0) Modifier.shadow((appearance.shadow * 2).dp, shape, ambientColor = Color(appearance.shadowColor), spotColor = Color(appearance.shadowColor)) else Modifier)
                        .then(if (appearance.glow > 0) Modifier.shadow((appearance.glow * 4).dp, shape, clip = false,
                            ambientColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "glowColor")) Color(appearance.glowColor) else if (borderCustomized) Color(appearance.border) else LocalTheme.current.hues.a).copy(alpha = .58f),
                            spotColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "glowColor")) Color(appearance.glowColor) else if (borderCustomized) Color(appearance.border) else LocalTheme.current.hues.a).copy(alpha = .72f)) else Modifier),
                    shape,
                    onLongClick = {
                        appearancePreviewModel = entry.logo.takeIf { it.isNotBlank() }
                        appearanceTarget = elementId
                    },
                    onClick = {
                        if (mobilePreviewInput && touchPreviewEntryId != entry.id) touchPreviewEntryId = entry.id
                        else { touchPreviewEntryId = null; ui.go("iptv") }
                    }
                ) { focused ->
                    val previewFocused = focused || (mobilePreviewInput && touchPreviewEntryId == entry.id)
                    var trailerVideoId by remember(entry.id) { mutableStateOf<String?>(null) }
                    var livePreviewUrl by remember(entry.sourceId, entry.id) { mutableStateOf<String?>(null) }
                    LaunchedEffect(previewFocused, entry.sourceId, entry.id, kind, trailersEnabled, livePreviewEnabled, previewDelayMs) {
                        trailerVideoId = null
                        livePreviewUrl = null
                        if (previewFocused && trailersEnabled && kind in setOf("movie", "series")) {
                            delay(previewDelayMs)
                            trailerVideoId = withContext(Dispatchers.IO) {
                                HayalTrailerRepository.findLatestTrailer(context, entry.title, kind)
                            }
                            if (trailerVideoId == null && kind == "series") {
                                livePreviewUrl = IptvHomeContentRepository.resolveLatestEpisodePreview(context, entry.sourceId, entry.id)
                            }
                        } else if (previewFocused && livePreviewEnabled && kind == "live") {
                            delay(previewDelayMs)
                            livePreviewUrl = IptvHomeContentRepository.resolvePreviewStream(context, entry.sourceId, entry.id)
                        }
                    }
                    val customBackground = Color(appearance.background)
                    val backgroundBrush = if (backgroundPackCustomized && appearance.backgroundPack > 0) themeElementBackgroundBrush(appearance, if (backgroundCustomized) customBackground else hues.a.copy(alpha = .20f), hues.a) else if (backgroundCustomized) Brush.linearGradient(listOf(customBackground, customBackground)) else if (oceanTheme) Brush.linearGradient(listOf(hues.a.copy(alpha = if (focused) .30f else .13f), Color(0xFF102638), hues.b.copy(alpha = .18f))) else Brush.linearGradient(listOf(if (focused) LocalTheme.current.hues.a.copy(alpha = .38f) else customBackground, customBackground.copy(alpha = .82f), themeColor(Color(0x553D5270), LocalTheme.current)))
                    val defaultBorderBase = if (borderCustomized) Color(appearance.border) else if (focused) themeColor(Color(0xFFB7C8FF), LocalTheme.current) else themeColor(Color(0x557B9CC4), LocalTheme.current)
                    val borderBrush = if (appearance.borderStyle > 0) themeElementBorderBrush(appearance, defaultBorderBase, hues.a)
                        else if (borderCustomized) Brush.horizontalGradient(listOf(Color(appearance.border), Color(appearance.border).copy(alpha = .75f))) else if (oceanTheme) Brush.horizontalGradient(listOf(hues.a.copy(alpha = if (focused) 1f else .65f), hues.b.copy(alpha = .75f), hues.c.copy(alpha = .65f))) else Brush.horizontalGradient(listOf(Color(appearance.border), Color(appearance.border).copy(alpha = .75f)))
                    Box(Modifier.fillMaxSize().clip(shape)
                        .background(backgroundBrush)
                        .border(
                            if (borderWidthCustomized) appearance.borderWidth.coerceIn(0, 4).dp
                            else if (focused) 2.dp else 1.dp,
                            borderBrush, shape)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (kind == "live") "CANLI TV" else "HAYALOS", color = themeColor(Color(0xFF9EACC0), LocalTheme.current), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        if (entry.logo.isNotBlank()) {
                            AsyncImage(
                                model = entry.logo,
                                contentDescription = entry.title,
                                modifier = Modifier.fillMaxSize().graphicsLayer { val zoom = 0.8f + appearance.artworkZoom.coerceIn(0, 4) * 0.1f; scaleX = zoom; scaleY = zoom },
                                alignment = androidx.compose.ui.BiasAlignment((appearance.artworkPositionX.coerceIn(0, 4) - 2) * 0.5f, (appearance.artworkPositionY.coerceIn(0, 4) - 2) * 0.5f),
                                contentScale = when (appearance.artworkFit) {
                                    1 -> androidx.compose.ui.layout.ContentScale.Crop
                                    2 -> androidx.compose.ui.layout.ContentScale.Fit
                                    3 -> androidx.compose.ui.layout.ContentScale.FillBounds
                                    else -> if (poster) androidx.compose.ui.layout.ContentScale.Crop else androidx.compose.ui.layout.ContentScale.Fit
                                }
                            )
                        }
                        if (previewFocused && kind in setOf("live", "series") && livePreviewUrl != null) {
                            SilentLiveCardPreview(livePreviewUrl!!, Modifier.fillMaxSize())
                        }
                        if (previewFocused && trailerVideoId != null) {
                            SilentYouTubeTrailerPreview(trailerVideoId!!, Modifier.fillMaxSize())
                        }
                        if (overlayCustomized && appearance.overlay > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .10f, .18f, .28f, .40f)[appearance.overlay.coerceIn(0, 4)])))
                        if (!overlayCustomized) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, themeColor(Color(0xF0000000), LocalTheme.current)))))
                        Column(Modifier.align(when (appearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth().padding(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "textPadding")) listOf(3, 5, 7, 9, 12)[appearance.textPadding.coerceIn(0, 4)].dp else 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(entry.title, color = if (foregroundCustomized) Color(appearance.foreground) else Color.White, fontSize = listOf(6, 7, 8, 9, 10)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "titleTextSize")) appearance.titleTextSize else appearance.textSize).coerceIn(0, 4)].sp, fontWeight = FontWeight.Bold, fontFamily = themeElementFontFamily(appearance), modifier = Modifier.fillMaxWidth().offset(y = ((appearance.titlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "titleAlignment")) appearance.titleAlignment else appearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(entry.group.ifBlank { entry.sourceName }, color = if (foregroundCustomized) Color(appearance.foreground).copy(alpha = .82f) else themeColor(Color(0xFFCAD6E8), LocalTheme.current), fontSize = listOf(5, 6, 7, 8, 9)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "subtitleTextSize")) appearance.subtitleTextSize else appearance.textSize).coerceIn(0, 4)].sp, fontFamily = themeElementFontFamily(appearance), modifier = Modifier.fillMaxWidth().offset(y = ((appearance.subtitlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, LocalTheme.current.id, elementId, "subtitleAlignment")) appearance.subtitleAlignment else appearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
    appearanceTarget?.let { elementId ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = elementId,
            title = when (kind) { "movie" -> "Film kartı görünümü"; "series" -> "Dizi kartı görünümü"; else -> "TV kartı görünümü" },
            previewModel = appearancePreviewModel,
            onDismiss = { appearanceTarget = null; appearancePreviewModel = null }
        )
    }
}

@Composable
private fun PublishedContentRail(ui: UiCtx, compact: Boolean) {
    val context = LocalContext.current
    val mobile = !context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val previewPrefs = remember(context) { CardPreviewPrefs(context) }
    val previewsEnabled = previewPrefs.trailersEnabled() && !previewPrefs.lowDataMode()
    val previewDelay = previewPrefs.delayMs()
    var touchPreviewItemId by remember { mutableStateOf<String?>(null) }
    var programs by remember { mutableStateOf(emptyList<TvContentItem>()) }
    var mobileItems by remember { mutableStateOf(emptyList<MobileMediaContent>()) }
    var iptvCatalog by remember { mutableStateOf(emptyList<IptvHomeItem>()) }
    var posterOverrides by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var permissionGranted by remember { mutableStateOf(false) }
    var mobileMediaAccess by remember { mutableStateOf(false) }
    var contentAppearanceTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(context, mobile) {
        // Ana ekranın ilk karesi çizildikten sonra içerik kaynaklarını tara.
        delay(650L)
        // Üretici TV yazılımı bildirim köprüsünü ayırmış olabilir.
        // Kullanıcı erişimi önceden verdiyse medya oturumlarını okumadan önce yeniden bağlanmayı iste.
        HayalNotificationListener.rebindIfAllowed(context)
        while (true) {
            try {
            if (mobile) {
                runCatching {
                    withContext(Dispatchers.IO) { MobileMediaContentRepository.refresh(context) }
                }.getOrNull()?.let { snapshot ->
                    mobileMediaAccess = snapshot.listenerAccess
                    // Medya uygulaması launcher kataloğunda görünmese bile Android'in yayınladığı oturumu göster.
                    mobileItems = snapshot.items
                }
                programs = emptyList()
                permissionGranted = false
            } else {
                // TV Provider erişimi çoğu üretici cihazında sistem-imzalı izin gerektirir.
                // Bu nedenle aktif medya oturumlarını da oku.
                permissionGranted = runCatching {
                    context.checkSelfPermission("android.permission.READ_TV_LISTINGS") == PackageManager.PERMISSION_GRANTED
                }.getOrDefault(false)
                runCatching {
                    withContext(Dispatchers.IO) { MobileMediaContentRepository.refresh(context) }
                }.getOrNull()?.let { snapshot ->
                    mobileMediaAccess = snapshot.listenerAccess
                    mobileItems = snapshot.items
                }
                programs = if (permissionGranted) runCatching {
                    withContext(Dispatchers.IO) { TvContentRepository.readPublishedPrograms(context) }
                }.getOrDefault(emptyList()) else emptyList()
            }
            // Bozuk/erişilemeyen IPTV önbelleği ana ekranın Compose görevini düşürmemeli.
            iptvCatalog = runCatching {
                withContext(Dispatchers.IO) { IptvHomeContentRepository.read(context) }
            }.getOrDefault(emptyList())
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // Bir üretici medya servisi veya bozuk kaynak kaydı ana ekranı çökertmesin.
            }
            delay(if (mobile) 6_000L else 20_000L)
        }
    }

    // Bazı TV Provider uygulamaları farklı satırlara aynı içerik kimliğini verebilir.
    // LazyRow için kimlikleri tekilleştir; yinelenen anahtar Compose çökmesine yol açabilir.
    val ranked = programs.distinctBy { it.id }.sortedWith(
        compareByDescending<TvContentItem> { ui.store.counts[it.packageName] ?: 0 }
            .thenByDescending { it.lastEngagement }
    ).take(15)
    // Medya sağlayıcıları aynı kimliği birden fazla kez döndürebilir.
    // LazyRow anahtar çakışmasını önlemek için sıralamadan önce tekilleştir.
    val recentMobile = mobileItems.distinctBy { it.id }.sortedWith(
        compareByDescending<MobileMediaContent> { it.playing }
            .thenByDescending { it.lastPlayedAt }
    ).take(15)

    // TV uygulamaları poster paylaşmadığında oynatılan başlık için herkese açık mağaza
    // görseli ara. Sonuçlar yerel önbelleğe alınır; ana ekran çizimini bekletmez.
    LaunchedEffect(
        context,
        ranked.map { "${it.id}|${it.title}|${it.posterUri}" },
        recentMobile.map { "${it.id}|${it.title}|${it.artUri}" }
    ) {
        try {
            val requests = buildList {
                ranked.filter { it.posterUri.isBlank() }.forEach { add("tv:${it.id}" to it.title) }
                recentMobile.filter { item ->
                    item.artUri.isBlank() && ui.apps.any { it.pkg == item.packageName && it.kind == Kind.VIDEO }
                }.forEach { add("media:${it.id}" to it.title) }
            }.distinctBy { it.second.trim().lowercase(Locale.ROOT) }.take(15)
            val resolved = requests.map { (key, title) ->
                async(Dispatchers.IO) {
                    runCatching { HayalPosterRepository.findPoster(context, title, "media") }
                        .getOrNull()?.let { key to it }
                }
            }.awaitAll().filterNotNull().toMap()
            if (resolved.isNotEmpty()) posterOverrides = posterOverrides + resolved
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            throw cancel
        } catch (_: Exception) {
            // Poster servisi erişilemezse mevcut gerçek medya kartları gösterilmeye devam eder.
        }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (mobile) "UYGULAMALARINDAN SON İÇERİKLER" else "UYGULAMALARINDAN İÇERİKLER",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                when {
                    mobile && recentMobile.isNotEmpty() -> "${recentMobile.size} kayıt"
                    mobile && mobileMediaAccess -> "Oynatma bekleniyor"
                    mobile -> "Medya erişimi gerekli"
                    permissionGranted -> "${ranked.size} içerik"
                    recentMobile.isNotEmpty() -> "${recentMobile.size} oynatma"
                    mobileMediaAccess -> "Oynatma bekleniyor"
                    else -> "Medya erişimi gerekli"
                },
                color = themeColor(Color(0xFF9EACC0), LocalTheme.current),
                fontSize = 8.sp
            )
        }

        if (mobile || (ranked.isEmpty() && recentMobile.isNotEmpty())) {
            if (recentMobile.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        if (mobileMediaAccess) {
                            if (mobile) "Bir video veya müzik uygulamasında içerik oynat. Uygulama Android medya oturumu ya da medya bildirimi yayınladığında son içerik burada görünür."
                            else "Bir TV uygulamasında video oynat. Uygulama Android medya oturumu veya medya bildirimi yayınladığında içerik burada görünür."
                        } else {
                            "İzlenen içerikleri ve uygulamaların paylaştığı kapakları göstermek için HayalOS Bildirim Köprüsü erişimini aç."
                        },
                        color = themeColor(Color(0xFF9EACC0), LocalTheme.current),
                        fontSize = 9.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!mobileMediaAccess) {
                        GlassButton("Medya erişimini aç", Icons.Rounded.Notifications) {
                            ui.go("notif")
                        }
                    }
                }
            } else {
                LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(recentMobile, key = { it.id }) { item ->
                        val app = ui.apps.firstOrNull { it.pkg == item.packageName }
                        val itemTheme = LocalTheme.current
                        val itemAppearanceId = "media.content.${item.id}"
                        val itemAppearance = ThemeElementAppearancePrefs.get(context, itemTheme.id, itemAppearanceId)
                        val itemCustomized = ThemeElementAppearancePrefs.isCustomized(context, itemTheme.id, itemAppearanceId)
                        val itemOverlayCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "overlay")
                        val itemShape = RoundedCornerShape(listOf(0, 6, 12, 20, 28, 50)[itemAppearance.radius.coerceIn(0, 5)].dp)
                        FocusBox(
                            Modifier.width((if (compact) 128.dp else 154.dp) * (if (itemCustomized) 0.70f + itemAppearance.width * 0.15f else 1f))
                                .height((if (compact) 156.dp else 184.dp) * (if (itemCustomized) 0.70f + itemAppearance.height * 0.15f else 1f))
                                .then(if (itemCustomized && itemAppearance.shadow > 0) Modifier.shadow((itemAppearance.shadow * 2).dp, itemShape, ambientColor = Color(itemAppearance.shadowColor), spotColor = Color(itemAppearance.shadowColor)) else Modifier)
                                .then(if (itemCustomized && itemAppearance.glow > 0) Modifier.shadow((itemAppearance.glow * 4).dp, itemShape, clip = false, ambientColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "glowColor")) Color(itemAppearance.glowColor) else itemTheme.hues.a).copy(alpha = .58f), spotColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "glowColor")) Color(itemAppearance.glowColor) else itemTheme.hues.a).copy(alpha = .72f)) else Modifier)
                                .then(if (itemCustomized) themeElementMotion(itemAppearance) else Modifier),
                            itemShape,
                            onLongClick = { contentAppearanceTarget = itemAppearanceId to item.title },
                            onClick = {
                                if (mobile && !item.playing && touchPreviewItemId != item.id) {
                                    touchPreviewItemId = item.id
                                } else {
                                    touchPreviewItemId = null
                                    if (app != null) ui.open(app) else {
                                        runCatching { launchPkg(context, item.packageName) }
                                    }
                                }
                            }
                        ) { focused ->
                            val previewFocused = focused || (mobile && !item.playing && touchPreviewItemId == item.id)
                            var trailerVideoId by remember(item.id) { mutableStateOf<String?>(null) }
                            LaunchedEffect(previewFocused, item.id, item.title, app?.kind, previewsEnabled, previewDelay) {
                                trailerVideoId = null
                                if (previewFocused && previewsEnabled && app?.kind == Kind.VIDEO) {
                                    delay(previewDelay)
                                    trailerVideoId = withContext(Dispatchers.IO) {
                                        HayalTrailerRepository.findLatestTrailer(context, item.title, "movie")
                                    }
                                }
                            }
                            Box(
                                Modifier.fillMaxSize()
                                    .clip(itemShape)
                                    .background(if (focused) SolidColor(themeColor(Color(0xFF34465F), itemTheme))
                                        else if (itemAppearance.backgroundPack > 0 || itemAppearance.background != 0x332A3548) themeElementBackgroundBrush(itemAppearance, Color(itemAppearance.background), itemTheme.hues.a)
                                        else Brush.linearGradient(listOf(themeColor(Color(0xAA34465F), itemTheme), themeColor(Color(0x66202B3D), itemTheme), themeColor(Color(0x553D5270), itemTheme))))
                                    .border(
                                        if (itemCustomized && itemAppearance.borderWidth == 0) 0.dp else if (focused) 2.dp else if (itemCustomized) itemAppearance.borderWidth.coerceIn(0, 4).dp else 1.dp,
                                        themeElementBorderBrush(itemAppearance, if (itemCustomized && itemAppearance.borderWidth == 0) Color.Transparent else if (focused) themeColor(Color(0xFFB7C8FF), itemTheme) else if (itemAppearance.border != 0x667E9AB8) Color(itemAppearance.border) else themeColor(Color(0x557B9CC4), itemTheme), itemTheme.hues.a),
                                        itemShape
                                    )
                            ) {
                                val artwork: Any? = item.artBitmap
                                    ?: posterOverrides["media:${item.id}"]
                                    ?: item.artUri.takeIf { it.isNotBlank() }
                                // Uzak kapak adresi açılamazsa uygulama simgesi altta kalır.
                                if (app != null) {
                                    Image(
                                        app.icon,
                                        app.label,
                                        Modifier.align(Alignment.Center).size(38.dp)
                                    )
                                }
                                if (artwork != null) {
                                    AsyncImage(
                                        model = artwork,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                }
                                if (previewFocused && trailerVideoId != null) {
                                    SilentYouTubeTrailerPreview(trailerVideoId!!, Modifier.fillMaxSize())
                                }
                                if (itemCustomized && itemAppearance.overlay > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .10f, .18f, .28f, .40f)[itemAppearance.overlay.coerceIn(0, 4)])))
                                Box(
                                    Modifier.fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, themeColor(Color(0xF0000000), LocalTheme.current))))
                                )
                                Column(
                                    Modifier.align(when (itemAppearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth().padding(listOf(3, 5, 7, 9, 12)[itemAppearance.textPadding.coerceIn(0, 4)].dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (item.playing) {
                                        Text("ŞİMDİ OYNATIYOR", color = themeColor(Color(0xFFFFD36F), LocalTheme.current), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        item.title,
                                        color = if (itemCustomized) Color(itemAppearance.foreground) else Color.White,
                                        fontFamily = if (itemCustomized) themeElementFontFamily(itemAppearance) else androidx.compose.ui.text.font.FontFamily.Default,
                                        fontSize = if (itemCustomized) listOf(7, 8, 9, 10, 11)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "titleTextSize")) itemAppearance.titleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        modifier = Modifier.fillMaxWidth().offset(y = ((itemAppearance.titlePositionY.coerceIn(0, 4) - 2) * 3).dp),
                                        textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "titleAlignment")) itemAppearance.titleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start },
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        item.appName,
                                        color = if (itemCustomized) Color(itemAppearance.foreground).copy(alpha = .82f) else themeColor(Color(0xFFCAD6E8), LocalTheme.current),
                                        fontFamily = if (itemCustomized) themeElementFontFamily(itemAppearance) else androidx.compose.ui.text.font.FontFamily.Default,
                                        fontSize = if (itemCustomized) listOf(6, 7, 7, 8, 9)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "subtitleTextSize")) itemAppearance.subtitleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else 7.sp,
                                        maxLines = 1,
                                        modifier = Modifier.fillMaxWidth().offset(y = ((itemAppearance.subtitlePositionY.coerceIn(0, 4) - 2) * 3).dp),
                                        textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "subtitleAlignment")) itemAppearance.subtitleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start },
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.durationMs > 0L) {
                                        val progress = (item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f)
                                        Box(
                                            Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(3.dp))
                                                .background(themeColor(Color(0x668B9AAF), LocalTheme.current))
                                        ) {
                                            Box(
                                                Modifier.fillMaxWidth(progress).height(3.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(themeColor(Color(0xFFFFD36F), LocalTheme.current))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "Gösterilenler uygulamaların Android'e verdiği oynatma bilgisidir; tam film/dizi kataloğu değildir.",
                    color = themeColor(Color(0xFF788BA5), LocalTheme.current),
                    fontSize = 8.sp,
                    maxLines = 2
                )
            }
        } else if (ranked.isEmpty()) {
            Text(
                if (mobileMediaAccess) "Henüz içerik oynatılmadı. Bir TV uygulamasında video başlat; desteklenen medya oturumları burada görünecek."
                else "TV uygulamalarının tüm katalogları Android tarafından üçüncü taraf başlatıcılara açılmaz. Oynatma bilgileri için Bildirim Köprüsü erişimini etkinleştir.",
                color = themeColor(Color(0xFF9EACC0), LocalTheme.current),
                fontSize = 9.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
            )
        } else {
            LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                items(ranked, key = { it.id }) { program ->
                    val app = ui.apps.firstOrNull { it.pkg == program.packageName }
                    val itemTheme = LocalTheme.current
                    val itemAppearanceId = "media.tv.${program.id}"
                    val itemAppearance = ThemeElementAppearancePrefs.get(context, itemTheme.id, itemAppearanceId)
                    val itemCustomized = ThemeElementAppearancePrefs.isCustomized(context, itemTheme.id, itemAppearanceId)
                    val itemOverlayCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "overlay")
                    val itemShape = RoundedCornerShape(listOf(0, 6, 12, 20, 28, 50)[itemAppearance.radius.coerceIn(0, 5)].dp)
                    FocusBox(
                        Modifier.width((if (compact) 116.dp else 142.dp) * (if (itemCustomized) 0.70f + itemAppearance.width * 0.15f else 1f))
                            .height((if (compact) 142.dp else 170.dp) * (if (itemCustomized) 0.70f + itemAppearance.height * 0.15f else 1f))
                            .then(if (itemCustomized && itemAppearance.shadow > 0) Modifier.shadow((itemAppearance.shadow * 2).dp, itemShape, ambientColor = Color(itemAppearance.shadowColor), spotColor = Color(itemAppearance.shadowColor)) else Modifier)
                                .then(if (itemCustomized && itemAppearance.glow > 0) Modifier.shadow((itemAppearance.glow * 4).dp, itemShape, clip = false, ambientColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "glowColor")) Color(itemAppearance.glowColor) else itemTheme.hues.a).copy(alpha = .58f), spotColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "glowColor")) Color(itemAppearance.glowColor) else itemTheme.hues.a).copy(alpha = .72f)) else Modifier)
                            .then(if (itemCustomized) themeElementMotion(itemAppearance) else Modifier),
                        itemShape,
                        onLongClick = { contentAppearanceTarget = itemAppearanceId to program.title },
                        onClick = {
                            val launched = runCatching {
                                if (program.intentUri.isBlank()) error("Bu içerik için doğrudan açma bağlantısı yok.")
                                val intent = Intent.parseUri(program.intentUri, Intent.URI_INTENT_SCHEME)
                                context.startActivity(intent)
                            }.isSuccess
                            if (!launched) {
                                if (app != null) ui.open(app)
                                else runCatching {
                                    launchPkg(context, program.packageName)
                                }
                            }
                        }
                    ) { focused ->
                        Box(Modifier.fillMaxSize().clip(itemShape)
                            .background(if (focused) SolidColor(themeColor(Color(0xFF34465F), itemTheme))
                                else if (itemAppearance.backgroundPack > 0 || itemAppearance.background != 0x332A3548) themeElementBackgroundBrush(itemAppearance, Color(itemAppearance.background), itemTheme.hues.a)
                                else Brush.linearGradient(listOf(themeColor(Color(0xAA34465F), itemTheme), themeColor(Color(0x66202B3D), itemTheme), themeColor(Color(0x553D5270), itemTheme))))
                            .border(if (itemCustomized && itemAppearance.borderWidth == 0) 0.dp else if (focused) 2.dp else if (itemCustomized) itemAppearance.borderWidth.coerceIn(0, 4).dp else 1.dp,
                                themeElementBorderBrush(itemAppearance, if (itemCustomized && itemAppearance.borderWidth == 0) Color.Transparent else if (focused) themeColor(Color(0xFFB7C8FF), itemTheme) else if (itemAppearance.border != 0x667E9AB8) Color(itemAppearance.border) else themeColor(Color(0x557B9CC4), itemTheme), itemTheme.hues.a), itemShape)) {
                            // Poster yüklenemezse boş kart yerine uygulama simgesi görünür.
                            if (app != null) {
                                Image(app.icon, app.label, Modifier.align(Alignment.Center).size(34.dp))
                            }
                            if (program.posterUri.isNotBlank()) {
                                AsyncImage(
                                    model = posterOverrides["tv:${program.id}"] ?: program.posterUri,
                                    contentDescription = program.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                            if (itemCustomized && itemAppearance.overlay > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .10f, .18f, .28f, .40f)[itemAppearance.overlay.coerceIn(0, 4)])))
                            if (!itemOverlayCustomized) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, themeColor(Color(0xF0000000), LocalTheme.current)))))
                            Column(Modifier.align(when (itemAppearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth().padding(listOf(3, 5, 7, 9, 12)[itemAppearance.textPadding.coerceIn(0, 4)].dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(program.title, color = if (itemCustomized) Color(itemAppearance.foreground) else Color.White, fontSize = if (itemCustomized) listOf(6, 7, 8, 9, 10)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "titleTextSize")) itemAppearance.titleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else 8.sp, fontFamily = if (itemCustomized) themeElementFontFamily(itemAppearance) else androidx.compose.ui.text.font.FontFamily.Default, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().offset(y = ((itemAppearance.titlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "titleAlignment")) itemAppearance.titleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(app?.label ?: program.packageName.substringAfterLast('.'), color = if (itemCustomized) Color(itemAppearance.foreground).copy(alpha = .82f) else themeColor(Color(0xFFCAD6E8), LocalTheme.current), fontSize = if (itemCustomized) listOf(5, 6, 7, 8, 9)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "subtitleTextSize")) itemAppearance.subtitleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else 7.sp, fontFamily = if (itemCustomized) themeElementFontFamily(itemAppearance) else androidx.compose.ui.text.font.FontFamily.Default, modifier = Modifier.fillMaxWidth().offset(y = ((itemAppearance.subtitlePositionY.coerceIn(0, 4) - 2) * 3).dp), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(context, itemTheme.id, itemAppearanceId, "subtitleAlignment")) itemAppearance.subtitleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        IptvCatalogRail(ui, iptvCatalog, "movie", "FİLM KÜTÜPHANESİ", compact)
        IptvCatalogRail(ui, iptvCatalog, "series", "DİZİ KÜTÜPHANESİ", compact)
        IptvCatalogRail(ui, iptvCatalog, "live", "CANLI TV KANALLARI", compact)
    }
    contentAppearanceTarget?.let { target ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = target.first,
            title = target.second,
            onDismiss = { contentAppearanceTarget = null }
        )
    }
}

internal data class MosaicMediaEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val artwork: String,
    val packageName: String,
    val kind: String,
    val timestamp: Long,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val intentUri: String = "",
    val sourceId: String = "",
    val sourceItemId: String = "",
    val streamUrl: String = "",
    val genres: String = "",
    val artworkBitmap: android.graphics.Bitmap? = null,
    val description: String = "",
    val releaseYear: String = "",
    val rating: String = "",
    val imdbId: String = "",
    val sourceName: String = "",
    val cast: String = ""
)

internal object ContinueShelfPrefs {
    private var loadedTheme: String? = null
    private fun storageKey(themeId:String,key:String)=if(themeId=="midnight")key else "theme.$themeId.$key"
    private fun defaultCount(themeId:String)=PremiumHomeLayout.forWindow(themeId,960f,540f).defaultContinueCount
    val count = mutableIntStateOf(4)
    val gap = mutableIntStateOf(1)
    val radius = mutableIntStateOf(2)
    val widthInset = mutableIntStateOf(1)
    val heightInset = mutableIntStateOf(1)
    val border = mutableIntStateOf(1)
    val textScale = mutableIntStateOf(2)
    val headingBackground = mutableIntStateOf(0)
    val headingTextColor = mutableIntStateOf(0)
    val headingSize = mutableIntStateOf(3)
    val headingWidth = mutableIntStateOf(2)
    val headingHeight = mutableIntStateOf(0)
    val headingRadius = mutableIntStateOf(2)
    val headingX = mutableIntStateOf(1)
    val headingY = mutableIntStateOf(0)
    val headingWeight = mutableIntStateOf(1)
    fun load(context: android.content.Context, themeId:String=ThemeAppearanceScope.currentId()) {
        if (loadedTheme==themeId) return
        val p = context.getSharedPreferences("hayalos_continue_shelf", 0)
        fun pref(key:String,default:Int)=p.getInt(storageKey(themeId,key),default)
        count.intValue = pref("count",defaultCount(themeId)).coerceIn(1,10)
        gap.intValue = pref("gap", 1).coerceIn(0, 4)
        radius.intValue = pref("radius", 2).coerceIn(0, 5)
        widthInset.intValue = pref("widthInset", pref("inset", 1)).coerceIn(0, 4)
        heightInset.intValue = pref("heightInset", pref("inset", 1)).coerceIn(0, 4)
        border.intValue = pref("border", 1).coerceIn(0, 3)
        textScale.intValue = pref("textScale", 2).coerceIn(0, 4)
        headingBackground.intValue = pref("headingBackground", 0).coerceIn(0, 7)
        headingTextColor.intValue = pref("headingTextColor", 0).coerceIn(0, 7)
        headingSize.intValue = pref("headingSize", 3).coerceIn(0, 4)
        headingWidth.intValue = pref("headingWidth", 2).coerceIn(0, 3)
        headingHeight.intValue = pref("headingHeight", 0).coerceIn(0, 3)
        headingRadius.intValue = pref("headingRadius", 2).coerceIn(0, 5)
        headingX.intValue = pref("headingX", 1).coerceIn(0, 3)
        headingY.intValue = pref("headingY", 0).coerceIn(0, 3)
        headingWeight.intValue = pref("headingWeight", 1).coerceIn(0, 2)
        loadedTheme=themeId
    }
    fun set(context: android.content.Context, key: String, value: Int) {
        val themeId=ThemeAppearanceScope.currentId()
        load(context,themeId)
        val bounded = when (key) {
            "count" -> value.coerceIn(1, 10)
            "gap" -> value.coerceIn(0, 4)
            "radius" -> value.coerceIn(0, 5)
            "widthInset", "heightInset" -> value.coerceIn(0, 4)
            "border" -> value.coerceIn(0, 3)
            "headingBackground", "headingTextColor" -> value.coerceIn(0, 7)
            "headingSize", "headingWeight" -> value.coerceIn(0, 4).coerceAtMost(if (key == "headingWeight") 2 else 4)
            "headingWidth", "headingHeight", "headingX", "headingY" -> value.coerceIn(0, 3)
            "headingRadius" -> value.coerceIn(0, 5)
            else -> value.coerceIn(0, 4)
        }
        when (key) {
            "count" -> count.intValue = bounded
            "gap" -> gap.intValue = bounded
            "radius" -> radius.intValue = bounded
            "widthInset" -> widthInset.intValue = bounded
            "heightInset" -> heightInset.intValue = bounded
            "border" -> border.intValue = bounded
            "textScale" -> textScale.intValue = bounded
            "headingBackground" -> headingBackground.intValue = bounded
            "headingTextColor" -> headingTextColor.intValue = bounded
            "headingSize" -> headingSize.intValue = bounded
            "headingWidth" -> headingWidth.intValue = bounded
            "headingHeight" -> headingHeight.intValue = bounded
            "headingRadius" -> headingRadius.intValue = bounded
            "headingX" -> headingX.intValue = bounded
            "headingY" -> headingY.intValue = bounded
            "headingWeight" -> headingWeight.intValue = bounded.coerceAtMost(2)
        }
        context.getSharedPreferences("hayalos_continue_shelf", 0).edit().putInt(storageKey(themeId,key),bounded).apply()
    }
    fun reset(context: android.content.Context) {
        load(context)
        mapOf("count" to defaultCount(ThemeAppearanceScope.currentId()), "gap" to 1, "radius" to 2, "widthInset" to 1,
            "heightInset" to 1, "border" to 1, "textScale" to 2,
            "headingBackground" to 0, "headingTextColor" to 0, "headingSize" to 3,
            "headingWidth" to 2, "headingHeight" to 0, "headingRadius" to 2,
            "headingX" to 1, "headingY" to 0, "headingWeight" to 1
        ).forEach { (key, value) -> set(context, key, value) }
    }

    internal fun clearCache() { loadedTheme = null }

}

@Composable
private fun ContinueShelfAppearanceDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    ContinueShelfPrefs.load(context)
    val accent = LocalTheme.current.hues.a
    val gaps = listOf(2, 4, 7, 10, 14)
    val radii = listOf(0, 4, 8, 12, 18, 26)
    val insets = listOf(0, 2, 4, 6, 9)
    val borders = listOf(0, 1, 2, 3)
    val textSizes = listOf("Küçük", "Biraz küçük", "Normal", "Büyük", "Çok büyük")
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        HayalDialogFocusGuard("continue_shelf_appearance_dialog")
        Column(Modifier.fillMaxWidth(.92f).widthIn(max = 560.dp).heightIn(max = 680.dp)
            .verticalScroll(rememberScrollState())
            .clip(RoundedCornerShape(18.dp)).background(Color(0xF0141D2C))
            .border(1.dp, accent.copy(alpha = .65f), RoundedCornerShape(18.dp)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("İZLEMEYE DEVAM ET — KART DÜZENİ", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    Text("Herhangi bir karta basılı tutarak bu ayarları açabilirsin.", color = Color(0xFFB7C5D8), fontSize = 9.sp)
                }
                FocusBox(Modifier.size(32.dp), RoundedCornerShape(8.dp), onClick = onDismiss) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "Kapat", tint = Color.White)
                    }
                }
            }
            Text("KART SAYISI", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..10).forEach { n ->
                    FocusBox(Modifier.weight(1f).height(32.dp), RoundedCornerShape(6.dp),
                        selected = ContinueShelfPrefs.count.intValue == n,
                        onClick = { ContinueShelfPrefs.set(context, "count", n) }) { focused ->
                        Box(Modifier.fillMaxSize().background(
                            if (focused || ContinueShelfPrefs.count.intValue == n) accent.copy(alpha = .34f) else Color.White.copy(alpha = .06f),
                            RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                            Text(n.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            @Composable
            fun setting(label: String, value: String, key: String, current: Int, max: Int) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = Color.White, fontSize = 9.sp, modifier = Modifier.weight(1f))
                    FocusBox(Modifier.size(width = 30.dp, height = 28.dp), RoundedCornerShape(6.dp),
                        onClick = { ContinueShelfPrefs.set(context, key, current - 1) }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("−", color = if (focused) Color.White else accent, fontSize = 16.sp)
                        }
                    }
                    Text(value, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(94.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    FocusBox(Modifier.size(width = 30.dp, height = 28.dp), RoundedCornerShape(6.dp),
                        onClick = { ContinueShelfPrefs.set(context, key, current + 1) }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("+", color = if (focused) Color.White else accent, fontSize = 16.sp)
                        }
                    }
                }
            }
            setting("Kartlar arası boşluk", "${gaps[ContinueShelfPrefs.gap.intValue]} dp", "gap", ContinueShelfPrefs.gap.intValue, 4)
            setting("Kart köşe şekli", if (ContinueShelfPrefs.radius.intValue == 0) "Kare" else "${radii[ContinueShelfPrefs.radius.intValue]} dp", "radius", ContinueShelfPrefs.radius.intValue, 5)
            setting("Kart genişliği", "${insets[ContinueShelfPrefs.widthInset.intValue]} dp iç pay", "widthInset", ContinueShelfPrefs.widthInset.intValue, 4)
            setting("Kart yüksekliği", "${insets[ContinueShelfPrefs.heightInset.intValue]} dp iç pay", "heightInset", ContinueShelfPrefs.heightInset.intValue, 4)
            setting("Çerçeve kalınlığı", "${borders[ContinueShelfPrefs.border.intValue]} dp", "border", ContinueShelfPrefs.border.intValue, 3)
            setting("Yazı boyutu", textSizes[ContinueShelfPrefs.textScale.intValue], "textScale", ContinueShelfPrefs.textScale.intValue, 4)
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .12f)))
            Text("BAŞLIK YAZISI • RENK, ŞEKİL VE KONUM", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            val headingBgNames = listOf("Tema", "Gece mavi", "Lacivert", "Mor", "Turkuaz", "Bronz", "Bordo", "Siyah")
            val headingTextNames = listOf("Tema rengi", "Beyaz", "Altın", "Buz mavi", "Yeşil", "Mercan", "Koyu", "Siyah")
            val headingSizeNames = listOf("7 sp", "8 sp", "9 sp", "10 sp", "12 sp")
            val headingWidthNames = listOf("Dar", "Orta", "Geniş", "Çok geniş")
            val headingHeightNames = listOf("22 dp", "26 dp", "30 dp", "34 dp")
            val headingRadiusNames = listOf("Kare", "4 dp", "8 dp", "12 dp", "18 dp", "26 dp")
            val headingXNames = listOf("Sol", "Hafif sağ", "Orta sağ", "Daha sağ")
            val headingYNames = listOf("Üst", "Biraz aşağı", "Orta", "Daha aşağı")
            val headingWeightNames = listOf("Normal", "Kalın", "Çok kalın")
            setting("Başlık arka plan rengi", headingBgNames[ContinueShelfPrefs.headingBackground.intValue], "headingBackground", ContinueShelfPrefs.headingBackground.intValue, 7)
            setting("Başlık yazı rengi", headingTextNames[ContinueShelfPrefs.headingTextColor.intValue], "headingTextColor", ContinueShelfPrefs.headingTextColor.intValue, 7)
            setting("Başlık yazı boyutu", headingSizeNames[ContinueShelfPrefs.headingSize.intValue], "headingSize", ContinueShelfPrefs.headingSize.intValue, 4)
            setting("Başlık genişliği", headingWidthNames[ContinueShelfPrefs.headingWidth.intValue], "headingWidth", ContinueShelfPrefs.headingWidth.intValue, 3)
            setting("Başlık yüksekliği", headingHeightNames[ContinueShelfPrefs.headingHeight.intValue], "headingHeight", ContinueShelfPrefs.headingHeight.intValue, 3)
            setting("Başlık köşe şekli", headingRadiusNames[ContinueShelfPrefs.headingRadius.intValue], "headingRadius", ContinueShelfPrefs.headingRadius.intValue, 5)
            setting("Yatay konum", headingXNames[ContinueShelfPrefs.headingX.intValue], "headingX", ContinueShelfPrefs.headingX.intValue, 3)
            setting("Dikey konum", headingYNames[ContinueShelfPrefs.headingY.intValue], "headingY", ContinueShelfPrefs.headingY.intValue, 3)
            setting("Yazı kalınlığı", headingWeightNames[ContinueShelfPrefs.headingWeight.intValue], "headingWeight", ContinueShelfPrefs.headingWeight.intValue, 2)
            Text("1–3 kart: tek sıra ve tam yükseklik • 4–6 kart: 3 sütun • 7–10 kart: 5 sütun ve daha küçük kartlar.",
                color = Color(0xFF9FB0C5), fontSize = 8.sp)
            FocusBox(Modifier.fillMaxWidth().height(34.dp), RoundedCornerShape(8.dp), onClick = onDismiss) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("TAMAM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun MosaicMediaPanels(
    ui: UiCtx, compact: Boolean, accent: Color, contentWidth: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier, artDock: (@Composable () -> Unit)? = null, artTarget: Pair<String,Int>? = null,
    premiumLayout: PremiumHomeLayout = PremiumHomeLayout.CLASSIC,
    premiumDock: (@Composable () -> Unit)? = null,
    premiumDockHeight: androidx.compose.ui.unit.Dp = 0.dp,
    viewportHeight: androidx.compose.ui.unit.Dp = 440.dp,
    embeddedRadio: (@Composable () -> Unit)? = null,
    onHomeEdit: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val oceanTheme = false
    val themedGlass = false
    val homeTheme = LocalTheme.current
    val sections = remember(homeTheme.id, context) { UnifiedHomeSections(context, homeTheme.id) }
    val playerEnabled=HayalSections.enabled(context,"player")
    val showHero = playerEnabled&&sections.visible("poster")
    val showContinue = playerEnabled&&sections.visible("continue") && ui.cfg.wContinue.value
    var premiumShortcutEditor by remember { mutableStateOf<PremiumHomeShortcut?>(null) }
    val themeHues = LocalTheme.current.hues
    var continueItems by remember { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var movieItems by remember { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var seriesItems by remember { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    val favoriteProfile = AdvancedPrefs.get(context).profile
    var liveItems by remember(favoriteProfile) { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var favoriteTvItems by remember(favoriteProfile) { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var favoriteRadioItems by remember(favoriteProfile) { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var radioItems by remember { mutableStateOf(emptyList<MosaicMediaEntry>()) }
    var preferredGenres by remember { mutableStateOf(emptyList<String>()) }
    var watchedTitles by remember { mutableStateOf(emptySet<String>()) }
    val tvListingsSupported = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }
    var tvListingsGranted by remember(context) {
        mutableStateOf(!tvListingsSupported ||
            context.checkSelfPermission("android.permission.READ_TV_LISTINGS") == PackageManager.PERMISSION_GRANTED)
    }
    val tvListingsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        tvListingsGranted = granted
    }
    var featuredIndex by remember { mutableIntStateOf(0) }
    var heroDetails by remember { mutableStateOf<MosaicMediaEntry?>(null) }
    var heroFavoriteRevision by remember { mutableIntStateOf(0) }
    var featuredFocused by remember { mutableStateOf(false) }
    var featuredTouchPreviewIndex by remember { mutableIntStateOf(-1) }
    var featuredTrailerId by remember { mutableStateOf<String?>(null) }
    var featuredEpisodeStream by remember { mutableStateOf<String?>(null) }
    var showContinueAppearance by remember { mutableStateOf(false) }
    val mobilePreviewInput = !context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    val continuePreviewPrefs = remember(context) { CardPreviewPrefs(context) }
    val continuePreviewsEnabled = continuePreviewPrefs.trailersEnabled() && !continuePreviewPrefs.lowDataMode()
    val continuePreviewDelay = continuePreviewPrefs.delayMs()
    var touchContinuePreviewId by remember { mutableStateOf<String?>(null) }
    ContinueShelfPrefs.load(context,homeTheme.id)

    LaunchedEffect(context, tvListingsGranted,playerEnabled,favoriteProfile) {
        if(!playerEnabled){continueItems=emptyList();movieItems=emptyList();seriesItems=emptyList();liveItems=emptyList();favoriteTvItems=emptyList();favoriteRadioItems=emptyList();radioItems=emptyList();return@LaunchedEffect}
        delay(250L)
        // Katalogları arka planda yenile; ilk açılışta önbellekteki kartları bekletme.
        val catalogRefreshJob = launch(Dispatchers.IO) {
            runCatching { IptvHomeContentRepository.refreshIfEmpty(context) }
        }
        // Ana ekran açık kaldığında da katalogları periyodik kontrol et; kaynak başına
        // 12 saatlik önbellek süresi dolmadıysa yeni HTTP isteği yapılmaz.
        launch(Dispatchers.IO) {
            while (true) {
                delay(2L * 60L * 1000L)
                runCatching { IptvHomeContentRepository.refreshCatalogsIfStale(context) }
            }
        }
        while (true) {
            try {
                val snapshot = withContext(Dispatchers.IO) {
                    val mobile = runCatching { MobileMediaContentRepository.refresh(context) }.getOrNull()
                    val tv = runCatching { TvContentRepository.readPublishedPrograms(context) }.getOrDefault(emptyList())
                    val iptv = runCatching { IptvHomeContentRepository.read(context) }.getOrDefault(emptyList())
                    Triple(mobile?.items.orEmpty(), tv, iptv)
                }
                val recent = buildList {
                    snapshot.first.filter { MediaCardFeedPreferences.includes(context, it.packageName) }.forEach { item ->
                        add(MosaicMediaEntry("media:${item.packageName}:${item.id}", item.title, item.appName,
                            item.artUri, item.packageName, "media", item.lastPlayedAt, item.positionMs, item.durationMs,
                            artworkBitmap = item.artBitmap))
                    }
                    snapshot.second.filter { it.watchNext && MediaCardFeedPreferences.includes(context, it.packageName) }.forEach { item ->
                        add(MosaicMediaEntry("tv:${item.id}", item.title,
                            item.description.ifBlank { item.packageName.substringAfterLast('.') },
                            item.posterUri, item.packageName, item.contentType.takeIf { it in setOf("movie", "series") } ?: "tv", item.lastEngagement, item.positionMs, item.durationMs, intentUri = item.intentUri,
                            genres = item.genres))
                    }
                    val knownSources = (IptvVault.load(context) + HAYALOS_BUILTIN_IPTV_SOURCES.filter { HayTvSourceConsent.builtInAllowed(context, it) }).map { it.id }.toSet()
                    val watched = HayTvWatchHistory.read(context).filter { it.sourceId in knownSources }
                    watched.forEach { item ->
                        add(MosaicMediaEntry("iptv-watch:${item.sourceId}:${item.itemId}",item.title,item.subtitle,item.artwork,"",
                            if(item.kind=="episode") "series" else item.kind,item.watchedAt,item.positionMs,item.durationMs,
                            sourceId=item.sourceId,sourceItemId=item.itemId))
                    }
                    // Recover older saved movie positions where the catalogue still has the actual item.
                    val oldPrefs=context.getSharedPreferences("haytv_player",android.content.Context.MODE_PRIVATE)
                    val oldKeys=oldPrefs.getString("recent_entries_ordered","").orEmpty().split("\n")
                    oldKeys.forEachIndexed { order,key ->
                        val source=key.substringBefore("|");val id=key.substringAfter("|","")
                        val pos=oldPrefs.getLong("resume_${source}_${id}",0L)
                        if(pos<=0L || source !in knownSources || watched.any { it.sourceId==source && it.itemId==id }) return@forEachIndexed
                        snapshot.third.firstOrNull { it.sourceId==source && it.id==id && it.kind=="movie" }?.let { item ->
                            add(MosaicMediaEntry("iptv-watch:$source:$id",item.title,item.group,item.logo,"","movie",1L+oldKeys.size-order,pos,sourceId=source,sourceItemId=id))
                        }
                    }
                }.distinctBy { it.id }.sortedByDescending { it.timestamp }.take(60)

                fun catalog(kind: String): List<MosaicMediaEntry> {
                    val allowedSources = (IptvVault.load(context) + HAYALOS_BUILTIN_IPTV_SOURCES.filter { HayTvSourceConsent.builtInAllowed(context, it) }).map { it.id }.toSet()
                    val stremioPackage = MediaCardFeedPreferences.installedApps(context).firstOrNull { app ->
                        app.packageName.startsWith("com.stremio.") && MediaCardFeedPreferences.includes(context, app.packageName)
                    }?.packageName.orEmpty()
                    val bySource = snapshot.third.asSequence()
                        .filter { it.kind == kind && it.title.isNotBlank() && (it.sourceId in allowedSources || it.sourceId == "builtin-stremio-cinemeta") }
                        .distinctBy { it.sourceId + "|" + it.id }
                        .groupBy { it.sourceId.ifBlank { it.sourceName } }
                        .toSortedMap()
                    val queues = bySource.mapValues { (_, entries) -> entries.take(120) }
                    return buildList {
                        val rounds = queues.values.maxOfOrNull { it.size } ?: 0
                        for (round in 0 until rounds) {
                            queues.values.forEach { entries ->
                                entries.getOrNull(round)?.let { item ->
                                    val builtinStremio = item.sourceId == "builtin-stremio-cinemeta"
                                    val contentId = item.id.substringAfterLast(':')
                                    val stremioDeepLink = if (builtinStremio && stremioPackage.isNotBlank() && contentId.matches(Regex("tt[0-9]+"))) {
                                        when (item.kind) {
                                            "movie" -> "stremio:///detail/movie/$contentId/$contentId"
                                            "series" -> "stremio:///detail/series/$contentId"
                                            else -> ""
                                        }
                                    } else ""
                                    add(MosaicMediaEntry(
                                        id = "iptv:${item.sourceId}:${item.id}",
                                        title = item.title,
                                        subtitle = if (builtinStremio && stremioPackage.isBlank()) "Keşfet • yayın yeri ara" else item.group.ifBlank { item.sourceName },
                                        artwork = item.logo,
                                        packageName = if (builtinStremio) stremioPackage else "",
                                        kind = item.kind,
                                        timestamp = 0L,
                                        intentUri = if (builtinStremio && stremioDeepLink.isBlank()) "https://www.justwatch.com/tr/arama?q=" + android.net.Uri.encode(item.title) else stremioDeepLink,
                                        sourceId = item.sourceId.takeUnless { builtinStremio }.orEmpty(),
                                        sourceItemId = item.id.takeUnless { builtinStremio }.orEmpty(),
                                        genres = item.genre,
                                        description = item.description,
                                        releaseYear = item.releaseYear,
                                        rating = item.rating,
                                        imdbId = item.imdbId,
                                        sourceName = if (builtinStremio && stremioPackage.isBlank()) "Cinemeta • katalog önerisi" else item.sourceName,
                                        cast = item.cast
                                    ))
                                }
                            }
                        }
                    }.take(300)
                }

                val publishedMovies = snapshot.second.filter { MediaCardFeedPreferences.includes(context, it.packageName) && it.contentType == "movie" }.map { item ->
                    MosaicMediaEntry("tv:${item.id}", item.title,
                        item.genres.ifBlank { item.packageName.substringAfterLast('.') },
                        item.posterUri, item.packageName, "movie", item.lastEngagement, intentUri = item.intentUri,
                        genres = item.genres)
                }
                val publishedSeries = snapshot.second.filter { MediaCardFeedPreferences.includes(context, it.packageName) && it.contentType == "series" }.map { item ->
                    MosaicMediaEntry("tv:${item.id}", item.title,
                        item.genres.ifBlank { item.packageName.substringAfterLast('.') },
                        item.posterUri, item.packageName, "series", item.lastEngagement, intentUri = item.intentUri,
                        genres = item.genres)
                }
                val customCards = CustomHomeShelfPreferences.load(context).map { card ->
                    MosaicMediaEntry(
                        id = card.id, title = card.title, subtitle = card.sourceLabel,
                        artwork = card.posterUrl, packageName = "", kind = card.kind,
                        timestamp = 0L, intentUri = card.targetUrl
                    )
                }
                fun mergeShelf(kind: String, published: List<MosaicMediaEntry>): List<MosaicMediaEntry> {
                    val known = catalog(kind)
                    val direct = (published + customCards.filter { it.kind == kind } + known.filterNot { it.id.startsWith("iptv:builtin-stremio-cinemeta:") })
                        .distinctBy { it.id }.sortedByDescending { it.timestamp }
                    val suggestions = known.filter { it.id.startsWith("iptv:builtin-stremio-cinemeta:") }
                    val seen = direct.map { it.title.trim().lowercase(Locale.ROOT) }.toMutableSet()
                    return (direct + suggestions.filter { seen.add(it.title.trim().lowercase(Locale.ROOT)) }).take(100)
                }
                val movies = mergeShelf("movie", publishedMovies)
                val series = mergeShelf("series", publishedSeries)
                val allLive = snapshot.third.filter { it.kind=="live"&&it.title.isNotBlank()&&!hayRadioKind(it.kind,it.group,it.sourceId) }.distinctBy{it.sourceId+"|"+it.id}.map { item ->
                    item.copy(logo=hayChannelLogoUrl(IptvEntry(item.id,item.title,"",group=item.group,logo=item.logo,kind="live",sourceId=item.sourceId)))
                }
                val allRadio = snapshot.third.filter { it.title.isNotBlank()&&hayRadioKind(it.kind,it.group,it.sourceId) }.distinctBy{it.sourceId+"|"+it.id}
                radioItems = allRadio.map { item -> MosaicMediaEntry("iptv:${item.sourceId}:${item.id}", item.title, item.group.ifBlank { item.sourceName }, item.logo, "", "live", 0L, sourceId = item.sourceId, sourceItemId = item.id) }
                val favoriteIds = IptvVault.favorites(context)
                val shownLive = allLive.sortedByDescending { item -> IptvVault.isFavorite(favoriteIds, item.id, item.sourceId) }
                favoriteTvItems = allLive.filter { IptvVault.isFavorite(favoriteIds, it.id, it.sourceId) }
                    .map { item -> MosaicMediaEntry("iptv:${item.sourceId}:${item.id}", item.title,
                        item.group.ifBlank { item.sourceName }, item.logo, "", "live", 0L,
                        sourceId = item.sourceId, sourceItemId = item.id) }
                favoriteRadioItems = allRadio.filter { IptvVault.isFavorite(favoriteIds, it.id, it.sourceId) }
                    .map { item -> MosaicMediaEntry("iptv:${item.sourceId}:${item.id}", item.title,
                        item.group.ifBlank { item.sourceName }, item.logo, "", "live", 0L,
                        sourceId = item.sourceId, sourceItemId = item.id) }
                // Öneri sinyali yalnızca Android TV Provider'ın gerçek Watch Next
                // kayıtlarından ve yayımladığı tür bilgisinden çıkarılır; uygulama adı,
                // sanatçı veya IPTV grup adları film türüymüş gibi yorumlanmaz.
                val historyPrograms = snapshot.second.filter { it.watchNext && it.genres.isNotBlank() }
                preferredGenres = historyPrograms
                    .flatMap { it.genres.split(Regex("[,|;/]")) }
                    .map { it.trim().lowercase(Locale.ROOT) }
                    .filter { it.length >= 3 }
                    .groupingBy { it }.eachCount()
                    .entries.sortedByDescending { it.value }.map { it.key }.take(8)
                watchedTitles = (recent.map { it.title } + historyPrograms.map { it.title })
                    .map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotBlank() }.toSet()

                continueItems = recent
                movieItems = movies
                seriesItems = series
                liveItems = shownLive.map { item ->
                    MosaicMediaEntry("iptv:" + item.sourceId + ":" + item.id, item.title,
                        item.group.ifBlank { item.sourceName }, item.logo, "", "live", 0L,
                        sourceId = item.sourceId, sourceItemId = item.id)
                } + customCards.filter { it.kind == "live" }

                val missing = (movies.take(24) + series.take(24) + recent)
                    .filter { it.artwork.isBlank() && it.kind in setOf("movie", "series", "media", "tv") }
                    .distinctBy { it.id }.take(48)
                val posters = missing.map { item ->
                    async(Dispatchers.IO) {
                        runCatching { HayalPosterRepository.findPoster(context, item.title, item.kind)?.takeIf{it.isNotBlank()} ?: HayalMediaDetailMetadata.load(item.kind,item.title,item.releaseYear,item.imdbId,HayalMediaDetailMetadata.token(context))?.poster?.takeIf{it.isNotBlank()} }
                            .getOrNull()?.let { item.id to it }
                    }
                }.awaitAll().filterNotNull().toMap()
                if (posters.isNotEmpty()) {
                    continueItems = continueItems.map { it.copy(artwork = it.artwork.ifBlank { posters[it.id].orEmpty() }) }
                    movieItems = movieItems.map { it.copy(artwork = it.artwork.ifBlank { posters[it.id].orEmpty() }) }
                    seriesItems = seriesItems.map { it.copy(artwork = it.artwork.ifBlank { posters[it.id].orEmpty() }) }
                }
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // Kaynak güncellemesi başarısız olsa da ana ekran çalışmaya devam eder.
            }
            // İlk katalog indirmesi sürerken kısa aralıklarla önbelleği kontrol et;
            // tamamlandıktan sonra normal, düşük ağ trafiğine sahip yenileme aralığına dön.
            delay(if (catalogRefreshJob.isCompleted) 30_000L else 1_000L)
        }
    }

    fun openHomeMediaEntry(item: MosaicMediaEntry?) {
        if (item == null) { ui.go("haytv"); return }
        if (item.sourceName=="YouTube"&&extractYouTubeVideoId(item.streamUrl)!=null) {
            ui.go("haytv")
        } else if (item.sourceId.isNotBlank() && item.sourceItemId.isNotBlank()) {
            IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
            ui.go("haytv")
        } else {
            openMosaicContent(context, item)
        }
    }

    val featuredItems = remember(movieItems, seriesItems, preferredGenres, watchedTitles) {
        val interleaved = buildList {
            val maxLen = maxOf(movieItems.size, seriesItems.size)
            for (i in 0 until maxLen) {
                movieItems.getOrNull(i)?.let { add(it) }
                seriesItems.getOrNull(i)?.let { add(it) }
            }
        }.distinctBy { it.title.trim().lowercase(Locale.ROOT) }
        if (preferredGenres.isEmpty()) {
            interleaved.sortedWith(
                compareByDescending<MosaicMediaEntry> { it.artwork.isNotBlank() }
                    .thenByDescending { it.timestamp }
            ).take(15)
        } else {
            val unseen = interleaved.filter { it.title.trim().lowercase(Locale.ROOT) !in watchedTitles }
            val pool = unseen.ifEmpty { interleaved }
            pool.sortedWith(
                compareByDescending<MosaicMediaEntry> { it.artwork.isNotBlank() }
                    .thenByDescending { item ->
                        val metadata = item.genres.lowercase(Locale.ROOT)
                        preferredGenres.fold(0) { score, genre ->
                            score + if (metadata.contains(genre)) 1 else 0
                        }
                    }.thenByDescending { it.timestamp }
            ).take(15)
        }
    }

    val featuredPreview = featuredItems.getOrNull(LauncherHomePolicy.carouselIndex(featuredIndex, featuredItems.size))
    LaunchedEffect(featuredItems.size) {
        featuredIndex = LauncherHomePolicy.carouselIndex(featuredIndex, featuredItems.size)
        if (featuredTouchPreviewIndex !in featuredItems.indices) featuredTouchPreviewIndex = -1
    }
    var heroResolvedArtwork by remember(featuredPreview?.id,featuredPreview?.artwork){mutableStateOf("")}
    var heroArtworkFailed by remember(featuredPreview?.id,featuredPreview?.artwork){mutableStateOf(false)}
    LaunchedEffect(featuredPreview?.id,featuredPreview?.artwork,heroArtworkFailed,showHero){
        val item=featuredPreview?:return@LaunchedEffect
        if(!showHero)return@LaunchedEffect
        if(item.artwork.isBlank()||heroArtworkFailed){
            heroResolvedArtwork=withContext(Dispatchers.IO){
                val d=runCatching{HayalMediaDetailMetadata.load(item.kind,item.title,item.releaseYear,item.imdbId,HayalMediaDetailMetadata.token(context))}.getOrNull()
                listOf(d?.backdrop.orEmpty(),d?.poster.orEmpty(),runCatching{HayalPosterRepository.findPoster(context,item.title,item.kind)}.getOrNull().orEmpty()).firstOrNull{it.isNotBlank()&&it!=item.artwork}.orEmpty()
            }
        }
    }
    val featuredPreviewFocused = featuredFocused || (mobilePreviewInput && featuredTouchPreviewIndex == featuredIndex)
    LaunchedEffect(featuredIndex, featuredPreview?.id, featuredPreviewFocused, continuePreviewsEnabled, continuePreviewDelay, showHero) {
        featuredTrailerId = null
        featuredEpisodeStream = null
        if (showHero && featuredPreviewFocused && continuePreviewsEnabled && featuredPreview != null && featuredPreview.kind in setOf("movie", "series")) {
            delay(continuePreviewDelay)
            featuredTrailerId = withContext(Dispatchers.IO) {
                HayalTrailerRepository.findLatestTrailer(context, featuredPreview.title, featuredPreview.kind)
            }
            if (featuredTrailerId == null && featuredPreview.kind == "series" && featuredPreview.sourceId.isNotBlank()) {
                featuredEpisodeStream = withContext(Dispatchers.IO) {
                    IptvHomeContentRepository.resolveLatestEpisodePreview(context, featuredPreview.sourceId, featuredPreview.sourceItemId)
                }
            }
        }
    }

    LaunchedEffect(featuredItems.size, featuredFocused, showHero) {
        if (showHero && featuredItems.size > 1 && !featuredFocused) {
            while (true) {
                delay(150_000L)
                featuredIndex = (featuredIndex + 1) % featuredItems.size
            }
        }
    }

    fun referenceHeight(region:String, fallback:androidx.compose.ui.unit.Dp):androidx.compose.ui.unit.Dp {
        val fraction=premiumLayout.referenceHeightFraction(region)
        return if(fraction>0f && viewportHeight.value.isFinite())
            (viewportHeight*fraction).coerceAtLeast(fallback*.62f) else fallback
    }
    val classicReferenceCompact = compact && premiumLayout == PremiumHomeLayout.CLASSIC && homeTheme.id in setOf("midnight","skin-nature","skin-islamic","skin-space")
    val contentScroll = rememberScrollState()
    val artAnchors = remember { UnifiedHomeSections.shelfKeys.associateWith { BringIntoViewRequester() } }
    LaunchedEffect(artTarget) {
        val target = artTarget?.first ?: return@LaunchedEffect
        if (target == "home") contentScroll.animateScrollTo(0)
        else if (sections.homeShelfVisible(target)) artAnchors[target]?.bringIntoView()
        else when (target) {
            "movies" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","movie"); ui.go("haytv") }
            "series" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","series"); ui.go("haytv") }
            "radio" -> { IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__"); ui.go("haytv") }
            "channels" -> ui.go("haytv")
        }
    }
    Column(
        modifier.fillMaxSize().clipToBounds().verticalScroll(contentScroll)
            .then(if (premiumLayout == PremiumHomeLayout.GOLD_VISTA) Modifier.testTag("premium-home-gold-shelves") else Modifier),
        verticalArrangement = Arrangement.spacedBy(if (classicReferenceCompact) 4.dp else if (compact) 8.dp else 12.dp)
    ) {
        val heroSize = sections.sizeScale("poster")
        val continueSize = sections.sizeScale("continue")
        val mediaRowSize = maxOf(if (showHero) heroSize else 0f, if (showContinue) continueSize else 0f).coerceAtLeast(.8f)
            val featured = featuredPreview

        val heroContent: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
            if (showHero) FocusBox(
                Modifier.weight(heroSize * when(homeTheme.id) { "skin-aurora-glass" -> 1.7f; "skin-obsidian-cinema" -> 2.35f; "skin-solar-luxe" -> .9f; else -> if (homeTheme.isParchmentTheme()) 5.8f else if (homeTheme.isArtReferenceTheme()) 2.8f else 1f }).fillMaxHeight(if (homeTheme.id == "watercolor" || premiumLayout != PremiumHomeLayout.CLASSIC) 1f else (heroSize / mediaRowSize).coerceIn(0f, 1f))
                    .onPreviewKeyEvent { event ->
                        if (premiumLayout == PremiumHomeLayout.CLASSIC && event.type == KeyEventType.KeyDown && featuredItems.size > 1) {
                            when (event.key) {
                                Key.DirectionLeft -> {
                                    featuredIndex = (featuredIndex - 1 + featuredItems.size) % featuredItems.size
                                    true
                                }
                                Key.DirectionRight -> {
                                    featuredIndex = (featuredIndex + 1) % featuredItems.size
                                    true
                                }
                                else -> false
                            }
                        } else false
                    }
                    .pointerInput(featuredItems.size) {
                        var dragDistance = 0f
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, amount -> dragDistance += amount },
                            onDragEnd = {
                                if (featuredItems.isNotEmpty() && kotlin.math.abs(dragDistance) > 42f) {
                                    featuredIndex = if (dragDistance < 0f)
                                        (featuredIndex + 1) % featuredItems.size
                                    else (featuredIndex - 1 + featuredItems.size) % featuredItems.size
                                }
                                dragDistance = 0f
                            },
                            onDragCancel = { dragDistance = 0f }
                        )
                    },
                if(premiumLayout.htmlReference)homeTheme.shape() else RoundedCornerShape(15.dp), bareSurface = true, showFocusBorder = false,
                onLongClick = if (premiumLayout == PremiumHomeLayout.CLASSIC) null else onHomeEdit,
                onClick = {
                    if (mobilePreviewInput && (featured?.kind == "movie" || featured?.kind == "series") && featuredTouchPreviewIndex != featuredIndex) {
                        featuredTouchPreviewIndex = featuredIndex
                    } else {
                        featuredTouchPreviewIndex = -1
                        openHomeMediaEntry(featured)
                    }
                }
            ) { focused ->
                SideEffect { featuredFocused = focused }
                Box(Modifier.fillMaxSize().clip(RoundedCornerShape(if (homeTheme.id == "watercolor") 0.dp else if (oceanTheme) 16.dp else 13.dp))
                    .background(if (homeTheme.isArtReferenceTheme()) homeBackgroundBrush(homeTheme) else Brush.linearGradient(listOf(accent.copy(alpha = .30f), homePanel(homeTheme), tvThemeBackground(homeTheme.id).base)))
                    .border(if (homeTheme.id == "watercolor") 0.dp else if (focused) 2.dp else 1.dp, if (homeTheme.id == "watercolor") Color.Transparent else if (focused) homeFocus(homeTheme) else hayalOutline(homeTheme), RoundedCornerShape(if (oceanTheme) 16.dp else 13.dp)).artFrame(homeTheme, focused)) {
                    val heroArtwork=heroResolvedArtwork.ifBlank{if(heroArtworkFailed)"" else featured?.artwork.orEmpty()}
                    if (heroArtwork.isNotBlank() && premiumLayout !in setOf(PremiumHomeLayout.SKY,PremiumHomeLayout.NEON,PremiumHomeLayout.THEATER)) {
                        AsyncImage(model = heroArtwork, contentDescription = featured?.title.orEmpty(),
                            onError = { if(heroResolvedArtwork.isBlank())heroArtworkFailed=true },
                            modifier = if (homeTheme.isArtReferenceTheme()) Modifier.align(Alignment.CenterEnd).fillMaxWidth(.70f).fillMaxHeight() else Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    } else if(premiumLayout.htmlReference){
                        val art=when(premiumLayout){PremiumHomeLayout.ECLIPSE->R.drawable.hayal_ref_aurora;PremiumHomeLayout.SKY->R.drawable.hayal_ref_cloud;PremiumHomeLayout.NEON->R.drawable.hayal_ref_circuit;else->R.drawable.hayal_ref_gold}
                        Image(androidx.compose.ui.res.painterResource(art),null,Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
                    } else if (!homeTheme.isArtReferenceTheme()) {
                        Icon(Icons.Rounded.Movie, null, tint = Color.White.copy(alpha = .16f),
                            modifier = Modifier.align(Alignment.Center).size(58.dp))
                    }
                    if (featuredPreviewFocused && featuredEpisodeStream != null) {
                        SilentLiveCardPreview(featuredEpisodeStream!!, Modifier.fillMaxSize())
                    }
                    if (featuredPreviewFocused && featuredTrailerId != null) {
                        SilentYouTubeTrailerPreview(featuredTrailerId!!, Modifier.fillMaxSize())
                    }
                    if (premiumLayout==PremiumHomeLayout.SKY) Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xDDE8F6FF),Color(0x48E8F6FF),Color.Transparent))))
                    else if (!homeTheme.isArtReferenceTheme()) Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE9080D16), Color(0x77080D16), Color.Transparent))))
                    if (!homeTheme.isArtReferenceTheme()&&premiumLayout!=PremiumHomeLayout.SKY) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x33080D16), Color(0x77080D16))
                    )))
                    else if(homeTheme.isArtReferenceTheme()) ReferenceArtHero(homeTheme, heroArtwork.isNotBlank() || featuredTrailerId != null || featuredEpisodeStream != null, Modifier.fillMaxSize())
                    Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(if(homeTheme.isParchmentTheme()) .52f else if(homeTheme.isArtReferenceTheme()) .48f else if(premiumLayout==PremiumHomeLayout.MOSAIC_PRO) .79f else if(premiumLayout==PremiumHomeLayout.IVORY_LOUNGE) .68f else if(premiumLayout.showcase) .65f else if(premiumLayout==PremiumHomeLayout.NOVA_COMMAND) .68f else .72f).padding(start = if (homeTheme.isArtReferenceTheme()) 18.dp else 12.dp, top = 7.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (homeTheme.isArtReferenceTheme() || homeTheme.isSignatureTheme()) Text("ÖNE ÇIKAN", color = homeMuted(homeTheme), fontSize = 9.sp, letterSpacing = 1.5.sp)
                        Text(LauncherHomePolicy.heroTitle(featured?.title), color = if (homeTheme.isArtReferenceTheme()||premiumLayout==PremiumHomeLayout.SKY) homeInk(homeTheme) else Color.White,
                            fontFamily = artTitleFont(homeTheme), fontSize = if (homeTheme.isParchmentTheme()) { if (compact) 25.sp else 38.sp } else if (homeTheme.isArtReferenceTheme()) { if (compact) 42.sp else 58.sp } else if(premiumLayout==PremiumHomeLayout.MOSAIC_PRO||premiumLayout==PremiumHomeLayout.IVORY_LOUNGE){if(compact)30.sp else 43.sp}
                            else if(premiumLayout.htmlReference){if(compact)28.sp else 38.sp}
                            else if(premiumLayout.showcase){if(compact)26.sp else 36.sp}
                            else if(premiumLayout==PremiumHomeLayout.NOVA_COMMAND){if(compact)27.sp else 37.sp}
                            else if(premiumLayout == PremiumHomeLayout.AURORA_TV) { if(compact) 23.sp else 34.sp } else if(homeTheme.isSignatureTheme()) { if(compact) 17.sp else 23.sp } else if (compact) 13.sp else 17.sp, fontWeight = if(homeTheme.isSignatureTheme()) FontWeight.SemiBold else if (homeTheme.isArtReferenceTheme()) FontWeight.Normal else FontWeight.Black,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            when (featured?.kind) {
                                "movie" -> "FİLM  •  ${featured.subtitle.ifBlank { "Keşfet" }}"
                                "series" -> "DİZİ  •  ${featured.subtitle.ifBlank { "Keşfet" }}"
                                else -> "Film ve dizi kaynaklarını HayPlayer’da keşfet"
                            },
                            color = if (homeTheme.isArtReferenceTheme()||premiumLayout==PremiumHomeLayout.SKY) homeMuted(homeTheme) else Color(0xFFE8EAF0), fontSize = if(premiumLayout!=PremiumHomeLayout.CLASSIC)11.sp else 9.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if ((homeTheme.isArtReferenceTheme() || homeTheme.isSignatureTheme()) && !featured?.description.isNullOrBlank()) Text(featured?.description.orEmpty(), color = if(homeTheme.isSignatureTheme()) Color.White else homeInk(homeTheme), fontSize = if (compact) 9.sp else 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (premiumLayout != PremiumHomeLayout.CLASSIC && featured != null) {
                            val metadata = listOf(featured.genres, featured.releaseYear, featured.rating).filter { it.isNotBlank() }.joinToString("  •  ")
                            if (metadata.isNotBlank()) Text(metadata, color = Color(0xFFD5E7EB), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if(premiumLayout!=PremiumHomeLayout.CLASSIC){
                            val favoriteEligible=featured?.let{it.sourceId.isNotBlank()&&it.sourceItemId.isNotBlank()}==true
                            val favorited=remember(featured?.id,heroFavoriteRevision){featured?.let{favoriteEligible&&IptvVault.isFavorite(IptvVault.favorites(context),it.sourceItemId,it.sourceId)}==true}
                            ReferenceHeroActions(homeTheme,premiumLayout,featured!=null,favoriteEligible,favorited,
                                onPlay={openHomeMediaEntry(featured)},onDetail={heroDetails=featured},onFavorite={
                                    featured?.takeIf{favoriteEligible}?.let{IptvVault.toggleFavorite(context,it.sourceItemId,it.sourceId);heroFavoriteRevision++}
                                })
                        }else{
                        Row(Modifier.padding(top = 2.dp).clip(RoundedCornerShape(7.dp))
                            .background(if (themedGlass) Brush.linearGradient(listOf(accent.copy(alpha = .45f), themeHues.b.copy(alpha = .30f), Color(0xEE111B28))) else if (homeTheme.id == "watercolor") Brush.linearGradient(listOf(Color(0xFF102F53), Color(0xFF164C75))) else if(premiumLayout.scenic) Brush.horizontalGradient(listOf(homeFocus(homeTheme), homeTheme.hues.c)) else if(homeTheme.isSignatureTheme()) Brush.horizontalGradient(if(homeTheme.id == "midnight" || homeTheme.light) listOf(Color(0xFFF1E1BF),Color(0xFFE6C993)) else listOf(homeTheme.hues.c,androidx.compose.ui.graphics.lerp(homeTheme.hues.c,homeTheme.hues.a,.20f))) else Brush.linearGradient(listOf(Color(0xFFFFD36F), Color(0xFFF2B32F))))
                            .border(1.dp, if (themedGlass) accent.copy(alpha = .85f) else Color.White.copy(alpha = .22f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = if (homeTheme.id == "watercolor") Color.White else Color(0xFF211707), modifier = Modifier.size(13.dp))
                            Text(LauncherHomePolicy.heroActionLabel(featured != null), color = if (homeTheme.id == "watercolor") Color.White else Color(0xFF211707), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        }
                    }
                    if (LauncherHomePolicy.hasCarouselNavigation(featuredItems.size)) Row(Modifier.align(if (homeTheme.isArtReferenceTheme()) Alignment.BottomStart else Alignment.BottomEnd).padding(6.dp).clip(RoundedCornerShape(18.dp))
                        .background(if (homeTheme.isArtReferenceTheme()) homePanel(homeTheme).copy(alpha=.90f) else Color.Black.copy(alpha = .70f)).padding(horizontal = 3.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        FocusBox(Modifier.size(if (mobilePreviewInput) 48.dp else 28.dp).semantics { contentDescription = "Önceki içerik" }, RoundedCornerShape(12.dp), bareSurface = true,
                            onClick = { if (featuredItems.size > 1) featuredIndex = (featuredIndex - 1 + featuredItems.size) % featuredItems.size }) { focusedArrow ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("‹", color = if (homeTheme.isArtReferenceTheme()) homeFocus(homeTheme) else if (focusedArrow) Color(0xFFFFD36F) else Color.White, fontSize = 22.sp) }
                        }
                        Text("${LauncherHomePolicy.carouselIndex(featuredIndex, featuredItems.size) + 1}/${featuredItems.size}",
                            color = if (homeTheme.isArtReferenceTheme()) homeInk(homeTheme) else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        FocusBox(Modifier.size(if (mobilePreviewInput) 48.dp else 28.dp).semantics { contentDescription = "Sonraki içerik" }, RoundedCornerShape(12.dp), bareSurface = true,
                            onClick = { if (featuredItems.size > 1) featuredIndex = (featuredIndex + 1) % featuredItems.size }) { focusedArrow ->
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("›", color = if (homeTheme.isArtReferenceTheme()) homeFocus(homeTheme) else if (focusedArrow) Color(0xFFFFD36F) else Color.White, fontSize = 22.sp) }
                        }
                    }
                }
            }


        }
        val continueContent: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
            if (showContinue) Column(Modifier.weight(1.05f * continueSize).fillMaxHeight(if (homeTheme.id == "watercolor" || premiumLayout != PremiumHomeLayout.CLASSIC) 1f else (continueSize / mediaRowSize).coerceIn(0f, 1f)).clip(RoundedCornerShape(13.dp)).background(hayalSurfaceBrush(homeTheme)).border(1.dp, hayalOutline(homeTheme), RoundedCornerShape(13.dp)).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.PlayArrow, "İzlemeye devam et", tint = homeInk(homeTheme), modifier = Modifier.size(17.dp))
                    val headingBackgrounds = listOf(Color.Transparent, Color(0xFF17243A), Color(0xFF263B59), Color(0xFF7657FF), Color(0xFF0C756B), Color(0xFF9A5420), Color(0xFF8C2945), Color(0xFF101010))
                    val headingColors = listOf(homeInk(homeTheme), Color.White, Color(0xFFFFD166), Color(0xFF8DE1FF), Color(0xFFB7F34A), Color(0xFFFF8E9E), Color(0xFF101820), Color(0xFF000000))
                    val headingSizes = listOf(7, 8, 9, 10, 12)
                    val headingWidths = listOf(108, 138, 168, 198)
                    val headingHeights = listOf(22, 26, 30, 34)
                    val headingRadii = listOf(0, 4, 8, 12, 18, 26)
                    val headingWeights = listOf(FontWeight.Normal, FontWeight.Bold, FontWeight.Black)
                    val headingXOffsets = listOf(0, 6, 12, 18)
                    val headingYOffsets = listOf(0, 2, 4, 6)
                    FocusBox(
                        Modifier.padding(start = headingXOffsets[ContinueShelfPrefs.headingX.intValue].dp, top = headingYOffsets[ContinueShelfPrefs.headingY.intValue].dp)
                            .width(headingWidths[ContinueShelfPrefs.headingWidth.intValue].dp)
                            .height(headingHeights[ContinueShelfPrefs.headingHeight.intValue].dp),
                        RoundedCornerShape(headingRadii[ContinueShelfPrefs.headingRadius.intValue].dp),
                        onLongClick = { showContinueAppearance = true }, onClick = { showContinueAppearance = true }
                    ) { focused ->
                        Box(
                            Modifier.fillMaxSize().background(
                                if (focused) accent.copy(alpha = .30f) else headingBackgrounds[ContinueShelfPrefs.headingBackground.intValue],
                                RoundedCornerShape(headingRadii[ContinueShelfPrefs.headingRadius.intValue].dp)
                            ).padding(horizontal = 5.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("İZLEMEYE DEVAM ET",
                                color = if (focused) homeInk(homeTheme) else headingColors[ContinueShelfPrefs.headingTextColor.intValue],
                                fontSize = headingSizes[ContinueShelfPrefs.headingSize.intValue].sp,
                                fontWeight = headingWeights[ContinueShelfPrefs.headingWeight.intValue],
                                letterSpacing = if (ContinueShelfPrefs.headingWeight.intValue == 0) .2.sp else .8.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                val continueCount = if (homeTheme.isParchmentTheme()) ContinueShelfPrefs.count.intValue.coerceAtMost(3) else ContinueShelfPrefs.count.intValue
                val continueColumns = if (homeTheme.isSignatureTheme() && continueCount in 2..4) when(homeTheme.id) { "skin-aurora-glass" -> continueCount; "skin-obsidian-cinema" -> 2; "skin-solar-luxe" -> 3.coerceAtMost(continueCount); else -> 2 } else if (homeTheme.isParchmentTheme()) 1 else when (continueCount) { 1 -> 1; 2 -> 2; 3 -> 3; in 4..6 -> 3; else -> 5 }
                val layoutContinueColumns = if(premiumLayout in setOf(PremiumHomeLayout.ECLIPSE,PremiumHomeLayout.TERRA)) 1 else if(premiumLayout.htmlReference)continueCount.coerceAtMost(5) else if(premiumLayout.showcase)continueCount.coerceAtMost(4) else if (premiumLayout == PremiumHomeLayout.NOVA_COMMAND || premiumLayout.scenic) continueCount.coerceAtMost(5) else continueColumns
                val continueRows = kotlin.math.ceil(continueCount.toFloat() / layoutContinueColumns).toInt().coerceAtLeast(1)
                val continueGap = listOf(2.dp, 4.dp, 7.dp, 10.dp, 14.dp)[ContinueShelfPrefs.gap.intValue]
                val continueRadius = listOf(0.dp, 4.dp, 8.dp, 12.dp, 18.dp, 26.dp)[ContinueShelfPrefs.radius.intValue]
                val continueWidthInset = listOf(0.dp, 2.dp, 4.dp, 6.dp, 9.dp)[ContinueShelfPrefs.widthInset.intValue]
                val continueHeightInset = listOf(0.dp, 2.dp, 4.dp, 6.dp, 9.dp)[ContinueShelfPrefs.heightInset.intValue]
                val continueBorder = listOf(0.dp, 1.dp, 2.dp, 3.dp)[ContinueShelfPrefs.border.intValue]
                val continueTextScale = listOf(.8f, .9f, 1f, 1.1f, 1.2f)[ContinueShelfPrefs.textScale.intValue]
                repeat(continueRows) { row ->
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(continueGap)) {
                        repeat(layoutContinueColumns) { col ->
                            val cellIndex = row * layoutContinueColumns + col
                            if (cellIndex < continueCount) {
                            val item = continueItems.getOrNull(cellIndex)
                            if (item != null) {
                                FocusBox(Modifier.weight(1f).fillMaxHeight().padding(horizontal = continueWidthInset / 2, vertical = continueHeightInset / 2), RoundedCornerShape(continueRadius),
                                    focusSection = "continue_shelf", focusKey = "continue_card_${cellIndex}", contentId = item.id, focusIndex = cellIndex,
                                    onLongClick = { showContinueAppearance = true }, onClick = {
                                        if (mobilePreviewInput && item.kind in setOf("movie", "series") && touchContinuePreviewId != item.id) {
                                            touchContinuePreviewId = item.id
                                        } else {
                                            touchContinuePreviewId = null
                                            // Android TV Provider içeriklerinin intent_uri alanı
                                            // doğrudan ilgili film/bölüm detayını açar.
                                            if (item.sourceId.isNotBlank() && item.sourceItemId.isNotBlank()) openHomeMediaEntry(item)
                                            else if (item.intentUri.isNotBlank()) openMosaicContent(context, item)
                                            else {
                                                val resumed = item.kind == "media" && MobileMediaContentRepository.resume(context, item.packageName, item.title)
                                                val launched = resumed || (item.packageName.isNotBlank() && launchPkg(context, item.packageName))
                                                if (!launched) ui.go(if (item.kind == "media" || item.kind == "tv") "nowplaying" else "iptv")
                                            }
                                        }
                                    }) { focused ->
                                    val previewFocused = focused || (mobilePreviewInput && touchContinuePreviewId == item.id)
                                    var continueTrailerId by remember(item.id) { mutableStateOf<String?>(null) }
                                    var continueTrailerStream by remember(item.id) { mutableStateOf<String?>(null) }
                                    LaunchedEffect(previewFocused, item.id, item.kind, continuePreviewsEnabled, continuePreviewDelay) {
                                        continueTrailerId = null
                                        continueTrailerStream = null
                                        if (previewFocused && continuePreviewsEnabled && item.kind in setOf("movie", "series")) {
                                            delay(continuePreviewDelay)
                                            continueTrailerId = withContext(Dispatchers.IO) {
                                                HayalTrailerRepository.findLatestTrailer(context, item.title, item.kind)
                                            }
                                            if (continueTrailerId == null && item.kind == "series" && item.sourceId.isNotBlank()) {
                                                continueTrailerStream = withContext(Dispatchers.IO) {
                                                    IptvHomeContentRepository.resolveLatestEpisodePreview(context, item.sourceId, item.sourceItemId)
                                                }
                                            }
                                        }
                                    }
                                    Row(Modifier.fillMaxSize().clip(RoundedCornerShape(continueRadius))
                                        .background(if (themedGlass) Brush.linearGradient(listOf(accent.copy(alpha = if (focused) .30f else .16f), themeHues.b.copy(alpha = .10f), Color(0xAA101A28))) else Brush.linearGradient(listOf(homePanel(homeTheme), homePanel(homeTheme))))
                                        .border(if (focused) continueBorder + 1.dp else continueBorder, if (focused) homeFocus(homeTheme) else homeTheme.border1, RoundedCornerShape(continueRadius))
                                        .padding(continueHeightInset + 2.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.fillMaxHeight().weight(.34f).clip(RoundedCornerShape(5.dp))
                                            .background(if (themedGlass) Brush.linearGradient(listOf(themeHues.b.copy(alpha = .22f), Color(0xFF152234))) else Brush.linearGradient(listOf(Color(0xFF26364A), Color(0xFF26364A)))), contentAlignment = Alignment.Center) {
                                            val artworkModel = item.artwork.takeIf { it.isNotBlank() } ?: item.artworkBitmap
                                            if (artworkModel != null) AsyncImage(model = artworkModel, contentDescription = item.title,
                                                modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                            else Icon(Icons.Rounded.PlayArrow, null, tint = Color.White.copy(alpha = .65f), modifier = Modifier.size(20.dp))
                                            if (previewFocused && continueTrailerStream != null) {
                                                SilentLiveCardPreview(continueTrailerStream!!, Modifier.fillMaxSize())
                                            }
                                            if (previewFocused && continueTrailerId != null) {
                                                SilentYouTubeTrailerPreview(continueTrailerId!!, Modifier.fillMaxSize())
                                            }
                                        }
                                        Column(Modifier.weight(.66f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                                            Text(item.title, color = homeInk(homeTheme), fontSize = 10.sp * continueTextScale, fontWeight = FontWeight.Bold,
                                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Text(item.subtitle, color = homeMuted(homeTheme), fontSize = 8.sp * continueTextScale,
                                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            val progress = if (item.durationMs > 0L) (item.positionMs.toFloat() / item.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                                            Box(Modifier.fillMaxWidth().padding(top = 4.dp).height(3.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = .20f))) {
                                                if (progress > 0f) Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(homeFocus(homeTheme)))
                                            }
                                            Text("Devam et", color = homeFocus(homeTheme), fontSize = 6.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            } else {
                                FocusBox(Modifier.weight(1f).fillMaxHeight().padding(horizontal=continueWidthInset/2,vertical=continueHeightInset/2),RoundedCornerShape(continueRadius),
                                    focusSection="continue_shelf", focusKey="continue_empty_${cellIndex}", focusIndex=cellIndex,
                                    onLongClick={showContinueAppearance=true},onClick={ui.go("haytv")}) { focused ->
                                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(continueRadius)).background(hayalSurfaceBrush(homeTheme,focused)).border(.7.dp,hayalOutline(homeTheme,focused),RoundedCornerShape(continueRadius)),contentAlignment=Alignment.Center) {
                                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                            Icon(Icons.Rounded.PlayArrow,null,tint=homeFocus(homeTheme),modifier=Modifier.size(15.dp))
                                            Text("Henüz izlenen içerik yok",color=homeMuted(homeTheme),fontSize=8.sp,maxLines=1)
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }

        }
        val premiumShortcuts = buildList {
            if (playerEnabled && TopNavButtonPrefs.visible(context, "tv")) {
                add(PremiumHomeShortcut("tv", if(premiumLayout==PremiumHomeLayout.WEB_AURORA||premiumLayout.showcase)"HayPlayer" else "Canlı TV", if (premiumLayout in setOf(PremiumHomeLayout.IVORY_LOUNGE,PremiumHomeLayout.MOSAIC_PRO)) liveItems.firstOrNull()?.title ?: "Canlı yayınlar" else if(premiumLayout.showcase)"TV · Film · Dizi · Radyo" else "HayPlayer", Icons.Rounded.LiveTv, "haytv", Color(0xFF10935C),if(premiumLayout in setOf(PremiumHomeLayout.IVORY_LOUNGE,PremiumHomeLayout.MOSAIC_PRO))liveItems.firstOrNull()?.artwork.orEmpty()else ""))
            }
            if (HayalSections.enabled(context, "book") && TopNavButtonPrefs.visible(context, "haybook")) {
                add(PremiumHomeShortcut("book", "HayBook", "Kitaplık", Icons.Rounded.MenuBook, "haybook", Color(0xFFBA6A26)))
            }
            if (premiumLayout.showcase || premiumLayout == PremiumHomeLayout.WEB_AURORA) {
                if (HayalSections.enabled(context,"cast")) add(PremiumHomeShortcut("cast", "HayCast", "Telefon kumandası", Icons.Rounded.Tv, "haycast", homeTheme.hues.a))
                add(PremiumHomeShortcut("settings", "Ayarlar", "Tema ve sistem", Icons.Rounded.Settings, "settings", homeTheme.hues.c))
            }
            if (premiumLayout == PremiumHomeLayout.WEB_AURORA) {
                add(PremiumHomeShortcut("apps", "Uygulamalar", "Kurulu uygulamalar", Icons.Rounded.Apps, "apps", homeTheme.hues.a))
                if (playerEnabled) add(PremiumHomeShortcut("radio", "HayRadio", "Radyo istasyonları", Icons.Rounded.Radio, "haytv", homeTheme.hues.c))
            }
        }.sortedBy{premiumLayout.referenceShortcutOrder().indexOf(it.key).let{index->if(index<0)Int.MAX_VALUE else index}}
        val shortcutTile: @Composable (PremiumHomeShortcut, Modifier) -> Unit = { shortcut, tileModifier ->
            PremiumHomeShortcutTile(shortcut, homeTheme, premiumLayout, tileModifier,
                onClick = {
                    if (shortcut.key=="radio") IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__")
                    if(shortcut.key=="tv" && premiumLayout!=PremiumHomeLayout.WEB_AURORA&&!premiumLayout.showcase) IptvHomeContentRepository.requestOpen(context,"__browse_mode__","live")
                    if(shortcut.key=="apps")ui.goApps("Tümü")else ui.go(shortcut.route)
                }, onEdit = { premiumShortcutEditor = shortcut })
        }
        fun scenicPosterKey(entry: MosaicMediaEntry): String = "${entry.sourceId}|${entry.id}"
        val cinematicPosterStrip: @Composable () -> Unit = {
            val shape = RoundedCornerShape(12.dp)
            if (featuredItems.isNotEmpty()) {
                BoxWithConstraints(Modifier.fillMaxSize()){
                val visibleCards=when{premiumLayout.showcase->3;premiumLayout==PremiumHomeLayout.NOVA_COMMAND->5;premiumLayout==PremiumHomeLayout.AURORA_TV->5;else->5}
                val refWidth=((maxWidth-7.dp*(visibleCards-1))/visibleCards).coerceAtLeast(54.dp)
                LazyRow(Modifier.fillMaxSize().testTag("premium-home-aurora-posters").focusGroup(),
                    state = rememberLazyListState(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    itemsIndexed(featuredItems, key = { index, entry -> "${scenicPosterKey(entry)}-$index" }) { index, entry ->
                        FocusBox(Modifier.fillMaxHeight().width(refWidth), shape,
                            selected = index == featuredIndex, bareSurface = true, showFocusBorder = false,
                            focusSection = "scenic_featured_posters", focusIndex = index, contentId = entry.id,
                            onClick = { if (featuredIndex == index) openHomeMediaEntry(entry) else featuredIndex = index },
                            onLongClick = { openHomeMediaEntry(entry) }) { focused ->
                            Box(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(homeTheme, focused))
                                .border(if (focused || index == featuredIndex) 2.dp else 1.dp,
                                    if (focused || index == featuredIndex) homeFocus(homeTheme) else hayalOutline(homeTheme), shape)) {
                                val model = entry.artwork.takeIf { it.isNotBlank() } ?: entry.artworkBitmap
                                if (model != null) AsyncImage(model, entry.title, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                else Icon(Icons.Rounded.Movie, null, tint = homeMuted(homeTheme), modifier = Modifier.align(Alignment.Center).size(28.dp))
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0xE8000A10)))))
                                Text(entry.title, color = Color.White, fontSize = if (compact) 11.sp else 15.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(7.dp))
                            }
                        }
                    }
                }
                }
            } else Box(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(homeTheme)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Movie, null, tint = homeMuted(homeTheme), modifier = Modifier.size(25.dp))
                    Text("Vitrin için film veya dizi kaynağı ekleyin", color = homeMuted(homeTheme), fontSize = 11.sp)
                }
            }
        }
        val landscapeReferenceShelf:@Composable (String,List<MosaicMediaEntry>) -> Unit={ title, entries ->
            val height=referenceHeight("poster",if(compact)82.dp else 116.dp)
            Column(Modifier.fillMaxWidth().testTag("premium-home-web-landscape-"+title),verticalArrangement=Arrangement.spacedBy(4.dp)){
                Text(title,color=homeInk(homeTheme),fontSize=if(compact)13.sp else 17.sp,fontWeight=FontWeight.Bold)
                if(entries.isEmpty())FocusBox(Modifier.fillMaxWidth().height(height),RoundedCornerShape(10.dp),onClick={ui.go("haytv")}){ focused ->
                    Box(Modifier.fillMaxSize().background(hayalSurfaceBrush(homeTheme,focused)),contentAlignment=Alignment.Center){
                        Text("HayPlayer kaynaklarını aç",color=homeInk(homeTheme),fontSize=12.sp)
                    }
                }else LazyRow(Modifier.fillMaxWidth().height(height).focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    itemsIndexed(entries.take(12),key={i,e->"${scenicPosterKey(e)}-$i"}){i,entry->
                        val shape=RoundedCornerShape(9.dp)
                        FocusBox(Modifier.width(height*premiumLayout.referencePosterAspectRatio()).fillMaxHeight(),shape,bareSurface=true,
                            focusSection="web_shelf_$title",focusIndex=i,contentId=entry.id,onClick={openHomeMediaEntry(entry)},onLongClick={openHomeMediaEntry(entry)}){focused->
                            Box(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(homeTheme,focused)).border(if(focused)2.dp else 1.dp,hayalOutline(homeTheme),shape)){
                                val model=entry.artwork.takeIf{it.isNotBlank()}?:entry.artworkBitmap
                                if(model!=null)AsyncImage(model,entry.title,Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color(0xAA000000)))))
                                Text(entry.title,color=Color.White,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.align(Alignment.BottomStart).padding(5.dp))
                            }
                        }
                    }
                }
            }
        }
        val scenicContinue: @Composable () -> Unit = {
            if (showContinue) Row(Modifier.fillMaxWidth().height(referenceHeight("continue",if(compact)94.dp else 130.dp) * continueSize *
                if (ContinueShelfPrefs.count.intValue > 5) 1.7f else 1f).testTag("premium-home-scenic-continue")) { continueContent() }
        }
        val scenicApps: @Composable () -> Unit = {
            if (premiumDock != null) Column(Modifier.fillMaxWidth().testTag("premium-home-scenic-apps"), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Apps, null, tint = homeFocus(homeTheme), modifier = Modifier.size(17.dp))
                    Text("Uygulamalar", color = homeInk(homeTheme), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 6.dp))
                    FocusBox(Modifier.height(30.dp).width(105.dp), RoundedCornerShape(8.dp), onClick = { ui.goApps("Tümü") }) { focused ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Tümü ›", color = if (focused) homeFocus(homeTheme) else homeMuted(homeTheme), fontSize = 11.sp) }
                    }
                }
                premiumDock()
            }
        }
        val referenceQuickLinks: @Composable () -> Unit = {
            if (playerEnabled) Row(Modifier.fillMaxWidth().height(if(compact) 34.dp else 46.dp)
                .testTag("premium-home-reference-quick-links").focusGroup(), horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                val shortcuts = listOf(Triple("Filmler",Icons.Rounded.Movie,"movies"),Triple("Diziler",Icons.Rounded.VideoLibrary,"series"),
                    Triple("TV Kanalları",Icons.Rounded.LiveTv,"channels"),Triple("Radyolar",Icons.Rounded.Radio,"radio"))
                shortcuts.forEach { (label,icon,target) ->
                    FocusBox(Modifier.weight(1f).fillMaxHeight(), RoundedCornerShape(if(homeTheme.light) 8.dp else 12.dp),
                        bareSurface=true,onLongClick=onHomeEdit,onClick={
                            when(target){
                                "movies" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","movie"); ui.go("haytv") }
                                "series" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","series"); ui.go("haytv") }
                                "radio" -> { IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__");ui.go("haytv") }
                                else -> ui.go("haytv")
                            }
                        }) { focused ->
                        Row(Modifier.fillMaxSize().clip(RoundedCornerShape(9.dp)).background(hayalSurfaceBrush(homeTheme,focused))
                            .border(if(focused) 2.dp else 1.dp,hayalOutline(homeTheme,focused),RoundedCornerShape(9.dp)),
                            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp,Alignment.CenterHorizontally)){
                            Icon(icon,null,tint=homeFocus(homeTheme),modifier=Modifier.size(17.dp))
                            Text(label,color=homeInk(homeTheme),fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        val htmlCatalog: @Composable () -> Unit = {
            var tab by remember(homeTheme.id) { mutableStateOf(if(premiumLayout in setOf(PremiumHomeLayout.SKY,PremiumHomeLayout.NEON))"Kanallar" else "Filmler") }
            val entries=when(tab){"Diziler"->seriesItems;"Kanallar"->liveItems;else->movieItems}
            val htmlCardStyle=ThemeElementAppearancePrefs.get(context,homeTheme.id,"html.cards")
            Column(Modifier.fillMaxSize().testTag("html-catalog-content"),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Row(Modifier.fillMaxWidth().height(25.dp).focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    Text(when(tab){"Kanallar"->"Canlı TV";"Diziler"->"Dizi önerileri";else->if(premiumLayout==PremiumHomeLayout.ECLIPSE)"Sizin için seçtiklerimiz" else "Film önerileri"},color=homeInk(homeTheme),fontWeight=FontWeight.Bold,fontSize=14.sp,modifier=Modifier.weight(1f).align(Alignment.CenterVertically),maxLines=1,overflow=TextOverflow.Ellipsis)
                    listOf("Filmler","Diziler","Kanallar").forEach{label->
                        FocusBox(Modifier.width(65.dp).fillMaxHeight(),RoundedCornerShape(6.dp),selected=tab==label,onClick={tab=label},onLongClick=onHomeEdit){focused->
                            Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){
                                Text(label,color=if(focused||tab==label)homeFocus(homeTheme)else homeInk(homeTheme),fontSize=11.sp,fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                    FocusBox(Modifier.width(65.dp).fillMaxHeight(),RoundedCornerShape(6.dp),onClick={
                        IptvHomeContentRepository.requestOpen(context,"__browse_mode__",when(tab){"Diziler"->"series";"Kanallar"->"live";else->"movie"});ui.go("haytv")
                    }){focused->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Tümü ›",color=if(focused)homeFocus(homeTheme)else homeMuted(homeTheme),fontSize=11.sp)}}
                }
                if(entries.isEmpty())FocusBox(Modifier.fillMaxWidth().weight(1f),RoundedCornerShape(8.dp),onClick={ui.go("haytv")}){focused->
                    Box(Modifier.fillMaxSize().background(hayalSurfaceBrush(homeTheme,focused)),contentAlignment=Alignment.Center){Text("HayPlayer kaynaklarını aç",color=homeInk(homeTheme),fontSize=11.sp)}
                }else LazyRow(Modifier.fillMaxWidth().weight(1f).focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    itemsIndexed(entries.take(20),key={i,e->"${scenicPosterKey(e)}-$i"}){i,entry->
                        FocusBox(Modifier.width((if(premiumLayout==PremiumHomeLayout.THEATER)104.dp else 117.dp)*(if(htmlCardStyle.width>2)1.20f else 1f)).fillMaxHeight().then(if(htmlCardStyle.shadow>0)Modifier.shadow((htmlCardStyle.shadow*2).dp,homeTheme.shape())else Modifier),homeTheme.shape(),onClick={openHomeMediaEntry(entry)},onLongClick={openHomeMediaEntry(entry)}){focused->
                            Box(Modifier.fillMaxSize().clip(homeTheme.shape()).background(hayalSurfaceBrush(homeTheme,focused))){
                                val model=entry.artwork.takeIf{it.isNotBlank()}?:entry.artworkBitmap
                                if(tab=="Kanallar")Column(Modifier.fillMaxSize().padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                                    if(model!=null)AsyncImage(model,entry.title,Modifier.width(36.dp).height(22.dp),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
                                    else Icon(Icons.Rounded.LiveTv,null,tint=homeFocus(homeTheme),modifier=Modifier.size(21.dp))
                                    Text(entry.title,color=homeInk(homeTheme),fontSize=10.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }else{
                                    if(model!=null)AsyncImage(model,entry.title,Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
                                    Text(entry.title,color=Color.White,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis,modifier=Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0xCC101721)).padding(3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        when (premiumLayout) {
            PremiumHomeLayout.ECLIPSE,PremiumHomeLayout.TERRA,PremiumHomeLayout.GOLD_AURORA,PremiumHomeLayout.SKY,PremiumHomeLayout.NEON,PremiumHomeLayout.THEATER -> ApprovedHtmlHome(
                layout=premiumLayout,viewport=viewportHeight,
                hero={Row(Modifier.fillMaxSize()){heroContent()}},
                history={Row(Modifier.fillMaxSize()){continueContent()}},
                catalog=htmlCatalog,posters=cinematicPosterStrip,
                apps={
                    if(premiumLayout in setOf(PremiumHomeLayout.SKY,PremiumHomeLayout.NEON,PremiumHomeLayout.THEATER))
                        Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Row(Modifier.fillMaxWidth().height(22.dp),verticalAlignment=Alignment.CenterVertically){
                                Text("Uygulamalarınız",color=homeInk(homeTheme),fontSize=16.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                                FocusBox(Modifier.width(110.dp).fillMaxHeight(),homeTheme.shape(),onClick={ui.goApps("Tümü")},onLongClick=onHomeEdit){focused->
                                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Tüm uygulamalar ›",color=if(focused)homeFocus(homeTheme)else homeMuted(homeTheme),fontSize=10.sp)}
                                }
                            }
                            Box(Modifier.weight(1f).fillMaxWidth()){premiumDock?.invoke()}
                        }
                    else premiumDock?.invoke()
                },radio={embeddedRadio?.invoke()},
                showHero=showHero,showHistory=showContinue,showApps=premiumDock!=null,showRadio=embeddedRadio!=null,showMedia=playerEnabled)
            PremiumHomeLayout.AURORA_GLASS, PremiumHomeLayout.OBSIDIAN_CINEMA, PremiumHomeLayout.SOLAR_LUXE -> {
                val hasSide = premiumShortcuts.isNotEmpty()
                val stageHeight = referenceHeight("stage", when (premiumLayout) {
                    PremiumHomeLayout.OBSIDIAN_CINEMA -> if (compact) 184.dp else 268.dp
                    PremiumHomeLayout.SOLAR_LUXE -> if (compact) 170.dp else 240.dp
                    else -> if (compact) 180.dp else 252.dp
                })
                if (showHero || hasSide) Row(Modifier.fillMaxWidth().height(stageHeight * heroSize)
                    .testTag("premium-home-showcase-stage"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showHero) Row(Modifier.weight(if (hasSide) 3.4f else 1f).fillMaxHeight()) { heroContent() }
                    if (hasSide) Column(Modifier.weight(1f).fillMaxHeight().testTag("premium-home-showcase-shortcuts"),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        premiumShortcuts.forEach { shortcut -> shortcutTile(shortcut, Modifier.weight(1f).fillMaxWidth()) }
                    }
                }
                if (showContinue || featuredItems.isNotEmpty()) Row(Modifier.fillMaxWidth().height(referenceHeight("continue",if(compact)92.dp else 126.dp) * continueSize),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showContinue) Row(Modifier.weight(1.25f).fillMaxHeight()) { continueContent() }
                    if (featuredItems.isNotEmpty()) Box(Modifier.weight(1f).fillMaxHeight()) { cinematicPosterStrip() }
                }
                Row(Modifier.fillMaxWidth().testTag("premium-home-showcase-footer"),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    Box(Modifier.weight(1.5f)){referenceQuickLinks()}
                    if(premiumDock!=null) Box(Modifier.weight(1f)){premiumDock()}
                }
            }
            PremiumHomeLayout.WEB_AURORA -> {
                // Approved website TV: full-width scenic backdrop, icon-led module dock, then media shelves.
                if (showHero) Spacer(Modifier.fillMaxWidth().height(referenceHeight("stage",if(compact)107.dp else 174.dp)*heroSize)
                    .testTag("premium-home-web-aurora-banner"))
                if (premiumShortcuts.isNotEmpty()) Row(Modifier.fillMaxWidth().height(referenceHeight("modules",if(compact)56.dp else 76.dp))
                    .testTag("premium-home-web-aurora-module-dock"), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    premiumShortcuts.forEach { shortcut -> shortcutTile(shortcut, Modifier.weight(1f).fillMaxHeight()) }
                }
                landscapeReferenceShelf("Öne Çıkanlar",featuredItems)
                landscapeReferenceShelf("Dizi Önerileri",seriesItems)
                if(premiumLayout.continueBeforeDock())scenicContinue()
                scenicApps()
                if(!premiumLayout.continueBeforeDock())scenicContinue()
            }
            PremiumHomeLayout.WEB_SIGNATURE -> {
                // Website TV: scenic image is uninterrupted, not the common text-heavy hero card.
                if (showHero && premiumLayout.scenicBanner()) Spacer(Modifier.fillMaxWidth().height(referenceHeight("stage",if(compact)182.dp else 260.dp)*heroSize)
                    .testTag("premium-home-web-signature-stage"))
                landscapeReferenceShelf("Öne Çıkanlar",featuredItems)
                if(premiumLayout.continueBeforeDock())scenicContinue()
                if(premiumDock!=null)Box(Modifier.fillMaxWidth().testTag("premium-home-web-signature-dock")){premiumDock()}
                if(!premiumLayout.continueBeforeDock())scenicContinue()
            }
            PremiumHomeLayout.AURORA_TV -> {
                if (showHero) Row(Modifier.fillMaxWidth().height(referenceHeight("stage",if(compact)174.dp else 246.dp)*heroSize)
                    .testTag("premium-home-aurora-stage"), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(Modifier.weight(.46f).fillMaxHeight().testTag("premium-home-aurora-hero")) { heroContent() }
                    Box(Modifier.weight(.54f).fillMaxHeight()) { cinematicPosterStrip() }
                }
                scenicContinue()
                scenicApps()
            }
            PremiumHomeLayout.GOLD_VISTA -> Unit // Primary shelves and apps come first; featured and continue remain below.
            PremiumHomeLayout.NOVA_COMMAND -> {
                // A cinematic stage spans the central content column. Continue is a separate filmstrip.
                if (showHero) Row(Modifier.fillMaxWidth().height(referenceHeight("stage",if(compact)184.dp else 300.dp)*heroSize)
                    .testTag("premium-home-nova-hero")) { heroContent() }
                if (playerEnabled) Column(Modifier.fillMaxWidth().testTag("premium-home-nova-recommendations"),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text("Sizin İçin Seçtiklerimiz",color=homeInk(homeTheme),fontSize=15.sp,fontWeight=FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().height(referenceHeight("recommendations",if(compact)85.dp else 124.dp))) { cinematicPosterStrip() }
                }
                if (showContinue) Row(Modifier.fillMaxWidth().height(referenceHeight("continue",if(compact)104.dp else 150.dp)*continueSize* if (ContinueShelfPrefs.count.intValue > 5) 1.5f else 1f)
                    .testTag("premium-home-nova-continue")) { continueContent() }
            }
            PremiumHomeLayout.MOSAIC_PRO -> {
                // Bento: hero in the left tile, real module shortcuts and watch progress on the right.
                val hasSide = premiumShortcuts.isNotEmpty() || showContinue
                if (showHero || hasSide) Row(Modifier.fillMaxWidth().height(referenceHeight("stage",if(compact)265.dp else 312.dp)*mediaRowSize)
                    .testTag("premium-home-mosaic-bento"), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (showHero) Row(Modifier.weight(if(hasSide) .92f else 1f).fillMaxHeight()) { heroContent() }
                    if (hasSide) Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (premiumShortcuts.isNotEmpty()) Row(Modifier.weight(if (showContinue) 0.9f else 1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            premiumShortcuts.forEach { shortcut -> shortcutTile(shortcut, Modifier.weight(1f).fillMaxHeight()) }
                        }
                        if (showContinue) Row(Modifier.weight(1.1f * continueSize).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.weight(1.3f).fillMaxHeight()) { continueContent() }
                            PremiumHomeStatusTile(ui,homeTheme,Modifier.weight(1f).fillMaxHeight()) { onHomeEdit?.invoke() }
                        }
                    }
                }
                if (premiumDock != null) Box(Modifier.fillMaxWidth().testTag("premium-home-mosaic-apps")) { premiumDock() }
            }
            PremiumHomeLayout.IVORY_LOUNGE -> {
                // Left: stacked continuation and module cards. Right: hero over installed-app tiles.
                val hasLeft = showContinue || premiumShortcuts.isNotEmpty()
                val hasRight = showHero || premiumDock != null
                val stageHeight = referenceHeight("stage",maxOf(
                    if(showHero)(if(compact)193.dp else 282.dp)*heroSize + premiumDockHeight + 40.dp else premiumDockHeight + 40.dp,
                    if(hasLeft)(if(compact)180.dp else 260.dp)*continueSize else 0.dp
                )).coerceAtLeast(140.dp)
                if (hasLeft || hasRight) Row(Modifier.fillMaxWidth().height(stageHeight)
                    .testTag("premium-home-ivory-stage"), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hasLeft) Column(Modifier.weight(if(hasRight) .62f else 1f).fillMaxHeight().testTag("premium-home-ivory-left"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (showContinue) Row(Modifier.weight(1.2f * continueSize).fillMaxWidth()) { continueContent() }
                        premiumShortcuts.forEach { shortcut -> shortcutTile(shortcut, Modifier.weight(.9f).fillMaxWidth()) }
                    }
                    if (hasRight) Column(Modifier.weight(1f).fillMaxHeight().testTag("premium-home-ivory-right"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (showHero) Row(Modifier.weight(1f).fillMaxWidth()) { heroContent() }
                        if (premiumDock != null) Box(Modifier.fillMaxWidth().testTag("premium-home-ivory-apps")) { premiumDock() }
                        referenceQuickLinks()
                    }
                }
            }
            PremiumHomeLayout.CLASSIC -> {
        if (homeTheme.id == "watercolor") {
            if (showHero) Row(Modifier.fillMaxWidth().height((if (compact) 193.dp else 290.dp) * heroSize)) { heroContent() }
        } else if (showHero || showContinue) {
            val mediaHeight = when(homeTheme.id) {
                "skin-aurora-glass" -> if(compact) 158.dp else 230.dp
                "skin-obsidian-cinema" -> if(compact) 166.dp else 260.dp
                "skin-solar-luxe" -> if(compact) 144.dp else 205.dp
                else -> if (homeTheme.isParchmentTheme()) { if (compact) 154.dp else 230.dp } else if(homeTheme.isSignatureTheme()) { if(classicReferenceCompact) 120.dp else if(compact) 132.dp else 210.dp } else if (compact) 126.dp else 154.dp
            }
            Row(Modifier.fillMaxWidth().height(mediaHeight * mediaRowSize),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                if(homeTheme.id == "skin-solar-luxe") { continueContent(); heroContent() }
                else { heroContent(); continueContent() }
            }
        }

            }
        }

        heroDetails?.let{media->HayalMediaDetailDialog(media,onDismiss={heroDetails=null},onPlay={chosen->heroDetails=null;openHomeMediaEntry(chosen)})}
        if (showContinueAppearance) ContinueShelfAppearanceDialog(onDismiss = { showContinueAppearance = false })
        premiumShortcutEditor?.let { target ->
            ThemeElementAppearanceDialog(homeTheme.id, "button.premium.shortcut.${target.key}", target.title, onDismiss = { premiumShortcutEditor = null })
        }


        // Gold Vista's app dock sits immediately after the primary TV shelf; the saved shelf order is not rewritten.
        sections.shelfOrder().filter { sections.homeShelfVisible(it) }.forEach { shelfKey ->
            androidx.compose.runtime.key(shelfKey) {
                Column(Modifier.then(if (sections.visible(shelfKey)) Modifier.bringIntoViewRequester(artAnchors.getValue(shelfKey)) else Modifier)) {
                when (shelfKey) {
                    "favorite_tv" -> { 
        if (playerEnabled && sections.visible("favorite_tv") && favoriteTvItems.isNotEmpty()) {
            MosaicContentShelf("FAVORİ TV", favoriteTvItems, compact, accent, categoryType = "live", availableWidth = contentWidth, shelfId = "favorite_tv",
                onEntryClick = { item ->
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                }) {
                favoriteTvItems.firstOrNull()?.let { item ->
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                } ?: ui.go("haytv")
            }
            MosaicShelfDivider()
        }

                    }
                    "favorite_radio" -> { 
        if (playerEnabled && sections.visible("favorite_radio") && favoriteRadioItems.isNotEmpty()) {
            MosaicContentShelf("FAVORİ RADYO", favoriteRadioItems, compact, accent, categoryType = "live", availableWidth = contentWidth, shelfId = "favorite_radio",
                onEntryClick = { item ->
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                }) {
                favoriteRadioItems.firstOrNull()?.let { item ->
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                } ?: ui.go("haytv")
            }
            MosaicShelfDivider()
        }

                    }
                    "movies" -> { 
        if (playerEnabled && sections.visible("movies")) { MosaicContentShelf("Film İzle", movieItems, compact, accent, categoryType = "movie", availableWidth = contentWidth,
            onEntryClick = { item -> openHomeMediaEntry(item) }) { openHomeMediaEntry(movieItems.firstOrNull()) }
        MosaicShelfDivider() }

                    }
                    "series" -> { 
        if (playerEnabled && sections.visible("series")) { MosaicContentShelf("Dizi İzle", seriesItems, compact, accent, categoryType = "series", availableWidth = contentWidth,
            onEntryClick = { item -> openHomeMediaEntry(item) }) { openHomeMediaEntry(seriesItems.firstOrNull()) }
        MosaicShelfDivider() }

                    }
                    "channels" -> { 
        if (playerEnabled && sections.visible("channels")) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(if (artDock != null) 1.22f else 1f)) {
            MosaicContentShelf("TV İzle", liveItems, compact, accent, categoryType = "live", availableWidth = if (artDock != null) contentWidth * .55f else contentWidth,
            onEntryClick = { item ->
                if (item.sourceId.isNotBlank() && item.sourceItemId.isNotBlank()) {
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                } else if (item.intentUri.isNotBlank()) openHomeMediaEntry(item) else ui.go("haytv")
            }) { ui.go("haytv") }
            }
            if (artDock != null) Box(Modifier.weight(1f)) { artDock() }
            }
            if (premiumLayout == PremiumHomeLayout.GOLD_VISTA) scenicApps()
        }

                    }
                    "radio" -> { 
        if (playerEnabled && sections.visible("radio")) {
            MosaicShelfDivider()
            MosaicContentShelf("Radyo Dinle", radioItems, compact, accent, categoryType = "live", availableWidth = contentWidth, shelfId = "radio",
                onEntryClick = { item ->
                    IptvHomeContentRepository.requestOpen(context, item.sourceId, item.sourceItemId)
                    ui.go("haytv")
                }) {
                    val first = radioItems.firstOrNull()
                    if(first != null) IptvHomeContentRepository.requestOpen(context,first.sourceId,first.sourceItemId)
                    else IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__")
                    ui.go("haytv")
                }
        }

                    }
                    "widgets" -> { 
        if (sections.visible("widgets")) ThemeExtraWidgets(ui, homeTheme, compact)
                    }
                    else -> Unit
                }
                }
                Unit
            }
        }
        if (premiumLayout == PremiumHomeLayout.GOLD_VISTA) {
            if (!playerEnabled || !sections.visible("channels")) scenicApps()
            if (showHero) Row(Modifier.fillMaxWidth().height((if (compact) 142.dp else 205.dp) * heroSize)
                .testTag("premium-home-gold-featured")) { heroContent() }
            scenicContinue()
        }
        if (sections.visible("catalog_permission") && tvListingsSupported && !tvListingsGranted) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = .045f))
                    .border(1.dp, accent.copy(alpha = .35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("UYGULAMA KATALOG ÖNERİLERİ", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Netflix, Prime Video ve diğer uygulamaların Android TV'ye yayınladığı poster/önerileri okuyabilmek için izin ver.",
                        color = Color(0xFFB5C4D2), fontSize = 7.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
                FocusBox(Modifier.width(94.dp).height(30.dp), RoundedCornerShape(8.dp), onClick = {
                    tvListingsPermissionLauncher.launch("android.permission.READ_TV_LISTINGS")
                }) { focused ->
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                            .background(if (focused) accent.copy(alpha = .35f) else accent.copy(alpha = .16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("İZİN VER", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (artDock != null && (!playerEnabled||!sections.visible("channels"))) artDock()
        if (homeTheme.id == "watercolor" && showContinue) Row(Modifier.fillMaxWidth().height((if (compact) 125.dp else 155.dp) * continueSize)) { continueContent() }
    }
}

internal class HayalCategoryRibbonShape : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val slant = size.width * 0.18f
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(slant, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - slant, size.height)
            lineTo(0f, size.height)
            close()
        }
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

private val HayalMovieCategoryPalette = listOf(
    Color(0xFFE5C34D), Color(0xFF167FC0), Color(0xFF168DB5), Color(0xFF8736B5),
    Color(0xFFD83D52), Color(0xFFD94A8C), Color(0xFF148D83), Color(0xFFE27625),
    Color(0xFF354E9C), Color(0xFFC13A87), Color(0xFF244C83), Color(0xFFB62F48),
    Color(0xFF85733A), Color(0xFF398D83), Color(0xFF8A6A2A), Color(0xFFB45A35)
)
private val HayalSeriesCategoryPalette = listOf(
    Color(0xFFE5C34D), Color(0xFF167FC0), Color(0xFFD83D52), Color(0xFF8736B5),
    Color(0xFFD94A8C), Color(0xFFB62F48), Color(0xFF244C83), Color(0xFF148D83),
    Color(0xFFE27625), Color(0xFF354E9C), Color(0xFFC13A87), Color(0xFF398D83)
)
private val HayalChannelCategoryPalette = listOf(
    Color(0xFFE5C34D), Color(0xFF167FC0), Color(0xFFD83D52), Color(0xFF268E48),
    Color(0xFF168D83), Color(0xFF244C83), Color(0xFF8736B5), Color(0xFFE0A52E),
    Color(0xFFC13A87), Color(0xFFE27625), Color(0xFF6E4C9C), Color(0xFF398D83)
)
private // Cam Etiket için mücevher tonlarında, derin ve canlı aurora paleti.
val HayalDockAccentPalette = listOf(
    Color(0xFFFF496C), Color(0xFFFF7A45), Color(0xFFFFC857), Color(0xFFB7F34A),
    Color(0xFF35D6A4), Color(0xFF38D9E8), Color(0xFF4B9BFF), Color(0xFF806BFF),
    Color(0xFFC16BFF), Color(0xFFFF65C8)
)

private fun mediaShelfCategories(type: String): List<String> = when (type) {
    "movie" -> listOf("Tümü", "Aksiyon", "Macera", "Komedi", "Dram", "Romantik", "Gerilim", "Bilim Kurgu", "Korku", "Fantastik", "Gizem", "Polisiye", "Suç", "Savaş", "Tarih", "Biyografi", "Belgesel", "Aile", "Çocuk", "Animasyon", "Anime", "Spor", "Vahşi Batı")
    "series" -> listOf("Tümü", "Aksiyon", "Macera", "Komedi", "Dram", "Romantik", "Gerilim", "Bilim Kurgu", "Korku", "Fantastik", "Gizem", "Polisiye", "Suç", "Savaş", "Tarih", "Biyografi", "Belgesel", "Aile", "Çocuk", "Animasyon", "Anime", "Spor", "Vahşi Batı", "Reality Şov", "Talk Show", "Yarışma")
    "radio" -> listOf("Tümü", "Ulusal", "Yerel", "Haber", "Spor", "Müzik", "Din", "Uluslararası")
    else -> listOf("Tümü", "Ulusal", "Yerel", "Haber", "Spor", "Müzik", "Çocuk", "Belgesel", "Film", "Dizi", "Eğlence", "Yaşam", "Ekonomi", "Eğitim", "Din", "Uluslararası", "Diğer")
}

private fun normalizeShelfCategoryText(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()

private fun mediaShelfMatches(item: MosaicMediaEntry, type: String, category: String): Boolean {
    val sourceGroup = normalizeShelfCategoryText(item.subtitle)
    val genres = normalizeShelfCategoryText(item.genres)
    val channelName = normalizeShelfCategoryText(item.title)

    val terms = when (category) {
        "Aksiyon" -> listOf("action", "aksiyon")
        "Macera" -> listOf("adventure", "macera")
        "Komedi" -> listOf("comedy", "komedi", "sitcom")
        "Dram" -> listOf("drama", "dram")
        "Romantik" -> listOf("romance", "romantik", "romant")
        "Gerilim" -> listOf("thriller", "gerilim", "suspense")
        "Korku" -> listOf("horror", "korku")
        "Bilim Kurgu" -> listOf("science fiction", "sci fi", "scifi", "bilim kurgu")
        "Fantastik" -> listOf("fantasy", "fantastik")
        "Gizem" -> listOf("mystery", "gizem")
        "Polisiye" -> listOf("detective", "polisiye", "crime mystery")
        "Suç" -> listOf("crime", "suc")
        "Savaş" -> listOf("war", "savas")
        "Tarih" -> listOf("history", "historical", "tarih")
        "Biyografi" -> listOf("biography", "biographical", "biyografi")
        "Belgesel" -> listOf("documentary", "belgesel", "docu")
        "Aile" -> listOf("family", "aile")
        "Çocuk" -> listOf("kids", "children", "cocuk", "cartoon", "junior")
        "Animasyon" -> listOf("animation", "animated", "animasyon")
        "Anime" -> listOf("anime")
        "Spor" -> listOf("spor", "sport", "sports", "football", "futbol", "basket", "basketbol")
        "Vahşi Batı" -> listOf("western", "vahsi bati")
        "Reality Şov" -> listOf("reality tv", "reality", "reality show")
        "Talk Show" -> listOf("talk show", "talkshow")
        "Yarışma" -> listOf("game show", "gameshow", "yarisma")
        "Ulusal" -> listOf("ulusal", "national", "genel", "national tv", "turkey", "turkish", "turkiye")
        "Yerel" -> listOf("yerel", "local", "bolgesel", "regional", "city", "sehir", "il tv")
        "Haber" -> listOf("haber", "news", "son dakika", "breaking news")
        "Müzik" -> listOf("muzik", "music", "klip", "radio music")
        "Film" -> listOf("sinema", "movie", "film", "cinema", "vod")
        "Dizi" -> listOf("dizi", "series", "serial")
        "Eğlence" -> listOf("eglence", "entertainment", "show", "variety")
        "Yaşam" -> listOf("yasam", "life", "lifestyle", "travel", "gezi", "yemek")
        "Ekonomi" -> listOf("ekonomi", "finance", "business", "borsa", "economy")
        "Eğitim" -> listOf("egitim", "education", "science")
        "Din" -> listOf("din", "religion", "dini", "islam", "kur an", "quran")
        "Radyo" -> listOf("radyo", "radio")
        "Uluslararası" -> listOf("international", "uluslararasi", "world", "dunya", "global")
        else -> emptyList()
    }

    if (type != "live" && type != "radio") {
        val movieMetadata = listOf(genres, sourceGroup).filter { it.isNotBlank() }.joinToString(" ")
        return terms.any { movieMetadata.contains(it) }
    }

    // Ulusal ve yerel birbirinden ayrıdır; yerel sözcüğü ulusal eşleşmesine dahil edilmez.
    if (category == "Ulusal") {
        val nationalNames = listOf("trt", "atv", "kanal d", "show tv", "star tv", "now tv", "fox", "tv8", "beyaz tv", "teve2", "a haber", "a spor", "haberturk", "cnn turk", "ntv", "halk tv", "tele1", "tv100")
        val isKnownNationalChannel = nationalNames.any { channelName == it || channelName.startsWith("$it ") }
        val hasNationalGroup = terms.any { sourceGroup.contains(it) } ||
            Regex("(^| )tr( |$)|(^| )(tr|tur)( |$)").containsMatchIn(sourceGroup)
        return isKnownNationalChannel || hasNationalGroup
    }
    if (category == "Yerel") {
        return terms.any { sourceGroup.contains(it) || channelName.contains(it) }
    }
    if (category == "Diğer") {
        val known = listOf("Ulusal", "Yerel", "Haber", "Spor", "Müzik", "Çocuk", "Film", "Dizi", "Belgesel", "Eğlence", "Yaşam", "Ekonomi", "Eğitim", "Din", "Radyo", "Uluslararası")
        return known.none { mediaShelfMatches(item, type, it) }
    }
    return terms.any { term -> sourceGroup.contains(term) || genres.contains(term) || channelName.contains(term) }
}

private fun openMosaicContent(context: android.content.Context, item: MosaicMediaEntry) {
    val intent = runCatching {
        item.intentUri.takeIf { it.isNotBlank() }?.let { target ->
            if (target.startsWith("https://", true) || target.startsWith("http://", true)) {
                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(target))
            } else {
                android.content.Intent.parseUri(target, android.content.Intent.URI_INTENT_SCHEME)
            }
        }
    }.getOrNull()
    if (intent != null) {
        val launched = runCatching { context.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
        if (launched) return
    }
    if (item.packageName.isNotBlank() && launchPkg(context, item.packageName)) return
    android.widget.Toast.makeText(context, "İçerik bağlantısını açacak uygulama bulunamadı.", android.widget.Toast.LENGTH_SHORT).show()
}

@Composable
private fun MosaicShelfDivider() {
    val tightReference = LocalTheme.current.id in setOf("midnight","skin-nature","skin-islamic","skin-space")
    Box(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp).then(if(tightReference) Modifier.padding(top = 1.dp, bottom = 1.dp) else Modifier.padding(top = 7.dp, bottom = 7.dp)).height(1.dp)
            .background(if (LocalTheme.current.id == "midnight") Brush.horizontalGradient(listOf(Color.Transparent, HayalMainDockPalette[2].copy(alpha = .22f), HayalMainDockPalette[6], HayalMainDockPalette[4].copy(alpha = .35f), Color.Transparent)) else Brush.horizontalGradient(listOf(Color.Transparent, themeColor(Color(0x66B88618), LocalTheme.current), themeColor(Color(0xFFFFD45A), LocalTheme.current), themeColor(Color(0x66B88618), LocalTheme.current), Color.Transparent)))
    )
}

private fun turkishPosterKindLabel(rawKind: String): String {
    val key = rawKind.trim().lowercase(Locale.ROOT)
        .replace('-', '_').replace(' ', '_')
        .replace(Regex("_+"), "_")
    return when {
        key in setOf("movie", "film", "movies", "feature", "feature_film", "feature_movies") -> "FİLMLER"
        key in setOf("classic_movie", "classic_movies", "classic_film", "classic_films", "classics") -> "KLASİK FİLM"
        key in setOf("series", "tv_series", "show", "shows", "tv_show", "tv_shows",
            "season", "seasons", "episode", "episodes", "tv_episode", "tv_episodes", "miniseries") -> "DİZİLER"
        key in setOf("live", "channel", "channels", "tv", "live_tv", "live_channel", "live_channels") -> "TV KANALI"
        key in setOf("news", "new", "breaking_news", "news_channel") || key.contains("news") -> "HABER"
        key in setOf("general", "generic", "default", "misc", "miscellaneous", "other", "others") -> "DİĞER"
        key.contains("documentary") || key == "doc" || key == "docs" -> "BELGESEL"
        key.contains("animation") || key.contains("cartoon") || key == "anime" || key == "animes" -> "ANİMASYON"
        key.contains("sport") || key == "sports_event" || key == "match" -> "SPOR"
        key.contains("music_video") || key == "musicvideo" -> "MÜZİK KLİBİ"
        key.contains("music") || key == "audio" || key == "song" || key == "songs" -> "MÜZİK"
        key.contains("game_show") || key == "gameshow" -> "YARIŞMA"
        key.contains("game") -> "OYUN"
        key.contains("kids") || key.contains("children") -> "ÇOCUK"
        key.contains("trailer") || key.contains("teaser") -> "FRAGMAN"
        key.contains("podcast") -> "PODCAST"
        key.contains("concert") || key.contains("live_performance") -> "KONSER"
        key.contains("behind_the_scenes") || key.contains("making_of") -> "KAMERA ARKASI"
        key.contains("featurette") || key.contains("special_feature") -> "ÖZEL İÇERİK"
        key.contains("talk_show") || key == "talkshow" || key.contains("interview") || key.contains("talk") -> "SÖYLEŞİ"
        key.contains("stand_up") || key == "standup" -> "STAND-UP"
        key.contains("short") -> "KISA FİLM"
        key.contains("reality") -> "REALİTY"
        key.contains("educational") || key.contains("education") -> "EĞİTİM"
        key.contains("web_series") || key == "webseries" -> "İNTERNET DİZİSİ"
        key.contains("drama") -> "DRAM"
        key.contains("comedy") -> "KOMEDİ"
        key.contains("horror") -> "KORKU"
        key.contains("romance") -> "ROMANTİK"
        key.contains("action") -> "AKSİYON"
        key.contains("adventure") -> "MACERA"
        key.contains("crime") -> "SUÇ"
        key.contains("fantasy") -> "FANTASTİK"
        key.contains("science_fiction") || key == "sci_fi" || key == "scifi" -> "BİLİM KURGU"
        key.contains("thriller") -> "GERİLİM"
        key.contains("western") -> "VİZYON"
        key.contains("family") -> "AİLE"
        key.contains("history") || key.contains("historical") -> "TARİH"
        key.contains("biography") || key.contains("biopic") -> "BİYOGRAFİ"
        key.contains("technology") || key.contains("tech") -> "TEKNOLOJİ"
        key.contains("travel") -> "GEZİ"
        key.contains("food") || key.contains("cooking") -> "YEMEK"
        key.contains("nature") || key.contains("wildlife") -> "DOĞA"
        key.contains("religion") || key.contains("spiritual") -> "MANEVİYAT"
        key.isBlank() -> ""
        else -> "DİĞER"
    }
}

private fun turkishShelfCardLabel(rawLabel: String, fallbackKind: String): String {
    // Genre/group text is a filter field, not a media-type badge.
    return when (fallbackKind) {
        "movie" -> "FİLMLER"
        "series" -> "DİZİLER"
        "live" -> turkishPosterKindLabel(rawLabel).ifBlank { "TV KANALI" }
        else -> turkishPosterKindLabel(rawLabel).ifBlank { turkishPosterKindLabel(fallbackKind) }
    }
}

/** Measure the rotated label with swapped constraints so its layout centre stays in the rail. */
private fun Modifier.hayalVerticalShelfLabel():Modifier = this.layout { measurable, constraints ->
    val child=measurable.measure(Constraints(maxWidth=constraints.maxHeight,maxHeight=constraints.maxWidth))
    val w=child.height.coerceIn(constraints.minWidth,constraints.maxWidth)
    val h=child.width.coerceIn(constraints.minHeight,constraints.maxHeight)
    layout(w,h){child.placeRelative((w-child.width)/2,(h-child.height)/2)}
}.graphicsLayer{rotationZ=-90f}

@Composable
private fun MosaicContentShelf(
    title: String,
    entries: List<MosaicMediaEntry>,
    compact: Boolean,
    accent: Color,
    categoryType: String,
    availableWidth: androidx.compose.ui.unit.Dp,
    shelfId: String = categoryType,
    actionLabel: String? = null,
    onEntryClick: ((MosaicMediaEntry) -> Unit)? = null,
    onAction: () -> Unit
) {
    val radioShelf = shelfId in setOf("radio", "favorite_radio")
    val filterType = if (radioShelf) "radio" else categoryType
    val categories = remember(filterType) { mediaShelfCategories(filterType) }
    val glassTheme = false
    val homeTheme = LocalTheme.current
    val palette = homePalette(homeTheme)
    val themeHues = LocalTheme.current.hues
    val shelfContext = androidx.compose.ui.platform.LocalContext.current
    val sectionSize = remember(shelfContext, homeTheme.id) { UnifiedHomeSections(shelfContext, homeTheme.id) }
        .sizeScale(when (shelfId) { "movie" -> "movies"; "live" -> "channels"; else -> shelfId })
    val mobilePreviewInput = !shelfContext.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    var touchPreviewItemId by remember(categoryType) { mutableStateOf<String?>(null) }
    var selectedMediaDetails by remember(categoryType) { mutableStateOf<MosaicMediaEntry?>(null) }
    var lastTouchTapAt by remember(categoryType) { mutableStateOf(0L) }
    val previewPrefs = remember(shelfContext) { CardPreviewPrefs(shelfContext) }
    val previewsEnabled = previewPrefs.trailersEnabled() && !previewPrefs.lowDataMode()
    val livePreviewsEnabled = previewPrefs.liveEnabled() && !previewPrefs.lowDataMode()
    val previewDelay = previewPrefs.delayMs()
    val shelfAppearance = ShelfTitleAppearancePrefs.get(shelfContext, shelfId)
    val storedTitle = shelfAppearance.titleOverride.trim()
    val obsoleteTitle = storedTitle.lowercase(Locale("tr")) in setOf("filmler", "diziler", "kanallar", "tüm kanallar", "canlı tv", "radyolar")
    val shelfDisplayTitle = if (storedTitle.isBlank() || obsoleteTitle) title else storedTitle
    var showShelfAppearance by remember(categoryType) { mutableStateOf(false) }
    var categoryToRename by remember(categoryType) { mutableStateOf<String?>(null) }
    var categoryAppearanceTarget by remember(categoryType) { mutableStateOf<Pair<String, String>?>(null) }
    var cardAppearanceTarget by remember(categoryType) { mutableStateOf<Pair<String, String>?>(null) }
    var cardAppearancePreviewModel by remember(categoryType) { mutableStateOf<Any?>(null) }
    val shelfAccentBase = when (categoryType) {
        "movie" -> palette[0]
        "series" -> palette[1]
        "live" -> palette[3]
        else -> palette[4]
    }
    val shelfAccent = when {
        shelfAppearance.accent >= 0 -> listOf(
            Color(0xFFFFD36F), Color(0xFF75D8FF), Color(0xFFC5A2FF), Color(0xFF72DDAA),
            Color(0xFFFF9288), Color(0xFFFF6EAA), Color(0xFF8FA8FF), Color(0xFF65D6C4),
            Color(0xFFFFB86B), Color(0xFFE6EDF7)
        )[shelfAppearance.accent]
        else -> shelfAccentBase
    }
    var selectedCategory by rememberSaveable(categoryType) { mutableStateOf("Tümü") }
    val filteredEntries = remember(entries, selectedCategory, categoryType) {
        if (selectedCategory == "Tümü") entries
        else entries.filter { mediaShelfMatches(it, filterType, selectedCategory) }
    }
    val shelfSection = "shelf_${categoryType}_${selectedCategory}"
    val shelfItemIds = remember(filteredEntries) {
        filteredEntries.map { if (it.sourceId.isNotBlank()) "${it.sourceId}|${it.id}" else it.id }
    }
    val posterRowState = rememberHayalLazyListState(shelfSection, itemCount = filteredEntries.size, itemIds = shelfItemIds)
    var focusedPosterIndex by remember(categoryType) { mutableIntStateOf(-1) }
    LaunchedEffect(selectedCategory) {
        // Kategori değişiminde scrollToItem(0) yapılmaz; rememberHayalLazyListState
        // her kategorinin kendi ScrollAnchor konumunu korur ve geri yükler.
        focusedPosterIndex = -1
    }
    LaunchedEffect(filteredEntries.size, focusedPosterIndex, categoryType) {
        if (filteredEntries.size > 1 && focusedPosterIndex < 0) {
            // Raflar 2,5 dakikada bir değişir; üç raf 45 saniye arayla sırayla ilerler.
            val phaseDelay = when (categoryType) {
                "movie" -> 0L
                "series" -> 45_000L
                "live" -> 90_000L
                else -> 0L
            }
            delay(phaseDelay)
            while (true) {
                delay(150_000L)
                if (focusedPosterIndex < 0 && !posterRowState.isScrollInProgress && filteredEntries.size > 1) {
                    val next = (posterRowState.firstVisibleItemIndex + 1) % filteredEntries.size
                    posterRowState.animateScrollToItem(next)
                }
            }
        }
    }
    val dimensionScale = listOf(.75f, .88f, 1f, 1.14f, 1.28f)
    val horizontalReferenceShelf = homeTheme.id in setOf("skin-aurora-tv", "skin-gold-vista", "skin-web-aurora-experience", "skin-web-signature-studio", "skin-aurora-glass", "skin-obsidian-cinema", "skin-solar-luxe")
    val shelfRailWidth = if(horizontalReferenceShelf) 0.dp else if(homeTheme.isSignatureTheme()) (if(compact) 42.dp else 58.dp) * dimensionScale[shelfAppearance.railWidth] else if (homeTheme.isParchmentTheme() || (homeTheme.id == "watercolor" && categoryType == "live")) 0.dp else if (homeTheme.id == "watercolor") (if (compact) 92.dp else 120.dp) else (if (compact) 44.dp else 52.dp) * dimensionScale[shelfAppearance.railWidth]
    val innerWidth = (availableWidth - shelfRailWidth - 9.dp).coerceAtLeast(180.dp)
    val visibleCards = if (horizontalReferenceShelf && categoryType != "live") 5 else 6
    val visibleCategories = 8
    val cardGap = listOf(2.dp, 5.dp, 9.dp, 13.dp, 18.dp)[shelfAppearance.cardGap]
    val referenceCardWidth = ((innerWidth - cardGap * (visibleCards - 1)) / visibleCards).coerceAtLeast(56.dp)
    val classicReferenceCompact = compact && homeTheme.id in setOf("midnight","skin-nature","skin-islamic","skin-space")
    val referenceClassicShelfHeight = when(categoryType){"live"->45.dp;"series"->51.dp;else->58.dp}
    val shelfCardHeight = (if(classicReferenceCompact) referenceClassicShelfHeight else if(homeTheme.isSignatureTheme()) { if(categoryType=="live") { if(compact) 52.dp else 76.dp } else if(categoryType=="series") { if(compact) 56.dp else 94.dp } else { if(compact) 63.dp else 105.dp } } else if (homeTheme.isArtReferenceTheme()) { if (categoryType == "live") { if (compact) 37.dp else 52.dp } else if (homeTheme.isParchmentTheme()) { if (compact) 58.dp else 82.dp } else { if (compact) 67.dp else 92.dp } } else if (categoryType == "live") { if (compact) 46.dp else 66.dp } else if (categoryType == "series") { if (compact) 58.dp else 82.dp } else { if (compact) 66.dp else 90.dp }) * dimensionScale[shelfAppearance.cardHeight] * sectionSize
    val shelfCategoryHeight = (if(classicReferenceCompact) 18.dp else if(homeTheme.isSignatureTheme()) { if(compact) 19.dp else 28.dp } else if (homeTheme.isArtReferenceTheme()) { if (compact) 16.dp else 22.dp } else if (compact) 22.dp else 26.dp) * dimensionScale[shelfAppearance.categoryHeight] * sectionSize
    val shelfContentHeight = shelfCategoryHeight + 5.dp + shelfCardHeight
    val shelfIcon = when (if (radioShelf && shelfAppearance.titleIcon !in 0..7) 6 else shelfAppearance.titleIcon) {
        0 -> Icons.Rounded.Movie
        1 -> Icons.Rounded.LiveTv
        2 -> Icons.Rounded.AutoAwesome
        3 -> Icons.Rounded.Star
        4 -> Icons.Rounded.PlayArrow
        5 -> Icons.Rounded.VideoLibrary
        6 -> Icons.Rounded.Radio
        7 -> Icons.Rounded.Tv
        else -> when (categoryType) {
            "movie" -> Icons.Rounded.Movie
            "series" -> Icons.Rounded.AutoAwesome
            "live" -> Icons.Rounded.LiveTv
            else -> Icons.Rounded.Movie
        }
    }
    val titleTextPalette = listOf(
        Color(0xFFFFD36F), Color(0xFF75D8FF), Color(0xFFC5A2FF), Color(0xFF72DDAA),
        Color(0xFFFF9288), Color(0xFFFF6EAA), Color(0xFF8FA8FF), Color(0xFF65D6C4),
        Color(0xFFFFB86B), Color.White
    )
    val shelfTitleColor = if ((homeTheme.isArtReferenceTheme() || homeTheme.light) && shelfAppearance.titleTextColor == 9) homeInk(homeTheme) else titleTextPalette[shelfAppearance.titleTextColor]
    val shelfIconColor = if ((homeTheme.isArtReferenceTheme() || homeTheme.light) && shelfAppearance.iconColor == 9) homeInk(homeTheme) else titleTextPalette[shelfAppearance.iconColor]
    val categoryColorOverride = if (shelfAppearance.categoryColor >= 0) titleTextPalette[shelfAppearance.categoryColor] else null
    val railRadius = listOf(4.dp, 8.dp, 12.dp, 18.dp, 24.dp)[shelfAppearance.radius]
    val railShape = RoundedCornerShape(topStart = railRadius, bottomStart = railRadius, topEnd = (railRadius - 4.dp).coerceAtLeast(0.dp), bottomEnd = (railRadius - 4.dp).coerceAtLeast(0.dp))
    val railOpacity = listOf(.08f, .14f, .20f, .28f, .38f)[shelfAppearance.opacity]
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (homeTheme.isParchmentTheme()) 3.dp else 0.dp)) {
    if (horizontalReferenceShelf || homeTheme.isParchmentTheme() || (homeTheme.id == "watercolor" && categoryType == "live")) {
        FocusBox(Modifier.fillMaxWidth().height(if (compact) 19.dp else 28.dp), RoundedCornerShape(5.dp), bareSurface = true,
            onClick = { showShelfAppearance = true }, onLongClick = { showShelfAppearance = true }) { focused ->
            Row(Modifier.fillMaxSize().padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if(horizontalReferenceShelf) Icon(shelfIcon, null, tint = homeFocus(homeTheme), modifier = Modifier.size(if(compact) 16.dp else 21.dp))
                Text(shelfDisplayTitle, color = if (focused) homeFocus(homeTheme) else if (shelfAppearance.titleTextColor == 9) homeInk(homeTheme) else shelfTitleColor, fontFamily = artTitleFont(homeTheme), fontSize = if (compact) 15.sp else 21.sp, maxLines = 1)
                if(horizontalReferenceShelf) Text("›", color=homeFocus(homeTheme), fontSize=16.sp)
                else ReferenceArtUnderline(homeTheme, Modifier.width(34.dp).height(5.dp))
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        if (homeTheme.id == "watercolor" && categoryType != "live") {
            FocusBox(Modifier.width(shelfRailWidth).height(shelfContentHeight), RoundedCornerShape(8.dp), bareSurface = true, onLongClick = { showShelfAppearance = true }, onClick = { showShelfAppearance = true }) { focused ->
                Column(Modifier.fillMaxSize().padding(3.dp), verticalArrangement = Arrangement.Center) {
                    Text(shelfDisplayTitle, color = if (shelfAppearance.titleTextColor == 9) homeInk(homeTheme) else shelfTitleColor, fontFamily = artTitleFont(homeTheme), fontSize = if (compact) 22.sp else 29.sp, maxLines = 2)
                    Text(if (categoryType == "movie") "Seçkin sinema" else "Unutulmaz hikâyeler", color = homeMuted(homeTheme), fontSize = 8.sp, maxLines = 1)
                    ReferenceArtUnderline(homeTheme, Modifier.width(if (compact) 60.dp else 76.dp).height(6.dp))
                }
            }
        } else if(homeTheme.isSignatureTheme() && !horizontalReferenceShelf) {
            val labelShape=RoundedCornerShape(8.dp)
            FocusBox(Modifier.width(shelfRailWidth).height(shelfContentHeight),labelShape,bareSurface=true,showFocusBorder=false,onClick={showShelfAppearance=true},onLongClick={showShelfAppearance=true}) { focused ->
                Column(Modifier.fillMaxSize().clip(labelShape).background(hayalSurfaceBrush(homeTheme,focused)).border(if(focused) 1.2.dp else .7.dp,hayalOutline(homeTheme,focused),labelShape).padding(vertical=4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                    Icon(shelfIcon,shelfDisplayTitle,tint=if(shelfAppearance.iconColor==9)homeFocus(homeTheme)else shelfIconColor,modifier=Modifier.size(if(compact) 17.dp else 22.dp))
                    Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center) {
                        Text(if(categoryType=="live" && title=="KANALLAR") "CANLI TV" else shelfDisplayTitle,modifier=Modifier.hayalVerticalShelfLabel(),color=if(shelfAppearance.titleTextColor==9)homeInk(homeTheme)else shelfTitleColor,fontSize=if(compact) 9.sp else 12.sp,fontWeight=FontWeight.SemiBold,maxLines=1,softWrap=false,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        } else if (!homeTheme.isArtReferenceTheme() && !horizontalReferenceShelf) {
        // Dikey raf plakası: dokunmatik uzun basışın yanında kumanda odağı da alır.
        // Boş/etiketsiz bölümün ilk erişilebilir öğesi olarak raf düzenleyicisini açar.
        FocusBox(
            Modifier.width(shelfRailWidth).height(shelfContentHeight),
            shape = railShape,
            showFocusBorder = false,
            bareSurface = true,
            onLongClick = { showShelfAppearance = true },
            onClick = { }
        ) { _ ->
        Box(
            Modifier.fillMaxSize()
                .pointerInput(categoryType) {
                    detectTapGestures(onLongPress = { showShelfAppearance = true })
                }
                .clip(railShape)
                .background(
                    if (shelfAppearance.background) Brush.verticalGradient(
                        listOf(
                            shelfAccent.copy(alpha = railOpacity),
                            homePanel(homeTheme).copy(alpha = .88f),
                            homePanel(homeTheme).copy(alpha = .92f),
                            shelfAccent.copy(alpha = (railOpacity * .72f).coerceAtLeast(.06f))
                        )
                    ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                )
                .border(if (shelfAppearance.outline) 1.dp else 0.dp,
                    if (shelfAppearance.outline) hayalOutline(homeTheme) else Color.Transparent, railShape)
                .padding(horizontal = 4.dp, vertical = 5.dp)
        ) {
            // İç çerçeve, dış çerçeveyi bastırmadan derinlik verir.
            val railHighlight = if (homeTheme.light) Color.Black else Color.White
            Box(
                Modifier.fillMaxSize()
                    .border(.7.dp, railHighlight.copy(alpha = .13f), RoundedCornerShape(7.dp))
            )
            Box(
                Modifier.align(Alignment.CenterStart).padding(vertical = 5.dp)
                    .width(1.5.dp).fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, shelfAccent.copy(alpha = .95f), Color.Transparent)))
            )
            Box(
                Modifier.align(Alignment.CenterEnd).padding(vertical = 5.dp)
                    .width(1.dp).fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, railHighlight.copy(alpha = .26f), Color.Transparent)))
            )
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier.padding(top = 1.dp)
                        .size((if (compact) 20.dp else 28.dp) * dimensionScale[shelfAppearance.iconSize])
                        .clip(HayalCategoryRibbonShape())
                        .background(
                            if (shelfAppearance.iconBackground) Brush.linearGradient(
                                listOf(shelfAccent.copy(alpha = .98f), shelfAccent.copy(alpha = .48f))
                            ) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .border(if (shelfAppearance.iconBackground) 1.dp else 0.dp,
                            if (shelfAppearance.iconBackground) railHighlight.copy(alpha = .50f) else Color.Transparent, HayalCategoryRibbonShape()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        shelfIcon,
                        contentDescription = shelfDisplayTitle,
                        tint = if (shelfAppearance.iconBackground) Color(0xFF101722) else shelfIconColor,
                        modifier = Modifier.size((if (compact) 13.dp else 18.dp) * dimensionScale[shelfAppearance.iconSize])
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        shelfDisplayTitle,
                        modifier = Modifier
                            .pointerInput(categoryType) {
                                detectTapGestures(onLongPress = { showShelfAppearance = true })
                            }
                            .hayalVerticalShelfLabel(),
                        color = shelfTitleColor,
                        fontSize = (if (compact) 9.5.sp else 12.sp) * dimensionScale[shelfAppearance.titleSize],
                        fontWeight = FontWeight.Black,
                        fontFamily = listOf(androidx.compose.ui.text.font.FontFamily.Default, androidx.compose.ui.text.font.FontFamily.SansSerif, androidx.compose.ui.text.font.FontFamily.Serif, androidx.compose.ui.text.font.FontFamily.Monospace, androidx.compose.ui.text.font.FontFamily.Cursive)[shelfAppearance.fontFamily.coerceIn(0, 4)],
                        letterSpacing = if (compact) .75.sp else 1.15.sp,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Row(
                    Modifier.padding(bottom = 1.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.width(if (compact) 10.dp else 15.dp).height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, shelfAccent)))
                    )
                    Box(
                        Modifier.size(if (compact) 3.dp else 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(shelfAccent)
                    )
                    Box(
                        Modifier.width(if (compact) 10.dp else 15.dp).height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(shelfAccent, Color.Transparent)))
                    )
                }
            }
        }
        }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth().height(shelfCategoryHeight).testTag("home_shelf_categories_$shelfId"), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                    LazyRow(
                        modifier = Modifier.fillMaxSize().clipToBounds().focusGroup(),
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
            itemsIndexed(categories, key = { _, category -> "cat-$categoryType-$category" }) { index, category ->
                val selected = selectedCategory == category
                val glassTheme = LocalTheme.current.id == "glass-label"
                val categoryColor = categoryColorOverride ?: palette[index % palette.size]
                // Etiketler kesilmesin: genişlik metnin uzunluğuna göre hesaplanır.
                val categoryTextScale = dimensionScale[shelfAppearance.categoryTextSize]
                val categoryLabel = ShelfCategoryLabelPrefs.get(shelfContext, shelfId, category)
                val categoryFont = listOf(androidx.compose.ui.text.font.FontFamily.Default, androidx.compose.ui.text.font.FontFamily.SansSerif, androidx.compose.ui.text.font.FontFamily.Serif, androidx.compose.ui.text.font.FontFamily.Monospace, androidx.compose.ui.text.font.FontFamily.Cursive)[shelfAppearance.fontFamily.coerceIn(0, 4)]
                val categoryFontSize = (if(compact) 9.5.sp else 11.sp) * categoryTextScale
                val measure = androidx.compose.ui.text.rememberTextMeasurer()
                val density = androidx.compose.ui.platform.LocalDensity.current
                val measuredWidth = with(density) { measure.measure(androidx.compose.ui.text.AnnotatedString(categoryLabel), style = androidx.compose.ui.text.TextStyle(fontFamily=categoryFont,fontSize=categoryFontSize,fontWeight=FontWeight.Black,letterSpacing=.15.sp),softWrap=false,maxLines=1).size.width.toDp() }
                val minimumWidth = measuredWidth + (if(compact) 18.dp else 22.dp) + if(shelfAppearance.showCategoryDots && !homeTheme.isArtReferenceTheme()) 10.dp else 0.dp
                val dockHues = LocalTheme.current.hues
                // Kategoriler dock ile aynı çok tonlu, parlak gradyan dilini kullanır.
                val categoryElementId = "shelf-category.$shelfId.$category"
                val categoryAppearance = ThemeElementAppearancePrefs.get(shelfContext, LocalTheme.current.id, categoryElementId, defaultRadius = 0)
                val categoryShape = RoundedCornerShape(listOf(0.dp, 4.dp, 8.dp, 12.dp, 18.dp)[shelfAppearance.categoryRadius])
                // Segmentlerin arka planı birbirine tam birleşir. Yalnız şeridin dış uçları yuvarlatılır.
                val corner = if(ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext,homeTheme.id,categoryElementId,"radius")) listOf(0.dp,6.dp,12.dp,20.dp,28.dp,50.dp)[categoryAppearance.radius.coerceIn(0,5)] else listOf(0.dp,4.dp,8.dp,12.dp,18.dp)[shelfAppearance.categoryRadius.coerceIn(0,4)]
                val categoryElementShape = RoundedCornerShape(topStart=if(index==0)corner else 0.dp,bottomStart=if(index==0)corner else 0.dp,topEnd=if(index==categories.lastIndex)corner else 0.dp,bottomEnd=if(index==categories.lastIndex)corner else 0.dp)
                val widthScale=1f + categoryAppearance.width.coerceIn(0,4)*.075f
                FocusBox(Modifier.height(shelfCategoryHeight)
                    .width(minimumWidth*widthScale),
                    categoryElementShape, bareSurface = true, showFocusBorder = false, scaleOnFocus = false,
                    focusSection = "shelf_cats_${shelfId}",
                    focusKey = "cat_${shelfId}",
                    contentId = category,
                    focusIndex = index,
                    onLongClick = { categoryAppearanceTarget = categoryElementId to categoryLabel },
                    onClick = { selectedCategory = category }) { focused ->
                    val activeGradient = hayalRibbonBrush(homeTheme, categoryColor, focused)
                    val chipInk = if (homeTheme.light && (!shelfAppearance.categoryBackground || homeTheme.isSignatureTheme() || homeTheme.isArtReferenceTheme())) homeInk(homeTheme) else Color.White
                    Box(
                        Modifier.fillMaxSize()
                            .shadow(0.dp, categoryElementShape)
                            .clip(categoryElementShape)
                            .background(if (categoryAppearance.background != 0x332A3548) Brush.linearGradient(listOf(Color(categoryAppearance.background), Color(categoryAppearance.background))) else if (shelfAppearance.categoryBackground) activeGradient else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                            .border(
                                if (focused) 1.7.dp else if (shelfAppearance.categoryOutline) 1.dp else 0.dp,
                                if (focused) chipInk else if (shelfAppearance.categoryOutline) categoryColor.copy(alpha = 0.72f) else Color.Transparent,
                                categoryElementShape
                            )
                            .padding(horizontal = if (compact) 7.dp else 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (shelfAppearance.showCategoryDots && !homeTheme.isArtReferenceTheme()) {
                                Box(Modifier.size(if (compact) 4.dp else 5.dp).clip(RoundedCornerShape(50))
                                    .background(if (selected || focused) chipInk else categoryColor))
                            }
                            Text(categoryLabel, color = if (categoryAppearance.foreground != 0xFFFFFFFF.toInt()) Color(categoryAppearance.foreground) else if (shelfAppearance.categoryTextColor == 9 && (homeTheme.isSignatureTheme() || homeTheme.isArtReferenceTheme())) homeInk(homeTheme) else if (homeTheme.light && shelfAppearance.categoryTextColor == 9) chipInk else titleTextPalette[shelfAppearance.categoryTextColor],
                                fontFamily = categoryFont,
                                fontSize = categoryFontSize,
                                fontWeight = if (selected || focused) FontWeight.Black else FontWeight.SemiBold,
                                letterSpacing = if (glassTheme) .15.sp else .05.sp,
                                maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
                        }
                        if(selected&&!focused) Box(Modifier.fillMaxWidth(.68f).height(2.dp).align(Alignment.BottomCenter).background(chipInk.copy(alpha=.75f)))
                        if(!homeTheme.isSignatureTheme()) Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter)
                            .background(Brush.horizontalGradient(listOf(
                                chipInk.copy(alpha = .04f), chipInk.copy(alpha = if (selected || focused) .42f else .18f),
                                chipInk.copy(alpha = .04f)
                            ))))
                    }
                }
            }
                    }
                }
            }
            if (actionLabel != null) {
                val actionAppearanceKey = "shelf-action.$shelfId"
                val actionAppearance = ThemeElementAppearancePrefs.get(shelfContext, LocalTheme.current.id, actionAppearanceKey)
                val actionShape = RoundedCornerShape((4 + actionAppearance.radius * 4).dp)
                FocusBox(Modifier.height(21.dp * (0.85f + actionAppearance.height * 0.075f)).widthIn(min = (58.dp * (0.85f + actionAppearance.width * 0.075f))),
                    actionShape, onLongClick = { categoryAppearanceTarget = actionAppearanceKey to actionLabel }, onClick = onAction) { focused ->
                    val actionAccent = palette[7]
                    Box(Modifier.fillMaxSize()
                        .background(if (actionAppearance.background != 0x332A3548) Color(actionAppearance.background) else actionAccent.copy(alpha = if (glassTheme) .20f else .16f), actionShape)
                        .border(1.dp, if (focused) actionAccent else if (actionAppearance.border != 0x667E9AB8) Color(actionAppearance.border) else actionAccent.copy(alpha = .42f), actionShape)
                        .padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
                        Text(actionLabel, color = if (focused) homeInk(homeTheme) else if (actionAppearance.foreground == 0xFFFFFFFF.toInt() && homeTheme.light) homeInk(homeTheme) else Color(actionAppearance.foreground), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        if (filteredEntries.isEmpty()) {
            FocusBox(Modifier.fillMaxWidth().height(shelfCardHeight),RoundedCornerShape(9.dp),onClick=onAction,onLongClick={showShelfAppearance=true}) { _ ->
                Text(if (entries.isEmpty() && radioShelf) "Radyo kaynağı henüz yüklenmedi. Radyo Dinle rafından kaynak seçebilir ve onay verebilirsin." else if (entries.isEmpty() && categoryType == "live") "Canlı TV kaynaklarında henüz kanal bulunamadı. Kaynaklarını kontrol edip yeniden yükleyebilirsin." else if (entries.isEmpty() && categoryType in setOf("movie", "series")) "Film/dizi kataloğu yükleniyor veya bağlantı yok. Katalog otomatik yeniden denenecek." else if (entries.isEmpty()) "Bu bölümde henüz içerik yok. Kaynaklarını yenilediğinde içerikler burada görünecek." else "Bu kategoride henüz içerik bulunamadı. Diğer kategorileri veya Tümü'nü deneyebilirsin.",
                    Modifier.padding(horizontal = 12.dp), color = themeColor(Color(0xFF8F9DB0), LocalTheme.current), fontSize = 8.sp, maxLines = 2)
            }
        } else {
            androidx.compose.runtime.CompositionLocalProvider(LocalFocusSection provides shelfSection) {
            LazyRow(state = posterRowState, modifier = Modifier.fillMaxWidth().clipToBounds().testTag("home_shelf_catalog_$shelfId"),
                horizontalArrangement = Arrangement.spacedBy(cardGap)) {
                itemsIndexed(filteredEntries, key = { _, item -> item.id }) { index, item ->
                    val cardAccent = if (shelfAppearance.cardColor >= 0) titleTextPalette[shelfAppearance.cardColor] else palette[index % palette.size]
                    val itemAppearanceKey = "shelf.$shelfId.${item.id}"
                    val itemAppearance = ThemeElementAppearancePrefs.get(shelfContext, LocalTheme.current.id, itemAppearanceKey, defaultRadius = shelfAppearance.cardRadius)
                    val radiusCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "radius")
                    val widthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "width")
                    val heightCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "height")
                    val backgroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "background")
                    val backgroundPackCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "backgroundPack")
                    val foregroundCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "foreground")
                    val borderWidthCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "borderWidth") || ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "borderStyle")
                    val borderColorCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "border")
                    val overlayCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "overlay")
                    val shadowCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "shadow") || ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "shadowColor")
                    val glowCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "glow")
                    val animationCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "animation")
                    val fontCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "font")
                    val textSizeCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "textSize")
                    val iconPackCustomized = ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "iconPack")
                    val cardShape = if(homeTheme.isSignatureTheme()) RoundedCornerShape(listOf(4.dp,8.dp,12.dp,16.dp,22.dp)[shelfAppearance.cardRadius.coerceIn(0,4)]) else if (homeTheme.id == "watercolor" && categoryType == "live") RoundedCornerShape(50) else if (homeTheme.isArtReferenceTheme()) RoundedCornerShape(6.dp) else RoundedCornerShape(listOf(0.dp, 4.dp, 7.dp, 12.dp, 18.dp)[shelfAppearance.cardRadius.coerceIn(0, 4)])
                    val elementShape = if (radiusCustomized) RoundedCornerShape(listOf(0.dp, 6.dp, 12.dp, 20.dp, 28.dp, 50.dp)[itemAppearance.radius.coerceIn(0, 5)]) else cardShape
                    val itemWidthScale = if (widthCustomized) 0.70f + itemAppearance.width * 0.15f else 1f
                    val itemHeightScale = if (heightCustomized) 0.70f + itemAppearance.height * 0.15f else 1f
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
                    FocusBox(Modifier.semantics { testTagsAsResourceId = true }.testTag("hayal-card-${item.kind}")
                        .width((if (homeTheme.id == "watercolor" && categoryType == "live") shelfCardHeight else referenceCardWidth) * dimensionScale[shelfAppearance.cardWidth] * itemWidthScale).height(shelfCardHeight * itemHeightScale),
                        elementShape, onLongClick = {
                            cardAppearancePreviewModel = item.artwork.takeIf { it.isNotBlank() }
                            cardAppearanceTarget = itemAppearanceKey to item.title
                        },
                        focusSection = shelfSection,
                        focusKey = "shelf_${shelfId}",
                        contentId = if (item.sourceId.isNotBlank()) "${item.sourceId}|${item.id}" else item.id,
                        focusIndex = index,
                        onClick = {
                            touchPreviewItemId = null
                            lastTouchTapAt = 0L
                            selectedMediaDetails = item
                        }) { focused ->
                        val previewFocused = focused || (mobilePreviewInput && touchPreviewItemId == item.id)
                        if (focused) focusedPosterIndex = index else if (focusedPosterIndex == index) focusedPosterIndex = -1
                        var posterModel by remember(item.id, item.artwork) { mutableStateOf(item.artwork) }
                        var posterFailed by remember(item.id, item.artwork) { mutableStateOf(item.artwork.isBlank()) }
                        LaunchedEffect(item.id, item.artwork, item.kind, item.title, item.releaseYear, item.imdbId, posterFailed) {
                            if (posterFailed && item.kind in setOf("movie", "series") && posterModel == item.artwork) {
                                val replacement = try {
                                    HayalMediaDetailMetadata.load(item.kind, item.title, item.releaseYear, item.imdbId.ifBlank { HayalMediaDetailMetadata.imdbId(item.sourceItemId) }, HayalMediaDetailMetadata.token(shelfContext))?.poster.orEmpty()
                                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    ""
                                }
                                if (replacement.isNotBlank() && replacement != posterModel) {
                                    posterModel = replacement
                                    posterFailed = false
                                }
                            }
                        }
                        var trailerVideoId by remember(item.id) { mutableStateOf<String?>(null) }
                        var livePreviewUrl by remember(item.id) { mutableStateOf<String?>(null) }
                        LaunchedEffect(previewFocused, item.id, item.kind, previewsEnabled, livePreviewsEnabled, previewDelay) {
                            trailerVideoId = null
                            livePreviewUrl = null
                            if (previewFocused && previewsEnabled && item.kind in setOf("movie", "series")) {
                                delay(if (mobilePreviewInput && touchPreviewItemId == item.id) 0L else previewDelay)
                                trailerVideoId = withContext(Dispatchers.IO) {
                                    HayalTrailerRepository.findLatestTrailer(shelfContext, item.title, item.kind)
                                }
                                if (trailerVideoId == null && item.kind == "series" && item.sourceId.isNotBlank()) {
                                    livePreviewUrl = withContext(Dispatchers.IO) {
                                        IptvHomeContentRepository.resolveLatestEpisodePreview(shelfContext, item.sourceId, item.sourceItemId)
                                    }
                                }
                            } else if (previewFocused && livePreviewsEnabled && item.kind == "live" &&
                                item.sourceId.isNotBlank() && item.sourceItemId.isNotBlank()) {
                                delay(previewDelay)
                                livePreviewUrl = withContext(Dispatchers.IO) {
                                    IptvHomeContentRepository.resolvePreviewStream(shelfContext, item.sourceId, item.sourceItemId)
                                }
                            }
                        }
                        Box(Modifier.fillMaxSize()
                            .then(if (animationCustomized) themeElementMotion(itemAppearance) else Modifier)
                            .then(if (shadowCustomized) {
                                if (itemAppearance.shadow > 0) Modifier.shadow((itemAppearance.shadow * 2).dp, elementShape, ambientColor = Color(itemAppearance.shadowColor), spotColor = Color(itemAppearance.shadowColor)) else Modifier
                            } else Modifier.shadow(if(homeTheme.isSignatureTheme()) 1.dp else 3.dp, elementShape))
                            .then(if (glowCustomized && itemAppearance.glow > 0) Modifier.shadow((itemAppearance.glow * 4).dp, elementShape, clip = false,
                                ambientColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "glowColor")) Color(itemAppearance.glowColor) else if (borderColorCustomized) Color(itemAppearance.border) else cardAccent).copy(alpha = .58f),
                                spotColor = (if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "glowColor")) Color(itemAppearance.glowColor) else if (borderColorCustomized) Color(itemAppearance.border) else cardAccent).copy(alpha = .72f)) else Modifier)
                            .clip(elementShape)
                            .background(
                                if (backgroundPackCustomized && itemAppearance.backgroundPack > 0) themeElementBackgroundBrush(
                                    itemAppearance,
                                    if (backgroundCustomized) Color(itemAppearance.background) else cardAccent.copy(alpha = if (glassTheme) .22f else .16f),
                                    cardAccent
                                ) else if (backgroundCustomized) Brush.linearGradient(listOf(Color(itemAppearance.background), Color(itemAppearance.background)))
                                else if(homeTheme.isSignatureTheme()) hayalSurfaceBrush(homeTheme,focused)
                                else Brush.linearGradient(listOf(
                                    cardAccent.copy(alpha = .25f),
                                    homePanel(homeTheme), homePanel(homeTheme),
                                    cardAccent.copy(alpha = .08f)
                                ))
                            )
                            .border(
                                when {
                                    borderWidthCustomized && itemAppearance.borderWidth == 0 -> 0.dp
                                    !shelfAppearance.cardOutline && !borderWidthCustomized && !borderColorCustomized -> 0.dp
                                    borderWidthCustomized -> itemAppearance.borderWidth.coerceIn(0, 4).dp
                                    focused -> 1.5.dp
                                    else -> (0.5f + itemAppearance.width * 0.25f).dp
                                },
                                themeElementBorderBrush(itemAppearance, when {
                                    borderWidthCustomized && itemAppearance.borderWidth == 0 -> Color.Transparent
                                    !shelfAppearance.cardOutline && !borderWidthCustomized && !borderColorCustomized -> Color.Transparent
                                    borderColorCustomized -> Color(itemAppearance.border)
                                    focused -> homeFocus(homeTheme)
                                    homeTheme.isSignatureTheme() -> (if(homeTheme.id == "midnight") Color(0xFF8296AC) else homeTheme.border1).copy(alpha=.30f)
                                    homeTheme.isParchmentTheme() -> homeCardOutline(homeTheme)
                                     else -> cardAccent.copy(alpha = .40f)
                                }, cardAccent),
                                elementShape
                            )) {
                            if(item.kind=="live"){
                                Column(Modifier.fillMaxSize().padding(horizontal=5.dp,vertical=3.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
                                    Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(5.dp)).background((if (homeTheme.light) Color.Black else Color.White).copy(alpha=.07f)),contentAlignment=Alignment.Center){
                                        if(item.artwork.isNotBlank())AsyncImage(model=item.artwork,contentDescription=item.title,modifier=Modifier.fillMaxSize().padding(3.dp),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
                                        else Icon(Icons.Rounded.LiveTv,null,tint=homeFocus(homeTheme),modifier=Modifier.size(20.dp))
                                        if(previewFocused&&livePreviewUrl!=null)SilentLiveCardPreview(livePreviewUrl!!,Modifier.fillMaxSize())
                                    }
                                    Text(item.title,color=if(foregroundCustomized)Color(itemAppearance.foreground)else if(shelfAppearance.cardTextColor==9)homeInk(homeTheme)else titleTextPalette[shelfAppearance.cardTextColor],fontSize=if(compact)9.sp else 12.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis,textAlign=androidx.compose.ui.text.style.TextAlign.Center,modifier=Modifier.fillMaxWidth())
                                }
                            }else{
                            if (posterModel.isNotBlank()&&!posterFailed) AsyncImage(model = posterModel, contentDescription = item.title,onError={posterFailed=true},
                                modifier = Modifier.fillMaxSize().graphicsLayer { val zoom = 0.8f + itemAppearance.artworkZoom.coerceIn(0, 4) * 0.1f; scaleX = zoom; scaleY = zoom }, alignment = androidx.compose.ui.BiasAlignment((itemAppearance.artworkPositionX.coerceIn(0, 4) - 2) * 0.5f, (itemAppearance.artworkPositionY.coerceIn(0, 4) - 2) * 0.5f), contentScale = when (itemAppearance.artworkFit) {
                                    1 -> androidx.compose.ui.layout.ContentScale.Crop
                                    2 -> androidx.compose.ui.layout.ContentScale.Fit
                                    3 -> androidx.compose.ui.layout.ContentScale.FillBounds
                                    else -> if (item.kind == "live") androidx.compose.ui.layout.ContentScale.Fit else androidx.compose.ui.layout.ContentScale.Crop
                                })
                            else Icon(if (item.kind == "live") Icons.Rounded.LiveTv else Icons.Rounded.Movie, null,
                                tint = themeElementIconTint(if (iconPackCustomized) itemAppearance else itemAppearance.copy(iconPack = 0), homeInk(homeTheme).copy(alpha = .55f), cardAccent),
                                modifier = Modifier.align(Alignment.Center).size(24.dp))
                            if (previewFocused && item.kind in setOf("live", "series") && livePreviewUrl != null) {
                                SilentLiveCardPreview(livePreviewUrl!!, Modifier.fillMaxSize())
                            }
                            if (focused && trailerVideoId != null) {
                                SilentYouTubeTrailerPreview(trailerVideoId!!, Modifier.fillMaxSize())
                            }
                            if (overlayCustomized) {
                                if (itemAppearance.overlay > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .10f, .18f, .28f, .40f)[itemAppearance.overlay.coerceIn(0, 4)])))
                            } else if (shelfAppearance.cardOverlay && (item.kind != "live" || item.artwork.isBlank())) {
                                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000)))))
                            }
                            val cardLabel = turkishShelfCardLabel(item.subtitle, item.kind)
                            if (LocalTheme.current.id == "glass-label" && cardLabel.isNotBlank()) {
                                val badgePalette = if (glassTheme) HayalDockAccentPalette else HayalMainDockPalette
                                val badgeColor = when {
                                    cardLabel.contains("HABER") -> badgePalette[2]
                                    cardLabel.contains("BELGESEL") || cardLabel.contains("DOĞA") -> badgePalette[4]
                                    cardLabel.contains("DİZİ") || item.kind == "series" -> badgePalette[6]
                                    cardLabel.contains("KANAL") || cardLabel.contains("TV") || item.kind == "live" -> badgePalette[8]
                                    cardLabel.contains("KLASİK") -> badgePalette[7]
                                    cardLabel.contains("SPOR") -> badgePalette[0]
                                    else -> badgePalette[9]
                                }
                                val badgeIcon = when {
                                    cardLabel.contains("HABER") -> Icons.Rounded.Movie
                                    cardLabel.contains("DİZİ") || item.kind == "series" -> Icons.Rounded.AutoAwesome
                                    cardLabel.contains("KANAL") || cardLabel.contains("TV") || item.kind == "live" -> Icons.Rounded.LiveTv
                                    cardLabel.contains("BELGESEL") -> Icons.Rounded.WaterDrop
                                    else -> Icons.Rounded.Movie
                                }
                                val badgeShape = RoundedCornerShape(7.dp)
                                Box(
                                    Modifier.align(Alignment.BottomEnd).padding(6.dp)
                                        .clip(badgeShape)
                                        .background(Brush.linearGradient(listOf(
                                            badgeColor.copy(alpha = .30f),
                                            Color(0xE916202D),
                                            Color(0xF20B1420)
                                        )))
                                        .border(1.dp, badgeColor.copy(alpha = .82f), badgeShape)
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.width(2.dp).height(10.dp).clip(RoundedCornerShape(2.dp))
                                            .background(Brush.verticalGradient(listOf(Color.White, badgeColor))))
                                        Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(10.dp))
                                        Text(cardLabel, color = Color.White, fontSize = 6.5.sp,
                                            fontWeight = FontWeight.Black, letterSpacing = .35.sp,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Column(Modifier.align(when (itemAppearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth(.72f).padding(if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "textPadding")) listOf(3, 5, 7, 9, 12)[itemAppearance.textPadding.coerceIn(0, 4)].dp else 6.dp)) {
                                    Text(item.title, color = if (foregroundCustomized) Color(itemAppearance.foreground) else if (homeTheme.isArtReferenceTheme()) { if (shelfAppearance.cardTextColor != 9) titleTextPalette[shelfAppearance.cardTextColor] else if (item.artwork.isBlank()) homeInk(homeTheme) else Color.White } else if(homeTheme.isSignatureTheme()) { if(shelfAppearance.cardTextColor != 9) titleTextPalette[shelfAppearance.cardTextColor] else if(homeTheme.light && item.artwork.isBlank()) homeInk(homeTheme) else Color(0xFFF4F6FA) } else if (homeTheme.light && shelfAppearance.cardTextColor == 9 && item.artwork.isBlank()) homeInk(homeTheme) else titleTextPalette[shelfAppearance.cardTextColor], fontFamily = if (fontCustomized) themeElementFontFamily(itemAppearance) else if (homeTheme.isArtReferenceTheme() && shelfAppearance.fontFamily == 0) artTitleFont(homeTheme) else listOf(androidx.compose.ui.text.font.FontFamily.Default, androidx.compose.ui.text.font.FontFamily.SansSerif, androidx.compose.ui.text.font.FontFamily.Serif, androidx.compose.ui.text.font.FontFamily.Monospace, androidx.compose.ui.text.font.FontFamily.Cursive)[shelfAppearance.fontFamily.coerceIn(0, 4)], fontSize = if (textSizeCustomized || ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "titleTextSize")) listOf(7, 8, 9, 10, 11)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "titleTextSize")) itemAppearance.titleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else (if(homeTheme.isSignatureTheme()) 11.sp else 8.sp) * dimensionScale[shelfAppearance.cardTextSize], fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().offset(y = ((itemAppearance.titlePositionY.coerceIn(0, 4) - 2) * 3).dp),
                                        textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "titleAlignment")) itemAppearance.titleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start },
                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            } else if (item.kind != "live" || item.artwork.isBlank()) {
                                Column(Modifier.align(when (itemAppearance.textPositionY.coerceIn(0, 2)) { 0 -> Alignment.TopStart; 1 -> Alignment.CenterStart; else -> Alignment.BottomStart }).fillMaxWidth().padding(if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "textPadding")) listOf(3, 5, 7, 9, 12)[itemAppearance.textPadding.coerceIn(0, 4)].dp else 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(item.title, color = if (foregroundCustomized) Color(itemAppearance.foreground) else if (homeTheme.isArtReferenceTheme()) { if (shelfAppearance.cardTextColor != 9) titleTextPalette[shelfAppearance.cardTextColor] else if (item.artwork.isBlank()) homeInk(homeTheme) else Color.White } else if(homeTheme.isSignatureTheme()) { if(shelfAppearance.cardTextColor != 9) titleTextPalette[shelfAppearance.cardTextColor] else if(homeTheme.light && item.artwork.isBlank()) homeInk(homeTheme) else Color(0xFFF4F6FA) } else if (homeTheme.light && shelfAppearance.cardTextColor == 9 && item.artwork.isBlank()) homeInk(homeTheme) else titleTextPalette[shelfAppearance.cardTextColor], fontFamily = if (fontCustomized) themeElementFontFamily(itemAppearance) else if (homeTheme.isArtReferenceTheme() && shelfAppearance.fontFamily == 0) artTitleFont(homeTheme) else listOf(androidx.compose.ui.text.font.FontFamily.Default, androidx.compose.ui.text.font.FontFamily.SansSerif, androidx.compose.ui.text.font.FontFamily.Serif, androidx.compose.ui.text.font.FontFamily.Monospace, androidx.compose.ui.text.font.FontFamily.Cursive)[shelfAppearance.fontFamily.coerceIn(0, 4)], fontSize = if (textSizeCustomized || ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "titleTextSize")) listOf(7, 8, 9, 10, 11)[(if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "titleTextSize")) itemAppearance.titleTextSize else itemAppearance.textSize).coerceIn(0, 4)].sp else (if(homeTheme.isSignatureTheme()) 11.sp else 8.sp) * dimensionScale[shelfAppearance.cardTextSize], fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = when ((if (ThemeElementAppearancePrefs.isPropertyCustomized(shelfContext, LocalTheme.current.id, itemAppearanceKey, "subtitleAlignment")) itemAppearance.subtitleAlignment else itemAppearance.textAlignment).coerceIn(0, 2)) { 1 -> androidx.compose.ui.text.style.TextAlign.Center; 2 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start },
                                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (cardLabel.isNotBlank() && item.artwork.isBlank()) {
                                        Box(
                                            Modifier.align(Alignment.Start)
                                                .background(Color(0xCC101820), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 5.dp, vertical = 3.dp)
                                        ) {
                                            Text(cardLabel, color = Color.White, fontSize = 6.sp,
                                                fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                    }
                }
            }
            }
        }
        }
    }
    }
    selectedMediaDetails?.let { media ->
        HayalMediaDetailDialog(media,onDismiss={selectedMediaDetails=null},onPlay={chosen->
            selectedMediaDetails=null
            onEntryClick?.invoke(chosen) ?: onAction()
        })
    }
    categoryAppearanceTarget?.let { target ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = target.first,
            title = target.second,
            onDismiss = { categoryAppearanceTarget = null },
            defaultRadius = shelfAppearance.categoryRadius
        )
    }
    cardAppearanceTarget?.let { target ->
        ThemeElementAppearanceDialog(
            themeId = LocalTheme.current.id,
            elementId = target.first,
            title = target.second,
            previewModel = cardAppearancePreviewModel,
            onDismiss = { cardAppearanceTarget = null; cardAppearancePreviewModel = null }
        )
    }
    if (showShelfAppearance) {
        ShelfTitleAppearanceDialog(
            shelfKey = shelfId,
            title = shelfDisplayTitle,
            onDismiss = { showShelfAppearance = false }
        )
    }
    categoryToRename?.let { original ->
        ShelfCategoryRenameDialog(
            shelfKey = categoryType,
            originalName = original,
            onDismiss = { categoryToRename = null }
        )
    }
}

@Composable
private fun HayalTopNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean = false,
    compact: Boolean = false,
    ultraCompact: Boolean = false,
    shortLabels: Boolean = false,
    suStyle: Boolean = false,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val iconKey = when (label.lowercase(Locale.ROOT)) {
        "ara" -> HayalSettingsCatalog.appearanceKeyForTopIcon("search")
        "hayapps", "uygulamalar" -> HayalSettingsCatalog.appearanceKeyForTopIcon("apps")
        else -> "nav_" + label.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_")
    }
    val brandIcon = when (label) {
        "HayPlayer" -> R.drawable.ic_hayplayer
        "HayBook" -> R.drawable.ic_haybook
        "HayCast" -> R.drawable.ic_haycast
        "HayApps", "Uygulamalar" -> R.drawable.ic_hayapps
        "Ana" -> R.drawable.ic_hayalos_logo
        else -> 0
    }
    var showIconAppearance by remember { mutableStateOf(false) }
    var showAdvancedAppearance by remember { mutableStateOf(false) }
    val iconAppearance = TopIconAppearancePrefs.get(context, iconKey)
    val elementAppearance = ThemeElementAppearancePrefs.get(context, LocalTheme.current.id, iconKey)
    val iconScale = TopIconAppearancePrefs.scale(context, iconKey)
    val navShape = if (selected && iconAppearance.shape == 2) RoundedCornerShape(24.dp) else TopIconAppearancePrefs.shape(context, iconKey)
    val advancedWidthScale = 0.85f + elementAppearance.width * 0.075f
    val advancedHeightScale = 0.85f + elementAppearance.height * 0.075f
    FocusBox(modifier.fillMaxWidth().height(if (ultraCompact) 34.dp else if (compact) 40.dp else 48.dp)
        .graphicsLayer { scaleX = advancedWidthScale; scaleY = advancedHeightScale }, navShape, showFocusBorder = false, bareSurface = true, onLongClick = { onLongClick?.invoke() ?: run { showIconAppearance = true } }, focusSection = "top_nav", focusKey = iconKey, onClick = onClick) { focused ->
        val active = selected || focused
        val glassTheme = LocalTheme.current.id == "glass-label"
        val oceanTheme = false
        val themedGlass = glassTheme || oceanTheme
        val hues = LocalTheme.current.hues
        val palette = homePalette(LocalTheme.current)
        val iconAccent = palette[when (label.uppercase(Locale.ROOT)) {
            "ANA" -> 2
            "HAYPLAYER" -> 0
            "HAYBOOK" -> 7
            "HAYCAST" -> 6
            "AYARLAR" -> 4
            else -> (label.hashCode().ushr(1)) % palette.size
        }]
        Row(
            Modifier.fillMaxSize().clip(navShape)
                .then(if (iconAppearance.shadow || elementAppearance.shadow > 1 || elementAppearance.glow > 0) Modifier.shadow((if (iconAppearance.shadow) 8 else elementAppearance.shadow * 3 + elementAppearance.glow * 2).dp, TopIconAppearancePrefs.shape(context, iconKey)) else Modifier)
                .then(if (elementAppearance.backgroundPack > 0) {
                    val base = if (elementAppearance.background != 0x332A3548) Color(elementAppearance.background) else TopIconAppearancePrefs.background(context, iconKey, iconAccent, active)
                    Modifier.background(themeElementBackgroundBrush(elementAppearance, base, iconAccent))
                } else if (iconAppearance.backgroundColor > 0 || iconAppearance.iconBackground || elementAppearance.background != 0x332A3548) {
                    Modifier.background(if (elementAppearance.background != 0x332A3548) Brush.linearGradient(listOf(Color(elementAppearance.background), Color(elementAppearance.background))) else Brush.linearGradient(listOf(TopIconAppearancePrefs.background(context, iconKey, iconAccent, active), TopIconAppearancePrefs.background(context, iconKey, iconAccent, active))))
                } else Modifier.background(
                    when {
                        suStyle -> Brush.linearGradient(listOf(Color(0xFF16464B), Color(0xFF1B5260), Color(0xFF20264B)))
                        active -> hayalSurfaceBrush(LocalTheme.current, selected = true)
                        else -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                ))
                .then(if (focused || selected) Modifier.border(1.2.dp, hayalOutline(LocalTheme.current, true), navShape) else if (iconAppearance.outline && iconAppearance.outlineWidth > 0) Modifier.border(
                    (iconAppearance.outlineWidth * .6f).dp,
                    TopIconAppearancePrefs.outlineColor(context, iconKey, iconAccent),
                    TopIconAppearancePrefs.shape(context, iconKey)
                ) else Modifier)
                .padding(vertical = listOf(0, 2, 4, 6, 8, 10)[iconAppearance.verticalPadding].dp,
                    horizontal = listOf(0, 2, 4, 6, 8, 10)[iconAppearance.horizontalPadding].dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
        ) {
            Box(Modifier.size(if (ultraCompact) 17.dp else if (compact) 20.dp else 23.dp)
                .clip(TopIconAppearancePrefs.shape(context, iconKey))
                .then(if (TopIconAppearancePrefs.ring(context, iconKey) || iconAppearance.iconBackground) Modifier.background(
                    TopIconAppearancePrefs.background(context, iconKey, iconAccent, active)
                ) else Modifier)
                .then(if (iconAppearance.outline && iconAppearance.outlineWidth > 0) Modifier.border(
                    (iconAppearance.outlineWidth * .6f).dp,
                    TopIconAppearancePrefs.outlineColor(context, iconKey, iconAccent),
                    TopIconAppearancePrefs.shape(context, iconKey)
                ) else Modifier),
                contentAlignment = Alignment.Center) {
                if (iconAppearance.customGlyph.isNotBlank()) {
                    Text(iconAppearance.customGlyph, color = TopIconAppearancePrefs.tint(context, iconKey, iconAccent),
                        fontSize = (if (ultraCompact) 16 else if (compact) 18 else 21).sp * iconScale)
                } else if (brandIcon != 0) Icon(
                    painter = androidx.compose.ui.res.painterResource(brandIcon), contentDescription = label,
                    tint = Color.Unspecified, modifier = Modifier.size((if (ultraCompact) 17.dp else if (compact) 20.dp else 23.dp) * iconScale)
                        .rotate(iconAppearance.rotation.toFloat())
                ) else StyledTopIcon(
                    icon = if (suStyle) Icons.Rounded.WaterDrop else icon,
                    contentDescription = null,
                    tint = if (suStyle) themeColor(Color(0xFF79F0DC), LocalTheme.current) else if (active) homeFocus(LocalTheme.current) else themeElementIconTint(elementAppearance, if (elementAppearance.foreground != 0xFFFFFFFF.toInt()) Color(elementAppearance.foreground) else TopIconAppearancePrefs.tint(context, iconKey, homeInk(LocalTheme.current)), iconAccent),
                    style = iconAppearance.iconStyle,
                    size = (if (ultraCompact) 16.dp else if (compact) 18.dp else 21.dp) * iconScale,
                    rotation = iconAppearance.rotation.toFloat()
                )
                if (suStyle) Icon(Icons.Rounded.AutoAwesome, null, tint = themeColor(Color(0xFFFFD66B), LocalTheme.current),
                    modifier = Modifier.align(Alignment.TopEnd).size(if (ultraCompact) 8.dp else 10.dp))
            }
            val displayLabel = iconAppearance.customLabel.ifBlank {
                if (shortLabels) when (label) {
                    "UYGULAMALAR" -> "UYG."
                    "HayBook" -> "HayBook"
                    "AYARLAR" -> "AYAR"
                    "CANLI TV" -> "TV"
                    else -> label
                } else label
            }
            if (iconAppearance.labelVisible && !iconAppearance.iconOnly) Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    if (brandIcon != 0 && iconAppearance.customLabel.isBlank() && displayLabel.startsWith("Hay")) {
                        pushStyle(androidx.compose.ui.text.SpanStyle(color = if (active) homeFocus(LocalTheme.current) else LocalTheme.current.hues.c))
                        append("Hay")
                        pop()
                        append(displayLabel.removePrefix("Hay"))
                    } else append(displayLabel)
                },
                color = if (elementAppearance.foreground != 0xFFFFFFFF.toInt()) Color(elementAppearance.foreground) else if (active) homeFocus(LocalTheme.current) else homeInk(LocalTheme.current),
                fontSize = if (ultraCompact) 7.sp else if (compact) 9.sp else 11.sp,
                fontFamily = when (elementAppearance.font) {
                    2 -> androidx.compose.ui.text.font.FontFamily.Serif
                    3 -> androidx.compose.ui.text.font.FontFamily.Monospace
                    4 -> androidx.compose.ui.text.font.FontFamily.Cursive
                    else -> androidx.compose.ui.text.font.FontFamily.SansSerif
                },
                fontWeight = if (active || suStyle) FontWeight.Black else FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Clip)

        }
    }
    if (showIconAppearance) {
        TopIconAppearanceDialog(iconKey, label, onDismiss = { showIconAppearance = false }, onAdvanced = { showIconAppearance = false; showAdvancedAppearance = true })
    }
    if (showAdvancedAppearance) {
        ThemeElementAppearanceDialog(themeId = LocalTheme.current.id, elementId = iconKey, title = label, onDismiss = { showAdvancedAppearance = false })
    }
}

@Composable
private fun MosaicTvHome(ui: UiCtx, theme: AppTheme, showRadio: Boolean, onExpandRadio: () -> Unit) {
    val weatherContext = LocalContext.current
    WeatherAppearancePrefs.load(weatherContext)
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackgroundBrush(theme)), contentAlignment = Alignment.Center) {
        // Yatay telefon/tablet: TV ana ekranını 16:9 sanal tuvalde tek parça ölçekle.
        // Böylece menü, raflar, kartlar ve dock birbirine göre aynı ölçüde kalır.
        val landscapeTouchCanvas = maxWidth > maxHeight &&
            maxWidth < 1600.dp && maxHeight < 900.dp &&
            maxWidth / maxHeight >= 1.35f
        if (landscapeTouchCanvas) {
            val virtualWidth = if (theme.isSignatureTheme()) 540.dp * (maxWidth / maxHeight) else 960.dp
            val scale = minOf(maxWidth / virtualWidth, maxHeight / 540.dp)
            Box(
                Modifier.requiredSize(virtualWidth, 540.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin.Center
                    }
            ) {
                MosaicTvHomeCanvas(ui, theme, showRadio, onExpandRadio)
            }
        } else {
            MosaicTvHomeCanvas(ui, theme, showRadio, onExpandRadio)
        }
        val currentWeather = ui.live.weather
        if (!theme.isArtReferenceTheme() && !theme.isSignatureTheme()) WeatherAtmosphereOverlay(currentWeather?.code, currentWeather?.wind ?: 0, Modifier.fillMaxSize())
    }
}

@Composable
private fun MosaicTvHomeCanvas(ui: UiCtx, theme: AppTheme, showRadio: Boolean, onExpandRadio: () -> Unit) {
    val c = ui.cfg
    val homeContext = LocalContext.current
    val sections = remember(theme.id, homeContext) { UnifiedHomeSections(homeContext, theme.id) }
    var editHome by remember { mutableStateOf(false) }
    var showSearchAppearance by remember { mutableStateOf(false) }
    var showTopMenuAppearance by remember { mutableStateOf(false) }
    var showTopMenuActions by remember { mutableStateOf(false) }
    var topNavSelectedIcon by remember { mutableStateOf("nav_ana") }
    var editingTopNavIcon by remember { mutableStateOf<String?>(null) }
    var showHomeIconAppearance by remember { mutableStateOf(false) }
    var showBackgroundAppearance by remember { mutableStateOf(false) }
    var showDockContainerAppearance by remember { mutableStateOf(false) }
    var artTarget by remember { mutableStateOf<Pair<String,Int>?>(null) }
    val backgroundAppearance = ThemeElementAppearancePrefs.get(homeContext, theme.id, "background.main")
    val frameAppearance = TopMenuFramePrefs.get(homeContext)
    val dockContainerAppearance = ThemeElementAppearancePrefs.get(homeContext, theme.id, "dock.container")
    val dockContainerShape = RoundedCornerShape((8 + dockContainerAppearance.radius * 4).dp)
    val frameRadii = listOf(0.dp, 8.dp, 16.dp, 30.dp, 40.dp)
    val frameShape = when (frameAppearance.shape) {
        0 -> RoundedCornerShape(0.dp)
        1 -> RoundedCornerShape(frameRadii[frameAppearance.radius])
        2 -> RoundedCornerShape(22.dp)
        3 -> RoundedCornerShape(50.dp)
        4 -> androidx.compose.foundation.shape.CutCornerShape(12.dp)
        else -> androidx.compose.foundation.shape.CircleShape
    }
    val frameOpacity = listOf(.04f, .10f, .16f, .23f, .32f)[frameAppearance.opacity]
    val frameColors = listOf(Color(0xFF101A28), Color(0xFFFFD36F), Color(0xFF75D8FF), Color(0xFFC5A2FF),
        Color(0xFF72DDAA), Color(0xFFFF9288), Color(0xFFFF6EAA), Color(0xFF8FA8FF),
        Color(0xFF65D6C4), Color(0xFFFFB86B), Color.White)
    val frameBase = if (frameAppearance.backgroundColor == 0) homePanel(theme) else frameColors[frameAppearance.backgroundColor]
    val frameBorder = if (frameAppearance.outlineColor == 0) hayalOutline(theme) else frameColors[frameAppearance.outlineColor]
    val frameWidths = listOf(.80f, .85f, .90f, .95f, 1f)
    val frameHeights = listOf(.90f, .95f, 1f, 1.10f, 1.20f)
    val topMenuImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { homeContext.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            TopMenuFramePrefs.set(homeContext, TopMenuFramePrefs.get(homeContext).copy(imageUri = uri.toString()))
        }
    }
    val searchScale = TopIconAppearancePrefs.scale(homeContext, "search")
    val defaultHomeBackground = homeBackgroundBrush(theme)
    val homeBackground = when {
        backgroundAppearance.backgroundPack > 0 -> themeElementBackgroundBrush(backgroundAppearance, Color(backgroundAppearance.background), theme.hues.a)
        backgroundAppearance.background != 0x332A3548 -> Brush.linearGradient(listOf(Color(backgroundAppearance.background), Color(backgroundAppearance.background)))
        else -> defaultHomeBackground
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackground)) {
        val premiumLayout = PremiumHomeLayout.forWindow(theme.id, maxWidth.value, maxHeight.value)
        val novaNavigation = premiumLayout.sideNavigation && sections.visible("top")
        val novaWidth = if (novaNavigation && premiumLayout==PremiumHomeLayout.TERRA) maxWidth*(75f/1280f)+6.dp else if (novaNavigation) (maxWidth*.155f*sections.sizeScale("top")*frameWidths[frameAppearance.widthScale]).coerceIn(101.dp,180.dp) + 6.dp else 0.dp
        val artSidebar = theme.isArtReferenceTheme() && sections.visible("top") && maxWidth > maxHeight && maxWidth >= 640.dp
        val artSidebarWidth = if (!artSidebar) 0.dp else if (theme.isParchmentTheme()) (maxWidth * .105f).coerceIn(82.dp,132.dp) else (maxWidth * .055f).coerceIn(36.dp,60.dp)
        // Keep the actual decorative margins visible as in each approved classic theme.
        // Custom backgrounds and user-defined element scales still work inside this frame.
        val referenceFrameX = when(theme.id){"skin-eclipse-orbit","skin-terra-atelier","skin-sky-cloud","skin-neon-circuit","skin-grand-theater" -> (maxWidth*(34f/1280f)-14.dp).coerceAtLeast(0.dp);"skin-islamic"->18.dp;"skin-nature"->10.dp;"skin-space"->8.dp;else->0.dp}
        val referenceFrameY = when(theme.id){"skin-eclipse-orbit","skin-terra-atelier","skin-sky-cloud","skin-neon-circuit","skin-grand-theater" -> (maxHeight*(12f/720f)-6.dp).coerceAtLeast(0.dp);"skin-islamic"->8.dp;"skin-nature"->5.dp;"skin-space"->5.dp;else->0.dp}
        val canvasWidth = (maxWidth - artSidebarWidth - novaWidth - referenceFrameX*2).coerceAtLeast(1.dp)
        if (backgroundAppearance.backgroundPack == 0 && backgroundAppearance.background == 0x332A3548) UnifiedHomeBackdrop(theme)
        Box(Modifier.fillMaxSize().pointerInput(theme.id) {
            detectTapGestures(onLongPress = { showBackgroundAppearance = true })
        })
        val narrow = canvasWidth < 900.dp
        val ultraTiny = canvasWidth < 500.dp
        val compact = maxHeight < 760.dp || narrow
        // A home radio dock participates in layout: the header and app dock remain
        // usable, and the media shelves receive their real remaining width.
        val idleRadio = showRadio && sections.visible("radio_bar") && premiumLayout.scenic && HayRadioMini.entry == null
        val radioVisible = !premiumLayout.embeddedRadio && showRadio && sections.visible("radio_bar") && (HayRadioMini.entry != null || idleRadio)
        val radioPlacement = if (idleRadio) HayRadioMiniPolicy.preferredPosition(null, theme.id) else HayRadioMini.placement
        val wantsRadioSide = radioPlacement in setOf("left", "right")
        val radioSide = radioVisible && wantsRadioSide && canvasWidth >= 700.dp && maxHeight >= 390.dp
        val radioTop = radioVisible && (radioPlacement == "top" || (wantsRadioSide && !radioSide))
        val radioBottom = radioVisible && radioPlacement == "bottom"
        val radioIdleWidth=(canvasWidth*.22f).coerceIn(155.dp,250.dp)
        val radioSideSpace = if (radioSide) (if (idleRadio) radioIdleWidth else if (HayRadioMini.collapsed) 58.dp else HayRadioMiniPolicy.sideWidth((canvasWidth - (if (ultraTiny) 8.dp else if(narrow) 16.dp else 28.dp)).value.toInt()).dp) + 8.dp else 0.dp
        val radioLeft = radioSide && radioPlacement == "left"
        val radioViewportWidth = (canvasWidth - (if (ultraTiny) 8.dp else if (narrow) 16.dp else 28.dp)).value.toInt()
        val radioViewportHeight = maxHeight.value.toInt()
        val glassTheme = false
        Row(Modifier.fillMaxSize().padding(horizontal=referenceFrameX,vertical=referenceFrameY).testTag(if (premiumLayout == PremiumHomeLayout.CLASSIC) "home-classic" else premiumLayout.layoutTag)) {
        if(novaNavigation&&premiumLayout==PremiumHomeLayout.TERRA) HtmlThemeNavigation(ui,theme,Modifier.width((novaWidth-6.dp).coerceAtLeast(1.dp)).padding(top=48.dp,bottom=6.dp).fillMaxHeight(),true,{editHome=true})
        else if (novaNavigation) NovaCommandNavigation(ui, theme, Modifier.padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
            .width((novaWidth - 6.dp).coerceAtLeast(1.dp)).fillMaxHeight(),
            onEdit = { key -> topNavSelectedIcon = key; showTopMenuActions = true },
            onHomeEdit = { editHome = true })
        if (artSidebar) ArtReferenceSidebar(ui, theme, Modifier.width(artSidebarWidth).fillMaxHeight().padding(5.dp), showWidgets = sections.visible("widgets"), onMenuEdit = { topNavSelectedIcon = "nav_ana"; showTopMenuActions = true }, onNavigate = { target -> artTarget = target to ((artTarget?.second ?: 0)+1) })
        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = if (ultraTiny) 4.dp else if (narrow) 8.dp else 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (novaNavigation) Row(Modifier.fillMaxWidth().height((if (compact) 48.dp else 56.dp) * sections.sizeScale("top"))
                .testTag("premium-home-nova-status"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if(premiumLayout==PremiumHomeLayout.TERRA)Text("HayalOS",color=homeInk(theme),fontSize=20.sp,fontWeight=FontWeight.Bold)
                if(premiumLayout==PremiumHomeLayout.NOVA_COMMAND)Text("Ana Ekran",color=homeInk(theme),fontSize=if(compact)13.sp else 17.sp,fontWeight=FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                CompactStatusStrip(ui, compact = true, narrow = narrow, ultraCompact = ultraTiny)
            } else if(sections.visible("top") && premiumLayout.htmlReference && premiumLayout!=PremiumHomeLayout.GOLD_AURORA) {
                Row(Modifier.fillMaxWidth().height((if(compact)44.dp else 60.dp)*sections.sizeScale("top")).testTag("html-home-header").focusGroup(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    Row(Modifier.width(if(compact)84.dp else 118.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        HLogo(if(compact)23.dp else 29.dp)
                        Column(Modifier.weight(1f)){
                            Text("HAYALOS",color=homeInk(theme),fontSize=if(compact)11.sp else 14.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                            Text(theme.title,color=homeMuted(theme),fontSize=7.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                    }
                    HtmlThemeNavigation(ui,theme,Modifier.weight(1f).fillMaxHeight(),false,{editHome=true})
                    CompactStatusStrip(ui,compact=true,narrow=true,ultraCompact=ultraTiny)
                }
            } else if(sections.visible("top") && premiumLayout==PremiumHomeLayout.WEB_AURORA) {
                Row(Modifier.fillMaxWidth().height(48.dp*sections.sizeScale("top")).testTag("premium-home-web-aurora-header").focusGroup(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    BrandMark(if(compact)22.dp else 29.dp)
                    val webNav=listOf("home" to "Ana Sayfa","movies" to "Filmler","series" to "Diziler","apps" to "Uygulamalar","settings" to "Ayarlar")
                    webNav.forEach{(nav,label)->
                        if(nav !in setOf("movies","series") || HayalSections.enabled(homeContext,"player")){
                            FocusBox(Modifier.weight(1f).height(34.dp),RoundedCornerShape(10.dp),selected=nav=="home",bareSurface=true,
                                focusKey="web_aurora_nav_$nav",onLongClick={editHome=true},onClick={
                                    when(nav){
                                        "home","movies","series" -> artTarget=nav to ((artTarget?.second?:0)+1)
                                        "apps" -> ui.goApps("Tümü")
                                        else -> ui.go("settings")
                                    }
                                }){focused->
                                Box(Modifier.fillMaxSize().background(if(focused||nav=="home")hayalSurfaceBrush(theme,true) else Brush.horizontalGradient(listOf(Color.Transparent,Color.Transparent))),contentAlignment=Alignment.Center){
                                    Text(label,color=homeInk(theme),fontSize=if(narrow)10.sp else 13.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    CompactStatusStrip(ui,compact=true,narrow=true,ultraCompact=ultraTiny)
                }
            } else if (sections.visible("top") && premiumLayout.doubleHeader()) {
                ScenicHomeStatus(ui, theme, compact, narrow, ultraTiny, sections.sizeScale("top"), onEdit = { editHome = true })
                SignatureHomeHeader(ui,theme,compact,ultraTiny,onEdit={key -> topNavSelectedIcon=key; showTopMenuActions=true},onHomeEdit={editHome=true},includeStatus=false)
            } else if (sections.visible("top") && premiumLayout.scenic) {
                ScenicHomeStatus(ui, theme, compact, narrow, ultraTiny, sections.sizeScale("top"), onEdit = { editHome = true })
            } else if(sections.visible("top") && (theme.isSignatureTheme() || premiumLayout != PremiumHomeLayout.CLASSIC)) {
                SignatureHomeHeader(ui,theme,compact,ultraTiny,onEdit={key -> topNavSelectedIcon=key; showTopMenuActions=true},onHomeEdit={editHome=true})
            } else if (sections.visible("top") && theme.isArtReferenceTheme()) {
                ReferenceArtHeader(ui, theme, compact, narrow, ultraTiny, onEdit = { topNavSelectedIcon = "nav_ana"; showTopMenuActions = true }, onNavigate = { target -> artTarget = target to ((artTarget?.second ?: 0)+1) })
            } else if (sections.visible("top")) Box(Modifier.fillMaxWidth(frameWidths[frameAppearance.widthScale])
                .height((if (ultraTiny) 42.dp else if (compact) 46.dp else 54.dp) * frameHeights[frameAppearance.heightScale] * sections.sizeScale("top"))
                .align(Alignment.CenterHorizontally).clip(frameShape)
                .then(if (frameAppearance.shadow) Modifier.shadow(10.dp, frameShape) else Modifier)
                .background(if (frameAppearance.background) when (frameAppearance.gradientStyle) {
                    0 -> Brush.linearGradient(listOf(frameBase.copy(alpha = frameOpacity), frameBase.copy(alpha = frameOpacity)))
                    1 -> Brush.horizontalGradient(listOf(frameBase.copy(alpha = frameOpacity), homePanel(theme).copy(alpha = frameOpacity), frameBorder.copy(alpha = frameOpacity)))
                    2 -> Brush.verticalGradient(listOf(frameBase.copy(alpha = frameOpacity), frameBase.copy(alpha = frameOpacity * .65f)))
                    3 -> Brush.linearGradient(listOf(frameColors[1].copy(alpha = frameOpacity), frameColors[3].copy(alpha = frameOpacity), frameColors[8].copy(alpha = frameOpacity)))
                    else -> Brush.linearGradient(listOf(Color.White.copy(alpha = frameOpacity * .8f), frameBase.copy(alpha = frameOpacity * .45f), frameBorder.copy(alpha = frameOpacity * .65f)))
                } else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                .border(if (frameAppearance.outline) (0.45f + frameAppearance.outlineWidth * 0.35f).dp else 0.dp,
                    Brush.horizontalGradient(listOf(frameBorder.copy(alpha = if (frameAppearance.outline) .96f else 0f),
                        frameBorder.copy(alpha = if (frameAppearance.outline) .55f else 0f),
                        frameBase.copy(alpha = if (frameAppearance.outline) .9f else 0f))), frameShape)
            ) {
                if (frameAppearance.imageUri.isNotBlank()) AsyncImage(model = frameAppearance.imageUri, contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(frameShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                if (frameAppearance.imageUri.isNotBlank()) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = listOf(0f, .12f, .24f, .38f, .52f)[frameAppearance.imageOverlay])))
                if (frameAppearance.glow) Box(Modifier.fillMaxSize().border(2.dp, Brush.horizontalGradient(listOf(frameBorder.copy(alpha = .65f), Color.Transparent, frameBase.copy(alpha = .65f))), frameShape))
                Row(Modifier.fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures(onLongPress = { topNavSelectedIcon = "nav_ana"; showTopMenuActions = true }) }
                    .padding(horizontal = if (ultraTiny) 4.dp else 10.dp).focusGroup(),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (ultraTiny) 2.dp else 5.dp)) {
                if (!ultraTiny) Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        androidx.compose.ui.res.painterResource(R.drawable.ic_hayalos_logo),
                        contentDescription = "HayalOS",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(if (compact) 20.dp else 26.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF101A24))
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(if (theme.isArtReferenceTheme()) "HAYAL" else "Hayal", color = homeInk(theme), fontSize = if (compact) 17.sp else 22.sp, fontFamily = artTitleFont(theme), fontWeight = if (theme.isArtReferenceTheme()) FontWeight.Normal else FontWeight.Black, maxLines = 1)
                    Text("OS", color = homeInk(theme), fontSize = if (compact) 17.sp else 22.sp, fontFamily = artTitleFont(theme), fontWeight = if (theme.isArtReferenceTheme()) FontWeight.Normal else FontWeight.Black, maxLines = 1)
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.width(1.dp).height(22.dp).background(homeInk(theme).copy(alpha = .35f)))
                }
                if (TopNavButtonPrefs.visible(homeContext, "home")) HayalTopNavItem("ANA", Icons.Rounded.Home, selected = false, compact = compact, ultraCompact = ultraTiny, shortLabels = narrow, modifier = Modifier.weight(1f),
                    onLongClick = { topNavSelectedIcon = "nav_ana"; showTopMenuActions = true }) { ui.go("home") }
                if (HayalSections.enabled(homeContext,"player")&&TopNavButtonPrefs.visible(homeContext, "tv")) HayalTopNavItem("HayPlayer", Icons.Rounded.PlayArrow, compact = compact, ultraCompact = ultraTiny, shortLabels = narrow, modifier = Modifier.weight(1f), onLongClick = { topNavSelectedIcon = "nav_hayplayer"; showTopMenuActions = true }) { ui.go("haytv") }
                if (HayalSections.enabled(homeContext,"book")&&TopNavButtonPrefs.visible(homeContext, "haybook")) HayalTopNavItem("HayBook", Icons.Rounded.MenuBook, compact = compact, ultraCompact = ultraTiny, shortLabels = narrow, modifier = Modifier.weight(1f), onLongClick = { topNavSelectedIcon = "nav_haybook"; showTopMenuActions = true }) { ui.go("haybook") }
                if (HayalSections.enabled(homeContext,"cast")&&TopNavButtonPrefs.visible(homeContext, "haycast")) HayalTopNavItem("HayCast", Icons.Rounded.Tv, compact = compact, ultraCompact = ultraTiny, shortLabels = narrow, modifier = Modifier.weight(1f), onLongClick = { topNavSelectedIcon = "nav_haycast"; showTopMenuActions = true }) { ui.go("haycast") }
                HayalTopNavItem("AÇIKLAR", Icons.Rounded.Apps, compact=compact, ultraCompact=ultraTiny, shortLabels=narrow, modifier=Modifier.weight(.8f), onLongClick = { topNavSelectedIcon = "nav_a_klar"; showTopMenuActions = true }) { ui.go("recent") }
                if (TopNavButtonPrefs.visible(homeContext, "search")) {
                    val searchAppearance = TopIconAppearancePrefs.get(homeContext, "search")
                    val searchShape = TopIconAppearancePrefs.shape(homeContext, "search")
                    val searchFallback = if (theme.id == "midnight") HayalMainDockPalette[2] else theme.hues.c
                    val searchTint = TopIconAppearancePrefs.tint(homeContext, "search", searchFallback)
                    FocusBox(Modifier.weight(1f).height(if (ultraTiny) 30.dp else 38.dp), searchShape, bareSurface = true, showFocusBorder = !glassTheme, onLongClick = { topNavSelectedIcon = "search"; showTopMenuActions = true }, onClick = { ui.go("search") }) { focused ->
                        Box(Modifier.fillMaxSize()
                            .then(if (searchAppearance.shadow) Modifier.shadow(6.dp, searchShape) else Modifier)
                            .clip(searchShape)
                            .background(if (searchAppearance.iconBackground || searchAppearance.ring) TopIconAppearancePrefs.background(homeContext, "search", searchFallback, focused) else Color.Transparent)
                            .border(
                                width = if (searchAppearance.outline && searchAppearance.outlineWidth > 0) searchAppearance.outlineWidth.dp else if (searchAppearance.ring) 1.dp else 0.dp,
                                color = if (searchAppearance.outline && searchAppearance.outlineWidth > 0) TopIconAppearancePrefs.outlineColor(homeContext, "search", searchFallback) else if (searchAppearance.ring) searchFallback.copy(alpha = .72f) else Color.Transparent,
                                shape = searchShape
                            ), contentAlignment = Alignment.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (searchAppearance.customGlyph.isNotBlank()) Text(
                                    searchAppearance.customGlyph,
                                    color = searchTint.copy(alpha = searchTint.alpha * TopIconAppearancePrefs.styleAlpha(homeContext, "search")),
                                    fontSize = (if (ultraTiny) 20 else 26).sp * searchScale
                                )
                                else StyledTopIcon(
                                    icon = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = if (focused) Color.White else searchTint,
                                    style = searchAppearance.iconStyle,
                                    size = (if (ultraTiny) 16.dp else 19.dp) * searchScale,
                                    rotation = searchAppearance.rotation.toFloat()
                                )
                                if (!ultraTiny && searchAppearance.labelVisible && !searchAppearance.iconOnly) {
                                    Text(searchAppearance.customLabel.ifBlank { "ARA" }, color = homeInk(theme), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                CompactStatusStrip(ui, compact = compact, narrow = narrow, ultraCompact = ultraTiny)
                }
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, homeCardOutline(theme), Color.Transparent))))
            }
            if(radioTop&&premiumLayout==PremiumHomeLayout.GOLD_AURORA)Box(Modifier.fillMaxWidth(.81f).align(Alignment.CenterHorizontally).height(if(compact)45.dp else 60.dp)){HtmlHomeRadio(ui,theme,onExpandRadio)}
            else if (radioTop && idleRadio) ScenicRadioIdle(ui, theme, false, Modifier.fillMaxWidth().testTag("home-radio-idle-top"))
            else if (radioTop) HayRadioMiniBar(onExpand = onExpandRadio,
                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("home-radio-top"),
                viewportWidthDp = radioViewportWidth, viewportHeightDp = radioViewportHeight, forceHorizontal = wantsRadioSide)
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val showDock = sections.visible("dock") && c.wDock.value && !LocalHideDock.current
                val dockHeight = ((when(theme.id) { "skin-eclipse-orbit","skin-terra-atelier" -> 42; "skin-sky-cloud","skin-neon-circuit","skin-grand-theater","skin-gold-aurora" -> 54; "skin-aurora-glass" -> 34; "skin-obsidian-cinema" -> 34; "skin-solar-luxe" -> 34; "skin-mosaic-pro" -> 84; "skin-ivory-lounge" -> 74; else -> if(theme.isSignatureTheme()) 66 else 60 }) * AdvancedPrefs.get(homeContext).dockRowsFor(theme.id).coerceIn(1, 3) + 8).dp * sections.sizeScale("dock")
                val verticalDock = showDock && ui.live.dockOrientation == DockOrientation.VERTICAL
                val rightDock = verticalDock && premiumLayout == PremiumHomeLayout.NOVA_COMMAND
                val inlinePremiumDock = showDock && !verticalDock && premiumLayout.inlineApps
                val inlineArtDock = theme.isArtReferenceTheme() && showDock && !verticalDock && !ultraTiny && canvasWidth >= 640.dp
                val verticalDockWidth = (if(rightDock)(canvasWidth*.18f).coerceIn(112.dp,180.dp) else 58.dp) * sections.sizeScale("dock")
                val verticalDockSpace = verticalDockWidth + 8.dp
                val dockAvailableWidth = (canvasWidth - (if (ultraTiny) 8.dp else if (narrow) 16.dp else 28.dp)).coerceAtLeast(1.dp)
                val horizontalDockWidth = if(theme.isSignatureTheme()) dockAvailableWidth else (dockAvailableWidth * (.86f * sections.sizeScale("dock"))).coerceAtMost((dockAvailableWidth - 100.dp).coerceAtLeast(1.dp))
                MosaicMediaPanels(ui, compact, theme.hues.a,
                    (dockAvailableWidth - radioSideSpace - (if (verticalDock) verticalDockSpace else 0.dp)).coerceAtLeast(1.dp),
                    Modifier.fillMaxSize().padding(
                        start = (if (radioLeft) radioSideSpace else 0.dp) + (if (verticalDock && !rightDock) verticalDockSpace else 0.dp),
                        end = (if (radioSide && !radioLeft) radioSideSpace else 0.dp) + (if (rightDock) verticalDockSpace else 0.dp),
                        bottom = if(showDock && !verticalDock && !inlineArtDock && !inlinePremiumDock) dockHeight+6.dp else if(premiumLayout!=PremiumHomeLayout.CLASSIC) 4.dp else if(theme.isArtReferenceTheme()||inlinePremiumDock)18.dp else 40.dp
                    ), artDock = if (inlineArtDock) {
                        { ArtHomeDock(ui, theme, dockHeight) }
                    } else null, artTarget = artTarget, premiumLayout = premiumLayout,
                    premiumDock = if (inlinePremiumDock) {
                        {
                            DockBar(ui, Modifier.fillMaxWidth().height(dockHeight)
                                .clip(dockContainerShape)
                                .background(if (dockContainerAppearance.background == 0x332A3548) Color.Transparent else Color(dockContainerAppearance.background))
                                .border(if (dockContainerAppearance.border == 0x667E9AB8) 0.dp else (dockContainerAppearance.width * .5f).dp, Color(dockContainerAppearance.border), dockContainerShape),
                                size = if(premiumLayout.htmlReference) 33.dp else if(premiumLayout.showcase) 24.dp else if(premiumLayout==PremiumHomeLayout.MOSAIC_PRO)52.dp else 36.dp,
                                colorfulTiles = premiumLayout==PremiumHomeLayout.MOSAIC_PRO||premiumLayout.htmlReference,
                                referenceCompact = premiumLayout.showcase, referenceModules=premiumLayout.htmlReference)
                        }
                    } else null, premiumDockHeight = if (inlinePremiumDock) dockHeight else 0.dp,
                    viewportHeight=(maxHeight-4.dp).coerceAtLeast(1.dp),
                    embeddedRadio=if(premiumLayout.embeddedRadio&&showRadio&&sections.visible("radio_bar")){
                        { HtmlHomeRadio(ui,theme,onExpandRadio) }
                    }else null,
                    onHomeEdit = { editHome = true })
                if (showDock && !verticalDock && !inlineArtDock && !inlinePremiumDock) {
                    DockBar(ui, Modifier.align(Alignment.BottomCenter)
                        .then(if (theme.isSignatureTheme()) Modifier.fillMaxWidth() else Modifier.width(horizontalDockWidth)).height(dockHeight)
                        .clip(dockContainerShape)
                        .background(if (dockContainerAppearance.background == 0x332A3548) Color.Transparent else Color(dockContainerAppearance.background))
                        .border(if (dockContainerAppearance.border == 0x667E9AB8) 0.dp else (dockContainerAppearance.width * .5f).dp, Color(dockContainerAppearance.border), dockContainerShape)
                        ,
                        if(theme.isSignatureTheme()) 30.dp else 36.dp, angledTiles = !theme.isArtReferenceTheme() && !theme.isSignatureTheme())
                }
                    if((premiumLayout == PremiumHomeLayout.CLASSIC && !theme.isSignatureTheme()) || (!showDock && premiumLayout==PremiumHomeLayout.CLASSIC) || verticalDock || (premiumLayout.scenic && !sections.visible("top"))) FocusBox(Modifier.align(if (rightDock) Alignment.BottomStart else Alignment.BottomEnd).width(96.dp).height(38.dp), RoundedCornerShape(10.dp), onClick = { editHome = true }) { focused ->
                        Row(Modifier.fillMaxSize().padding(4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Rounded.Edit, null, tint = if (focused) homeFocus(theme) else homeInk(theme), modifier = Modifier.size(17.dp))
                            Text("Ana Ekranı\nDüzenle", color = homeInk(theme), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                if (verticalDock) {
                    DockRail(ui, Modifier.align(if (rightDock) Alignment.CenterEnd else Alignment.CenterStart)
                        .width(verticalDockWidth).fillMaxHeight().padding(vertical = 10.dp)
                        .then(if (rightDock) Modifier.testTag("premium-home-nova-apps") else Modifier),
                        if (rightDock) 40.dp else 38.dp,
                        wideTileWidth = if (rightDock) (verticalDockWidth - 16.dp).coerceAtLeast(44.dp) else null)
                }
                if (radioSide && idleRadio) ScenicRadioIdle(ui, theme, true, Modifier.align(if (radioLeft) Alignment.CenterStart else Alignment.CenterEnd).width(radioIdleWidth).testTag("home-radio-idle-side"))
                else if (radioSide) HayRadioMiniBar(
                    onExpand = onExpandRadio,
                    modifier = Modifier.align(if (radioLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(
                            start = if (radioLeft && verticalDock && !rightDock) verticalDockSpace else 0.dp,
                            end = if (!radioLeft && rightDock) verticalDockSpace else 0.dp,
                            bottom = if (showDock && !verticalDock && !inlineArtDock && !inlinePremiumDock) dockHeight + 6.dp else 0.dp
                        )
                        .testTag("home-radio-side"),
                    viewportWidthDp = radioViewportWidth, viewportHeightDp = radioViewportHeight
                )
            }
            if (radioBottom && idleRadio) ScenicRadioIdle(ui,theme,false,Modifier.fillMaxWidth().testTag("home-radio-idle-bottom"))
            else if (radioBottom) HayRadioMiniBar(onExpand = onExpandRadio,
                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("home-radio-bottom"),
                viewportWidthDp = radioViewportWidth, viewportHeightDp = radioViewportHeight)
            if (premiumLayout.scenic && sections.visible("top")) ScenicHomeNavigation(
                ui, theme, sections, compact, onHomeEdit = { editHome = true },
                onIconEdit = { key -> topNavSelectedIcon = key; showTopMenuActions = true },
                onShelf = { target -> artTarget = target to ((artTarget?.second ?: 0) + 1) })
        }
        }
        if (showHomeIconAppearance) TopIconAppearanceDialog("nav_ana", "Ana sayfa", onDismiss = { showHomeIconAppearance = false })
        if (showSearchAppearance) TopIconAppearanceDialog("search", "Arama", onDismiss = { showSearchAppearance = false })
        if (showTopMenuActions) TopNavButtonSettingsDialog(
            context = homeContext,
            selectedIcon = topNavSelectedIcon,
            onDismiss = { showTopMenuActions = false },
            onFrame = { showTopMenuActions = false; showTopMenuAppearance = true },
            onHomeIcon = { showTopMenuActions = false; showHomeIconAppearance = true },
            onIcon = { key -> showTopMenuActions = false; if (key == "search") showSearchAppearance = true else if (key == "nav_ana") showHomeIconAppearance = true else editingTopNavIcon = key }
        )
        editingTopNavIcon?.let { key -> TopIconAppearanceDialog(key, when (key) {
            "nav_hayplayer" -> "HayPlayer"
            "nav_haybook" -> "HayBook"
            "nav_haycast" -> "HayCast"
            "nav_a_klar" -> "Açık Uygulamalar"
            else -> key
        }, onDismiss = { editingTopNavIcon = null }) }
        if (showTopMenuAppearance) TopMenuFrameAppearanceDialog(
            onDismiss = { showTopMenuAppearance = false },
            onPickImage = { topMenuImagePicker.launch(arrayOf("image/*")) }
        )

        if (editHome) UnifiedHomeEditor(ui, theme, sections) { editHome = false }
        if (showBackgroundAppearance) ThemeElementAppearanceDialog(
            themeId = theme.id,
            elementId = "background.main",
            title = "Ana sayfa arka planı",
            onDismiss = { showBackgroundAppearance = false }
        )
        if (showDockContainerAppearance) ThemeElementAppearanceDialog(
            themeId = theme.id,
            elementId = "dock.container",
            title = "Dock menüsü • Genel görünüm",
            onDismiss = { showDockContainerAppearance = false }
        )
    }
}
/** New dashboard shortcut cards are real navigation actions, never sample content. */
private data class PremiumHomeShortcut(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String,
    val accent: Color,
    val artwork:String=""
)

@Composable
private fun ReferenceHeroActions(theme:AppTheme,layout:PremiumHomeLayout,hasItem:Boolean,canFavorite:Boolean,favorite:Boolean,onPlay:()->Unit,onDetail:()->Unit,onFavorite:()->Unit){
    val bright=layout==PremiumHomeLayout.MOSAIC_PRO
    val cream=layout==PremiumHomeLayout.IVORY_LOUNGE
    val actionColor=when(layout){PremiumHomeLayout.MOSAIC_PRO->Color(0xFF79F747);PremiumHomeLayout.IVORY_LOUNGE->Color(0xFF811B38);PremiumHomeLayout.SOLAR_LUXE->Color(0xFFE45B39);PremiumHomeLayout.AURORA_GLASS->Color(0xFF6158F5);else->theme.hues.a}
    val actionInk=if(bright||layout==PremiumHomeLayout.NOVA_COMMAND||layout==PremiumHomeLayout.OBSIDIAN_CINEMA||layout==PremiumHomeLayout.AURORA_TV)Color(0xFF111622)else Color.White
    val shape=RoundedCornerShape(if(cream)8.dp else 18.dp)
    @Composable fun button(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,primary:Boolean,enabled:Boolean=true,callback:()->Unit){
        FocusBox(Modifier.height(34.dp).widthIn(min=if(primary)76.dp else 46.dp),shape,bareSurface=true,showFocusBorder=false,enabled=enabled,focusKey="hero_action_$label",onClick=callback){focused->
            Row(Modifier.fillMaxHeight().clip(shape).background(if(primary)actionColor else Color.Black.copy(alpha=.47f))
                .border(if(focused)2.dp else 1.dp,if(focused)theme.hues.a else Color.White.copy(alpha=.36f),shape).padding(horizontal=7.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                Icon(icon,null,tint=if(primary)actionInk else Color.White,modifier=Modifier.size(15.dp))
                Text(label,color=if(primary)actionInk else Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1)
            }
        }
    }
    Row(Modifier.horizontalScroll(rememberScrollState()).focusGroup().testTag("premium-home-hero-actions"),horizontalArrangement=Arrangement.spacedBy(5.dp)){
        button(if(hasItem)if(cream)"Hemen İzle" else "Şimdi İzle" else "Keşfet",Icons.Rounded.PlayArrow,true,callback=onPlay)
        if(hasItem&&canFavorite&&layout.showcase)button(if(favorite)"Favoride" else "Favori",if(favorite)Icons.Rounded.Star else Icons.Rounded.StarBorder,false,callback=onFavorite)
        if(hasItem)button(if(cream)"Detaylar" else "Detay",Icons.Rounded.Info,false,callback=onDetail)
    }
}

@Composable
private fun PremiumHomeShortcutTile(
    shortcut: PremiumHomeShortcut, theme: AppTheme, layout: PremiumHomeLayout,
    modifier: Modifier = Modifier, onClick: () -> Unit, onEdit: () -> Unit
) {
    val context = LocalContext.current
    val appearance = ThemeElementAppearancePrefs.get(context, theme.id, "button.premium.shortcut.${shortcut.key}")
    val shape = RoundedCornerShape((6 + appearance.radius.coerceIn(0, 5) * 4).dp)
    val ivory = layout == PremiumHomeLayout.IVORY_LOUNGE
    val accent = if (ivory) theme.hues.a else shortcut.accent
    FocusBox(modifier.then(themeElementSizeScale(appearance)).then(themeElementMotion(appearance))
        .testTag("premium-shortcut-${shortcut.key}"), shape, focusSection = "premium_shortcuts",
        focusKey = shortcut.key, bareSurface = true, showFocusBorder = false, scaleOnFocus = false,
        onLongClick = onEdit, onClick = onClick) { focused ->
        val base = if (appearance.background != 0x332A3548) Color(appearance.background)
            else if (ivory) homePanel(theme) else androidx.compose.ui.graphics.lerp(theme.panelFill, accent, if(layout.showcase)if(focused).32f else .10f else if (focused) .68f else .38f)
        val foreground = if (appearance.foreground != 0xFFFFFFFF.toInt()) Color(appearance.foreground)
            else if (ivory||theme.light) homeInk(theme) else Color.White
        val outline = if (appearance.border != 0x667E9AB8) Color(appearance.border)
            else if (focused) homeFocus(theme) else accent.copy(alpha = .65f)
        val sizeFactor = .85f + appearance.textSize.coerceIn(0, 4) * .075f
        if(layout==PremiumHomeLayout.MOSAIC_PRO){
            Box(Modifier.fillMaxSize().clip(shape).background(Brush.linearGradient(listOf(
                if(focused)androidx.compose.ui.graphics.lerp(accent,Color.White,.18f)else accent.copy(alpha=.80f),base,base)))
                .border(if(focused)2.dp else 1.dp,outline,shape).padding(10.dp)){
                Icon(shortcut.icon,null,tint=foreground.copy(alpha=.12f),modifier=Modifier.align(Alignment.BottomEnd).size(87.dp))
                Column(Modifier.align(Alignment.CenterStart),verticalArrangement=Arrangement.spacedBy(3.dp)){
                    Icon(shortcut.icon,null,tint=foreground,modifier=Modifier.size(32.dp))
                    Text(shortcut.title,color=foreground,fontSize=19.sp*sizeFactor,fontWeight=FontWeight.Black,maxLines=1,overflow=TextOverflow.Ellipsis)
                    Text(shortcut.subtitle,color=foreground.copy(alpha=.90f),fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
            }
        }else{
        Row(Modifier.fillMaxSize().then(if (appearance.shadow > 1 || appearance.glow > 0)
            Modifier.shadow((appearance.shadow * 2 + appearance.glow * 3).dp, shape) else Modifier)
            .clip(shape).background(themeElementBackgroundBrush(appearance, base, accent))
            .border(if (focused) 2.dp else appearance.borderWidth.dp, themeElementBorderBrush(appearance, outline, accent), shape)
            .padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if((ivory||layout==PremiumHomeLayout.MOSAIC_PRO)&&shortcut.artwork.isNotBlank())AsyncImage(shortcut.artwork,shortcut.title,Modifier.width(if(ivory)68.dp else 48.dp).height(if(ivory)48.dp else 40.dp).clip(RoundedCornerShape(7.dp)),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
            else Icon(shortcut.icon,null,tint=themeElementIconTint(appearance,foreground,accent),modifier=Modifier.size(if(ivory)28.dp else 32.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(shortcut.title, color = foreground, fontFamily = themeElementFontFamily(appearance),
                    fontSize = (if (ivory) 14 else 16).sp * sizeFactor, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(shortcut.subtitle, color = foreground.copy(alpha = .85f), fontFamily = themeElementFontFamily(appearance),
                    fontSize = 10.sp * sizeFactor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        }
    }
}

/** Mosaic's live status card reads the same data as the header; no invented weather. */
@Composable
private fun PremiumHomeStatusTile(ui:UiCtx, theme:AppTheme, modifier:Modifier, onEdit:()->Unit) {
    val shape=premiumControlShape(theme,11.dp)
    FocusBox(modifier.testTag("premium-home-mosaic-status"),shape,bareSurface=true,showFocusBorder=false,onClick={ui.go("settings")},onLongClick=onEdit) { focused ->
        Column(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(theme,focused,accent=theme.hues.c))
            .border(if(focused)2.dp else 1.dp,hayalOutline(theme,focused),shape).padding(7.dp),verticalArrangement=Arrangement.spacedBy(5.dp,Alignment.CenterVertically)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                Column(Modifier.weight(1f)){Text(ui.city.name,color=homeInk(theme),fontSize=11.sp,maxLines=1)
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
                        Icon(Icons.Rounded.WbSunny,null,tint=theme.hues.c,modifier=Modifier.size(18.dp))
                        Text(ui.live.weather?.let{"${it.temp}°C"}?:"—",color=homeInk(theme),fontSize=18.sp,fontWeight=FontWeight.Bold,maxLines=1)
                    }
                }
                ClockBlock(ui,size=20.sp,dateSize=8.sp,editable=false,forceDate=true,compactDate=true)
            }
            val next=Prayer.next(ui.city,System.currentTimeMillis())
            if(widgetEnabled(ui.cfg,"prayer")&&next!=null)Text(next.name+" · "+Prayer.fmt(next.millis),color=homeMuted(theme),fontSize=10.sp,maxLines=1)
        }
    }
}

/** Nova converts the same top-navigation choices into a focusable vertical command rail. */
@Composable
private fun NovaCommandNavigation(
    ui: UiCtx, theme: AppTheme, modifier: Modifier = Modifier, onEdit: (String) -> Unit, onHomeEdit: () -> Unit
) {
    val context = LocalContext.current
    val frame = TopMenuFramePrefs.get(context)
    val radius = listOf(8, 12, 16, 20, 24)[frame.radius.coerceIn(0, 4)].dp
    val shape = when (frame.shape) {
        2 -> RoundedCornerShape(0.dp)
        3 -> androidx.compose.foundation.shape.CutCornerShape(radius)
        4 -> RoundedCornerShape(4.dp)
        5 -> RoundedCornerShape(50.dp)
        else -> RoundedCornerShape(radius)
    }
    val base = TopIconAppearancePrefs.palette.getOrNull(frame.backgroundColor - 1) ?: homePanel(theme)
    val edge = TopIconAppearancePrefs.palette.getOrNull(frame.outlineColor - 1) ?: hayalOutline(theme)
    val opacity = listOf(.12f, .25f, .48f, .75f, 1f)[frame.opacity.coerceIn(0, 4)]
    val color = base.copy(alpha = opacity)
    val brush = if (!frame.background) Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        else when (frame.gradientStyle) {
            0 -> Brush.verticalGradient(listOf(color, color))
            1 -> Brush.horizontalGradient(listOf(color, theme.hues.a.copy(alpha = opacity * .3f)))
            2 -> Brush.verticalGradient(listOf(color, theme.hues.a.copy(alpha = opacity * .25f)))
            3 -> Brush.linearGradient(listOf(color, theme.hues.b))
            else -> Brush.verticalGradient(listOf(color, color))
        }
    val webSignature=theme.id=="skin-web-signature-studio"
    val entries = (if(webSignature) listOf(
        Triple("home","Ana Sayfa",Icons.Rounded.Home),
        Triple("apps","Uygulamalar",Icons.Rounded.Apps),
        Triple("tv","HayPlayer",Icons.Rounded.PlayArrow),
        Triple("haycast","HayCast",Icons.Rounded.Tv),
        Triple("radio","HayRadyo",Icons.Rounded.Radio)
    ) else listOf(
        Triple("home","Ana Ekran",Icons.Rounded.Home),
        Triple("live","Canlı TV",Icons.Rounded.LiveTv),
        Triple("tv","HayPlayer",Icons.Rounded.PlayArrow),
        Triple("haybook","HayBook",Icons.Rounded.MenuBook),
        Triple("haycast","HayCast",Icons.Rounded.Tv),
        Triple("apps","Uygulamalar",Icons.Rounded.Apps),
        Triple("search","Ara",Icons.Rounded.Search)
    )).filter { (key, _, _) ->
        val playerRoute=key in setOf("tv","live","radio")
        HayalSections.pageEnabled(context,if(playerRoute)"haytv" else key) &&
            TopNavButtonPrefs.visible(context,if(playerRoute)"tv" else key)
    }
    Box(modifier.testTag("premium-home-nova-nav")
        .then(if (frame.shadow) Modifier.shadow(6.dp, shape) else Modifier)
        .clip(shape).background(brush)
        .border(if (frame.outline || frame.glow) (frame.outlineWidth + 1).dp else .7.dp,
            if (frame.glow) homeFocus(theme) else edge, shape)) {
        if (frame.imageUri.isNotBlank()) {
            AsyncImage(frame.imageUri, null, Modifier.matchParentSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = frame.imageOverlay * .20f)))
        }
        Column(Modifier.fillMaxSize().then(if(webSignature)Modifier.testTag("premium-home-web-signature-nav")else Modifier).padding(5.dp).verticalScroll(rememberScrollState()).focusGroup(),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth().height(35.dp), verticalAlignment=Alignment.CenterVertically) {
                BrandMark(18.dp)
            }
            entries.forEachIndexed { index, (key, label, icon) ->
                val appearanceKey=HayalSettingsCatalog.appearanceKeyForTopIcon(if(key=="live"||key=="radio")"tv" else key)
                val appearance = TopIconAppearancePrefs.get(context, appearanceKey)
                val itemShape = TopIconAppearancePrefs.shape(context, appearanceKey)
                val tint = TopIconAppearancePrefs.tint(context, appearanceKey, homeInk(theme))
                FocusBox(Modifier.fillMaxWidth().height((42.dp * listOf(.9f, .95f, 1f, 1.1f, 1.2f)[frame.heightScale.coerceIn(0, 4)]))
                    .semantics { contentDescription = label }, itemShape, focusSection = "nova_navigation",
                    focusKey = key, focusIndex = index,selected=key=="home", bareSurface = true, showFocusBorder = false, scaleOnFocus = false,
                    onLongClick = { if (key == "home") onHomeEdit() else onEdit(appearanceKey) },
                    onClick = { when(key){
                        "apps" -> ui.goApps("Tümü")
                        "live" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","live");ui.go("haytv") }
                        "radio" -> { IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__");ui.go("haytv") }
                        "tv" -> ui.go("haytv")
                        else -> ui.go(key)
                    } }) { focused ->
                    val surface = TopIconAppearancePrefs.background(context, appearanceKey, tint)
                    Row(Modifier.fillMaxSize().then(if (appearance.shadow) Modifier.shadow(3.dp, itemShape) else Modifier)
                        .clip(itemShape)
                        .background(if (focused||key=="home") hayalSurfaceBrush(theme, true) else Brush.verticalGradient(listOf(surface, surface)))
                        .border(if (focused) 2.dp else if (appearance.outline) appearance.outlineWidth.dp else 0.dp,
                            if (focused) homeFocus(theme) else TopIconAppearancePrefs.outlineColor(context, appearanceKey, tint), itemShape)
                        .padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val iconSize = 19.dp * TopIconAppearancePrefs.scale(context, appearanceKey)
                        if (appearance.customGlyph.isNotBlank()) Text(appearance.customGlyph, color = tint, fontSize = iconSize.value.sp)
                        else StyledTopIcon(icon = icon, contentDescription = label, tint = if (focused) homeFocus(theme) else tint,
                            style = appearance.iconStyle, size = iconSize, rotation = appearance.rotation.toFloat(),
                            modifier = if (appearance.ring) Modifier.border(1.dp, tint, androidx.compose.foundation.shape.CircleShape) else Modifier)
                        if (appearance.labelVisible && !appearance.iconOnly) Text(appearance.customLabel.ifBlank { label },
                            color = homeInk(theme), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            FocusBox(Modifier.fillMaxWidth().height(40.dp), RoundedCornerShape(9.dp), focusSection = "nova_navigation",
                focusKey = "settings", onClick = { ui.go("settings") }, onLongClick = onHomeEdit) { focused ->
                Row(Modifier.fillMaxSize().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Settings, "Ayarlar", tint = if (focused) homeFocus(theme) else homeInk(theme), modifier = Modifier.size(19.dp))
                    Text("Ayarlar", color = homeInk(theme), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Idle radio is discoverable before playback; only real playback shows transport/visualizer. */
@Composable
private fun ScenicRadioIdle(ui: UiCtx, theme: AppTheme, side: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val openRadio = {
        IptvHomeContentRepository.requestOpen(context, "hayalos-builtin-radio-tr", "__browse_radio__")
        ui.go("haytv")
    }
    FocusBox(modifier.height(if (side) 172.dp else 48.dp),shape,
        bareSurface=true,showFocusBorder=false,onClick=openRadio,onLongClick=openRadio) { focused ->
        val surface = Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(theme,focused))
            .border(if(focused) 2.dp else 1.dp, homeFocus(theme).copy(alpha=if(focused) 1f else .55f),shape).padding(10.dp)
        if (side) Column(surface,verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Radio,null,tint=homeFocus(theme),modifier=Modifier.size(42.dp))
            Spacer(Modifier.height(8.dp)); Text("Hayal Radyo",fontWeight=FontWeight.Bold,color=homeInk(theme),fontSize=17.sp)
            Text("İstasyon seç",color=homeFocus(theme),fontSize=13.sp)
            Text("Radyo merkezi ›",color=homeMuted(theme),fontSize=11.sp)
        } else Row(surface,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.Radio,null,tint=homeFocus(theme),modifier=Modifier.size(25.dp))
            Text("Hayal Radyo",color=homeInk(theme),fontWeight=FontWeight.Bold,fontSize=15.sp)
            Text("İstasyon seç ve dinlemeye başla",color=homeMuted(theme),fontSize=12.sp,modifier=Modifier.weight(1f))
            Icon(Icons.Rounded.PlayArrow,"Radyo merkezini aç",tint=homeFocus(theme),modifier=Modifier.size(24.dp))
        }
    }
}

/** Status remains above the scenic content; the real navigation moves to the bottom rail. */
@Composable
private fun ScenicHomeStatus(ui: UiCtx, theme: AppTheme, compact: Boolean, narrow: Boolean, tiny: Boolean, scale: Float, onEdit: () -> Unit) {
    Row(Modifier.fillMaxWidth().height((if (compact) 43.dp else 54.dp) * scale)
        .testTag("premium-home-scenic-status").focusGroup(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        FocusBox(Modifier.height(if (compact) 36.dp else 44.dp).width(if (compact) 112.dp else 158.dp),
            RoundedCornerShape(9.dp), bareSurface = true, onClick = onEdit, onLongClick = onEdit) { focused ->
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Image(androidx.compose.ui.res.painterResource(R.drawable.ic_hayalos_logo), null, Modifier.size(if (compact) 23.dp else 29.dp))
                Text("HayalOS", fontSize = if (compact) 17.sp else 23.sp, fontWeight = FontWeight.Black,
                    color = if (focused) homeFocus(theme) else homeInk(theme))
            }
        }
        Spacer(Modifier.weight(1f))
        CompactStatusStrip(ui, compact = compact, narrow = narrow, ultraCompact = tiny)
    }
}

@Composable
private fun ScenicHomeNavigation(ui: UiCtx, theme: AppTheme, sections: UnifiedHomeSections, compact: Boolean,
                                 onHomeEdit: () -> Unit, onIconEdit: (String) -> Unit, onShelf: (String) -> Unit) {
    val context = LocalContext.current
    data class Destination(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector,
                           val enabled: Boolean = true, val action: () -> Unit)
    val player = HayalSections.enabled(context, "player")
    val destinations = listOf(
        Destination("home", "Ana Sayfa", Icons.Rounded.Home, TopNavButtonPrefs.visible(context, "home")) { onShelf("home") },
        Destination("movies", "Filmler", Icons.Rounded.Movie, player) { onShelf("movies") },
        Destination("series", "Diziler", Icons.Rounded.VideoLibrary, player) { onShelf("series") },
        Destination("tv", "Canlı TV", Icons.Rounded.LiveTv, player && TopNavButtonPrefs.visible(context,"tv")) { ui.go("haytv") },
        Destination("radio", if(theme.id=="skin-gold-aurora")"Hayal Radyo" else "Radyo", Icons.Rounded.Radio, player) { onShelf("radio") },
        Destination("haybook", "HayBook", Icons.Rounded.MenuBook, HayalSections.enabled(context,"book") && TopNavButtonPrefs.visible(context,"haybook")) { ui.go("haybook") },
        Destination("haycast", "HayCast", Icons.Rounded.Tv, HayalSections.enabled(context,"cast") && TopNavButtonPrefs.visible(context,"haycast")) { ui.go("haycast") },
        Destination("apps", "Uygulamalar", Icons.Rounded.Apps, TopNavButtonPrefs.visible(context, "apps")) { ui.goApps("Tümü") },
        Destination("list", "Listem", Icons.Rounded.Star, theme.id=="skin-gold-aurora") { ui.goApps("Favoriler") },
        Destination("recent", "Açıklar", Icons.Rounded.Apps) { ui.go("recent") },
        Destination("search", "Ara", Icons.Rounded.Search, TopNavButtonPrefs.visible(context, "search")) { ui.go("search") },
        Destination("settings", "Ayarlar", Icons.Rounded.Settings) { ui.go("settings") }
    ).filter { it.enabled && (theme.id!="skin-gold-aurora"||it.key in setOf("home","movies","series","radio","apps","list","settings")) }.sortedBy{item->
        val order=if(theme.id=="skin-gold-aurora")listOf("home","movies","series","radio","apps","list","settings") else if(theme.id=="skin-gold-vista")listOf("home","movies","search","series","tv","radio","settings","apps","haybook","haycast","recent")else listOf("home","movies","series","radio","apps","settings","tv","haybook","haycast","recent","search")
        order.indexOf(item.key).let{if(it<0)Int.MAX_VALUE else it}
    }
    val frame = TopMenuFramePrefs.get(context)
    val shape = RoundedCornerShape(if (theme.id == "skin-aurora-tv") 17.dp else 10.dp)
    val surface = if (frame.background) hayalSurfaceBrush(theme) else Brush.horizontalGradient(listOf(Color.Transparent,Color.Transparent))
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("premium-home-scenic-navigation").clip(shape).background(surface)
        .border(if (frame.outline) (frame.outlineWidth + 1).dp else .7.dp, hayalOutline(theme), shape).padding(4.dp)) {
        val navWidth = ((maxWidth - 4.dp * 6) / 7).coerceIn(76.dp, 150.dp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            destinations.forEachIndexed { index, item ->
                val prefKey = if(item.key == "recent") "nav_a_klar" else HayalSettingsCatalog.appearanceKeyForTopIcon(item.key)
                val appearance = TopIconAppearancePrefs.get(context, prefKey)
                val tileShape = if(appearance.shape == 2) RoundedCornerShape(10.dp) else TopIconAppearancePrefs.shape(context, prefKey)
                FocusBox(Modifier.height(if (compact) 36.dp else 46.dp).width(navWidth),
                    tileShape, focusSection = "scenic_navigation", focusKey = item.key, focusIndex = index,
                    bareSurface = true, showFocusBorder = false, onClick = item.action,
                    onLongClick = if(item.key in TopNavButtonPrefs.keys && item.key != "home") ({ onIconEdit(prefKey) }) else onHomeEdit) { focused ->
                    val edge = homeFocus(theme)
                    Row(Modifier.fillMaxSize().clip(tileShape)
                        .background(if(focused || item.key == "home") hayalSurfaceBrush(theme, true) else Brush.horizontalGradient(listOf(Color.Transparent,Color.Transparent)))
                        .border(if(focused) 2.dp else if(item.key=="home") 1.dp else 0.dp, edge, tileShape).padding(horizontal=4.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
                        StyledTopIcon(icon = item.icon, contentDescription = item.label, tint = if(focused) edge else TopIconAppearancePrefs.tint(context,prefKey,homeInk(theme)),
                            style = appearance.iconStyle, size = (if(compact) 15.dp else 19.dp)*TopIconAppearancePrefs.scale(context,prefKey), rotation = appearance.rotation.toFloat())
                        if(appearance.labelVisible && !appearance.iconOnly) Text(appearance.customLabel.ifBlank { item.label },
                            color = homeInk(theme), fontSize = if(navWidth < 80.dp) 9.sp else if(compact) 10.sp else 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/** Signature navigation has no side rail; real actions and long-press editing remain available. */
@Composable
private fun SignatureHomeHeader(ui: UiCtx, theme: AppTheme, compact: Boolean, tiny: Boolean, onEdit: (String) -> Unit, active: String = "home", onHomeEdit: (() -> Unit)? = null, includeStatus: Boolean = true) {
    val context=LocalContext.current
    val layout=PremiumHomeLayout.forWindow(theme.id,960f,540f)
    val ivory=layout==PremiumHomeLayout.IVORY_LOUNGE
    val mosaic=layout==PremiumHomeLayout.MOSAIC_PRO
    val frame = TopMenuFramePrefs.get(context)
    val defaults = TopMenuFrameAppearance()
    val radius = listOf(8, 12, 16, 20, 24)[frame.radius].dp
    val shape = when (frame.shape) {
        1 -> RoundedCornerShape(radius + 4.dp)
        2 -> RoundedCornerShape(0.dp)
        3 -> androidx.compose.foundation.shape.CutCornerShape(radius)
        4 -> RoundedCornerShape(4.dp)
        5 -> androidx.compose.foundation.shape.CircleShape
        else -> RoundedCornerShape(radius)
    }
    val frameColor = TopIconAppearancePrefs.palette.getOrNull(frame.backgroundColor - 1) ?: homePanel(theme)
    val edge = if(frame.glow) homeFocus(theme) else TopIconAppearancePrefs.palette.getOrNull(frame.outlineColor - 1) ?: hayalOutline(theme)
    val base = frameColor.copy(alpha = listOf(.12f,.25f,.48f,.75f,1f)[frame.opacity])
    val colors = listOf(base, androidx.compose.ui.graphics.lerp(base,theme.hues.a,.20f))
    val fill = when {
        !frame.background -> Brush.horizontalGradient(listOf(Color.Transparent,Color.Transparent))
        frame == defaults -> hayalSurfaceBrush(theme)
        frame.gradientStyle == 0 -> Brush.horizontalGradient(listOf(base,base))
        frame.gradientStyle == 1 -> Brush.horizontalGradient(colors + base)
        frame.gradientStyle == 2 -> Brush.linearGradient(colors)
        frame.gradientStyle == 3 -> Brush.horizontalGradient(colors)
        else -> Brush.verticalGradient(colors)
    }
    val height = (if(tiny) 38.dp else when(theme.id) { "skin-aurora-glass" -> 54.dp; "skin-obsidian-cinema" -> 43.dp; "skin-solar-luxe" -> 51.dp; "skin-ivory-lounge" -> 62.dp; "skin-mosaic-pro" -> 52.dp; else -> 48.dp }) * listOf(.9f,.95f,1f,1.1f,1.2f)[frame.heightScale]
    val width = listOf(.80f,.85f,.90f,.95f,1f)[frame.widthScale]
    Row(Modifier.fillMaxWidth(width).height(height).focusGroup(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        if(includeStatus && (ivory||mosaic) && !tiny) Row(Modifier.width(if(compact)106.dp else 138.dp)
            .then(if(ivory)Modifier.testTag("premium-home-ivory-brand")else Modifier),verticalAlignment=Alignment.CenterVertically){
            BrandMark(if(compact)20.dp else 26.dp)
        }
        if(includeStatus && theme.id == "skin-obsidian-cinema") CompactStatusStrip(ui,compact=compact,narrow=compact,ultraCompact=tiny)
        Box(Modifier.weight(1f).fillMaxHeight()
            .then(if (frame.shadow && frame != defaults) Modifier.shadow(6.dp,shape) else Modifier)
            .clip(shape).background(fill)
            .border(if(frame.outline) (frame.outlineWidth+1).dp else .7.dp,
                if(frame.outline || frame.glow) edge else hayalOutline(theme),shape).padding(2.dp)){
            if(frame.imageUri.isNotBlank()){
                AsyncImage(frame.imageUri,null,Modifier.matchParentSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Color.Black.copy(alpha=frame.imageOverlay*.20f)))
            }
            Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(2.dp)) {
            val items=when {
                ivory -> listOf(Triple("home","Ana Ekran",Icons.Rounded.Home),Triple("live","Canlı TV",Icons.Rounded.LiveTv),Triple("haybook","HayBook",Icons.Rounded.MenuBook),Triple("apps","Uygulamalar",Icons.Rounded.Apps),Triple("settings","Ayarlar",Icons.Rounded.Settings))
                mosaic -> listOf(Triple("home","Ana Sayfa",Icons.Rounded.Home),Triple("live","Canlı TV",Icons.Rounded.LiveTv),Triple("haybook","HayBook",Icons.Rounded.MenuBook),Triple("apps","Uygulamalar",Icons.Rounded.Apps))
                layout.showcase -> listOf(Triple("home","Ana Sayfa",Icons.Rounded.Home),Triple("tv","HayPlayer",Icons.Rounded.PlayArrow),Triple("haybook","HayBook",Icons.Rounded.MenuBook),Triple("haycast","HayCast",Icons.Rounded.Tv),Triple("apps","Uygulamalar",Icons.Rounded.Apps),Triple("settings","Ayarlar",Icons.Rounded.Settings))
                else -> listOf(Triple("home","ANA",Icons.Rounded.Home),Triple("tv","HAYPLAYER",Icons.Rounded.PlayArrow),Triple("haybook","HAYBOOK",Icons.Rounded.MenuBook),Triple("haycast","HAYCAST",Icons.Rounded.Tv),Triple("apps","UYGULAMALAR",Icons.Rounded.Apps),Triple("recent","AÇIKLAR",Icons.Rounded.Apps),Triple("search","ARA",Icons.Rounded.Search))
            }
            items.forEach { (key,label,icon) ->
                if(HayalSections.pageEnabled(context,if(key=="live"||key=="tv")"haytv" else key)&&(key in setOf("recent","settings") || TopNavButtonPrefs.visible(context,if(key=="live")"tv" else key))) {
                    val appearanceKey = if(key=="recent")"nav_a_klar" else HayalSettingsCatalog.appearanceKeyForTopIcon(if(key=="live")"tv" else key)
                    val appearance = TopIconAppearancePrefs.get(context,appearanceKey)
                    val premiumDefault = premiumControlShape(theme,7.dp)
                    val itemShape = if (appearance.shape == 2) premiumDefault else TopIconAppearancePrefs.shape(context,appearanceKey)
                    FocusBox(Modifier.weight(if(key=="apps" && !tiny) 1.2f else 1f).fillMaxHeight(),itemShape,bareSurface=true,showFocusBorder=false,
                        selected=key==active,onLongClick={if(key in setOf("home","settings") && onHomeEdit!=null) onHomeEdit() else onEdit(appearanceKey)},
                        onClick={when(key){
                            "apps" -> ui.goApps("Tümü")
                            "live" -> { IptvHomeContentRepository.requestOpen(context,"__browse_mode__","live");ui.go("haytv") }
                            "tv" -> ui.go("haytv")
                            else -> ui.go(key)
                        }}) { focused ->
                        val tint = TopIconAppearancePrefs.tint(context,appearanceKey,homeInk(theme))
                        val borderColor = TopIconAppearancePrefs.outlineColor(context,appearanceKey,tint)
                        val surface = if(focused||key==active) {
                            if(theme.id=="midnight") Color(0xFF34576B) else androidx.compose.ui.graphics.lerp(theme.panelFill,theme.hues.a,.22f)
                        } else TopIconAppearancePrefs.background(context,appearanceKey,tint)
                        val premiumNav = theme.id in setOf("skin-aurora-glass","skin-obsidian-cinema","skin-solar-luxe","skin-mosaic-pro","skin-ivory-lounge")
                        val nativeActive=premiumNav&&(focused||key==active)
                        val navSelected=when(theme.id){"skin-mosaic-pro"->Color(0xFF7AF550);"skin-ivory-lounge"->Color(0xFF7C1933);"skin-solar-luxe"->Color(0xFFF06D49);"skin-aurora-glass"->Color(0xFF4F50C9);else->Color(0xFF8B5726)}
                        val activeInk=if(theme.id=="skin-mosaic-pro")Color(0xFF102616)else Color.White
                        val navSurface=when{nativeActive->Brush.verticalGradient(listOf(navSelected,navSelected.copy(alpha=.80f)));premiumNav&&surface.alpha<.10f->Brush.verticalGradient(listOf(Color.Transparent,Color.Transparent));else->Brush.verticalGradient(listOf(surface,surface))}
                        val navModifier=Modifier.fillMaxSize().then(if(appearance.shadow) Modifier.shadow(3.dp,itemShape) else Modifier)
                            .clip(itemShape).background(navSurface)
                            .border(if(focused)1.5.dp else appearance.outlineWidth.dp, if(focused)homeFocus(theme) else if(appearance.outline)borderColor else Color.Transparent,itemShape)
                            .padding(horizontal=2.dp)
                        val itemContent:@Composable ()->Unit={
                            val size = (if(tiny)14.dp else if(ivory)21.dp else 18.dp) * TopIconAppearancePrefs.scale(context,appearanceKey)
                            val iconModifier = Modifier.size(size).rotate(appearance.rotation.toFloat())
                                .then(if(appearance.ring) Modifier.border(1.dp,tint,androidx.compose.foundation.shape.CircleShape) else Modifier)
                            if (appearance.customGlyph.isNotBlank()) Text(appearance.customGlyph,color=tint.copy(alpha=tint.alpha*TopIconAppearancePrefs.styleAlpha(context,appearanceKey)),fontSize=size.value.sp)
                            else StyledTopIcon(
                                icon = icon,
                                contentDescription = label,
                                tint = if(nativeActive)activeInk else if (focused) homeFocus(theme) else tint,
                                style = appearance.iconStyle,
                                size = size,
                                rotation = appearance.rotation.toFloat(),
                                modifier = if (appearance.ring) Modifier.border(1.dp, tint, androidx.compose.foundation.shape.CircleShape) else Modifier
                            )
                            if(!tiny && appearance.labelVisible && !appearance.iconOnly) Text(appearance.customLabel.ifBlank{label},color=if(nativeActive)activeInk else homeInk(theme),fontSize=if(compact) 10.sp else 14.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                        }
                        if(ivory)Column(navModifier.testTag("premium-home-ivory-nav-icon"),horizontalAlignment=Alignment.CenterHorizontally,
                            verticalArrangement=Arrangement.spacedBy(2.dp,Alignment.CenterVertically)){itemContent()}
                        else Row(navModifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp,Alignment.CenterHorizontally)){itemContent()}
                    }
                }
            }
            }
        }
        if(includeStatus && theme.id != "skin-obsidian-cinema") CompactStatusStrip(ui,compact=compact,narrow=compact,ultraCompact=tiny)
    }
}

/** Separate reference header: no Mosaic menu cards or divider in either art theme. */
@Composable
private fun ReferenceArtHeader(ui: UiCtx, theme: AppTheme, compact: Boolean, narrow: Boolean, tiny: Boolean, onEdit: () -> Unit, onNavigate: (String) -> Unit) {
    val gold = theme.isParchmentTheme()
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().height(if (tiny) 42.dp else if (compact) 54.dp else 70.dp).focusGroup(),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (tiny) 2.dp else 8.dp)) {
        if (!tiny) FocusBox(Modifier.width(if (compact) 150.dp else 218.dp).fillMaxHeight(), RoundedCornerShape(6.dp), bareSurface = true, showFocusBorder = false,
            onClick = { onNavigate("home") }, onLongClick = onEdit) { focused ->
            Column(Modifier.fillMaxSize().padding(horizontal = 4.dp), verticalArrangement = Arrangement.Center) {
                Text("HAYALOS", color = if (focused) homeFocus(theme) else homeInk(theme), fontFamily = artTitleFont(theme), fontSize = if (compact) 28.sp else 38.sp, letterSpacing = 1.sp, maxLines = 1)
                Text(if (gold) "HAYALİNİZ BURADA HAYAT BULUR" else "HAYAL  •  İZLE  •  YAŞA", color = homeMuted(theme), fontSize = if (compact) 5.5.sp else 7.sp, letterSpacing = 1.sp, maxLines = 1)
                ReferenceArtUnderline(theme, Modifier.width(if (compact) 104.dp else 145.dp).height(6.dp))
            }
        }
        if (!gold && !tiny) {
            listOf("Ana" to "home","Filmler" to "movies","Diziler" to "series","Kanallar" to "channels","Uygulamalar" to "apps").forEach { (title,target) ->
                FocusBox(Modifier.weight(1f).height(35.dp), RoundedCornerShape(5.dp), bareSurface = true, showFocusBorder = false,
                    onClick = { if(target == "apps") ui.goApps("Tümü") else onNavigate(target) }, onLongClick = onEdit) { focused ->
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, color = if(focused) homeFocus(theme) else homeInk(theme), fontSize = if(compact) 9.sp else 13.sp, maxLines = 1)
                        if (focused) ReferenceArtUnderline(theme, Modifier.fillMaxWidth(.76f).height(5.dp))
                    }
                }
            }
        } else Spacer(Modifier.weight(1f))
        FocusBox(Modifier.width(if(tiny)32.dp else 65.dp).height(30.dp),RoundedCornerShape(7.dp),onClick={ui.go("recent")}) { focused -> Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center){Icon(Icons.Rounded.Apps,"Açık uygulamalar",tint=homeInk(theme),modifier=Modifier.size(16.dp));if(!tiny)Text("Açıklar",color=homeInk(theme),fontSize=9.sp)} }
        if (TopNavButtonPrefs.visible(context,"search")) FocusBox(Modifier.width(if (gold && !tiny) 138.dp else 27.dp).height(27.dp), RoundedCornerShape(50),
            bareSurface=true, onClick={ui.go("search")},onLongClick=onEdit) { focused ->
            Row(Modifier.fillMaxSize().then(if(gold) Modifier.clip(RoundedCornerShape(50)).background(hayalSurfaceBrush(theme,focused)).border(1.dp,hayalOutline(theme,focused),RoundedCornerShape(50)) else Modifier).padding(horizontal=4.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Search,"Ara",tint=homeInk(theme),modifier=Modifier.size(16.dp))
                if(gold && !tiny) Text("Film, dizi, kanal ara…",color=homeMuted(theme),fontSize=8.sp,maxLines=1)
            }
        }
        CompactStatusStrip(ui, compact = true, narrow = true, ultraCompact = tiny || !gold)
        if (tiny) FocusBox(Modifier.size(27.dp), RoundedCornerShape(50), onClick={ui.go("settings")},onLongClick=onEdit) { _ ->
            Box(Modifier.fillMaxSize(), contentAlignment=Alignment.Center) { Icon(Icons.Rounded.Settings,"Ayarlar",tint=homeInk(theme),modifier=Modifier.size(16.dp)) }
        }
    }
}

/** Art navigation is opt-in; old nine themes and playback paths are unchanged. */
@Composable
private fun ArtReferenceSidebar(ui: UiCtx, theme: AppTheme, modifier: Modifier = Modifier, active: String = "home", showWidgets: Boolean = false, onMenuEdit: (() -> Unit)? = null, onNavigate: ((String) -> Unit)? = null) {
    val gold = theme.isParchmentTheme()
    val context = LocalContext.current
    val shape = RoundedCornerShape(9.dp)
    var widgetDetail by remember { mutableStateOf("") }
    data class Entry(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val referenceIndex: Int)
    val entries = if (gold) listOf(
        Entry("home","ANA",Icons.Rounded.Home,0), Entry("haytv","CANLI TV",Icons.Rounded.LiveTv,1),
        Entry("apps","Uygulamalar",Icons.Rounded.ShoppingBag,2), Entry("games","OYUN",Icons.Rounded.SportsEsports,3),
        Entry("settings","Ayarlar",Icons.Rounded.Settings,4), Entry("search","Ara",Icons.Rounded.Search,5),
        Entry("haybook","HayBook",Icons.Rounded.MenuBook,-1), Entry("haycast","HayCast",Icons.Rounded.Tv,-1)
    ) else listOf(
        Entry("home","Ana",Icons.Rounded.Home,0), Entry("movies","Filmler",Icons.Rounded.Movie,1),
        Entry("series","Diziler",Icons.Rounded.VideoLibrary,2), Entry("channels","Kanallar",Icons.Rounded.LiveTv,3),
        Entry("apps","Uygulamalar",Icons.Rounded.Apps,4), Entry("settings","Ayarlar",Icons.Rounded.Settings,5),
        Entry("haybook","HayBook",Icons.Rounded.MenuBook,-1), Entry("haycast","HayCast",Icons.Rounded.Tv,-1),
        Entry("search","Ara",Icons.Rounded.Search,-1)
    )
    Column(modifier.focusGroup().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (gold) Column(Modifier.fillMaxWidth().height(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HayalBrandMark(Modifier.size(36.dp))
            ReferenceArtUnderline(theme, Modifier.fillMaxWidth(.85f).height(5.dp))
        } else Spacer(Modifier.height(72.dp))
        Column(Modifier.fillMaxWidth().then(if(gold) Modifier.clip(shape).background(hayalSurfaceBrush(theme)).border(1.dp, homeCardOutline(theme), shape).artFrame(theme).padding(4.dp) else Modifier),
            verticalArrangement = Arrangement.spacedBy(if(gold) 2.dp else 4.dp), horizontalAlignment=Alignment.CenterHorizontally) {
            entries.forEach { entry ->
                val pref = when(entry.route) { "haytv" -> "tv"; "home","haybook","haycast","search" -> entry.route; else -> null }
                if(!HayalSections.pageEnabled(context,entry.route)|| (entry.route in setOf("movies","series","channels")&&!HayalSections.enabled(context,"player")))return@forEach
                if(pref != null && !TopNavButtonPrefs.visible(context,pref)) return@forEach
                val selected = entry.route == active
                FocusBox(Modifier.fillMaxWidth().height(if(gold) 31.dp else 29.dp), RoundedCornerShape(50), bareSurface=true, showFocusBorder=false, onLongClick=onMenuEdit,
                    onClick={
                        when(entry.route) {
                            "apps" -> ui.goApps("Tümü")
                            "games" -> ui.goApps("Oyun")
                            "movies","series","channels" -> if(onNavigate != null) onNavigate(entry.route) else if(entry.route=="channels") ui.go("haytv") else ui.go("home")
                            else -> ui.go(entry.route)
                        }
                    }) { focused ->
                    Row(Modifier.fillMaxSize().clip(RoundedCornerShape(50)).then(if(gold && (focused || selected)) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFFB17B32),Color(0xFFF1CB7B),Color(0xFFE6BA67)))).artFrame(theme,true) else if(!gold && focused) Modifier.background(Color(0xFF739BAB).copy(alpha=.18f)) else Modifier).padding(horizontal=3.dp),
                        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=if(gold) Arrangement.spacedBy(4.dp) else Arrangement.Center) {
                        val brand = when(entry.route) { "home" -> R.drawable.ic_hayalos_logo; "haytv" -> R.drawable.ic_hayplayer; "haybook" -> R.drawable.ic_haybook; "haycast" -> R.drawable.ic_haycast; "apps" -> R.drawable.ic_hayapps; else -> 0 }
                        if(brand!=0) Icon(androidx.compose.ui.res.painterResource(brand),entry.label,tint=Color.Unspecified,modifier=Modifier.size(27.dp))
                        else if(entry.referenceIndex>=0) ReferenceArtNavIcon(theme,entry.referenceIndex,Modifier.size(if(gold) 27.dp else 28.dp),selected||focused)
                        else Icon(entry.icon,entry.label,tint=homeInk(theme),modifier=Modifier.size(19.dp))
                        if(gold) Text(entry.label,color=homeInk(theme),fontFamily=artTitleFont(theme),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if(gold && active=="home" && showWidgets) {
            Column(Modifier.fillMaxWidth().clip(shape).background(hayalSurfaceBrush(theme)).artFrame(theme).padding(4.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                if(ui.cfg.wWeather.value) {
                    Text("Hava Durumu",color=homeInk(theme),fontFamily=artTitleFont(theme),fontSize=9.sp)
                    CompactFiveDayWeatherStrip(ui,91.dp,onClick={widgetDetail="weather"})
                }
                val profilePrefs=context.getSharedPreferences("hayalos_profile",0)
                ProfileAvatarButton(profilePrefs.getString("image",null),profilePrefs.getString("name","Profilim")?:"Profilim",32.dp,0){ui.go("settings")}
            }
        }
    }
    if(widgetDetail.isNotBlank()) {
        Dialog(onDismissRequest={widgetDetail=""}) {
            HayalDialogFocusGuard("studio_widget_${widgetDetail}")
            CompositionLocalProvider(LocalFocusSection provides "studio_widget_${widgetDetail}") {
                Column(Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(14.dp)).background(hayalSurfaceBrush(theme)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    GlassButton("Kapat",Icons.Rounded.Close, focusKey = "studio_widget_close") { widgetDetail="" }
                    StudioWidget(widgetDetail,ui,Modifier.weight(1f).fillMaxWidth(),fullDetail=true)
                }
            }
        }
    }
}

@Composable
private fun ArtHomeDock(ui: UiCtx, theme: AppTheme, dockHeight: androidx.compose.ui.unit.Dp) {
    val shape = RoundedCornerShape(if (theme.isParchmentTheme()) 9.dp else 12.dp)
    Column(Modifier.fillMaxWidth().clip(shape).then(if (theme.isParchmentTheme()) Modifier.background(hayalSurfaceBrush(theme)).artFrame(theme) else Modifier).padding(4.dp)) {
        FocusBox(Modifier.fillMaxWidth().height(24.dp), RoundedCornerShape(5.dp), bareSurface = true, onClick = { ui.goApps("Tümü") }) { focused ->
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Uygulamalar", color = if (focused) homeFocus(theme) else homeInk(theme), fontFamily = artTitleFont(theme), fontSize = 15.sp)
                Spacer(Modifier.weight(1f))
                Text("Tümü →", color = homeMuted(theme), fontSize = 8.sp)
            }
        }
        DockBar(ui, Modifier.fillMaxWidth().height(dockHeight), size = 30.dp, angledTiles = false)
    }
}

/** Shared navigation for the main launcher destinations; HayPlayer remains immersive. */
@Composable
internal fun HayalCenterShell(ui: UiCtx, active: String, content: @Composable () -> Unit) {
    val theme = LocalTheme.current
    val context = LocalContext.current
    val scaleSpec = LocalDisplayScale.current
    LaunchedEffect(active) { HayalFocusHub.rememberItem("top_nav", active) }
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackgroundBrush(theme))) {
        val tiny = maxWidth < 500.dp
        val compact = maxWidth < 900.dp
        val padH = if (tiny) 4.dp else if (compact) 8.dp else (scaleSpec.safeHorizontalPaddingDp / 2).coerceIn(8, 24).dp
        val padV = if (tiny || compact) 4.dp else (scaleSpec.safeVerticalPaddingDp / 4).coerceIn(4, 12).dp
        val showArtSidebar = theme.isArtReferenceTheme() && maxWidth > maxHeight && maxWidth >= 640.dp
        if (theme.isArtReferenceTheme() || theme.isSignatureTheme()) UnifiedHomeBackdrop(theme)
        Row(Modifier.fillMaxSize()) {
        if (showArtSidebar) ArtReferenceSidebar(ui, theme, Modifier.width(if (theme.isParchmentTheme()) 112.dp else 42.dp).fillMaxHeight().padding(5.dp), active)
        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = padH, vertical = padV), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (theme.isSignatureTheme()) SignatureHomeHeader(ui,theme,compact,tiny,onEdit={ui.go("settings")},active=active)
            else if (theme.isArtReferenceTheme()) ReferenceArtHeader(ui, theme, compact, compact, tiny, onEdit = { ui.go("settings") }, onNavigate = { ui.go("home") })
            else Row(Modifier.fillMaxWidth().height(if (tiny) 38.dp else 48.dp).clip(RoundedCornerShape(10.dp))
                .background(hayalSurfaceBrush(theme)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp))
                .padding(horizontal = 5.dp).focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!tiny) Text(if (theme.isArtReferenceTheme()) "HAYALOS" else "HayalOS", color = homeInk(theme), fontSize = if (compact) 16.sp else 22.sp, fontFamily = artTitleFont(theme), fontWeight = if (theme.isArtReferenceTheme()) FontWeight.Normal else FontWeight.Black, maxLines = 1)
                if (TopNavButtonPrefs.visible(context, "home")) HayalTopNavItem("ANA", Icons.Rounded.Home, selected = false, compact = compact, ultraCompact = tiny, modifier = Modifier.weight(1f)) { ui.go("home") }
                if (HayalSections.enabled(context,"player")&&TopNavButtonPrefs.visible(context, "tv")) HayalTopNavItem("HayPlayer", Icons.Rounded.PlayArrow, compact = compact, ultraCompact = tiny, modifier = Modifier.weight(1f)) { ui.go("haytv") }
                if (HayalSections.enabled(context,"book")&&TopNavButtonPrefs.visible(context, "haybook")) HayalTopNavItem("HayBook", Icons.Rounded.MenuBook, selected = active == "haybook", compact = compact, ultraCompact = tiny, modifier = Modifier.weight(1f)) { ui.go("haybook") }
                if (HayalSections.enabled(context,"cast")&&TopNavButtonPrefs.visible(context, "haycast")) HayalTopNavItem("HayCast", Icons.Rounded.Tv, selected = active == "haycast", compact = compact, ultraCompact = tiny, modifier = Modifier.weight(1f)) { ui.go("haycast") }
                HayalTopNavItem("AÇIKLAR", Icons.Rounded.Apps, compact=compact, ultraCompact=tiny, modifier=Modifier.weight(.8f)) { ui.go("recent") }
                if (TopNavButtonPrefs.visible(context, "search")) HayalTopNavItem("ARA", Icons.Rounded.Search, selected = active == "search", compact = compact, ultraCompact = tiny, modifier = Modifier.weight(.7f)) { ui.go("search") }
                if (!tiny) CompactStatusStrip(ui, compact = compact, narrow = compact, ultraCompact = false)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                androidx.compose.runtime.CompositionLocalProvider(LocalFocusSection provides active) {
                    content()
                }
            }
        }
    }
    }
}

package com.hayalos.launcher

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hayalos.launcher.service.HayalRemoteAccessibilityService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// Bump only when the first-run flow changes materially. Existing launcher data stays intact.
internal const val HAYAL_SETUP_VERSION = 4
internal fun isHayalSetupComplete(prefs: android.content.SharedPreferences): Boolean =
    prefs.getBoolean("permission_setup_completed", false) &&
        prefs.getInt("setup_completed_version", 0) >= 3

private data class SetupPalette(
    val background: Color, val surface: Color, val raised: Color, val ink: Color,
    val muted: Color, val accent: Color, val accentInk: Color, val success: Color
)
private val DefaultSetupPalette = SetupPalette(
    Color(0xFF0C1521), Color(0xFF152538), Color(0xFF31465C), Color(0xFFF3F7FC),
    Color(0xFFC5D4E3), Color(0xFFE7C58E), Color(0xFF18150F), Color(0xFF9FD9AC)
)
private fun setupPalette(theme: AppTheme): SetupPalette = when (theme.id) {
    "skin-mosaic-pro" -> SetupPalette(Color(0xFF071C19), Color(0xFF102D27), Color(0xFF1C4138), Color(0xFFF1F8F5), Color(0xFFBED8CF), Color(0xFF82D9B6), Color(0xFF0B251D), Color(0xFFA5E8B8))
    "skin-ivory-lounge" -> SetupPalette(Color(0xFFF5EDE3), Color(0xFFFFFBF5), Color(0xFFEDE1D5), Color(0xFF33241E), Color(0xFF68564E), Color(0xFF87394E), Color.White, Color(0xFF206840))
    "skin-nova-command" -> DefaultSetupPalette
    else -> DefaultSetupPalette.copy(accent = androidx.compose.ui.graphics.lerp(theme.hues.a, Color.White, .55f))
}
private val LocalSetupPalette = staticCompositionLocalOf { DefaultSetupPalette }
private val SetupGold: Color
    @Composable get() = LocalSetupPalette.current.accent

@Composable
private fun SetupStepRail(current: Int, reviewed: Int, modifier: Modifier = Modifier) {
    val palette = LocalSetupPalette.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        setupChapters.forEachIndexed { index, item ->
            val active = index == current
            val complete = index < reviewed
            val fill = if (active) palette.accent else palette.raised
            val ink = if (active) palette.accentInk else if (complete) palette.success else palette.muted
            Column(Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(fill)
                .border(1.dp, if (active || complete) ink.copy(alpha = .55f) else palette.muted.copy(alpha = .18f), RoundedCornerShape(9.dp))
                .padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (complete && !active) Icons.Rounded.CheckCircle else item.icon,
                    contentDescription = item.label + if (active) " • Şu an" else if (complete) " • Gözden geçirildi" else " • Bekliyor",
                    tint = ink, modifier = Modifier.size(18.dp))
                Text("${index + 1}", color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
private data class SetupChapter(
    val label: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val mood: HayalMascotMood
)
private val setupChapters = listOf(
    SetupChapter("Hoş geldiniz", "HayalOS'a hoş geldiniz", "Birkaç adımda cihazınızı hazırlayın. Tema, kumanda ve modüler bileşenler tamamen sizin kontrolünüzde.", Icons.Rounded.Home, HayalMascotMood.GREET),
    SetupChapter("Cihaz tanıma", "Donanım ve sistem profili", "Ekran boyutu, bellek, işlemci mimarisi ve boş depolama alanı otomatik algılanır.", Icons.Rounded.Memory, HayalMascotMood.HARDWARE),
    SetupChapter("Tema seçimi", "Görünümünüzü belirleyin", "Tema ile renkler, kartlar ve desteklenen ekranların yerleşimi değişir; içerikleriniz korunur.", Icons.Rounded.Palette, HayalMascotMood.THEME),
    SetupChapter("Kontrol", "Kumanda ve giriş yöntemi", "TV kumandası, dokunmatik ekran, fare veya gamepad ile en rahat kullanım düzenini seçin.", Icons.Rounded.SettingsRemote, HayalMascotMood.REMOTE),
    SetupChapter("İsteğe bağlı izinler", "Özelliklerinizi hazırlayın", "Her kartta iznin amacı, mevcut durumu ve Android'de nasıl açılacağı açıklanır. Yalnızca kullanacağınız işlevler için izin verin.", Icons.Rounded.Security, HayalMascotMood.SHIELD),
    SetupChapter("Bildirim izni", "Gelişmelerden haberdar olun", "HayalOS bildirimleri ve diğer uygulamaların bildirim erişimi birbirinden ayrı izinlerdir.", Icons.Rounded.Notifications, HayalMascotMood.NOTIFY),
    SetupChapter("Bileşen seçimi", "Modüler bileşenler", "Temel APK küçük tutulur. Ses tanıma ve PDF hazırdır; çeviri ve OCR bileşenlerini ihtiyacınız varsa seçin.", Icons.Rounded.Extension, HayalMascotMood.MODULES),
    SetupChapter("İndirme", "Bileşen kurulum merkezi", "Seçilen imzalı bileşenler sırayla indirilir, SHA-256 ve imza doğrulamasından geçip Android onayına gönderilir.", Icons.Rounded.CloudDownload, HayalMascotMood.DOWNLOAD),
    SetupChapter("Launcher ayarı", "HayalOS ile başlayın", "Desteklenen cihazlarda Home tuşu HayalOS'u açar. Android'in varsayılan ana ekran seçimini kendiniz onaylayın.", Icons.Rounded.Home, HayalMascotMood.HOME),
    SetupChapter("Tamamlandı", "HayalOS hazır", "Kurulum tercihlerinizi gözden geçirin. Kapalı izinler zorla etkinleştirilmez; daha sonra Ayarlar bölümünden değiştirilebilir.", Icons.Rounded.CheckCircle, HayalMascotMood.CELEBRATE)
)

private fun setupSystem(ctx: Context, action: String, packageUri: Boolean = false) {
    openSystemSettingsSafe(
        context = ctx,
        primaryAction = action,
        packageUri = packageUri,
        helpOnFailure = "Bu cihazda ilgili sistem ekranı bulunamadı. Cihaz ayarlarından manuel kontrol edin."
    )
}

/** Layout and palette preview; no media requests or permission side effects. */
@Composable
internal fun SetupHomePreview(theme: AppTheme, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(9.dp))) {
        UnifiedHomeBackdrop(theme)
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val p = homePalette(theme)
            fun tile(x: Float, y: Float, width: Float, height: Float, color: Color) {
                drawRoundRect(color, Offset(x*w,y*h), androidx.compose.ui.geometry.Size(width*w,height*h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(h*.018f))
            }
            // Draw a schematic of each approved screen structure, not a static screenshot.
            when (theme.id) {
                "skin-eclipse-orbit" -> {
                    tile(.027f,.11f,.67f,.49f,p[2]);tile(.71f,.11f,.263f,.31f,p[1]);tile(.71f,.44f,.263f,.16f,p[3])
                    repeat(7){i->tile(.027f+i*.137f,.63f,.128f,.22f,p[(i+2)%p.size])};tile(.027f,.90f,.946f,.078f,homePanel(theme));return@Canvas
                }
                "skin-terra-atelier" -> {
                    tile(.024f,.12f,.059f,.76f,p[1]);tile(.092f,.12f,.285f,.43f,p[2]);tile(.092f,.57f,.285f,.31f,p[1])
                    tile(.385f,.11f,.592f,.428f,p[3]);repeat(4){i->tile(.385f+i*.149f,.56f,.14f,.31f,p[(i+3)%p.size])};tile(.092f,.90f,.885f,.078f,homePanel(theme));return@Canvas
                }
                "skin-gold-aurora" -> {
                    tile(.095f,.092f,.81f,.083f,p[1]);tile(.035f,.23f,.41f,.25f,p[2])
                    repeat(5){i->tile(.464f+i*.102f,.239f,.096f,.242f,p[(i+1)%p.size])}
                    repeat(4){i->tile(.030f+i*.239f,.515f,.225f,.117f,p[(i+2)%p.size])}
                    repeat(9){i->tile(.03f+i*.105f,.71f,.095f,.115f,p[i%p.size])}
                    tile(.01f,.89f,.98f,.095f,homePanel(theme));return@Canvas
                }
                "skin-sky-cloud","skin-neon-circuit","skin-grand-theater" -> {
                    val l=PremiumHomeLayout.forWindow(theme.id,1280f,720f)
                    val metrics=l.htmlMetrics()
                    val rows=metrics.rows
                    var y=78f/720f
                    val total=rows.sum()+metrics.gap*(rows.size-1)
                    rows.forEachIndexed{i,px->
                        val rowHeight=(px.toFloat()/total)*.865f
                        val isHero=when(l){PremiumHomeLayout.NEON->i==1;else->i==0}
                        if(isHero||i==rows.lastIndex)tile(.027f,y,.946f,rowHeight,p[2])
                        else repeat(7){j->tile(.027f+j*.135f,y,.127f,rowHeight,p[(j+2)%p.size])}
                        y+=rowHeight+(metrics.gap.toFloat()/total)*.865f
                    }
                    return@Canvas
                }
                "skin-nova-command" -> {
                    tile(.02f,.04f,.13f,.92f,homePanel(theme))
                    repeat(8) { i -> tile(.04f,.10f+i*.10f,.09f,.06f,p[i]) }
                    tile(.17f,.04f,.62f,.10f,homePanel(theme))
                    tile(.17f,.17f,.62f,.31f,theme.hues.b)
                    repeat(3) { row -> repeat(5) { i ->
                        tile(.17f+i*.125f,.53f+row*.145f,.116f,.11f,p[(i+row)%p.size])
                    } }
                    tile(.81f,.04f,.17f,.92f,homePanel(theme))
                    repeat(8) { i -> tile(.84f,.09f+i*.105f,.11f,.075f,p[i]) }
                    return@Canvas
                }
                "skin-mosaic-pro" -> {
                    tile(.02f,.04f,.96f,.105f,homePanel(theme))
                    tile(.02f,.17f,.45f,.36f,theme.hues.b)
                    tile(.49f,.17f,.24f,.17f,p[1])
                    tile(.75f,.17f,.23f,.17f,p[2])
                    tile(.49f,.36f,.49f,.17f,p[3])
                    repeat(2) { row -> repeat(6) { i ->
                        tile(.02f+i*.16f,.56f+row*.15f,.15f,.12f,p[(i+row)%p.size])
                    } }
                    repeat(9) { i -> tile(.02f+i*.107f,.89f,.099f,.075f,p[i]) }
                    return@Canvas
                }
                "skin-web-aurora-experience" -> {
                    tile(.02f,.03f,.96f,.09f,homePanel(theme))
                    tile(.02f,.14f,.96f,.28f,theme.hues.b)
                    repeat(6) { i -> tile(.02f+i*.16f,.45f,.15f,.15f,p[i]) }
                    repeat(2) { row -> repeat(5) { i -> tile(.02f+i*.195f,.64f+row*.17f,.18f,.145f,p[(i+row)%p.size]) } }
                    return@Canvas
                }
                "skin-web-signature-studio" -> {
                    tile(.02f,.03f,.17f,.94f,homePanel(theme))
                    repeat(5) { i -> tile(.04f,.11f+i*.13f,.13f,.09f,p[i]) }
                    tile(.21f,.03f,.77f,.51f,theme.hues.b)
                    repeat(5) { i -> tile(.21f+i*.155f,.58f,.145f,.18f,p[i]) }
                    repeat(7) { i -> tile(.21f+i*.11f,.82f,.10f,.13f,p[i]) }
                    return@Canvas
                }
                "skin-aurora-tv" -> {
                    tile(.02f,.03f,.96f,.09f,homePanel(theme))
                    tile(.10f,.14f,.80f,.08f,theme.hues.a.copy(alpha=.45f))
                    tile(.02f,.25f,.40f,.31f,homePanel(theme))
                    repeat(5) { i -> tile(.44f+i*.108f,.25f,.10f,.31f,p[i]) }
                    repeat(4) { i -> tile(.02f+i*.243f,.60f,.23f,.12f,p[i+1]) }
                    repeat(8) { i -> tile(.02f+i*.12f,.76f,.108f,.10f,p[i]) }
                    tile(.02f,.89f,.96f,.09f,homePanel(theme))
                    return@Canvas
                }
                "skin-gold-vista" -> {
                    tile(.02f,.03f,.96f,.09f,homePanel(theme))
                    repeat(3) { row -> repeat(5) { i -> tile(.02f+i*.146f,.18f+row*.18f,.137f,.14f,p[(i+row)%p.size]) } }
                    tile(.77f,.19f,.21f,.50f,theme.hues.a.copy(alpha=.36f))
                    repeat(8) { i -> tile(.02f+i*.12f,.76f,.108f,.10f,p[i]) }
                    tile(.02f,.89f,.96f,.09f,homePanel(theme))
                    return@Canvas
                }
                "skin-ivory-lounge" -> {
                    tile(.02f,.04f,.96f,.105f,homePanel(theme))
                    repeat(3) { row ->
                        tile(.02f,.18f+row*.26f,.45f,.24f,homePanel(theme))
                        repeat(4) { i -> tile(.04f+i*.105f,.24f+row*.26f,.095f,.14f,p[(i+row)%p.size]) }
                    }
                    tile(.49f,.18f,.49f,.38f,theme.hues.b)
                    tile(.49f,.59f,.49f,.37f,homePanel(theme))
                    repeat(2) { row -> repeat(4) { i ->
                        tile(.51f+i*.115f,.63f+row*.15f,.105f,.12f,p[(i+row*4)%p.size])
                    } }
                    return@Canvas
                }
            }
            if (theme.isArtReferenceTheme()) {
                val gold = theme.isParchmentTheme()
                val side = if (gold) .12f else .045f
                val left = side + .025f
                if (gold) tile(.015f,.035f,side,.925f,homePanel(theme))
                repeat(7) { i -> tile(.023f,.12f+i*.10f,side-.017f,.055f,if (i==0) theme.hues.a.copy(alpha=.6f) else theme.panelFill) }
                tile(left,.035f,.96f-left,.09f,homePanel(theme))
                tile(left,.15f,.71f-left,.29f,theme.hues.b)
                tile(.73f,.15f,.23f,.29f,homePanel(theme))
                repeat(3) { i -> tile(.75f,.165f+i*.09f,.19f,.07f,p[i].copy(alpha=.65f)) }
                repeat(3) { row ->
                    val y=.48f+row*.14f
                    val contentLeft=if(gold) left else left+.09f
                    tile(left,y,if(gold) .12f else .075f,.025f,theme.hues.a.copy(alpha=.65f))
                    repeat(6) { i -> tile(contentLeft+i*(.96f-contentLeft)/6f,y+.045f,(.96f-contentLeft)/6f-.008f,.082f,p[(i+row)%p.size].copy(alpha=.72f)) }
                }
                repeat(8) { i -> tile(left+i*(.96f-left)/8f,.91f,(.96f-left)/8f-.008f,.06f,p[i].copy(alpha=.75f)) }
                return@Canvas
            }
            tile(.025f,.035f,.95f,.12f,homePanel(theme))
            repeat(10) { i -> tile(.04f+i*.092f,.07f,.064f,.048f,p[i].copy(alpha=.85f)) }
            tile(.025f,.18f,.465f,.28f,theme.hues.b)
            repeat(4) { i -> tile(.505f+(i%2)*.235f,.18f+(i/2)*.145f,.225f,.13f,homePanel(theme)) }
            repeat(3) { row ->
                val y = .49f+row*.13f
                tile(.025f,y,.045f,.115f,p[row])
                repeat(10) { i -> tile(.08f+i*.089f,y,.083f,.028f,p[i]) }
                repeat(6) { i -> tile(.08f+i*.148f,y+.037f,.137f,.078f,homePanel(theme)) }
            }
            repeat(10) { i -> tile(.025f+i*.095f,.90f,.089f,.075f,p[i]) }
        }
    }
}

@Composable
private fun SetupThemePicker(ui: UiCtx) {
    val row = androidx.compose.foundation.lazy.rememberLazyListState(
        initialFirstVisibleItemIndex = ui.cfg.theme.intValue.coerceIn(0, Themes.lastIndex)
    )
    LazyRow(state = row, horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(3.dp)) {
        itemsIndexed(Themes, key = { _, theme -> theme.id }) { index, theme ->
            val selected = ui.cfg.theme.intValue == index
            val chosen = selected
            FocusBox(Modifier.width(222.dp).height(164.dp).testTag("hayal-theme-" + theme.id).semantics { this.selected = chosen }, RoundedCornerShape(16.dp), selected = selected,
                onClick = { ui.cfg.setInt("theme", ui.cfg.theme, index) }) { focused ->
                Column(
                    Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(theme.panelFill, theme.hues.a.copy(alpha = .5f), theme.hues.b.copy(alpha = .6f))))
                        .border(if (selected || focused) 2.dp else 1.dp, if (selected || focused) theme.hues.c else Color.White.copy(alpha = .18f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    SetupHomePreview(theme, Modifier.fillMaxWidth().height(96.dp))
                    Column {
                        Text(theme.title, color = homeInk(theme), fontSize = 13.sp, fontFamily = artTitleFont(theme), fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(if (selected) "SEÇİLİ" else theme.tagline, color = homeMuted(theme), fontSize = 10.sp, maxLines = 2)
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeInstallPage(ui: UiCtx, onBack: () -> Unit) {
    CompositionLocalProvider(LocalFocusSection provides "theme_gallery") {
    Column(Modifier.fillMaxSize().background(homeBackgroundBrush(LocalTheme.current)).padding(18.dp).verticalScroll(rememberHayalScrollState("theme_gallery_scroll")),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        PageHeader("Tema galerisi", "${Themes.size} tema • farklı renkler ve ekran yerleşimleri. İzinler ve kurulum korunur.", onBack)
        SetupThemePicker(ui)
        GlassButton("Tamam", Icons.Rounded.CheckCircle, onClick = onBack)
    }
    }
}

@Composable
internal fun HayalBrandMark(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_hayalos_logo),
        contentDescription = "HayalOS",
        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF101A24))
    )
}

@Composable
private fun SetupHero(
    chapter: SetupChapter,
    step: Int,
    accent: Color,
    downloadProgress: Float,
    modifier: Modifier,
    compact: Boolean,
    reduceMotion: Boolean
) {
    val palette = LocalSetupPalette.current
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier.clip(shape)
            .background(Brush.radialGradient(listOf(palette.raised, palette.surface, palette.background)))
            .border(1.dp, Brush.linearGradient(listOf(palette.muted, palette.accent, palette.raised)), shape),
        contentAlignment = Alignment.Center
    ) {
        if (compact) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) {
                    HayalSetupMascot(
                        mood = chapter.mood,
                        accent = accent,
                        secondary = SetupGold,
                        downloadProgress = downloadProgress,
                        reduceMotion = reduceMotion
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("ADIM ${step + 1} / ${setupChapters.size}", color = SetupGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(chapter.label, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(chapter.description, color = palette.muted, fontSize = 11.sp, maxLines = 3)
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                    HayalSetupMascot(
                        mood = chapter.mood,
                        accent = accent,
                        secondary = SetupGold,
                        downloadProgress = downloadProgress,
                        reduceMotion = reduceMotion
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HayalBrandMark(Modifier.size(28.dp))
                    Text("ADIM ${step + 1} / ${setupChapters.size}", color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                }
                Text(chapter.label, color = palette.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(chapter.description, color = palette.muted, fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun SetupSection(title: String, subtitle: String) {
    val palette = LocalSetupPalette.current
    Column(Modifier.fillMaxWidth().padding(top = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = SetupGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun SetupAction(text: String, icon: ImageVector, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    val palette = LocalSetupPalette.current
    val shape = RoundedCornerShape(12.dp)
    FocusBox(modifier.heightIn(min = 44.dp), shape, onClick = onClick) { focused ->
        Row(Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(
            if (primary) listOf(palette.accent, palette.accent)
            else listOf(palette.raised, palette.surface)))
            .border(if (focused) 3.dp else 1.dp, if (focused) palette.ink else palette.accent.copy(.55f), shape).padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)) {
            val ink = if (primary) palette.accentInk else palette.ink
            Icon(icon, null, tint = if (primary) ink else SetupGold, modifier = Modifier.size(19.dp))
            Text(text, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SetupStatus(
    title: String,
    description: String,
    status: String,
    directions: String,
    icon: ImageVector,
    action: String,
    feature: String = "HayalOS",
    privacy: String = "Yalnızca açıkça başlattığınız işlem sırasında kullanılır; izinsiz veri dışarı aktarılmaz.",
    required: Boolean = false,
    onOpenSettings: (() -> Unit)? = null,
    onLater: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val palette = LocalSetupPalette.current
    val granted = SetupFlowProgress.isReady(status, SystemAccessState.GRANTED.label)
    var deferred by rememberSaveable(title, status) { mutableStateOf(false) }
    val statusColor = if (granted) palette.success else palette.accent
    Column(Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(listOf(palette.raised, palette.surface)))
        .border(1.dp, statusColor.copy(alpha = .35f), shape).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(statusColor.copy(alpha = .11f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = statusColor, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(feature, color = palette.muted, fontSize = 11.sp)
                Text((if (deferred && !granted) "Ertelendi • " else "") + status + " • " + if (required) "Zorunlu" else "İsteğe bağlı", color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
        Text(description, color = palette.ink, fontSize = 12.sp, lineHeight = 18.sp)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(palette.background.copy(alpha = .46f)).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Gizlilik ve güvenlik", color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(privacy, color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
            Text("Nasıl açılır? $directions", color = palette.ink, fontSize = 11.sp, lineHeight = 16.sp)
        }
        if (deferred && !granted) Text("Daha sonra Ayarlar’dan yönetebilirsiniz.", color = palette.muted, fontSize = 11.sp)
        // Full-width primary action and a separate secondary row prevent narrow-screen clipping.
        SetupAction(action, icon, Modifier.fillMaxWidth(), primary = !granted, onClick = onClick)
        if (onOpenSettings != null || (onLater != null && !granted)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (onOpenSettings != null) SetupAction("Ayarları aç", Icons.Rounded.Settings, Modifier.weight(1f), onClick = onOpenSettings)
                if (onLater != null && !granted) SetupAction("Daha sonra", Icons.Rounded.Schedule, Modifier.weight(1f)) { deferred = true; onLater() }
            }
        }
    }
}

@Composable
fun HayalSetupPage(ui: UiCtx, onFinish: () -> Unit, onExit: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember(ctx) { ctx.getSharedPreferences("hayalos_permission_onboarding", Context.MODE_PRIVATE) }
    val completedInitially = remember { isHayalSetupComplete(prefs) }
    val lastStep = setupChapters.lastIndex
    var step by rememberSaveable { mutableIntStateOf(if (completedInitially) 0 else prefs.getInt("setup_step_v4", 0).coerceIn(0, lastStep)) }
    var reviewed by rememberSaveable { mutableIntStateOf(if (completedInitially) 0 else prefs.getInt("setup_reviewed_v4", step).coerceIn(0, setupChapters.size)) }
    var skipDialog by rememberSaveable { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var practice by rememberSaveable { mutableIntStateOf(-1) }
    val tv = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) || ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
    val fire = Build.MANUFACTURER.equals("Amazon",true) || Build.BRAND.equals("Amazon",true) || Build.DEVICE.startsWith("aft",true)
    val device = when { fire -> "Fire TV"; tv -> "Android TV / Google TV / TV Box"; ctx.resources.configuration.smallestScreenWidthDp >= 600 -> "Tablet"; else -> "Telefon" }
    val primaryAbi = remember { Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "Bilinmiyor" } }
    val hayBookCount = remember(ctx) { HayalComponentCatalog.hayBookEditionCount(ctx) }
    val freeStorage = remember(refresh) { HayalComponentCatalog.freeStorageBytes(ctx.cacheDir) }
    val am = remember(ctx) { ctx.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager }
    val lowRam = remember(am) { am?.isLowRamDevice == true }
    val systemReducedMotion = remember(ctx, lowRam, refresh) { lowRam || shouldReduceSetupMotion(ctx) }
    var setupAnimationEnabled by rememberSaveable { mutableStateOf(true) }
    val reduceMotion = !setupAnimationEnabled || !ui.cfg.anim.value || ui.cfg.lite.value || systemReducedMotion
    val ramClassMb = remember(am) { am?.memoryClass ?: 0 }
    var control by rememberSaveable { mutableStateOf(if (tv || fire) "Kumanda" else "Dokunmatik") }
    var selectedComponents by remember { mutableStateOf(HayalComponentCatalog.loadSelection(ctx)) }
    var completedComponents by remember(refresh) { mutableStateOf(HayalComponentCatalog.completedSet(ctx)) }
    var queueRunning by remember { mutableStateOf(false) }
    var queueActiveComponent by remember { mutableStateOf<HayalComponent?>(null) }
    var queueProgress by remember { mutableStateOf<ComponentDownloadProgress?>(null) }
    var queueError by remember { mutableStateOf("") }
    var queueJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var remoteComponents by remember { mutableStateOf<Map<HayalComponent, RemoteComponentInfo>>(emptyMap()) }
    var remoteLoading by remember { mutableStateOf(false) }
    var remoteFetched by remember { mutableStateOf(false) }
    var remoteFetchNonce by remember { mutableIntStateOf(0) }
    val wizardScope = rememberCoroutineScope()
    LaunchedEffect(step, remoteFetchNonce) {
        if ((step == 6 || step == 7) && (!remoteFetched || remoteFetchNonce > 0) && !remoteLoading) {
            remoteLoading = true
            try {
                remoteComponents = HayalComponentCatalog.fetchRemoteCatalog(ctx)
                remoteFetched = true
            } finally {
                remoteLoading = false
            }
        }
    }
    var showRestrictedHelp by remember { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh++
            }
        }
        owner.lifecycle.addObserver(observer); onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(step, reviewed) { if (!completedInitially) prefs.edit().putInt("setup_step_v4",step).putInt("setup_reviewed_v4",reviewed).apply() }
    fun finishSetup() {
        queueJob?.cancel()
        prefs.edit().putBoolean("permission_setup_completed",true).putBoolean("permission_center_seen",true)
            .putInt("setup_completed_version",HAYAL_SETUP_VERSION).putString("setup_device",device).putString("setup_control",control)
            .remove("setup_step_v2").remove("setup_step_v3").remove("setup_step_v4").remove("setup_reviewed_v4").apply()
        onFinish()
    }
    val single = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }
    val multiple = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        refresh++
        if (grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true || grants[Manifest.permission.ACCESS_FINE_LOCATION] == true)
            nearestCityFromLastLocation(ctx)?.let { ui.cfg.setInt("city",ui.cfg.city,it) }
    }
    fun ask(permission: String) { runCatching { single.launch(permission) }.onFailure { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) } }
    fun askMany(permissions: Array<String>) { runCatching { multiple.launch(permissions) }.onFailure { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) } }
    fun stateText(state: SystemAccessState) = state.label
    val nextFocus = remember { FocusRequester() }
    LaunchedEffect(step) {
        val epoch = HayalFocusHub.userNavigationEpoch()
        delay(120)
        if (!skipDialog && !showRestrictedHelp && HayalFocusHub.dialogStack.depth() == 0 && HayalFocusHub.userNavigationEpoch() == epoch) {
            nextFocus.safeRequest()
        }
    }
    BackHandler { if(step>0) step-- else if(completedInitially) onExit() else skipDialog=true }
    val report = remember(refresh) { evaluateSystemPermissions(ctx) }
    val theme = LocalTheme.current
    val palette = setupPalette(theme)
    CompositionLocalProvider(LocalFocusSection provides "hayal_setup_step_$step", LocalSetupPalette provides palette) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(palette.background, palette.surface)))) {
        val wide = maxWidth >= 680.dp
        val short = maxHeight < 400.dp
        Column(Modifier.fillMaxSize().padding(horizontal = if(wide) 18.dp else 10.dp, vertical = if(short) 6.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                HayalBrandMark(Modifier.size(34.dp))
                Column(Modifier.weight(1f)) {
                    Text("HAYALOS  /  KURULUM",color=SetupGold,fontSize=12.sp,fontWeight=FontWeight.Black,letterSpacing=1.4.sp)
                    Text(device+" • Android "+Build.VERSION.RELEASE,color=palette.muted,fontSize=11.sp,maxLines=1)
                }
                SetupAction("Daha sonra",Icons.Rounded.Close,Modifier.width(112.dp)){if(completedInitially)onExit() else skipDialog=true}
            }
            val progressPercent = SetupFlowProgress.percent(reviewed, setupChapters.size)
            val targetRatio = progressPercent / 100f
            val progressRatio by androidx.compose.animation.core.animateFloatAsState(
                targetValue = targetRatio,
                animationSpec = tween(durationMillis = if (reduceMotion) 0 else 280),
                label = "setup_progress"
            )
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(palette.raised)) {
                    Box(Modifier.fillMaxWidth(progressRatio).fillMaxHeight().clip(CircleShape).background(Brush.horizontalGradient(listOf(theme.hues.a, SetupGold))))
                }
                Text("Gözden geçirilen: $reviewed/${setupChapters.size} • %$progressPercent", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            if (wide && !short) SetupStepRail(step, reviewed)
            else Text("ADIM ${step + 1} / ${setupChapters.size} • ${setupChapters[step].label}", color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            AnimatedContent(targetState=step,modifier=Modifier.weight(1f).fillMaxWidth(),transitionSpec={
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val forward=targetState>initialState
                    (fadeIn(tween(220))+slideInHorizontally(tween(260)){if(forward)it/10 else -it/10}) togetherWith
                        (fadeOut(tween(160))+slideOutHorizontally(tween(200)){if(forward)-it/12 else it/12})
                }
            },label="premium-setup"){ active ->
                val chapter=setupChapters[active]
                val content: @Composable ()->Unit = {
                    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(palette.surface,palette.background)))
                        .border(1.dp,palette.muted.copy(alpha = .35f),RoundedCornerShape(16.dp)).verticalScroll(rememberHayalScrollState("hayal_setup_step_$active")).padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                        Text(chapter.title,color = palette.ink,fontSize=if(wide)24.sp else 20.sp,fontWeight=FontWeight.Bold)
                        Text(chapter.description,color = palette.muted,fontSize=12.sp,lineHeight=18.sp)
                        when(active){
                            0 -> {
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.raised).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    HayalBrandMark(Modifier.size(48.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("HayalOS Launcher ${BuildConfig.VERSION_NAME}", color = SetupGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("İmzalı ek bileşenler isteğe bağlıdır.\nhayalos.tech  •  info@hayalos.tech", color = palette.muted, fontSize = 11.sp)
                                    }
                                }
                                Text("• Tüm izinler isteğe bağlıdır ve dilediğiniz an Ayarlar'dan değiştirilebilir.\n• Kurulum sırasında kaldığınız yerden güvenle devam edebilirsiniz.\n• Düşük bellekli cihazlarda hafif animasyon modu otomatik devreye girer.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
                                SetupSection("Kurulum rotası", "Cihaz profili, seçtiğiniz tema, kumanda denemesi, izinler ve isteğe bağlı ek bileşenler.")
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    SetupAction("Sihirbaz animasyonu ${if (setupAnimationEnabled) "açık" else "kapalı"}", Icons.Rounded.Settings, Modifier.weight(1f)) {
                                        setupAnimationEnabled = !setupAnimationEnabled
                                    }
                                    Text(if (reduceMotion) "Hafif / hareketsiz görünüm" else "Animasyonlu görünüm", color = palette.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                }
                            }
                            1 -> {
                                listOf(
                                    "Cihaz türü" to device,
                                    "Marka / Model" to "${Build.MANUFACTURER} ${Build.MODEL}",
                                    "Android sürümü" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                                    "İşlemci mimarisi (ABI)" to primaryAbi,
                                    "Boş depolama alanı" to HayalComponentCatalog.formatBytesTr(freeStorage),
                                    "Bellek profili" to (if (lowRam) "Düşük RAM ($ramClassMb MB sınıfı) • Hafif mod önerilir" else "Standart ($ramClassMb MB sınıfı)"),
                                    "İsteğe bağlı HayBook baskısı" to "$hayBookCount indirilebilir kitap"
                                ).forEach { (k, v) ->
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(palette.raised).padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(k, color = palette.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(v, color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            2 -> {
                                Text("Tema seçimi",color=SetupGold,fontWeight=FontWeight.Bold)
                                SetupThemePicker(ui)
                                Text("Seçili tema: ${Themes.getOrNull(ui.cfg.theme.intValue)?.title.orEmpty()}", color = palette.muted, fontSize = 11.sp)
                            }
                            3 -> {
                                Text("Kontrol yöntemi",color=SetupGold,fontWeight=FontWeight.Bold)
                                listOf("Kumanda","Dokunmatik","Gamepad","Fare").forEach { label ->
                                    SetupAction((if(control==label)"✓ " else "")+label,Icons.Rounded.SettingsRemote,Modifier.fillMaxWidth(), primary = control == label){control=label}
                                }
                                Text("Hızlı test: aşağıdaki seçeneklerden birine OK veya dokunarak yanıtı kontrol edin.", color = palette.muted, fontSize = 11.sp)
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                                    listOf("TV","Film","Dizi").forEachIndexed { i,label ->
                                        SetupAction((if(practice==i)"✓ " else "")+label,Icons.Rounded.PlayArrow,Modifier.weight(1f)){practice=i}
                                    }
                                }
                                if(practice>=0)Text("Seçim başarılı ($control).",color = palette.success,fontSize=12.sp)
                            }
                            4 -> {
                                val deferredLater: () -> Unit = { Toast.makeText(ctx, "İzin ertelendi. Ayarlar > İzinler ve Sistem Erişimleri bölümünden istediğiniz zaman açabilirsiniz.", Toast.LENGTH_SHORT).show() }
                                val accessChecks = listOf(report.mediaState, report.locationState, report.micState,
                                    report.remoteAccessibilityState, report.shizukuState, report.installState, report.batteryState) +
                                    if (Build.VERSION.SDK_INT >= 31) listOf(report.bluetoothState, report.exactAlarmState) else emptyList()
                                val activeAccess = accessChecks.count { it == SystemAccessState.GRANTED }
                                Text("Etkin erişim: $activeAccess / ${accessChecks.size} kontrol • İzinler isteğe bağlıdır.",
                                    color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                SetupAction("İzin durumlarını yenile", Icons.Rounded.Refresh, Modifier.fillMaxWidth()) { refresh++ }
                                SetupSection("Kişisel içerik ve konum", "Yalnızca kullanmak istediğiniz özelliklere erişim verin.")
                                SetupStatus("Fotoğraf, video ve ses","Kendi dosyalarını açmak için. Android 14+ seçili görsellerle sınırlı (kısmi) erişime izin verebilir.",stateText(report.mediaState),"İzin ver veya yalnızca istediğiniz dosyaları seçin. Reddedildiyse uygulama ayarlarından değiştirin.",Icons.Rounded.FolderOpen,"Medya izni", feature = "HayPlayer / HayBook / Galeri", privacy = "Dosyalar cihazdan izinsiz yüklenmez; SAF dosya seçiciyle tekil seçim de yapılabilir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.mediaGrantedCount>0)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else askMany(mediaPermissions())}
                                SetupStatus("Konum","Hava durumu ve namaz vakitleri için şehir seçimi. Arka plan konumu istenmez.",stateText(report.locationState),"Uygulamayı kullanırken izin ver veya şehri manuel seç.",Icons.Rounded.LocationOn,"Konum izni", feature = "Hava Durumu / Namaz Vakitleri", privacy = "Yalnızca ön plan konumu en yakın şehri bulmak için okunur; saklanmaz veya paylaşılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.locationState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else askMany(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION))}
                                SetupStatus("Mikrofon","HayPlayer canlı altyazı ve sesli özellikler. İzin verilmesi tek başına kayıt başlatmaz.",stateText(report.micState),"Android izin ekranında onayla; istediğin zaman kapat.",Icons.Rounded.Mic,"Mikrofon izni", feature = "HayPlayer / HayBook / HayCast", privacy = "Yalnızca kullanıcı sesli özelliği başlattığında açılır; arka planda gizli kayıt yapılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.micState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else if(report.micSupported)ask(Manifest.permission.RECORD_AUDIO) else Toast.makeText(ctx,"Bu cihazda mikrofon donanımı tespit edilemedi.",Toast.LENGTH_SHORT).show()}
                                SetupSection("Bağlantı ve kontrol", "Yerel bağlantı ve kumanda erişimleri.")
                                if(Build.VERSION.SDK_INT>=31)SetupStatus("Yakındaki cihazlar / Bluetooth","HayCast Bluetooth bağlantısı için.",stateText(report.bluetoothState),"Yakındaki cihazlar iznini onayla.",Icons.Rounded.Bluetooth,"Bluetooth izni", feature = "HayCast BLE / Kumanda", privacy = "Yalnızca eşleşme ve yerel bağlantı içindir; tarama izni (BLUETOOTH_SCAN) talep edilmez.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_BLUETOOTH_SETTINGS) }, onLater = deferredLater){if(report.bluetoothState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else if(report.bluetoothSupported)askMany(arrayOf(Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_ADVERTISE)) else Toast.makeText(ctx,"Bu cihazda Bluetooth donanımı tespit edilemedi.",Toast.LENGTH_SHORT).show()}
                                SetupStatus("Kumanda köprüsü / erişilebilirlik","Gelişmiş kumanda ve uygulama değiştirme için özel erişim; normal launcher için zorunlu değil.",stateText(report.remoteAccessibilityState),"Erişilebilirlik > HayalOS Sistem Uygulama Değiştirici > etkinleştir. Android 13+ kısıtlarsa Uygulama Bilgileri > Kısıtlanmış ayarlara izin ver.",Icons.Rounded.SettingsRemote,"Erişilebilirlik", feature = "HayCast / Uygulama Değiştirici", privacy = "Parola ve hassas giriş alanları okunmaz ve ekran önizlemesi gizlenir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS)}
                                SetupStatus("Gelişmiş sistem köprüsü","Gerçek süreç görünümü, uygulama durdurma ve isteğe bağlı harici tuşlar.",stateText(report.shizukuState),HayalBridgeGuide.deviceInstructions(),Icons.Rounded.Security,"Shizuku aç / izin ver",feature="HayCast / Uygulama Yönetimi",privacy="İsteğe bağlı kullanıcı yetkisi; serbest shell veya otomatik root yok.",onOpenSettings={setupSystem(ctx,Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)},onLater=deferredLater){if(!HayalShizukuAccess.requestPermission()&&!launchPkg(ctx,"moe.shizuku.privileged.api"))Toast.makeText(ctx,"Shizuku kur ve servisi başlat.",Toast.LENGTH_LONG).show()}
                                SetupSection("Güncellemeler ve zamanlama", "İndirme ve planlı görevler için Android sistem erişimleri.")
                                if(Build.VERSION.SDK_INT>=31)SetupStatus("Kesin alarm","Namaz vakitleri ve zamanlı hatırlatmalar için. Kapalıysa kesin zaman garanti edilmez.",stateText(report.exactAlarmState),"Özel uygulama erişimi > Alarmlar ve hatırlatıcılar > HayalOS.",Icons.Rounded.Notifications,"Alarm erişimi", feature = "Namaz Vakitleri / Kayıt Planı", privacy = "Yalnızca kullanıcının ayarladığı vakit ve kayıt hatırlatmaları için kullanılır.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,true) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,true)}
                                SetupStatus("APK yükleme","Güncellemeler ve imzalı bileşenler. Her APK ayrı kullanıcı onayı ister.",stateText(report.installState),"Bilinmeyen uygulamaları yükle > HayalOS > bu kaynaktan izin ver.",Icons.Rounded.Extension,"Yükleme izni", feature = "Güncelleme Merkezi", privacy = "Her paket için SHA-256 sertifika doğrulaması ve Android sistem yükleyici onayı gerekir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,true) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,true)}
                                SetupStatus("Pil ve arka plan","Bağlantı ve bildirim gecikmelerini azaltabilir. Zorunlu değil.",stateText(report.batteryState),"Pil optimizasyonu > HayalOS. Üreticiye göre menü değişebilir.",Icons.Rounded.Settings,"Pil ayarları", feature = "HayCast / Zamanlı Görevler", privacy = "Yalnızca pil tasarrufu kısıtlamasını gevşetir; veri erişimi sağlamaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)}
                                Text("Ekran paylaşımı: ${report.mediaProjectionState.label}. Bulut Drive API: ${report.driveState.label}.",color = palette.muted,fontSize=11.sp)
                                SetupAction("Gelişmiş İzin ve Erişim Merkezi",Icons.Rounded.Security,Modifier.fillMaxWidth()){ui.go("permissions")}
                            }
                            5 -> {
                                val deferredLater: () -> Unit = { Toast.makeText(ctx, "Bildirim izni ertelendi. Ayarlar > İzinler bölümünden sonra açabilirsiniz.", Toast.LENGTH_SHORT).show() }
                                val activeNotifications = listOf(report.notificationState, report.listenerState).count { it == SystemAccessState.GRANTED }
                                Text("Etkin bildirim erişimi: $activeNotifications / 2", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                SetupAction("İzin durumlarını yenile", Icons.Rounded.Refresh, Modifier.fillMaxWidth()) { refresh++ }
                                SetupStatus("HayalOS bildirimleri","Güncelleme, indirme, vakit ve bağlantı uyarıları.",stateText(report.notificationState),"Android 13+ izin penceresini onayla; eski sürümlerde uygulama bildirim ayarını aç.",Icons.Rounded.Notifications,"Bildirim izni", feature = "Güncelleme / İndirme / Ezan", privacy = "Yalnızca HayalOS'un kendi bildirimlerini gösterir; diğer uygulamaların içeriğini okumaz.", onOpenSettings = { if(runCatching {ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName))}.isFailure)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){
                                    if(Build.VERSION.SDK_INT>=33 && !report.postNotifGranted)ask(Manifest.permission.POST_NOTIFICATIONS)
                                    else if(runCatching {ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName))}.isFailure)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true)
                                }
                                SetupStatus("Diğer uygulamaların bildirimleri","HayalOS bildirim merkezi için ayrı, hassas erişim; bildirim içeriklerini okuyabilir.",stateText(report.listenerState),"Ayarlar > Bildirim erişimi > HayalOS. Dışarıdan yüklenen APK'da kısıtlı ayar uyarısı varsa Uygulama Bilgileri > Kısıtlanmış ayarlara izin ver.",Icons.Rounded.Security,"Bildirim erişimi", feature = "Bildirim Merkezi / Medya", privacy = "Bildirimler cihazda tutulur; HayCast veya üçüncü taraf sunuculara izinsiz aktarılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }, onLater = deferredLater){
                                    setupSystem(ctx,Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                }
                                if(Build.VERSION.SDK_INT>=33 && !notificationListenerGranted(ctx))SetupAction("Kısıtlı ayar yardımı",Icons.Rounded.Settings,Modifier.fillMaxWidth()){showRestrictedHelp=true}
                                Text("Bildirim izni yalnızca HayalOS uyarılarını etkinleştirir. Diğer uygulamaların bildirim erişimi ayrı yönetilir.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            6 -> {
                                val selectedTotalBytes = HayalComponentCatalog.totalRequiredBytes(selectedComponents, remoteComponents)
                                val requiredWithMargin = HayalComponentCatalog.totalRequiredBytes(selectedComponents, remoteComponents, includeMargin = true)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (remoteLoading) "GitHub Release verileri alınıyor…"
                                        else if (remoteComponents.isNotEmpty()) "Gerçek sürüm verileri alındı (${HayalComponentCatalog.COMPONENTS_RELEASE_TAG}) • Boş: ${HayalComponentCatalog.formatBytesTr(freeStorage)}"
                                        else "Çevrimdışı: boyutlar doğrulanamadı • Boş: ${HayalComponentCatalog.formatBytesTr(freeStorage)}",
                                        color = SetupGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)
                                    )
                                    SetupAction("Yenile", Icons.Rounded.Refresh, Modifier.width(86.dp)) { remoteFetchNonce++ }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SetupAction("Tümünü seç", Icons.Rounded.CheckCircle, Modifier.weight(1f)) {
                                        val next = HayalComponent.optional.filterNot { HayalComponents.isInstalled(ctx, it) }.toSet()
                                        selectedComponents = next
                                        HayalComponentCatalog.saveSelection(ctx, next)
                                    }
                                    SetupAction("Seçimi temizle", Icons.Rounded.Close, Modifier.weight(1f)) {
                                        selectedComponents = emptySet()
                                        HayalComponentCatalog.saveSelection(ctx, emptySet())
                                    }
                                }
                                if (selectedComponents.isNotEmpty() && selectedTotalBytes > 0L) {
                                    Text("Seçili toplam: ${HayalComponentCatalog.formatBytesTr(selectedTotalBytes)} (önerilen boş alan: ${HayalComponentCatalog.formatBytesTr(requiredWithMargin)})", color = palette.muted, fontSize = 11.sp)
                                }
                                HayalComponentCatalog.all().forEach { desc ->
                                    val installed = HayalComponents.isInstalled(ctx, desc.component)
                                    val checked = desc.component in selectedComponents
                                    val remote = remoteComponents[desc.component]
                                    val sizeText = remote?.let { HayalComponentCatalog.formatBytesTr(it.sizeBytes) } ?: desc.estimatedSizeLabel
                                    val shaText = remote?.sha256?.takeIf { it.isNotBlank() }?.let { " • SHA-256: ${it.take(12)}…" } ?: ""
                                    val tagText = remote?.tag ?: desc.versionLabel
                                    SetupStatus(
                                        title = desc.component.title,
                                        description = "${desc.description}\nKullanım: ${desc.sections}\nBoyut: $sizeText • Sürüm: $tagText$shaText • Mimari: $primaryAbi • İzin: ${desc.requiredPermissions}",
                                        status = if (installed) "Kurulu" else if (checked) "İndirme sırasına alındı" else "Kurulu değil",
                                        directions = "APK kurulumunda SHA-256, HayalOS imzası, sürüm ve $primaryAbi mimarisi doğrulanır.",
                                        icon = if (desc.component == HayalComponent.SPEECH) Icons.Rounded.Mic else Icons.Rounded.Extension,
                                        action = if (installed) "Yönet" else if (checked) "Seçimi kaldır" else "Sıraya ekle",
                                        feature = "Modüler bileşen",
                                        privacy = desc.privacyNote,
                                        onOpenSettings = { HayalComponents.openInstaller(ctx, desc.component) },
                                        onLater = if (!installed && checked) { { val next = selectedComponents - desc.component; selectedComponents = next; HayalComponentCatalog.saveSelection(ctx, next) } } else null
                                    ) {
                                        if (installed) {
                                            HayalComponents.openInstaller(ctx, desc.component)
                                        } else {
                                            val next = if (checked) selectedComponents - desc.component else selectedComponents + desc.component
                                            selectedComponents = next
                                            HayalComponentCatalog.saveSelection(ctx, next)
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(palette.raised).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.MenuBook, null, tint = SetupGold, modifier = Modifier.size(22.dp))
                                    Text("HayBook içerik paketleri: $hayBookCount isteğe bağlı baskı uygulama içinde talep üzerine indirilir.", color = palette.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                }
                            }
                            7 -> {
                                val installedSet = selectedComponents.filter { HayalComponents.isInstalled(ctx, it) }.map { it.name }.toSet()
                                val pendingQueue = HayalComponentCatalog.filterPendingForQueue(selectedComponents.toList(), completedComponents + installedSet)
                                val totalBytes = HayalComponentCatalog.totalRequiredBytes(selectedComponents, remoteComponents)
                                if (selectedComponents.isEmpty()) {
                                    Text("Hiç ek bileşen seçilmedi. HayalOS temel APK ile hemen açılabilir; bileşenleri istediğiniz zaman Ayarlar'dan indirebilirsiniz.", color = palette.muted, fontSize = 12.sp)
                                } else {
                                    val names = selectedComponents.map { it.name }.toSet()
                                    val downloadedCount = SetupFlowProgress.downloaded(names, completedComponents)
                                    val installedCount = SetupFlowProgress.installed(names, installedSet)
                                    val overallRatio = installedCount.toFloat() / selectedComponents.size.toFloat()
                                    Text(
                                        "Boş depolama: ${HayalComponentCatalog.formatBytesTr(freeStorage)} • Toplam: ${if (totalBytes > 0L) HayalComponentCatalog.formatBytesTr(totalBytes) else "Çevrimiçi doğrulanacak"} • İndirilen: $downloadedCount / ${selectedComponents.size} • Kurulu: $installedCount / ${selectedComponents.size}",
                                        color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                                    )
                                    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(palette.raised)) {
                                        Box(Modifier.fillMaxWidth(overallRatio).fillMaxHeight().clip(CircleShape).background(SetupGold))
                                    }
                                    Text("APK yükleme izni: ${stateText(report.installState)}. İndirme ile kurulum ayrıdır: her APK için Android sistem yükleyicisi onayı gerekir. İzin verilmezse kurulumu bileşenler olmadan tamamlayabilirsiniz.", color = palette.muted, fontSize = 10.sp)
                                    if (!ctx.packageManager.canRequestPackageInstalls()) {
                                        SetupAction("APK yükleme izni ver", Icons.Rounded.Security, Modifier.fillMaxWidth()) {
                                            setupSystem(ctx, Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, true)
                                        }
                                    }
                                    selectedComponents.forEach { comp ->
                                        val isInstalledNow = HayalComponents.isInstalled(ctx, comp)
                                        val isDownloaded = comp.name in completedComponents
                                        val isActive = queueActiveComponent == comp && queueRunning
                                        val label = when {
                                            isInstalledNow -> "Kurulu (doğrulandı)"
                                            isDownloaded -> "İndirildi (kurulum onayı bekleniyor)"
                                            isActive -> "İndiriliyor… %${queueProgress?.percent ?: 0}"
                                            else -> "Bekliyor"
                                        }
                                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(palette.raised).padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(comp.title, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text(label, color = if (isInstalledNow) palette.success else SetupGold, fontSize = 10.sp)
                                                if (isActive) {
                                                    queueProgress?.let { p ->
                                                        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(palette.raised)) {
                                                            Box(Modifier.fillMaxWidth(SetupFlowProgress.downloadFraction(p.percent)).fillMaxHeight().clip(CircleShape).background(theme.hues.a))
                                                        }
                                                        Text("${HayalComponentCatalog.formatBytesTr(p.bytesRead)} / ${HayalComponentCatalog.formatBytesTr(p.totalBytes)} • ${HayalComponentCatalog.formatSpeedTr(p.bytesPerSecond)} • Kalan: ${HayalComponentCatalog.formatBytesTr(p.remainingBytes)} • Süre: ${HayalComponentCatalog.formatEtaTr(p.etaSeconds)}", color = palette.muted, fontSize = 10.sp)
                                                    }
                                                }
                                            }
                                            SetupAction(if (isInstalledNow) "Yönet" else if (isDownloaded) "Kur" else "Aç", Icons.Rounded.Extension, Modifier.width(86.dp)) {
                                                HayalComponents.openInstaller(ctx, comp)
                                            }
                                        }
                                    }
                                    if (queueError.isNotBlank()) {
                                        Text(queueError, color = Color(0xFFFFC982), fontSize = 11.sp)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (queueRunning) {
                                            SetupAction("Duraklat", Icons.Rounded.Close, Modifier.weight(1f)) {
                                                queueJob?.cancel()
                                            }
                                            SetupAction("İptal et", Icons.Rounded.Refresh, Modifier.weight(1f)) {
                                                queueJob?.cancel()
                                                queueError = "Kuyruk durduruldu. Kısmi dosyalar SHA-256 doğrulamasıyla korunur."
                                            }
                                        } else if (pendingQueue.isNotEmpty()) {
                                            SetupAction(if (queueError.isNotBlank()) "Tekrar dene / Devam et (${pendingQueue.size})" else "Seçilenleri sırayla indir (${pendingQueue.size})", Icons.Rounded.CloudDownload, Modifier.weight(1f), primary = true) {
                                                queueError = ""
                                                queueRunning = true
                                                queueJob = wizardScope.launch {
                                                    try {
                                                        for (comp in pendingQueue) {
                                                            queueActiveComponent = comp
                                                            queueProgress = null
                                                            HayalComponents.download(
                                                                context = ctx,
                                                                component = comp,
                                                                onTelemetry = { telemetry -> wizardScope.launch { if (queueActiveComponent == comp && queueRunning) queueProgress = telemetry } }
                                                            ) { _, _ -> }
                                                            completedComponents = HayalComponentCatalog.completedSet(ctx)
                                                            refresh++
                                                        }
                                                    } catch (e: kotlinx.coroutines.CancellationException) {
                                                        if (queueError.isBlank()) queueError = "İndirme duraklatıldı. Kalan yerden güvenle devam edebilirsiniz."
                                                        throw e
                                                    } catch (e: Throwable) {
                                                        queueError = e.message ?: "Bileşen indirilemedi. Bağlantıyı kontrol edip tekrar deneyin."
                                                    } finally {
                                                        queueRunning = false
                                                        queueActiveComponent = null
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            8 -> {
                                SetupStatus("Varsayılan ana ekran","Home tuşunun HayalOS'u açması için Android ana ekran rolünü seç.",stateText(report.homeState),"1. Ana ekran ayarını aç. 2. HayalOS'u seç. 3. Varsa her zaman kullan seçeneğini onayla.",Icons.Rounded.Home,"Launcher yap", feature = "HayalOS Ana Ekran", privacy = "Yalnızca Home tuşunun HayalOS'u açmasını sağlar.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_HOME_SETTINGS) }, onLater = { Toast.makeText(ctx,"Ana ekran seçimi daha sonra değiştirilebilir.",Toast.LENGTH_SHORT).show() }){requestHayalOsHomeRole(ctx)}
                                if(fire)SetupStatus("Fire TV Home yönlendirmesi","Fire OS bazı sürümlerde varsayılan launcher değişimine izin vermez. Desteklenen cihazlarda isteğe bağlı erişilebilirlik hizmeti kullanılabilir.",stateText(report.fireTvAccessibilityState),"Erişilebilirlik > HayalOS Fire TV Ana Ekran Yönlendirme. Cihaz desteklemiyorsa HayalOS'u uygulamalar listesinden aç.",Icons.Rounded.SettingsRemote,"Fire TV erişimi", feature = "Fire TV Home Desteği", privacy = "Yalnızca Amazon launcher pencere olayını algılar; pencere içeriği okumaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS) }, onLater = { Toast.makeText(ctx,"Fire TV erişimi daha sonra değiştirilebilir.",Toast.LENGTH_SHORT).show() }){setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS)}
                            }
                            else -> {
                                listOf(
                                    "Cihaz" to device,
                                    "Mimari (ABI)" to primaryAbi,
                                    "Kontrol" to control,
                                    "Tema" to Themes.getOrNull(ui.cfg.theme.intValue)?.title.orEmpty(),
                                    "Bildirimler" to stateText(report.notificationState),
                                    "Bildirim erişimi" to stateText(report.listenerState),
                                    "Ana ekran" to stateText(report.homeState),
                                    "Medya" to stateText(report.mediaState),
                                    "Konum" to stateText(report.locationState),
                                    "Kumanda köprüsü" to stateText(report.remoteAccessibilityState),
                                    "Modüler bileşenler" to "${HayalComponent.optional.count { HayalComponents.isInstalled(ctx, it) }} / ${HayalComponent.optional.size} kurulu"
                                ).forEach { (name,value) ->
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(palette.raised).padding(8.dp)){
                                        Text(name,color = palette.ink,fontSize=12.sp,modifier=Modifier.weight(1f));Text(value,color=SetupGold,fontSize=11.sp)
                                    }
                                }
                                SetupAction("İzinleri gözden geçir",Icons.Rounded.Security,Modifier.fillMaxWidth()){step=4}
                                Text("HayPlayer, HayBook, HayCast ve uygulamalar ana ekrandan açılır. Mevcut verileriniz korunur.",color = palette.muted,fontSize=12.sp)
                            }
                        }
                    }
                }
                val mascotDlProgress = if (queueRunning) SetupFlowProgress.downloadFraction(queueProgress?.percent) else 0f
                if(wide)Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    SetupHero(chapter,active,theme.hues.a,mascotDlProgress,Modifier.weight(.78f).fillMaxHeight(),false, reduceMotion = reduceMotion)
                    Box(Modifier.weight(1.42f).fillMaxHeight()){content()}
                }else Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    if(!short)SetupHero(chapter,active,theme.hues.a,mascotDlProgress,Modifier.fillMaxWidth().height(112.dp),true, reduceMotion = reduceMotion)
                    Box(Modifier.weight(1f).fillMaxWidth()){content()}
                }
            }
            if(queueRunning) Text("İndirme sürüyor. Kurulumdan çıkarsanız indirme duraklatılır.", color = palette.accent, fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                SetupAction("Geri",Icons.Rounded.ArrowBack,Modifier.weight(1f)){if(step>0)step-- else if(completedInitially)onExit() else skipDialog=true}
                SetupAction(if(step==lastStep)"HayalOS'u aç" else if(step==0)"Başla" else "Devam et",if(step==lastStep)Icons.Rounded.CheckCircle else Icons.Rounded.ArrowForward,Modifier.weight(1.5f).focusRequester(nextFocus),primary=true){reviewed = SetupFlowProgress.advance(reviewed, step, setupChapters.size); if(step<lastStep)step++ else finishSetup()}
            }
        }
    }
    }
    if(skipDialog)AlertDialog(
        onDismissRequest={skipDialog=false},
        title={
            HayalDialogFocusGuard("hayal_setup_skip_dialog")
            Text("Kurulumu daha sonra tamamla")
        },
        text={
            CompositionLocalProvider(LocalFocusSection provides "hayal_setup_skip_dialog"){
                Text("HayalOS şimdi açılır. İzinleri ve kurulum rehberini Ayarlar'dan yeniden açabilirsiniz." + if (queueRunning) "\n\nDevam eden bileşen indirmesi duraklatılır." else "")
            }
        },
        confirmButton={TextButton(onClick={skipDialog=false;finishSetup()}){Text("HayalOS'u aç")}},
        dismissButton={TextButton(onClick={skipDialog=false}){Text("Kuruluma dön")}}
    )
    if(showRestrictedHelp)AlertDialog(
        onDismissRequest={showRestrictedHelp=false},
        title={
            HayalDialogFocusGuard("hayal_setup_restricted_dialog")
            Text("Android kısıtlanmış ayarı")
        },
        text={
            CompositionLocalProvider(LocalFocusSection provides "hayal_setup_restricted_dialog"){
                Text("Bu güvenlik uyarısı Android tarafından gösterilir.\n\n1. ‘Uygulama bilgilerini aç’ düğmesine bas.\n2. Sağ üstteki ⋮ menüsünden (veya sayfanın en altından) ‘Kısıtlanmış ayarlara izin ver’ seçeneğini seç.\n3. PIN veya parmak iziyle onayla.\n4. HayalOS'a dönüp ‘Bildirim erişimini yönet’ ile erişimi aç.")
            }
        },
        confirmButton={TextButton(onClick={showRestrictedHelp=false;setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true)}){Text("Uygulama bilgilerini aç")}},
        dismissButton={TextButton(onClick={showRestrictedHelp=false}){Text("Kapat")}}
    )
}

internal object HayalBridgeGuide {
    fun deviceInstructions():String=when{
        isFireTvDevice()->"Fire TV: Cihazım / Fire TV > Geliştirici seçenekleri. Modelin desteklediği ADB bağlantısını ve Shizuku başlatma yöntemini kullan."
        android.os.Build.VERSION.SDK_INT>=33->"Android 13+: Geliştirici seçeneklerinde Kablosuz hata ayıklama görünüyorsa Shizuku eşleştirme rehberini kullan. Üretici menüyü sunmuyorsa bilgisayar üzerinden başlat."
        else->"Android 8–12: TV üreticisinin sunduğu hata ayıklama seçeneklerini kullan. Kablosuz eşleştirme görünmüyorsa Shizuku'nun bilgisayar üzerinden başlatma yöntemini izle."
    }
}

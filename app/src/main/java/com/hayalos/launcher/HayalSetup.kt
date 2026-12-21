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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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

// Bump only when the first-run flow changes materially. Existing launcher data stays intact.
internal const val HAYAL_SETUP_VERSION = 4
internal fun isHayalSetupComplete(prefs: android.content.SharedPreferences): Boolean =
    prefs.getBoolean("permission_setup_completed", false) &&
        prefs.getInt("setup_completed_version", 0) >= 3

private val SetupGold = Color(0xFFE7C58E)
private data class SetupChapter(val label: String, val title: String, val description: String, val icon: ImageVector)
private val setupChapters = listOf(
    SetupChapter("Hoş geldiniz", "HayalOS'a hoş geldiniz", "Birkaç adımda cihazınızı hazırlayın. Tema, kumanda ve kişiselleştirme seçenekleri sizin kontrolünüzde.", Icons.Rounded.Home),
    SetupChapter("Gerekli izinler", "İzinler sizin kontrolünüzde", "Medya, konum ve bağlantı özelliklerini seçin. Her izin isteğe bağlıdır; kapalı bıraktığınız izinleri daha sonra Ayarlar’dan yönetebilirsiniz.", Icons.Rounded.Security),
    SetupChapter("Bildirim izni", "Gelişmelerden haberdar olun", "HayalOS bildirimleri ve diğer uygulamaların bildirim erişimi birbirinden ayrı izinlerdir.", Icons.Rounded.Notifications),
    SetupChapter("Launcher ayarı", "HayalOS ile başlayın", "Desteklenen cihazlarda Home tuşu HayalOS'u açar. Android'in varsayılan ana ekran seçimini kendiniz onaylayın.", Icons.Rounded.Home),
    SetupChapter("Tamamlandı", "HayalOS hazır", "Kurulum tercihlerinizi gözden geçirin. Kapalı izinler zorla etkinleştirilmez; daha sonra Ayarlar bölümünden değiştirilebilir.", Icons.Rounded.CheckCircle)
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
private fun SetupHomePreview(theme: AppTheme, modifier: Modifier = Modifier) {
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
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(3.dp)) {
        itemsIndexed(Themes) { index, theme ->
            val selected = ui.cfg.theme.intValue == index
            FocusBox(Modifier.width(222.dp).height(164.dp), RoundedCornerShape(16.dp), selected = selected,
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
        PageHeader("Tema galerisi", "Aynı düzen, farklı renk ve arka planlar. İzinler ve kurulum korunur.", onBack)
        SetupThemePicker(ui)
        GlassButton("Tamam", Icons.Rounded.CheckCircle, onClick = onBack)
    }
    }
}

@Composable
internal fun HayalBrandMark(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.ic_hayalos), "HayalOS", modifier)
}

private val setupHeroNotes = listOf(
    "Kişiselleştir • Tema ve kontrol",
    "Güvenlik • Yalnızca seçtiğiniz erişimler",
    "Bildirimler • Ayrı izinler",
    "Ana ekran • Android onayı",
    "Hazır • Tercihleriniz sizinle"
)

@Composable
private fun SetupHero(chapter: SetupChapter, step: Int, modifier: Modifier, compact: Boolean, motionEnabled: Boolean) {
    // Finite, lightweight motion: no perpetual animation on low-power TV devices.
    val reveal = remember(step) { Animatable(if (motionEnabled) 0f else 1f) }
    LaunchedEffect(step, motionEnabled) {
        if (motionEnabled) {
            reveal.snapTo(0f)
            reveal.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        } else reveal.snapTo(1f)
    }
    val shape = RoundedCornerShape(22.dp)
    Box(modifier.clip(shape).background(Brush.radialGradient(listOf(Color(0xFF354B64), Color(0xFF172A3E), Color(0xFF0B1522))))
        .border(1.dp, Brush.linearGradient(listOf(Color(0xFF6B829B), SetupGold, Color(0xFF3D5168))), shape)) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension * .31f
            val progress = reveal.value
            drawCircle(SetupGold.copy(alpha = .05f), radius * 1.55f)
            drawCircle(SetupGold.copy(alpha = .10f), radius * 1.3f, style = Stroke(1.dp.toPx()))
            drawCircle(SetupGold.copy(alpha = .20f), radius, style = Stroke(1.dp.toPx()))
            drawArc(SetupGold.copy(alpha = .85f), -90f, 360f * progress, false,
                topLeft = center - Offset(radius, radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }
        Box(Modifier.align(Alignment.Center).size(if (compact) 54.dp else 108.dp)
            .graphicsLayer { val value = reveal.value; alpha = .55f + .45f * value; scaleX = .85f + .15f * value; scaleY = scaleX },
            contentAlignment = Alignment.Center) {
            if (step == 0) HayalBrandMark(Modifier.fillMaxSize())
            else Box(Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3F566D), Color(0xFF142334))))
                .border(1.dp, SetupGold.copy(alpha = .8f), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                Icon(chapter.icon, null, tint = SetupGold, modifier = Modifier.size(if (compact) 32.dp else 60.dp))
            }
        }
        Text("0${step + 1} / 0${setupChapters.size}", color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp))
        if (!compact) Text(setupHeroNotes[step], color = Color(0xFFD8E3EF), fontSize = 12.sp,
            textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.BottomCenter).padding(14.dp))
    }
}

@Composable
private fun SetupProgress(step: Int, wide: Boolean, short: Boolean, motionEnabled: Boolean) {
    val progress by animateFloatAsState((step + 1f) / setupChapters.size,
        animationSpec = tween(if (motionEnabled) 360 else 0), label = "setup-progress")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("ADIM ${step + 1} / ${setupChapters.size}  •  ${setupChapters[step].label}",
                color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${(step + 1) * 100 / setupChapters.size}%", color = Color(0xFFD0DEEB), fontSize = 11.sp)
        }
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color(0xFF33475C))) {
            Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(Color(0xFFB78B4E), SetupGold, Color(0xFFFFE5B6)))))
        }
        if (!short) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            setupChapters.forEachIndexed { index, item ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(if (wide) 30.dp else 24.dp).clip(CircleShape)
                        .background(if (index <= step) SetupGold else Color(0xFF223347))
                        .border(1.dp, SetupGold.copy(alpha = if (index == step) 1f else .35f), CircleShape), contentAlignment = Alignment.Center) {
                        if (index < step) Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF173021), modifier = Modifier.size(16.dp))
                        else Text((index + 1).toString(), color = if (index == step) Color(0xFF17130C) else SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (wide || index == step) Text(item.label, color = if (index == step) SetupGold else Color(0xFFB5C7D8),
                        fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun SetupSection(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(top = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = SetupGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(subtitle, color = Color(0xFFC1D1E2), fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun SetupAction(text: String, icon: ImageVector, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    FocusBox(modifier.heightIn(min = 44.dp), shape, onClick = onClick) { focused ->
        Row(Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(
            if (primary) listOf(Color(0xFFFFE5AC), SetupGold, Color(0xFFB78642))
            else listOf(Color(0xFF35475A), Color(0xFF14202D))))
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else SetupGold.copy(.55f), shape).padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)) {
            val ink = if (primary) Color(0xFF18150F) else Color.White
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
    val granted = status in listOf("Açık", SystemAccessState.GRANTED.label, "Etkin", "HayalOS seçili")
    var deferred by rememberSaveable(title) { mutableStateOf(false) }
    val statusColor = if (granted) Color(0xFF9FD9AC) else SetupGold
    Column(Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(listOf(Color(0xE6293B4E), Color(0xEB152334))))
        .border(1.dp, statusColor.copy(alpha = .35f), shape).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(statusColor.copy(alpha = .11f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = statusColor, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(feature, color = Color(0xFFB5C7D8), fontSize = 11.sp)
                Text(status + " • " + if (required) "Zorunlu" else "İsteğe bağlı", color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
        Text(description, color = Color(0xFFE2EAF3), fontSize = 12.sp, lineHeight = 18.sp)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = .18f)).padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Gizlilik ve güvenlik", color = SetupGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(privacy, color = Color(0xFFCAD7E5), fontSize = 11.sp, lineHeight = 16.sp)
            Text("Nasıl açılır? $directions", color = Color(0xFFD7E2EE), fontSize = 11.sp, lineHeight = 16.sp)
        }
        if (deferred && !granted) Text("Daha sonra Ayarlar’dan yönetebilirsiniz.", color = Color(0xFFC1D1E2), fontSize = 11.sp)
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
    var step by rememberSaveable { mutableIntStateOf(if (completedInitially) 0 else prefs.getInt("setup_step_v4", 0).coerceIn(0,4)) }
    var skipDialog by rememberSaveable { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var practice by rememberSaveable { mutableIntStateOf(-1) }
    val tv = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) || ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
    val fire = Build.MANUFACTURER.equals("Amazon",true) || Build.BRAND.equals("Amazon",true) || Build.DEVICE.startsWith("aft",true)
    val device = when { fire -> "Fire TV"; tv -> "Android TV / Google TV / TV Box"; ctx.resources.configuration.smallestScreenWidthDp >= 600 -> "Tablet"; else -> "Telefon" }
    var control by rememberSaveable { mutableStateOf(if (tv || fire) "Kumanda" else "Dokunmatik") }
    var showRestrictedHelp by remember { mutableStateOf(false) }
    var returningFromNotificationSettings by remember { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh++
                if (returningFromNotificationSettings) {
                    returningFromNotificationSettings = false
                    if (Build.VERSION.SDK_INT >= 33 && !notificationListenerGranted(ctx)) {
                        showRestrictedHelp = true
                    }
                }
            }
        }
        owner.lifecycle.addObserver(observer); onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(step) { if (!completedInitially) prefs.edit().putInt("setup_step_v4",step).apply() }
    fun finishSetup() {
        prefs.edit().putBoolean("permission_setup_completed",true).putBoolean("permission_center_seen",true)
            .putInt("setup_completed_version",HAYAL_SETUP_VERSION).putString("setup_device",device).putString("setup_control",control)
            .remove("setup_step_v2").remove("setup_step_v3").remove("setup_step_v4").apply()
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
    val motionEnabled = remember(refresh) { android.animation.ValueAnimator.areAnimatorsEnabled() }
    CompositionLocalProvider(LocalFocusSection provides "hayal_setup_step_$step") {
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackgroundBrush(theme))) {
        val wide = maxWidth >= 680.dp
        val short = maxHeight < 400.dp
        Column(Modifier.fillMaxSize().padding(horizontal = if(wide) 18.dp else 10.dp, vertical = if(short) 6.dp else 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                HayalBrandMark(Modifier.size(34.dp))
                Column(Modifier.weight(1f)) {
                    Text("HAYALOS  /  KURULUM",color=SetupGold,fontSize=12.sp,fontWeight=FontWeight.Black,letterSpacing=1.4.sp)
                    Text(device+" • Android "+Build.VERSION.RELEASE,color=homeMuted(theme),fontSize=10.sp,maxLines=1)
                }
                SetupAction("Daha sonra",Icons.Rounded.Close,Modifier.width(112.dp)){if(completedInitially)onExit() else skipDialog=true}
            }
            SetupProgress(step, wide, short, motionEnabled)
            AnimatedContent(targetState=step,modifier=Modifier.weight(1f).fillMaxWidth(),transitionSpec={
                val forward=targetState>initialState
                (fadeIn(tween(if(motionEnabled) 260 else 0))+slideInHorizontally(tween(if(motionEnabled) 320 else 0)){if(forward)it/12 else -it/12}) togetherWith
                    (fadeOut(tween(if(motionEnabled) 140 else 0))+slideOutHorizontally(tween(if(motionEnabled) 220 else 0)){if(forward)-it/14 else it/14})
            },label="premium-setup"){ active ->
                val chapter=setupChapters[active]
                val content: @Composable ()->Unit = {
                    Column(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xE6263646),Color(0xE60D1722))))
                        .border(1.dp,Color(0xFF64788D),RoundedCornerShape(16.dp)).verticalScroll(rememberHayalScrollState("hayal_setup_step_$active")).padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                        Text(chapter.title,color=Color.White,fontSize=if(wide)25.sp else 21.sp,fontWeight=FontWeight.Bold)
                        Text(chapter.description,color=Color(0xFFD2DEEA),fontSize=12.sp,lineHeight=18.sp)
                        when(active){
                            0 -> {
                                SetupSection("01 • Tema seçimi", "Önizlemeden beğendiğiniz temayı seçin. Daha sonra değiştirebilirsiniz.")
                                SetupThemePicker(ui)
                                SetupSection("02 • Kontrol yöntemi", "Cihazınızda en sık kullanacağınız yöntemi seçin.")
                                listOf("Kumanda" to Icons.Rounded.SettingsRemote,"Dokunmatik" to Icons.Rounded.TouchApp,"Gamepad" to Icons.Rounded.SportsEsports,"Fare" to Icons.Rounded.Mouse).chunked(2).forEach { options ->
                                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        options.forEach { (label, icon) -> SetupAction((if(control==label)"✓ " else "")+label,icon,Modifier.weight(1f),primary=control==label){control=label} }
                                    }
                                }
                                Text("Yön tuşları ile gezin, OK ile seç, Geri ile dön. Dokunmatik ve fare desteği korunur.",color=Color.White,fontSize=12.sp)
                            }
                            1 -> {
                                val deferredLater: () -> Unit = { Toast.makeText(ctx, "İzin ertelendi. Ayarlar > İzinler ve Sistem Erişimleri bölümünden istediğiniz zaman açabilirsiniz.", Toast.LENGTH_SHORT).show() }
                                SetupSection("01 • Kişisel içerikler", "Medya, konum ve mikrofon yalnızca ilgili işlevleri kullanırsanız gereklidir.")
                                SetupStatus("Fotoğraf, video ve ses","Kendi dosyalarını açmak için. Android 14+ seçili görsellerle sınırlı (kısmi) erişime izin verebilir.",stateText(report.mediaState),"İzin ver veya yalnızca istediğiniz dosyaları seçin. Reddedildiyse uygulama ayarlarından değiştirin.",Icons.Rounded.FolderOpen,"Medya izni", feature = "HayPlayer / HayBook / Galeri", privacy = "Dosyalar cihazdan izinsiz yüklenmez; SAF dosya seçiciyle tekil seçim de yapılabilir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.mediaGrantedCount>0)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else askMany(mediaPermissions())}
                                SetupStatus("Konum","Hava durumu ve namaz vakitleri için şehir seçimi. Arka plan konumu istenmez.",stateText(report.locationState),"Uygulamayı kullanırken izin ver veya şehri manuel seç.",Icons.Rounded.LocationOn,"Konum izni", feature = "Hava Durumu / Namaz Vakitleri", privacy = "Yalnızca ön plan konumu en yakın şehri bulmak için okunur; saklanmaz veya paylaşılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.locationState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else askMany(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,Manifest.permission.ACCESS_FINE_LOCATION))}
                                SetupStatus("Mikrofon","HayPlayer canlı altyazı ve sesli özellikler. İzin verilmesi tek başına kayıt başlatmaz.",stateText(report.micState),"Android izin ekranında onayla; istediğin zaman kapat.",Icons.Rounded.Mic,"Mikrofon izni", feature = "HayPlayer / HayBook / HayCast", privacy = "Yalnızca kullanıcı sesli özelliği başlattığında açılır; arka planda gizli kayıt yapılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){if(report.micState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else if(report.micSupported)ask(Manifest.permission.RECORD_AUDIO) else Toast.makeText(ctx,"Bu cihazda mikrofon donanımı tespit edilemedi.",Toast.LENGTH_SHORT).show()}
                                SetupSection("02 • Bağlantı ve kumanda", "HayCast ve sistem kumandası için ayrı erişimler.")
                                if(Build.VERSION.SDK_INT>=31)SetupStatus("Yakındaki cihazlar / Bluetooth","HayCast Bluetooth bağlantısı için.",stateText(report.bluetoothState),"Yakındaki cihazlar iznini onayla.",Icons.Rounded.Bluetooth,"Bluetooth izni", feature = "HayCast BLE / Kumanda", privacy = "Yalnızca eşleşme ve yerel bağlantı içindir; tarama izni (BLUETOOTH_SCAN) talep edilmez.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_BLUETOOTH_SETTINGS) }, onLater = deferredLater){if(report.bluetoothState==SystemAccessState.GRANTED)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) else if(report.bluetoothSupported)askMany(arrayOf(Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_ADVERTISE)) else Toast.makeText(ctx,"Bu cihazda Bluetooth donanımı tespit edilemedi.",Toast.LENGTH_SHORT).show()}
                                SetupStatus("Kumanda köprüsü / erişilebilirlik","Gelişmiş kumanda ve uygulama değiştirme için özel erişim; normal launcher için zorunlu değil.",stateText(report.remoteAccessibilityState),"Erişilebilirlik > HayalOS Sistem Uygulama Değiştirici > etkinleştir. Android 13+ kısıtlarsa Uygulama Bilgileri > Kısıtlanmış ayarlara izin ver.",Icons.Rounded.SettingsRemote,"Erişilebilirlik", feature = "HayCast / Uygulama Değiştirici", privacy = "Parola ve hassas giriş alanları okunmaz ve ekran önizlemesi gizlenir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS)}
                                SetupSection("03 • Güncelleme ve zamanlama", "Bu erişimler olmadan da ana ekran kullanılabilir.")
                                if(Build.VERSION.SDK_INT>=31)SetupStatus("Kesin alarm","Namaz vakitleri ve zamanlı hatırlatmalar için. Kapalıysa kesin zaman garanti edilmez.",stateText(report.exactAlarmState),"Özel uygulama erişimi > Alarmlar ve hatırlatıcılar > HayalOS.",Icons.Rounded.Notifications,"Alarm erişimi", feature = "Namaz Vakitleri / Kayıt Planı", privacy = "Yalnızca kullanıcının ayarladığı vakit ve kayıt hatırlatmaları için kullanılır.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,true) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,true)}
                                SetupStatus("APK yükleme","Güncellemeler ve imzalı bileşenler. Her APK ayrı kullanıcı onayı ister.",stateText(report.installState),"Bilinmeyen uygulamaları yükle > HayalOS > bu kaynaktan izin ver.",Icons.Rounded.Extension,"Yükleme izni", feature = "Güncelleme Merkezi", privacy = "Her paket için SHA-256 sertifika doğrulaması ve Android sistem yükleyici onayı gerekir.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,true) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,true)}
                                SetupStatus("Pil ve arka plan","Bağlantı ve bildirim gecikmelerini azaltabilir. Zorunlu değil.",stateText(report.batteryState),"Pil optimizasyonu > HayalOS. Üreticiye göre menü değişebilir.",Icons.Rounded.Settings,"Pil ayarları", feature = "HayCast / Zamanlı Görevler", privacy = "Yalnızca pil tasarrufu kısıtlamasını gevşetir; veri erişimi sağlamaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) }, onLater = deferredLater){setupSystem(ctx,Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)}
                                Text("Ekran paylaşımı: ${report.mediaProjectionState.label}. Bulut Drive API: ${report.driveState.label}. Ekran üstünde gösterme / sistem ayarları / kamera: ${SystemAccessState.NOT_REQUIRED.label}.",color=Color(0xFFD2DEEA),fontSize=11.sp)
                                SetupAction("Diğer özel erişimler, uyumluluk matrisi ve dosya seçimi",Icons.Rounded.Security,Modifier.fillMaxWidth()){ui.go("permissions")}
                                SetupSection("04 • Ek bileşenler", "Yalnızca ihtiyaç duyduğunuz bileşeni indirin; temel APK küçük kalır.")
                                SetupAction("Ses tanıma bileşeni (isteğe bağlı)",Icons.Rounded.Mic,Modifier.fillMaxWidth()){HayalComponents.openInstaller(ctx,HayalComponent.SPEECH)}
                                SetupAction("Çeviri bileşeni (isteğe bağlı)",Icons.Rounded.Extension,Modifier.fillMaxWidth()){HayalComponents.openInstaller(ctx,HayalComponent.TRANSLATION)}
                                SetupAction("Metin tanıma (OCR) bileşeni (isteğe bağlı)",Icons.Rounded.Extension,Modifier.fillMaxWidth()){HayalComponents.openInstaller(ctx,HayalComponent.OCR)}
                            }
                            2 -> {
                                val deferredLater: () -> Unit = { Toast.makeText(ctx, "Bildirim izni ertelendi. Ayarlar > İzinler bölümünden sonra açabilirsiniz.", Toast.LENGTH_SHORT).show() }
                                SetupStatus("HayalOS bildirimleri","Güncelleme, indirme, vakit ve bağlantı uyarıları.",stateText(report.notificationState),"Android 13+ izin penceresini onayla; eski sürümlerde uygulama bildirim ayarını aç.",Icons.Rounded.Notifications,"Bildirim izni", feature = "Güncelleme / İndirme / Ezan", privacy = "Yalnızca HayalOS'un kendi bildirimlerini gösterir; diğer uygulamaların içeriğini okumaz.", onOpenSettings = { if(runCatching {ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName))}.isFailure)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true) }, onLater = deferredLater){
                                    if(Build.VERSION.SDK_INT>=33 && !report.postNotifGranted)ask(Manifest.permission.POST_NOTIFICATIONS)
                                    else if(runCatching {ctx.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName))}.isFailure)setupSystem(ctx,Settings.ACTION_APPLICATION_DETAILS_SETTINGS,true)
                                }
                                SetupStatus("Diğer uygulamaların bildirimleri","HayalOS bildirim merkezi için ayrı, hassas erişim; bildirim içeriklerini okuyabilir.",stateText(report.listenerState),"Ayarlar > Bildirim erişimi > HayalOS. Dışarıdan yüklenen APK'da kısıtlı ayar uyarısı varsa Uygulama Bilgileri > Kısıtlanmış ayarlara izin ver.",Icons.Rounded.Security,"Bildirim erişimi", feature = "Bildirim Merkezi / Medya", privacy = "Bildirimler cihazda tutulur; HayCast veya üçüncü taraf sunuculara izinsiz aktarılmaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }, onLater = deferredLater){
                                    returningFromNotificationSettings = Build.VERSION.SDK_INT >= 33 && !notificationListenerGranted(ctx)
                                    setupSystem(ctx,Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                }
                                if(Build.VERSION.SDK_INT>=33 && !notificationListenerGranted(ctx))SetupAction("Kısıtlı ayar yardımı",Icons.Rounded.Settings,Modifier.fillMaxWidth()){showRestrictedHelp=true}
                                SetupAction("Bildirim kategorileri ve İzin Merkezi",Icons.Rounded.Settings,Modifier.fillMaxWidth()){ui.go("permissions")}
                                SetupSection("Bildirim önizlemesi", "Aşağıdaki metinler örnektir; gerçek güncelleme veya indirme durumu değildir.")
                                Text("↻ Güncelleme hazır — yeni sürüm indirilebilir.\n✓ İndirme tamamlandı — dosya hazır.",color=Color.White,fontSize=12.sp,lineHeight=20.sp)
                            }
                            3 -> {
                                SetupStatus("Varsayılan ana ekran","Home tuşunun HayalOS'u açması için Android ana ekran rolünü seç.",stateText(report.homeState),"1. Ana ekran ayarını aç. 2. HayalOS'u seç. 3. Varsa her zaman kullan seçeneğini onayla.",Icons.Rounded.Home,"Launcher yap", feature = "HayalOS Ana Ekran", privacy = "Yalnızca Home tuşunun HayalOS'u açmasını sağlar.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_HOME_SETTINGS) }, onLater = { step = 4 }){requestHayalOsHomeRole(ctx)}
                                if(fire)SetupStatus("Fire TV Home yönlendirmesi","Fire OS bazı sürümlerde varsayılan launcher değişimine izin vermez. Desteklenen cihazlarda isteğe bağlı erişilebilirlik hizmeti kullanılabilir.",stateText(report.fireTvAccessibilityState),"Erişilebilirlik > HayalOS Fire TV Ana Ekran Yönlendirme. Cihaz desteklemiyorsa HayalOS'u uygulamalar listesinden aç.",Icons.Rounded.SettingsRemote,"Fire TV erişimi", feature = "Fire TV Home Desteği", privacy = "Yalnızca Amazon launcher pencere olayını algılar; pencere içeriği okumaz.", onOpenSettings = { setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS) }, onLater = { step = 4 }){setupSystem(ctx,Settings.ACTION_ACCESSIBILITY_SETTINGS)}
                                SetupSection("Kumanda testi", "Yön tuşlarıyla bir kart seçin ve OK ile onaylayın.")
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                                    listOf("TV","Film","Dizi").forEachIndexed { i,label ->
                                        SetupAction((if(practice==i)"✓ " else "")+label,Icons.Rounded.PlayArrow,Modifier.weight(1f)){practice=i}
                                    }
                                }
                                if(practice>=0)Text("Seçim başarılı.",color=SetupGold,fontSize=12.sp)
                            }
                            else -> {
                                SetupSection("Kurulum özeti", "Bu ekran gerçek izin durumlarını gösterir. Kapalı izinler kurulumun bitmesini engellemez.")
                                listOf("Cihaz" to device,"Kontrol" to control,"Tema" to Themes.getOrNull(ui.cfg.theme.intValue)?.title.orEmpty(),"Bildirimler" to stateText(report.notificationState),"Bildirim erişimi" to stateText(report.listenerState),"Ana ekran" to stateText(report.homeState),"Medya" to stateText(report.mediaState),"Konum" to stateText(report.locationState),"Kumanda köprüsü" to stateText(report.remoteAccessibilityState),"Bulut Drive" to stateText(report.driveState)).forEach { (name,value) ->
                                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(.06f)).padding(8.dp)){
                                        Text(name,color=Color.White,fontSize=12.sp,modifier=Modifier.weight(1f));Text(value,color=SetupGold,fontSize=11.sp)
                                    }
                                }
                                SetupAction("İzinleri gözden geçir",Icons.Rounded.Security,Modifier.fillMaxWidth()){step=1}
                                Text("HayPlayer, HayBook, HayCast, HayFeed ve uygulamalar ana ekrandan açılır. Mevcut verileriniz korunur.",color=Color(0xFFD2DEEA),fontSize=12.sp)
                            }
                        }
                    }
                }
                if(wide)Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    SetupHero(chapter,active,Modifier.weight(.8f).fillMaxHeight(),false,motionEnabled)
                    Box(Modifier.weight(1.4f).fillMaxHeight()){content()}
                }else Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    if(!short)SetupHero(chapter,active,Modifier.fillMaxWidth().height(88.dp),true,motionEnabled)
                    Box(Modifier.weight(1f).fillMaxWidth()){content()}
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                SetupAction("Geri",Icons.Rounded.ArrowBack,Modifier.weight(1f)){if(step>0)step-- else if(completedInitially)onExit() else skipDialog=true}
                SetupAction(if(step==4)"HayalOS'u aç" else if(step==0)"Başla" else "Devam et",if(step==4)Icons.Rounded.CheckCircle else Icons.Rounded.ArrowForward,Modifier.weight(1.5f).focusRequester(nextFocus),primary=true){if(step<4)step++ else finishSetup()}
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
                Text("HayalOS şimdi açılır. İzinleri ve kurulum rehberini Ayarlar'dan yeniden açabilirsiniz.")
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

package com.hayalos.launcher

import android.Manifest
import android.content.Intent
import android.app.AppOpsManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.OpenableColumns
import android.provider.Settings
import android.content.Context
import android.content.ComponentName
import com.hayalos.launcher.service.HayalNotificationListener
import com.hayalos.launcher.service.HayalRemoteAccessibilityService
import com.hayalos.launcher.service.FireTvHomeRedirectService
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.media.session.PlaybackState
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

internal fun granted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

internal fun accessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
    val expected = ComponentName(context, service)
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
    return enabled.split(':').any { raw -> ComponentName.unflattenFromString(raw)?.let { it == expected } == true }
}

internal fun notificationListenerGranted(context: Context): Boolean {
    val expected = ComponentName(context, HayalNotificationListener::class.java)
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
    return enabled.split(':').any { raw ->
        ComponentName.unflattenFromString(raw)?.let { it == expected } == true
    }
}

internal fun nearestCityFromLastLocation(context: Context): Int? {
    val hasFineLocation = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val hasCoarseLocation = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasFineLocation && !hasCoarseLocation) return null

    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val location = manager.getProviders(true).mapNotNull { provider ->
            try {
                manager.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            }
        }.maxByOrNull { it.time } ?: return null
        Cities.indices.minByOrNull { index ->
            val city = Cities[index]
            val distance = FloatArray(1)
            Location.distanceBetween(location.latitude, location.longitude, city.lat, city.lon, distance)
            distance[0]
        }
    } catch (_: SecurityException) {
        null
    } catch (_: RuntimeException) {
        null
    }
}

internal fun mediaPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_AUDIO,
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        Manifest.permission.READ_MEDIA_AUDIO,
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO
    )
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

@Composable
fun PermissionCenterPage(ui: UiCtx, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var showRestrictedHelp by remember { mutableStateOf(false) }
    var returningFromNotificationSettings by remember { mutableStateOf(false) }
    var selectedFile by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("") }
    val lifecycleOwner = LocalLifecycleOwner.current
    val shizukuPermissionListener = remember(ctx) {
        rikka.shizuku.Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
            if (requestCode == HayalShizukuAccess.REQUEST_CODE) {
                android.os.Handler(android.os.Looper.getMainLooper()).post { refresh++ }
            }
        }
    }
    DisposableEffect(shizukuPermissionListener) {
        rikka.shizuku.Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        onDispose { rikka.shizuku.Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener) }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh++
                // Kullanıcı sistem ekranında kısıtlanmış ayar uyarısını gördükten sonra
                // HayalOS'a döndüğünde, sonraki zorunlu adımı otomatik göster.
                if (returningFromNotificationSettings) {
                    returningFromNotificationSettings = false
                    if (Build.VERSION.SDK_INT >= restrictionSdk() && !notificationListenerGranted(ctx)) {
                        showRestrictedHelp = true
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        refresh++
        if (grants.values.any { it }) {
            val nearest = nearestCityFromLastLocation(ctx)
            if (nearest != null) ui.cfg.setInt("city", ui.cfg.city, nearest)
            else Toast.makeText(ctx, "Konum izni verildi. Konum hizmetlerini açıp tekrar deneyebilirsin.", Toast.LENGTH_LONG).show()
        }
    }
    val mediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh++ }
    val microphoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refresh++
    }
    val isTvDevice = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
            selectedFolder = uri.toString()
        }
    }
    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            selectedFile = runCatching {
                ctx.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else uri.lastPathSegment ?: "Seçilen dosya"
                } ?: (uri.lastPathSegment ?: "Seçilen dosya")
            }.getOrDefault("Seçilen dosya")
        }
    }

    val report = remember(refresh) { evaluateSystemPermissions(ctx) }
    val compatibilityMatrix = remember { SystemPermissionPolicy.deviceCompatibilityMatrix() }
    val bluetoothLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh++ }
    val tvListingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }
    val h = LocalTheme.current.hues

    val permissionCategories = remember {
        listOf("Tümü", "Temel", "Bildirim", "Medya", "Kumanda", "Launcher", "Arka Plan", "HayCast", "HayPlayer", "HayBook", "Bulut", "Güncelleme", "Uyumluluk")
    }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    fun showCat(vararg cats: String): Boolean = selectedCategory == "Tümü" || selectedCategory in cats
    fun stateColor(state: SystemAccessState): Color = when (state) {
        SystemAccessState.GRANTED -> h.a
        SystemAccessState.PARTIAL,
        SystemAccessState.AWAITING_USER_APPROVAL,
        SystemAccessState.AWAITING_SERVICE_CONNECTION,
        SystemAccessState.CONFIGURATION_REQUIRED -> Color(0xFFE7C58E)
        SystemAccessState.RESTRICTED_BY_SYSTEM,
        SystemAccessState.DENIED -> Color(0xFFF29B8A)
        SystemAccessState.UNSUPPORTED,
        SystemAccessState.NOT_REQUIRED -> Ink.muted
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalFocusSection provides "permissions") {
    val categoryRailState = rememberHayalLazyListState("permissions_cats", permissionCategories.size, permissionCategories)
    Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 18.dp).verticalScroll(rememberHayalScrollState("permissions_$selectedCategory")), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageHeader("İzin ve erişim merkezi", "${report.deviceFamily} • Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • Gerçek Android API durumları", onBack)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                if (refresh > 0) "Son kontrol: güncel • Kategori: $selectedCategory" else "Merkezi izin denetimi hazır",
                color = Ink.muted, fontSize = 10.sp
            )
            GlassButton("Yeniden kontrol et", Icons.Rounded.Settings) { refresh++ }
        }
        Panel(Modifier.fillMaxWidth(), "Merkezi durum özeti") {
            Text(
                "Verildi: ${report.countByState(SystemAccessState.GRANTED)} • " +
                    "Verilmedi: ${report.countByState(SystemAccessState.DENIED)} • " +
                    "Kısmen: ${report.countByState(SystemAccessState.PARTIAL)} • " +
                    "Onay bekleniyor: ${report.countByState(SystemAccessState.AWAITING_USER_APPROVAL)} • " +
                    "Bağlantı bekleniyor: ${report.countByState(SystemAccessState.AWAITING_SERVICE_CONNECTION)}",
                color = Ink.text, fontSize = 10.sp
            )
            Text(
                "Kısıtlandı: ${report.countByState(SystemAccessState.RESTRICTED_BY_SYSTEM)} • " +
                    "Yapılandırma: ${report.countByState(SystemAccessState.CONFIGURATION_REQUIRED)} • " +
                    "Desteklemiyor: ${report.countByState(SystemAccessState.UNSUPPORTED)} • " +
                    "Gerekli değil: ${report.countByState(SystemAccessState.NOT_REQUIRED)}",
                color = Ink.muted, fontSize = 10.sp
            )
        }
        LazyRow(state = categoryRailState, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(permissionCategories.size, key = { permissionCategories[it] }) { idx ->
                val cat = permissionCategories[idx]
                GlassButton(cat, Icons.Rounded.Security, selected = selectedCategory == cat, focusKey = "perm_cat", contentId = cat, focusIndex = idx) { selectedCategory = cat }
            }
        }
        if (showCat("Temel", "Launcher", "HayCast")) Panel(Modifier.fillMaxWidth(), "Ağ, yerel ağ ve varsayılan ana ekran") {
            Text("İnternet bağlantısı: " + if (report.networkConnected) "Bağlı (${SystemAccessState.GRANTED.label})" else "Bağlantı yok", color = if (report.networkConnected) h.a else Ink.muted, fontSize = 11.sp)
            Text("Wi-Fi durumu (ACCESS_WIFI_STATE): ${report.wifiState.label}", color = stateColor(report.wifiState), fontSize = 11.sp)
            Text("mDNS / Multicast kilidi (CHANGE_WIFI_MULTICAST_STATE): ${report.multicastState.label}", color = stateColor(report.multicastState), fontSize = 11.sp)
            Text(SystemPermissionPolicy.android17LocalNetworkPlanNote(Build.VERSION.SDK_INT), color = Ink.muted, fontSize = 10.sp)
            Text("Varsayılan ana ekran (ROLE_HOME): ${report.homeState.label}", color = stateColor(report.homeState), fontSize = 11.sp)
            Text("TV kanal/izleme satırları (READ_TV_LISTINGS): ${report.readTvListingsState.label}", color = stateColor(report.readTvListingsState), fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Ağ ayarları", Icons.Rounded.Settings) {
                    openSystemSettingsSafe(ctx, Settings.ACTION_WIFI_SETTINGS, extraActions = listOf(Settings.ACTION_WIRELESS_SETTINGS))
                }
                GlassButton("Varsayılan launcher", Icons.Rounded.Home) {
                    requestHayalOsHomeRole(ctx)
                }
                if (report.readTvListingsState == SystemAccessState.DENIED) {
                    GlassButton("TV listeleri izni", Icons.Rounded.Settings) {
                        runCatching { tvListingsLauncher.launch("android.permission.READ_TV_LISTINGS") }
                            .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true) }
                    }
                }
            }
        }
        if (showCat("Bildirim", "Temel", "HayPlayer", "HayBook", "Güncelleme")) Panel(Modifier.fillMaxWidth(), "Bildirim sistemi") {
            Text("Android bildirim izni: ${report.notificationState.label}", color = stateColor(report.notificationState), fontSize = 11.sp)
            Text("HayalOS uygulama bildirimleri: " + if (report.appNotificationsEnabled) SystemAccessState.GRANTED.label else SystemAccessState.DENIED.label, color = if (report.appNotificationsEnabled) h.a else Color(0xFFF29B8A), fontSize = 11.sp)
            Text("Tanımlı bildirim kategorisi: ${report.notificationChannelCount}", color = Ink.muted, fontSize = 10.sp)
            Text("Rahatsız Etmeyin erişimi: ${report.dndState.label}", color = stateColor(report.dndState), fontSize = 11.sp)
            Text("Bildirim dinleme hizmeti: ${report.listenerState.label}", color = stateColor(report.listenerState), fontSize = 11.sp)
            Text(
                "Canlı servis bağlantısı: " + when (report.listenerState) {
                    SystemAccessState.GRANTED -> "Bağlı"
                    SystemAccessState.AWAITING_SERVICE_CONNECTION -> "İzin açık, yeniden bağlanması bekleniyor"
                    else -> "İzin bekleniyor"
                },
                color = stateColor(report.listenerState), fontSize = 11.sp
            )
            Text("Bildirim merkezi ve medya oturumları için Android'in özel Bildirim Erişimi izni gerekir. TV üreticisine göre ayar ekranının adı değişebilir.", color = Ink.muted, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Build.VERSION.SDK_INT >= 33 && !report.postNotifGranted) GlassButton("Bildirim izni", Icons.Rounded.Notifications) {
                    runCatching { notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APP_NOTIFICATION_SETTINGS) }
                }
                GlassButton(if (report.listenerState == SystemAccessState.GRANTED || report.listenerState == SystemAccessState.AWAITING_SERVICE_CONNECTION) "Erişimi yönet" else "Bildirim erişimini aç", Icons.Rounded.Notifications) {
                    returningFromNotificationSettings = Build.VERSION.SDK_INT >= restrictionSdk() && !notificationListenerGranted(ctx)
                    val opened = openSystemSettingsSafe(
                        ctx,
                        Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                        extraActions = listOf("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"),
                        helpOnFailure = "Bu cihaz bildirim erişimi ekranını sunmuyor. Cihaz ayarlarında Bildirim Erişimi menüsünü kontrol edin."
                    )
                    if (!opened) {
                        returningFromNotificationSettings = false
                        showRestrictedHelp = true
                    }
                }
                if (Build.VERSION.SDK_INT >= restrictionSdk() && !notificationListenerGranted(ctx)) GlassButton("Kısıtlı ayar adımları", Icons.Rounded.Settings) { showRestrictedHelp = true }
                GlassButton("Rahatsız Etmeyin", Icons.Rounded.Settings) {
                    openSystemSettingsSafe(
                        ctx,
                        Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS,
                        extraActions = listOf(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    )
                }
                GlassButton("Merkezi aç", Icons.Rounded.Notifications) { ui.go("notif") }
            }
        }
        if (showCat("Kumanda", "HayCast", "Temel")) Panel(Modifier.fillMaxWidth(), "Bluetooth ve cihaz bağlantısı") {
            Text("Bluetooth / Yakındaki cihazlar: ${report.bluetoothState.label}", color = stateColor(report.bluetoothState), fontSize = 11.sp)
            Text("Bluetooth tarama (BLUETOOTH_SCAN): ${SystemAccessState.NOT_REQUIRED.label}", color = Ink.muted, fontSize = 10.sp)
            Text("Yakındaki Wi-Fi cihazları (NEARBY_WIFI_DEVICES): ${SystemAccessState.NOT_REQUIRED.label}", color = Ink.muted, fontSize = 10.sp)
            Text("USB host desteği: ${if (report.usbSupported) SystemAccessState.GRANTED.label else SystemAccessState.UNSUPPORTED.label} (Bağlı: ${report.usbDeviceCount})", color = Ink.muted, fontSize = 10.sp)
            Text("Google Cast / Chromecast: ${report.castState.label} • ${HayalCastProtocol.readiness(receiverAppId = HayalCastSender.effectiveReceiverAppId(), sdkBundled = true).statusLabel} (${HayalCastSender.receiverModeLabel()})", color = stateColor(report.castState), fontSize = 10.sp)
            Text("HayCast BLE köprüsü ve Bluetooth kumanda bağlantıları için kullanılır. Doğrudan tarama izni istenmez.", color = Ink.muted, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (report.bluetoothSupported && Build.VERSION.SDK_INT >= 31 && report.bluetoothState != SystemAccessState.GRANTED) {
                    GlassButton("Bluetooth izni ver", Icons.Rounded.Settings) {
                        runCatching {
                            bluetoothLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE))
                        }.onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true) }
                    }
                }
                GlassButton("Bluetooth ayarları", Icons.Rounded.Settings) {
                    openSystemSettingsSafe(ctx, Settings.ACTION_BLUETOOTH_SETTINGS)
                }
            }
        }
        if (showCat("HayPlayer", "HayBook", "Kumanda", "Temel")) Panel(Modifier.fillMaxWidth(), "HayPlayer / HayBook mikrofonu") {
            Text("Mikrofon durumu: ${report.micState.label}", color = stateColor(report.micState), fontSize = 11.sp)
            Text("Mikrofon yalnızca HayTv Player canlı altyazı, sesli komut veya HayBook sesli özelliklerini başlattığında kullanılır. İzin vermek tek başına kayıt başlatmaz. API 34+ mikrofonlu ekran kaydı FGS türü ile korunur.",
                color = Ink.muted, fontSize = 10.sp)
            if (report.micSupported) {
                GlassButton(if (report.micState == SystemAccessState.GRANTED) "Uygulama izinlerini yönet" else "Mikrofon izni iste", Icons.Rounded.Mic) {
                    if (report.micState != SystemAccessState.GRANTED) runCatching { microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                        .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true) }
                    else openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true)
                }
            }
        }
        if (showCat("Güncelleme", "HayCast", "HayPlayer", "Arka Plan", "Launcher")) Panel(Modifier.fillMaxWidth(), "Özel sistem erişimleri ve sistem-özel yetkiler") {
            Text("Bu izinler Android tarafından ayrı güvenlik ekranlarında yönetilir. Sistem-özel yetkiler normal uygulama izni olarak sunulmaz.",
                color = Ink.muted, fontSize = 10.sp)
            Text("APK yükleme (güncellemeler): ${report.installState.label}", color = stateColor(report.installState), fontSize = 11.sp)
            GlassButton("APK yükleme iznini yönet", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri = true)
            }
            Text("Kesin alarm (namaz vakitleri / zamanlı kayıt): ${report.exactAlarmState.label}", color = stateColor(report.exactAlarmState), fontSize = 11.sp)
            if (Build.VERSION.SDK_INT >= 31) GlassButton("Kesin alarm erişimini yönet", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri = true)
            }
            Text("Güvenli sistem ayarları (WRITE_SECURE_SETTINGS): ${report.writeSecureSettingsState.label} • Yalnızca sistem/ADB yetkisi", color = stateColor(report.writeSecureSettingsState), fontSize = 10.sp)
            Text("Ekran üstünde gösterme (SYSTEM_ALERT_WINDOW): ${report.overlayState.label}", color = stateColor(report.overlayState), fontSize = 10.sp)
            Text("Sistem ayarlarını değiştirme (WRITE_SETTINGS): ${report.writeSettingsState.label}", color = stateColor(report.writeSettingsState), fontSize = 10.sp)
            Text("PiP (Resim içinde resim): ${if (report.pipSupported) SystemAccessState.GRANTED.label else SystemAccessState.UNSUPPORTED.label}", color = if (report.pipSupported) h.a else Ink.muted, fontSize = 11.sp)
            Text("Kamera: ${SystemAccessState.NOT_REQUIRED.label}" + if (report.cameraSupported) " (donanım mevcut, QR okuyucu yok)" else " (donanım yok)", color = Ink.muted, fontSize = 10.sp)
            Text("Ekran paylaşımı (MediaProjection): ${report.mediaProjectionState.label} • Her oturumda Android'in canlı onay penceresi açılır.", color = stateColor(report.mediaProjectionState), fontSize = 10.sp)
        }
        if (showCat("Kumanda", "Launcher", "HayCast")) Panel(Modifier.fillMaxWidth(), "Erişilebilirlik hizmetleri") {
            Text("Sistem uygulama değiştirici: ${report.remoteAccessibilityState.label}", color = stateColor(report.remoteAccessibilityState), fontSize = 11.sp)
            Text("Fire TV ana ekran yönlendirme: ${report.fireTvAccessibilityState.label}", color = stateColor(report.fireTvAccessibilityState), fontSize = 11.sp)
            Text("Bu özel izin Android'in Erişilebilirlik ayarlarından kullanıcı tarafından etkinleştirilir. Android 13+ dışarıdan yüklenen APK'larda 'Kısıtlanmış ayarlara izin ver' adımı gerekebilir.", color = Ink.muted, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Erişilebilirlik ayarlarını aç", Icons.Rounded.Accessibility) {
                    openSystemSettingsSafe(
                        ctx,
                        Settings.ACTION_ACCESSIBILITY_SETTINGS,
                        extraActions = listOf("com.amazon.device.settings.action.ACCESSIBILITY_SETTINGS"),
                        helpOnFailure = "Bu cihazda Erişilebilirlik ayar ekranı bulunamadı. Cihaz Ayarları > Erişilebilirlik yolunu kontrol edin."
                    )
                }
                GlassButton("Durumu yenile", Icons.Rounded.Settings) { refresh++ }
            }
        }
        if (showCat("Arka Plan", "Launcher", "Güncelleme", "HayPlayer")) Panel(Modifier.fillMaxWidth(), "Arka plan ve kullanım erişimi") {
            Text("Pil optimizasyonu istisnası: ${report.batteryState.label}", color = stateColor(report.batteryState), fontSize = 11.sp)
            Text("Android ve TV üreticileri (Xiaomi/Fire OS) arka plan işlemlerini kısıtlayabilir; sürekli çalışma veya kesin zamanlama garanti edilmez.", color = Ink.muted, fontSize = 10.sp)
            GlassButton("Pil optimizasyonu ayarlarını aç", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            }
            Text("Uygulama kullanım erişimi (PACKAGE_USAGE_STATS): ${report.usageAccessState.label}", color = stateColor(report.usageAccessState), fontSize = 11.sp)
            Text("Son kullanılan uygulamalar sırası için Android'in özel AppOps erişimidir.", color = Ink.muted, fontSize = 10.sp)
            GlassButton("Kullanım erişimini yönet", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_USAGE_ACCESS_SETTINGS)
            }
        }
        if (showCat("Launcher", "Kumanda", "Arka Plan")) Panel(Modifier.fillMaxWidth(), "İsteğe bağlı gelişmiş yetkiler (ADB / Shizuku / Root)") {
            Text(
                "ADB hata ayıklama: " + (if (report.adbEnabled) "Açık" else "Kapalı") +
                    " • WRITE_SECURE_SETTINGS: ${report.writeSecureSettingsState.label}",
                color = stateColor(report.writeSecureSettingsState), fontSize = 11.sp
            )
            Text("ADB'nin açık olması uygulamaya adb shell yetkisi vermez; bu iznin Android tarafından ayrıca verilmesi gerekir.", color = Ink.muted, fontSize = 10.sp)
            Text(
                "Shizuku: ${report.shizukuState.label}" + when {
                    !report.shizukuInstalled -> " • uygulama yüklü değil"
                    !report.shizukuBinderAvailable -> " • servis bağlı değil"
                    report.shizukuPermissionGranted -> " • HayalOS izni verildi"
                    else -> " • kullanıcı onayı gerekli"
                },
                color = stateColor(report.shizukuState), fontSize = 11.sp
            )
            if (report.shizukuInstalled && report.shizukuBinderAvailable && !report.shizukuPermissionGranted) {
                GlassButton("HayalOS için Shizuku izni iste", Icons.Rounded.Security) {
                    if (!HayalShizukuAccess.requestPermission()) {
                        Toast.makeText(ctx, "Shizuku izni açılamadı. Shizuku servisini yeniden başlatıp tekrar dene.", Toast.LENGTH_LONG).show()
                    }
                }
            } else if (!report.shizukuBinderAvailable) {
                GlassButton("Shizuku uygulamasını aç", Icons.Rounded.Settings) {
                    val launch = runCatching { ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api") }.getOrNull()
                    if (launch == null || !safeStartIntentCandidates(ctx, listOf(launch))) {
                        Toast.makeText(ctx, "Shizuku bulunamadı. İsteğe bağlı olarak yükleyip servisini başlat.", Toast.LENGTH_LONG).show()
                    }
                }
            }
            Text(
                "Root (su): " + (if (report.suBinaryPresent) "İkili bulundu — güvenlik gereği kullanılmaz" else "Tespit edilmedi (önerilen durum)"),
                color = if (report.suBinaryPresent) Color(0xFFE7C58E) else Ink.muted, fontSize = 11.sp
            )
            Text(
                "HayalOS standart Android API'leriyle çalışır; asla root istemez veya su çalıştırmaz. Android 14+ arka plan uygulama durdurma kısıtlarını aşmak için zorunlu yetki talep edilmez.",
                color = Ink.muted, fontSize = 10.sp
            )
            GlassButton("Geliştirici seçenekleri", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
            }
        }
        if (showCat("Bulut", "HayBook")) Panel(Modifier.fillMaxWidth(), "Google hesabı ve bulut yedekleme") {
            Text("Google Drive API v3 (drive.appdata): ${report.driveState.label}", color = stateColor(report.driveState), fontSize = 11.sp)
            Text(if (report.driveState == SystemAccessState.GRANTED) "Yalnızca drive.appdata kapsamı kullanılır; manuel yedekleme cihazda şifrelenir. Otomatik yedekleme için şifreli SAF klasörü kullanılabilir." else "Google Cloud Drive API/OAuth yapılandırması tamamlanmadı; paket adı ve imza SHA-1 kayıtları ile istemci kimliği gerekir. Şifreli SAF klasör yedeklemesi kullanılabilir.", color = Ink.muted, fontSize = 10.sp)
            GlassButton("Yedekleme ayarları", Icons.Rounded.Settings) { ui.go("settings") }
        }
        if (showCat("Temel")) Panel(Modifier.fillMaxWidth(), "Konum erişimi") {
            Text("Konum izni: ${report.locationState.label}", color = stateColor(report.locationState), fontSize = 11.sp)
            Text("Yalnızca hava durumu ve namaz vakitleri için ön plan konumu kullanılır. Arka plan konumu istenmez.", color = Ink.muted, fontSize = 10.sp)
            if (report.locationSupported) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton(if (report.locationState == SystemAccessState.GRANTED) "Konumdan şehir seç" else "Konum izni iste", Icons.Rounded.LocationOn) {
                        if (report.locationState != SystemAccessState.GRANTED) runCatching { locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)) }
                            .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true) }
                        else {
                            val nearest = nearestCityFromLastLocation(ctx)
                            if (nearest != null) ui.cfg.setInt("city", ui.cfg.city, nearest)
                            else Toast.makeText(ctx, "Son konum bulunamadı. Konum hizmetlerini açıp tekrar dene.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
        if (showCat("Medya", "HayPlayer", "HayBook", "HayCast")) Panel(Modifier.fillMaxWidth(), "Medya ve galeri erişimi") {
            Text("${report.mediaState.label} (${report.mediaGrantedCount}/${report.mediaTotalCount})", color = stateColor(report.mediaState), fontSize = 11.sp)
            Text(
                if (isTvDevice) "TV cihazlarında yerel video/ses ve USB dosyaları için Android dosya seçicisi veya medya izinleri kullanılır."
                else "Şu An Ne Çalıyor bilgisi bildirim erişimini kullanır. Android 14+ seçili fotoğraf/video (kısmi) erişimi desteklenir.",
                color = Ink.muted, fontSize = 10.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Medya izinlerini iste", Icons.Rounded.MusicNote) {
                    runCatching { mediaLauncher.launch(mediaPermissions()) }
                        .onFailure { openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true) }
                }
                GlassButton("Medya merkezini aç", Icons.Rounded.PlayArrow) { ui.go("nowplaying") }
            }
        }
        if (showCat("Medya", "HayBook", "HayCast", "HayPlayer", "Güncelleme", "Bulut")) Panel(Modifier.fillMaxWidth(), "Dosya, USB ve kalıcı klasör (SAF)") {
            Text("Dosya, PDF/EPUB ve USB erişimi geniş depolama izni yerine Android'in güvenli SAF seçicisiyle yapılır. Kalıcı izinli öğe sayısı: ${report.safPersistedCount}", color = Ink.muted, fontSize = 10.sp)
            if (selectedFile.isNotBlank()) Text("Dosya: $selectedFile", color = h.a, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (selectedFolder.isNotBlank()) Text("Klasör: $selectedFolder", color = h.a, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton("Dosya seç", Icons.Rounded.FolderOpen) {
                    runCatching { fileLauncher.launch(arrayOf("*/*")) }
                        .onFailure { Toast.makeText(ctx, "Bu cihazda dosya seçici uygulaması bulunamadı.", Toast.LENGTH_LONG).show() }
                }
                GlassButton("Klasör seç", Icons.Rounded.FolderOpen) {
                    runCatching { folderLauncher.launch(null) }
                        .onFailure { Toast.makeText(ctx, "Bu cihazda klasör seçici uygulaması bulunamadı.", Toast.LENGTH_LONG).show() }
                }
            }
        }
        if (showCat("Uyumluluk")) Panel(Modifier.fillMaxWidth(), "Cihaz uyumluluk matrisi (Android 8–17+)") {
            compatibilityMatrix.forEach { row ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.05f)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${row.deviceType} (${row.androidRange})", color = h.a, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Home: ${row.homeRole} • Erişilebilirlik: ${row.accessibility}", color = Ink.text, fontSize = 10.sp)
                    Text("Bildirim: ${row.notificationListener} • Alarm: ${row.exactAlarm}", color = Ink.muted, fontSize = 9.sp)
                    Text("Ekran paylaşımı: ${row.mediaProjection} • BLE/NSD: ${row.bleAndNsd}", color = Ink.muted, fontSize = 9.sp)
                    Text(row.notes, color = Ink.muted, fontSize = 9.sp)
                }
            }
        }
        if (showCat("Temel", "Launcher", "Bildirim", "Medya", "Kumanda", "Arka Plan", "HayCast", "HayPlayer", "HayBook", "Güncelleme", "Bulut")) Panel(Modifier.fillMaxWidth(), "Uygulama izinleri") {
            Text("Android izin yöneticisinden tüm izinleri ve son erişimleri görüntüleyebilirsin.", color = Ink.muted, fontSize = 10.sp)
            GlassButton("HayalOS uygulama izinleri", Icons.Rounded.Settings) {
                openSystemSettingsSafe(ctx, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri = true)
            }
        }
    }
    if (showRestrictedHelp) {
        HayalDialogFocusGuard("permissions_restricted_dialog")
        AlertDialog(
            onDismissRequest = { showRestrictedHelp = false },
            title = { Text("Android kısıtlanmış ayarı") },
            text = { Text("Bu güvenlik uyarısı Android tarafından gösterilir; HayalOS bunu kendi başına kaldıramaz. Şimdi şu adımları uygula:\n\n1. ‘Uygulama bilgilerini aç’ düğmesine bas.\n2. HayalOS Uygulama bilgileri ekranında sağ üstteki ⋮ menüsünü aç ve ‘Kısıtlanmış ayarlara izin ver’ seçeneğini seç. Xiaomi/Redmi/POCO sürümünde bu seçenek görünmüyorsa sayfanın en altına kadar kaydır.\n3. Telefon PIN'i veya parmak iziyle onayla.\n4. HayalOS'a dön, ‘Bildirim erişimini aç’ düğmesine tekrar bas ve ‘HayalOS Bildirim Köprüsü’ erişimini etkinleştir.\n\n‘Kısıtlanmış ayarlara izin ver’ seçeneği görünmüyorsa bildirim erişimi ekranına dön, HayalOS anahtarına dokunup çıkan ‘Kısıtlanmış ayar’ uyarısında TAMAM'a bas; ardından bu adımları tekrar uygula. Android bu izni kullanıcı onayı olmadan açtırmaz.") },
            confirmButton = { TextButton(onClick = {
                showRestrictedHelp = false
                openSystemSettingsSafe(
                    ctx,
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    packageUri = true,
                    helpOnFailure = "Uygulama bilgileri ekranı açılamadı. Cihaz Ayarları > Uygulamalar > HayalOS yolunu izleyin."
                )
            }) { Text("Uygulama bilgilerini aç") } },
            dismissButton = { TextButton(onClick = { showRestrictedHelp = false }) { Text("Kapat") } }
        )
    }
    }
}

private fun restrictionSdk(): Int = 33

@Composable
fun NowPlayingPage(ui: UiCtx, onBack: () -> Unit) {
    val h = LocalTheme.current.hues
    val media = ui.live.media
    Column(Modifier.fillMaxSize().padding(horizontal = 30.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageHeader("Şu An Ne Çalıyor?", "Aktif medya oturumu • medya uygulamasının oynatma kontrolleri", onBack)
        if (!ui.live.mediaPermission) {
            Panel(Modifier.fillMaxWidth(), "Medya erişimi gerekli") {
                Text("Medya oturumlarını görmek ve kontrol etmek için HayalOS Bildirim Erişimi gerekir.", color = Ink.muted, fontSize = 12.sp)
                GlassButton("İzin ve erişim merkezini aç", Icons.Rounded.Notifications) { ui.go("permissions") }
            }
        } else if (media == null) {
            Panel(Modifier.fillMaxWidth(), "Aktif medya yok") {
                Text("Bir müzik veya video uygulamasında oynatmayı başlat. Desteklenen medya oturumu burada görünecek.", color = Ink.muted, fontSize = 12.sp)
                GlassButton("Bildirim merkezine git", Icons.Rounded.Notifications) { ui.go("notif") }
            }
        } else {
            Panel(Modifier.fillMaxWidth(), "Şimdi oynatılıyor") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(Modifier.size(112.dp)) {
                        if (media.art != null) androidx.compose.foundation.Image(media.art, null, Modifier.fillMaxSize())
                        else Icon(Icons.Rounded.MusicNote, null, tint = h.a, modifier = Modifier.align(Alignment.Center).size(70.dp))
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(media.title, color = Ink.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(media.artist.ifBlank { "Sanatçı bilgisi yok" }, color = h.a, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(media.app, color = Ink.muted, fontSize = 12.sp)
                        Text(if (media.playing) "Oynatılıyor" else "Duraklatıldı", color = Ink.muted, fontSize = 11.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    GlassButton("Önceki", Icons.Rounded.SkipPrevious) { runCatching { media.controller.transportControls.skipToPrevious() } }
                    GlassButton(if (media.playing) "Duraklat" else "Oynat", if (media.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow) {
                        runCatching { if (media.playing) media.controller.transportControls.pause() else media.controller.transportControls.play() }
                    }
                    GlassButton("Sonraki", Icons.Rounded.SkipNext) { runCatching { media.controller.transportControls.skipToNext() } }
                }
            }
        }
        Panel(Modifier.fillMaxWidth(), "Medya kontrolü hakkında") {
            Text("Kontroller aktif medya uygulamasının MediaSession desteğine bağlıdır. Bazı TV uygulamaları sonraki/önceki parça veya duraklatma komutlarını desteklemeyebilir.", color = Ink.muted, fontSize = 10.sp)
        }
    }
}

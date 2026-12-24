package com.hayalos.launcher

import android.Manifest
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.hayalos.launcher.service.FireTvHomeRedirectService
import com.hayalos.launcher.service.HayalNotificationListener
import com.hayalos.launcher.service.HayalRemoteAccessibilityService

/**
 * Gerçek Android API sonuçlarını yansıtan merkezi izin durumu.
 * Kullanıcı izin vermeden veya servis bağlanmadan asla GRANTED döndürülmez.
 */
enum class SystemAccessState(val label: String) {
    GRANTED("Verildi"),
    DENIED("Verilmedi"),
    PARTIAL("Kısmen verildi"),
    AWAITING_USER_APPROVAL("Kullanıcı onayı bekleniyor"),
    RESTRICTED_BY_SYSTEM("Sistem tarafından kısıtlandı"),
    UNSUPPORTED("Cihaz desteklemiyor"),
    AWAITING_SERVICE_CONNECTION("Servis bağlantısı bekleniyor"),
    CONFIGURATION_REQUIRED("Yapılandırma gerekiyor"),
    NOT_REQUIRED("Bu özellik için gerekli değil")
}

enum class PermissionCategory(val label: String) {
    TEMEL("Temel"),
    LAUNCHER("Launcher"),
    BILDIRIM("Bildirim"),
    MEDYA("Medya"),
    KUMANDA("Kumanda"),
    ARKA_PLAN("Arka Plan"),
    HAYCAST("HayCast"),
    HAYPLAYER("HayPlayer"),
    HAYBOOK("HayBook"),
    GUNCELLEME("Güncelleme"),
    BULUT("Bulut")
}

data class SystemPermissionEntry(
    val id: String,
    val title: String,
    val permissionName: String,
    val category: PermissionCategory,
    val apiRange: String,
    val description: String,
    val relatedFeature: String,
    val state: SystemAccessState,
    val detail: String = "",
    val directions: String = "",
    val isSpecialAccess: Boolean = false,
    val isSystemOnly: Boolean = false
)

data class DeviceCompatibilityRow(
    val deviceType: String,
    val androidRange: String,
    val homeRole: String,
    val accessibility: String,
    val notificationListener: String,
    val exactAlarm: String,
    val mediaProjection: String,
    val bleAndNsd: String,
    val notes: String
)

data class SystemPermissionReport(
    val deviceFamily: String,
    val isTvDevice: Boolean,
    val isFireTv: Boolean,
    val networkConnected: Boolean,
    val wifiState: SystemAccessState,
    val multicastState: SystemAccessState,
    val homeState: SystemAccessState,
    val postNotifGranted: Boolean,
    val appNotificationsEnabled: Boolean,
    val notificationState: SystemAccessState,
    val notificationChannelCount: Int,
    val dndState: SystemAccessState,
    val listenerState: SystemAccessState,
    val listenerConnected: Boolean,
    val remoteAccessibilityState: SystemAccessState,
    val remoteAccessibilityConnected: Boolean,
    val fireTvAccessibilityState: SystemAccessState,
    val fireTvAccessibilityConnected: Boolean,
    val bluetoothSupported: Boolean,
    val bluetoothState: SystemAccessState,
    val micSupported: Boolean,
    val micState: SystemAccessState,
    val locationSupported: Boolean,
    val locationState: SystemAccessState,
    val cameraSupported: Boolean,
    val pipSupported: Boolean,
    val usbSupported: Boolean,
    val usbDeviceCount: Int,
    val mediaState: SystemAccessState,
    val mediaGrantedCount: Int,
    val mediaTotalCount: Int,
    val exactAlarmState: SystemAccessState,
    val batteryState: SystemAccessState,
    val usageAccessState: SystemAccessState,
    val installState: SystemAccessState,
    val overlayState: SystemAccessState,
    val writeSettingsState: SystemAccessState,
    val writeSecureSettingsState: SystemAccessState,
    val readTvListingsState: SystemAccessState,
    val mediaProjectionState: SystemAccessState,
    val driveState: SystemAccessState,
    val castState: SystemAccessState,
    val adbEnabled: Boolean,
    val shizukuInstalled: Boolean,
    val shizukuBinderAvailable: Boolean,
    val shizukuPermissionGranted: Boolean,
    val shizukuState: SystemAccessState,
    val suBinaryPresent: Boolean,
    val safPersistedCount: Int,
    val requestedPermissions: Set<String>,
    val entries: List<SystemPermissionEntry>
) {
    fun countByState(state: SystemAccessState): Int = entries.count { it.state == state }
}

/**
 * Saf JVM'de test edilebilen merkezi izin durum çözümleyicileri.
 */
object SystemPermissionPolicy {
    fun resolveRuntimeState(
        supported: Boolean,
        granted: Boolean,
        restricted: Boolean = false
    ): SystemAccessState = when {
        !supported -> SystemAccessState.UNSUPPORTED
        granted -> SystemAccessState.GRANTED
        restricted -> SystemAccessState.RESTRICTED_BY_SYSTEM
        else -> SystemAccessState.DENIED
    }

    fun resolveMediaState(
        sdkInt: Int,
        grantedCount: Int,
        totalCount: Int,
        visualUserSelectedGranted: Boolean = false
    ): SystemAccessState = when {
        totalCount <= 0 -> SystemAccessState.UNSUPPORTED
        sdkInt >= 34 && grantedCount >= totalCount -> SystemAccessState.GRANTED
        sdkInt >= 34 && (visualUserSelectedGranted || grantedCount > 0) -> SystemAccessState.PARTIAL
        grantedCount >= totalCount -> SystemAccessState.GRANTED
        grantedCount > 0 -> SystemAccessState.PARTIAL
        else -> SystemAccessState.DENIED
    }

    fun resolveSpecialServiceState(
        applicable: Boolean,
        enabledInSettings: Boolean,
        connected: Boolean,
        restrictedBySystem: Boolean = false
    ): SystemAccessState = when {
        !applicable -> SystemAccessState.NOT_REQUIRED
        enabledInSettings && connected -> SystemAccessState.GRANTED
        enabledInSettings && !connected -> SystemAccessState.AWAITING_SERVICE_CONNECTION
        restrictedBySystem -> SystemAccessState.RESTRICTED_BY_SYSTEM
        else -> SystemAccessState.DENIED
    }

    fun resolveBluetoothState(
        supported: Boolean,
        sdkInt: Int,
        connectGranted: Boolean,
        advertiseGranted: Boolean
    ): SystemAccessState = when {
        !supported -> SystemAccessState.UNSUPPORTED
        sdkInt < 31 -> SystemAccessState.GRANTED
        connectGranted && advertiseGranted -> SystemAccessState.GRANTED
        connectGranted || advertiseGranted -> SystemAccessState.PARTIAL
        else -> SystemAccessState.DENIED
    }

    fun resolveExactAlarmState(
        sdkInt: Int,
        allowed: Boolean
    ): SystemAccessState = when {
        sdkInt < 31 -> SystemAccessState.GRANTED
        allowed -> SystemAccessState.GRANTED
        else -> SystemAccessState.DENIED
    }

    fun resolveNotificationState(
        sdkInt: Int,
        postGranted: Boolean,
        appNotificationsEnabled: Boolean
    ): SystemAccessState = when {
        sdkInt >= 33 && !postGranted -> SystemAccessState.DENIED
        !appNotificationsEnabled -> SystemAccessState.DENIED
        else -> SystemAccessState.GRANTED
    }

    fun resolveOptionalDeclaredState(
        declaredInManifest: Boolean,
        granted: Boolean,
        isSystemOnly: Boolean = false
    ): SystemAccessState = when {
        !declaredInManifest -> SystemAccessState.NOT_REQUIRED
        granted -> SystemAccessState.GRANTED
        isSystemOnly -> SystemAccessState.RESTRICTED_BY_SYSTEM
        else -> SystemAccessState.DENIED
    }

    fun resolveExternalConfigState(configured: Boolean): SystemAccessState =
        if (configured) SystemAccessState.GRANTED else SystemAccessState.CONFIGURATION_REQUIRED

    fun resolveElevatedToolState(
        toolAvailable: Boolean,
        permissionGranted: Boolean,
        requiresManualSetup: Boolean = true
    ): SystemAccessState = when {
        permissionGranted -> SystemAccessState.GRANTED
        toolAvailable && requiresManualSetup -> SystemAccessState.CONFIGURATION_REQUIRED
        toolAvailable -> SystemAccessState.AWAITING_USER_APPROVAL
        else -> SystemAccessState.NOT_REQUIRED
    }

    fun resolveShizukuState(
        managerInstalled: Boolean,
        binderAvailable: Boolean,
        permissionGranted: Boolean
    ): SystemAccessState = when {
        !managerInstalled -> SystemAccessState.NOT_REQUIRED
        !binderAvailable -> SystemAccessState.AWAITING_SERVICE_CONNECTION
        permissionGranted -> SystemAccessState.GRANTED
        else -> SystemAccessState.AWAITING_USER_APPROVAL
    }

    fun android17LocalNetworkPlanNote(sdkInt: Int): String =
        if (sdkInt >= 37) {
            "Android 17+ yerel ağ izni (ACCESS_LOCAL_NETWORK) aktif: HayCast NSD/mDNS ve LAN keşfi öncesi çalışma zamanı onayı istenecek."
        } else {
            "Uyumluluk planı: Android 17 (API 37) ile gelecek ACCESS_LOCAL_NETWORK izni için NSD/mDNS ve yerel ağ erişimleri merkezi denetime bağlıdır (şu an API $sdkInt)."
        }

    fun deviceCompatibilityMatrix(): List<DeviceCompatibilityRow> = listOf(
        DeviceCompatibilityRow(
            deviceType = "Android TV",
            androidRange = "Android 8.0–14+",
            homeRole = "Genelde destekli (ROLE_HOME)",
            accessibility = "Destekli (bazı OEM'lerde alt menüde)",
            notificationListener = "Destekli (Android 13+ kısıtlı ayar)",
            exactAlarm = "API 31+ kullanıcı izni gerekir",
            mediaProjection = "Her oturumda sistem onayı (DRM siyah)",
            bleAndNsd = "BLE donanıma bağlı; NSD/MulticastLock etkin",
            notes = "Standart Leanback deneyimi. Kumanda Menü tek: Tüm Uygulamalar, çift: Arka Plan."
        ),
        DeviceCompatibilityRow(
            deviceType = "Google TV",
            androidRange = "Android 10–14+",
            homeRole = "Sınırlı; varsayılan launcher OEM'e göre değişir",
            accessibility = "Destekli (kısıtlı ayar gerekebilir)",
            notificationListener = "Destekli (Android 13+ kısıtlı ayar)",
            exactAlarm = "API 33+ varsayılan kapalı",
            mediaProjection = "Her oturumda sistem onayı",
            bleAndNsd = "BLE ve NSD destekli",
            notes = "Android 14+ üçüncü taraf uygulama durdurma kısıtlıdır; Uygulama Bilgileri > Zorla Durdur kullanılır."
        ),
        DeviceCompatibilityRow(
            deviceType = "Xiaomi Mi Box",
            androidRange = "Android 8.1–14",
            homeRole = "ROLE_HOME / Sistem ayarından seçim",
            accessibility = "Destekli (pil tasarrufu servisi kesebilir)",
            notificationListener = "Yeniden bağlanma gerekebilir",
            exactAlarm = "API 31+ özel izin",
            mediaProjection = "Her oturumda sistem onayı",
            bleAndNsd = "MulticastLock mDNS için kritik",
            notes = "MIUI/TV optimizasyonu servisleri ayırabilir; requestRebind otomatik denenir."
        ),
        DeviceCompatibilityRow(
            deviceType = "Xiaomi Mi Stick",
            androidRange = "Android 9–11/12+",
            homeRole = "Varsayılan seçim sınırlı olabilir",
            accessibility = "Düşük RAM nedeniyle sistem kapatabilir",
            notificationListener = "Kısmi/gecikmeli bağlantı",
            exactAlarm = "Android 11 ve altında otomatik; 12+ izin",
            mediaProjection = "Düşük RAM'de oturum sonlanabilir",
            bleAndNsd = "MulticastLock önerilir",
            notes = "Arka plan kısıtları agresiftir; pil optimizasyonu istisnası kullanıcı tercihidir."
        ),
        DeviceCompatibilityRow(
            deviceType = "Fire TV Stick",
            androidRange = "Fire OS 6–8 (Android 7.1–11 tabanlı)",
            homeRole = "Amazon Home korumalı; ROLE_HOME kilitli",
            accessibility = "FireTvHomeRedirectService isteğe bağlı",
            notificationListener = "Fire OS menüsü kısıtlı olabilir",
            exactAlarm = "Fire OS 8 (API 30) altında otomatik",
            mediaProjection = "DRM ve Fire OS kısıtlarına tabi",
            bleAndNsd = "BLE sınırlı; LAN/NSD destekli",
            notes = "Amazon Home tuşunu tamamen değiştirmek Fire OS tarafından engellenir; yönlendirme yardımcısı isteğe bağlıdır."
        ),
        DeviceCompatibilityRow(
            deviceType = "Android TV Box (Üçüncü taraf)",
            androidRange = "Android 8–14",
            homeRole = "Çoğunlukla destekli",
            accessibility = "Üretici arayüzüne göre değişir",
            notificationListener = "Bazı ROM'larda ekran gizli",
            exactAlarm = "API 31+ özel izin",
            mediaProjection = "Donanım kodlayıcıya bağlı",
            bleAndNsd = "BT çipi olmayabilir (Cihaz desteklemiyor)",
            notes = "USB host ve Ethernet yaygındır; eksik özel ekranlarda sistem ayarlarına güvenli dönüş yapılır."
        ),
        DeviceCompatibilityRow(
            deviceType = "Telefon",
            androidRange = "Android 8.0–15/16+",
            homeRole = "Tam destekli (ROLE_HOME)",
            accessibility = "Android 13+ sideload kısıtlı ayar",
            notificationListener = "Android 13+ kısıtlı ayar",
            exactAlarm = "API 33+ varsayılan kapalı",
            mediaProjection = "API 34+ tek uygulama veya tüm ekran",
            bleAndNsd = "BLE/NSD tam destekli; API 37 LAN izni planlı",
            notes = "Android 14+ seçili medya (PARTIAL) desteği ve PiP tam etkindir."
        ),
        DeviceCompatibilityRow(
            deviceType = "Tablet",
            androidRange = "Android 8.0–15/16+",
            homeRole = "Tam destekli (ROLE_HOME)",
            accessibility = "Android 13+ sideload kısıtlı ayar",
            notificationListener = "Android 13+ kısıtlı ayar",
            exactAlarm = "API 33+ varsayılan kapalı",
            mediaProjection = "API 34+ tek uygulama veya tüm ekran",
            bleAndNsd = "BLE/NSD tam destekli",
            notes = "Çoklu pencere, PiP ve klavye/fare girişi desteklenir."
        )
    )
}

/**
 * Kumanda tek/çift/uzun basma süreleri için güvenli sınırlandırma yardımcı sınıfı.
 * Varsayılanlar mevcut HayalOS davranışını birebir korur.
 */
object RemoteTimingPolicy {
    const val DEFAULT_LONG_PRESS_MS = 550L
    const val DEFAULT_DOUBLE_PRESS_MS = 380L
    const val DEFAULT_MENU_DOUBLE_PRESS_MS = 650L
    const val DEFAULT_BACK_ESCAPE_MS = 1200L
    const val DEFAULT_REPEAT_MS = 180L

    val LONG_PRESS_OPTIONS = listOf(400L, 550L, 750L, 1000L, 1250L)
    val DOUBLE_PRESS_OPTIONS = listOf(280L, 380L, 500L, 650L, 800L)
    val MENU_DOUBLE_PRESS_OPTIONS = listOf(450L, 650L, 850L, 1050L)
    val BACK_ESCAPE_OPTIONS = listOf(800L, 1200L, 1800L, 2400L)
    val REPEAT_OPTIONS = listOf(100L, 140L, 180L, 250L, 350L)

    fun clampLongPress(value: Long): Long = value.coerceIn(350L, 1800L)
    fun clampDoublePress(value: Long): Long = value.coerceIn(200L, 900L)
    fun clampMenuDoublePress(value: Long): Long = value.coerceIn(300L, 1200L)
    fun clampBackEscape(value: Long): Long = value.coerceIn(600L, 3000L)
    fun clampRepeatMs(value: Long): Long = value.coerceIn(80L, 500L)

    fun nextOption(current: Long, options: List<Long>): Long {
        val idx = options.indexOfFirst { it == current }
        return if (idx < 0) options.first() else options[(idx + 1) % options.size]
    }
}

/**
 * Bildirim okundu/okunmadı ve uygulama bazlı sessize alma durumları için saf Kotlin yardımcısı.
 */
class NotificationStateStore(
    initialReadKeys: Set<String> = emptySet(),
    initialMutedPackages: Set<String> = emptySet()
) {
    private val readKeys = initialReadKeys.toMutableSet()
    private val mutedPackages = initialMutedPackages.toMutableSet()

    @Synchronized
    fun isRead(key: String): Boolean = key in readKeys

    @Synchronized
    fun markRead(key: String): Boolean = readKeys.add(key)

    @Synchronized
    fun markAllRead(keys: Collection<String>): Boolean = readKeys.addAll(keys)

    @Synchronized
    fun removeKey(key: String) {
        readKeys.remove(key)
    }

    @Synchronized
    fun clearReadKeys() {
        readKeys.clear()
    }

    @Synchronized
    fun prune(activeKeys: Set<String>) {
        readKeys.retainAll(activeKeys)
    }

    @Synchronized
    fun unreadCount(allKeys: Collection<String>): Int =
        allKeys.asSequence().distinct().count { it !in readKeys && it.isNotBlank() }

    @Synchronized
    fun isMuted(pkg: String): Boolean = pkg in mutedPackages

    @Synchronized
    fun toggleMute(pkg: String): Boolean {
        if (pkg.isBlank()) return false
        return if (!mutedPackages.add(pkg)) {
            mutedPackages.remove(pkg)
            false
        } else true
    }

    @Synchronized
    fun readSnapshot(): Set<String> = readKeys.toSet()

    @Synchronized
    fun mutedSnapshot(): Set<String> = mutedPackages.toSet()
}

internal fun detectDeviceFamily(context: Context): String {
    val pm = context.packageManager
    val isFire = Build.MANUFACTURER.equals("Amazon", ignoreCase = true) ||
        Build.BRAND.equals("Amazon", ignoreCase = true) ||
        Build.DEVICE.startsWith("aft", ignoreCase = true)
    val modelLower = "${Build.MANUFACTURER} ${Build.BRAND} ${Build.MODEL} ${Build.DEVICE}".lowercase()
    val isMiTv = modelLower.contains("mitv") || modelLower.contains("mibox") ||
        modelLower.contains("mdz-") || modelLower.contains("xiaomi") && (
        pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
        )
    val isTv = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)
    return when {
        isFire -> "Fire TV"
        isMiTv -> "Xiaomi Mi Box / Mi Stick"
        isTv -> "Android TV / Google TV / TV Box"
        context.resources.configuration.smallestScreenWidthDp >= 600 -> "Tablet"
        else -> "Telefon"
    }
}

internal fun isFireTvDevice(): Boolean =
    Build.MANUFACTURER.equals("Amazon", ignoreCase = true) ||
        Build.BRAND.equals("Amazon", ignoreCase = true) ||
        Build.DEVICE.startsWith("aft", ignoreCase = true)

internal fun hasSystemFeatureSafe(context: Context, feature: String): Boolean =
    runCatching { context.packageManager.hasSystemFeature(feature) }.getOrDefault(false)

internal fun isNetworkConnected(context: Context): Boolean = runCatching {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH))
}.getOrDefault(false)

internal fun isBluetoothSupported(context: Context): Boolean =
    hasSystemFeatureSafe(context, PackageManager.FEATURE_BLUETOOTH) ||
        hasSystemFeatureSafe(context, PackageManager.FEATURE_BLUETOOTH_LE)

internal fun isMicrophoneSupported(context: Context): Boolean =
    hasSystemFeatureSafe(context, PackageManager.FEATURE_MICROPHONE)

internal fun isCameraSupported(context: Context): Boolean =
    hasSystemFeatureSafe(context, PackageManager.FEATURE_CAMERA_ANY)

internal fun isLocationSupported(context: Context): Boolean =
    hasSystemFeatureSafe(context, PackageManager.FEATURE_LOCATION) ||
        hasSystemFeatureSafe(context, PackageManager.FEATURE_LOCATION_NETWORK) ||
        hasSystemFeatureSafe(context, PackageManager.FEATURE_LOCATION_GPS)

internal fun isPipSupported(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        hasSystemFeatureSafe(context, PackageManager.FEATURE_PICTURE_IN_PICTURE)

internal fun isUsbHostSupported(context: Context): Boolean =
    hasSystemFeatureSafe(context, PackageManager.FEATURE_USB_HOST)

internal fun usbConnectedDeviceCount(context: Context): Int = runCatching {
    (context.getSystemService(Context.USB_SERVICE) as? UsbManager)?.deviceList?.size ?: 0
}.getOrDefault(0)

internal fun isUsageAccessGranted(context: Context): Boolean = runCatching {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
    val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, context.applicationInfo.uid, context.packageName)
    mode == AppOpsManager.MODE_ALLOWED
}.getOrDefault(false)

internal fun isBatteryOptimizationExempt(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M || runCatching {
        (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)
            ?.isIgnoringBatteryOptimizations(context.packageName) == true
    }.getOrDefault(false)

internal fun isExactAlarmAllowed(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S || runCatching {
        (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)
            ?.canScheduleExactAlarms() == true
    }.getOrDefault(false)

internal fun isNotificationsAllowed(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.N || runCatching {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)
            ?.areNotificationsEnabled() == true
    }.getOrDefault(false)

internal fun isDndPolicyGranted(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M || runCatching {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)
            ?.isNotificationPolicyAccessGranted == true
    }.getOrDefault(false)

internal fun isHomeRoleAvailable(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val manager = runCatching { context.getSystemService(RoleManager::class.java) }.getOrNull()
        if (manager != null && manager.isRoleAvailable(RoleManager.ROLE_HOME)) return true
    }
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    return runCatching { context.packageManager.resolveActivity(homeIntent, 0) != null }.getOrDefault(false)
}

internal fun isDefaultHomeSelected(context: Context): Boolean = runCatching {
    context.packageManager.resolveActivity(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
        PackageManager.MATCH_DEFAULT_ONLY
    )?.activityInfo?.packageName == context.packageName
}.getOrDefault(false)

internal fun hasManifestPermission(context: Context, permission: String): Boolean = runCatching {
    val pkg = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
    pkg.requestedPermissions.orEmpty().contains(permission)
}.getOrDefault(false)

internal fun isRuntimePermissionGranted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

internal fun isAdbEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
}.getOrDefault(false)

internal fun isPackageInstalledSafe(context: Context, pkg: String): Boolean = runCatching {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(pkg, 0)
    }
    true
}.getOrDefault(false)

internal fun isSuBinaryPresent(): Boolean = runCatching {
    // Yalnızca pasif dosya varlık kontrolü; su komutu asla çalıştırılmaz.
    listOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su").any { java.io.File(it).exists() }
}.getOrDefault(false)

internal fun isAccessibilityServiceEnabledCentral(context: Context, service: Class<*>): Boolean = runCatching {
    val expected = ComponentName(context, service)
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
    enabled.split(':').any { raw -> ComponentName.unflattenFromString(raw)?.let { it == expected } == true }
}.getOrDefault(false)

internal fun isNotificationListenerEnabledCentral(context: Context): Boolean = runCatching {
    val expected = ComponentName(context, HayalNotificationListener::class.java)
    if (Build.VERSION.SDK_INT >= 27) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (nm?.isNotificationListenerAccessGranted(expected) == true) return true
    }
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
    enabled.split(':').any { raw -> ComponentName.unflattenFromString(raw)?.let { it == expected } == true }
}.getOrDefault(false)

/**
 * Kurulum ekranı ve İzin Merkezi'nin tek kaynak olarak kullandığı gerçek Android API denetimi.
 */
internal fun evaluateSystemPermissions(context: Context): SystemPermissionReport {
    val pm = context.packageManager
    val requested = runCatching {
        pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty().toSet()
    }.getOrDefault(emptySet())
    val sdk = Build.VERSION.SDK_INT
    val isTv = hasSystemFeatureSafe(context, PackageManager.FEATURE_LEANBACK) ||
        hasSystemFeatureSafe(context, PackageManager.FEATURE_TELEVISION)
    val isFire = isFireTvDevice()
    val family = detectDeviceFamily(context)
    val networkConnected = isNetworkConnected(context)
    val wifiState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = Manifest.permission.ACCESS_WIFI_STATE in requested,
        granted = isRuntimePermissionGranted(context, Manifest.permission.ACCESS_WIFI_STATE)
    )
    val multicastState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = Manifest.permission.CHANGE_WIFI_MULTICAST_STATE in requested,
        granted = isRuntimePermissionGranted(context, Manifest.permission.CHANGE_WIFI_MULTICAST_STATE)
    )
    val homeAvailable = isHomeRoleAvailable(context)
    val homeSelected = isDefaultHomeSelected(context)
    val homeState = when {
        !homeAvailable -> SystemAccessState.UNSUPPORTED
        homeSelected -> SystemAccessState.GRANTED
        else -> SystemAccessState.DENIED
    }
    val postNotifGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        isRuntimePermissionGranted(context, Manifest.permission.POST_NOTIFICATIONS)
    val appNotificationsEnabled = isNotificationsAllowed(context)
    val notificationState = SystemPermissionPolicy.resolveNotificationState(sdk, postNotifGranted, appNotificationsEnabled)
    val channelCount = if (sdk >= 26) runCatching {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.notificationChannels?.size ?: 0
    }.getOrDefault(0) else 0
    val dndState = if (isDndPolicyGranted(context)) SystemAccessState.GRANTED else SystemAccessState.DENIED

    val listenerEnabled = isNotificationListenerEnabledCentral(context)
    val listenerConnected = HayalNotificationListener.connected
    val listenerState = SystemPermissionPolicy.resolveSpecialServiceState(
        applicable = true,
        enabledInSettings = listenerEnabled,
        connected = listenerConnected,
        restrictedBySystem = false
    )

    val remoteEnabled = isAccessibilityServiceEnabledCentral(context, HayalRemoteAccessibilityService::class.java)
    val remoteConnected = HayalRemoteAccessibilityService.connected
    val remoteState = SystemPermissionPolicy.resolveSpecialServiceState(
        applicable = true,
        enabledInSettings = remoteEnabled,
        connected = remoteConnected,
        restrictedBySystem = false
    )

    val fireEnabled = isAccessibilityServiceEnabledCentral(context, FireTvHomeRedirectService::class.java)
    val fireConnected = FireTvHomeRedirectService.connected
    val fireState = SystemPermissionPolicy.resolveSpecialServiceState(
        applicable = isFire,
        enabledInSettings = fireEnabled,
        connected = fireConnected,
        restrictedBySystem = false
    )

    val btSupported = isBluetoothSupported(context)
    val btState = SystemPermissionPolicy.resolveBluetoothState(
        supported = btSupported,
        sdkInt = sdk,
        connectGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            isRuntimePermissionGranted(context, Manifest.permission.BLUETOOTH_CONNECT),
        advertiseGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            isRuntimePermissionGranted(context, Manifest.permission.BLUETOOTH_ADVERTISE)
    )
    val micSupported = isMicrophoneSupported(context)
    val micState = SystemPermissionPolicy.resolveRuntimeState(
        supported = micSupported,
        granted = isRuntimePermissionGranted(context, Manifest.permission.RECORD_AUDIO)
    )
    val locSupported = isLocationSupported(context)
    val locGranted = isRuntimePermissionGranted(context, Manifest.permission.ACCESS_COARSE_LOCATION) ||
        isRuntimePermissionGranted(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val locState = SystemPermissionPolicy.resolveRuntimeState(supported = locSupported, granted = locGranted)
    val camSupported = isCameraSupported(context)
    val pipSupported = isPipSupported(context)
    val usbSupported = isUsbHostSupported(context)
    val usbCount = usbConnectedDeviceCount(context)

    val files = mediaPermissions()
    val mediaGrantedCount = files.count { isRuntimePermissionGranted(context, it) }
    val visualSelected = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        isRuntimePermissionGranted(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    val mediaState = SystemPermissionPolicy.resolveMediaState(sdk, mediaGrantedCount, files.size, visualSelected)

    val exactAlarmState = SystemPermissionPolicy.resolveExactAlarmState(sdk, isExactAlarmAllowed(context))
    val batteryState = if (isBatteryOptimizationExempt(context)) SystemAccessState.GRANTED else SystemAccessState.DENIED
    val usageAccessState = if (isUsageAccessGranted(context)) SystemAccessState.GRANTED else SystemAccessState.DENIED
    val installState = if (runCatching { pm.canRequestPackageInstalls() }.getOrDefault(false)) {
        SystemAccessState.GRANTED
    } else SystemAccessState.DENIED

    val overlayDeclared = "android.permission.SYSTEM_ALERT_WINDOW" in requested
    val overlayState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = overlayDeclared,
        granted = sdk < 23 || Settings.canDrawOverlays(context)
    )
    val writeSettingsDeclared = "android.permission.WRITE_SETTINGS" in requested
    val writeSettingsState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = writeSettingsDeclared,
        granted = sdk < 23 || Settings.System.canWrite(context)
    )
    val writeSecureState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = "android.permission.WRITE_SECURE_SETTINGS" in requested,
        granted = isRuntimePermissionGranted(context, "android.permission.WRITE_SECURE_SETTINGS"),
        isSystemOnly = true
    )
    val readTvState = SystemPermissionPolicy.resolveOptionalDeclaredState(
        declaredInManifest = "android.permission.READ_TV_LISTINGS" in requested,
        granted = isRuntimePermissionGranted(context, "android.permission.READ_TV_LISTINGS")
    )
    val driveState = SystemPermissionPolicy.resolveExternalConfigState(configured = BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID.isNotBlank())
    val castReadiness = HayalCastProtocol.readiness(
        receiverAppId = HayalCastSender.effectiveReceiverAppId(),
        sdkBundled = true
    )
    val castState = SystemPermissionPolicy.resolveExternalConfigState(configured = castReadiness.ready)
    val adbEnabled = isAdbEnabled(context)
    val shizukuInstalled = HayalShizukuAccess.managerInstalled(context)
    val shizukuBinderAvailable = HayalShizukuAccess.binderAvailable()
    val shizukuPermissionGranted = HayalShizukuAccess.permissionGranted()
    val suPresent = isSuBinaryPresent()
    val adbState = SystemPermissionPolicy.resolveElevatedToolState(
        toolAvailable = adbEnabled,
        permissionGranted = writeSecureState == SystemAccessState.GRANTED,
        requiresManualSetup = true
    )
    val shizukuState = SystemPermissionPolicy.resolveShizukuState(
        managerInstalled = shizukuInstalled,
        binderAvailable = shizukuBinderAvailable,
        permissionGranted = shizukuPermissionGranted
    )
    val rootState = if (suPresent) SystemAccessState.RESTRICTED_BY_SYSTEM else SystemAccessState.NOT_REQUIRED
    val safCount = runCatching { context.contentResolver.persistedUriPermissions.size }.getOrDefault(0)
    val mediaProjectionState = SystemAccessState.AWAITING_USER_APPROVAL

    val entries = listOf(
        SystemPermissionEntry("home_role", "Varsayılan Ana Ekran (ROLE_HOME)", "android.app.role.HOME", PermissionCategory.LAUNCHER, "API 26–36+", "Home tuşu ve açılışta HayalOS'un açılmasını sağlar.", "Launcher", homeState, if (isFire) "Fire OS Home tuşunu kilitler; Fire TV yönlendirme isteğe bağlıdır." else "", "Sistem ayarından HayalOS'u varsayılan ana ekran seç.", isSpecialAccess = true),
        SystemPermissionEntry("usage_stats", "Kullanım İstatistikleri", "PACKAGE_USAGE_STATS", PermissionCategory.LAUNCHER, "API 26–36+", "Son kullanılan uygulamalar sırası için özel AppOps erişimidir.", "Son Kullanılanlar / Arka Plan", usageAccessState, "Özel sistem erişimidir; normal çalışma zamanı izni değildir.", "Özel erişim > Kullanım erişimi > HayalOS.", isSpecialAccess = true),
        SystemPermissionEntry("write_secure", "Güvenli Sistem Ayarları (ADB/Sistem)", "WRITE_SECURE_SETTINGS", PermissionCategory.LAUNCHER, "API 26–36+", "Sadece sistem uygulamalarına veya kullanıcının ADB ile verdiği yetkiye açıktır.", "ADB yönetimi", writeSecureState, "Normal uygulama izni değildir; UI üzerinden istenemez.", "Gerekiyorsa yalnızca geliştirici ADB komutuyla verilir.", isSpecialAccess = true, isSystemOnly = true),
        SystemPermissionEntry("adb_optional", "ADB Hata Ayıklama (İsteğe bağlı)", "Settings.Global.ADB_ENABLED", PermissionCategory.LAUNCHER, "API 26–36+", "ADB anahtarının açık olması HayalOS'a adb shell yetkisi vermez; WRITE_SECURE_SETTINGS ayrı bir sistem iznidir.", "Gelişmiş yetki", adbState, "USB/Wireless ADB: ${if (adbEnabled) "Açık" else "Kapalı"}; HayalOS shell erişimi elde etmez. WRITE_SECURE_SETTINGS: ${writeSecureState.label}", "ADB yalnızca geliştirici bağlantısını açar; HayalOS'a shell yetkisi vermez.", isSpecialAccess = true, isSystemOnly = true),
        SystemPermissionEntry("shizuku_optional", "Shizuku (İsteğe bağlı)", "moe.shizuku.privileged.api", PermissionCategory.LAUNCHER, "API 26–36+", "Kullanıcı Shizuku izni verdiğinde süreç/PID görünümü, doğrulamalı tekli/toplu durdurma ve dondurma; ayrıca açıkça etkinleştirilen harici kumanda tuşları kullanılabilir.", "Gelişmiş yetki", shizukuState, when { !shizukuInstalled -> "Shizuku uygulaması yüklü değil (isteğe bağlı)."; !shizukuBinderAvailable -> "Shizuku yüklü; servisi başlatıp bu ekrana dön."; shizukuPermissionGranted -> "Shizuku servisi bağlı ve HayalOS kullanıcı izni verilmiş."; else -> "Servis bağlı; HayalOS için kullanıcı onayı gerekli." }, "Shizuku uygulamasını aç ve servisi başlat; sonra HayalOS için izin ver."),
        SystemPermissionEntry("root_optional", "Root / su (İsteğe bağlı — önerilmez)", "su (yalnızca pasif kontrol)", PermissionCategory.LAUNCHER, "API 26–36+", "HayalOS asla root istemez ve su komutu çalıştırmaz.", "Güvenlik politikası", rootState, if (suPresent) "Cihazda su ikilisi bulundu ancak güvenlik nedeniyle kullanılmaz." else "Root tespit edilmedi (önerilen durum).", "Standart Android izinleri yeterlidir.", isSystemOnly = true),
        SystemPermissionEntry("read_tv_listings", "TV Kanal ve İzleme Satırları", "READ_TV_LISTINGS", PermissionCategory.LAUNCHER, "API 26–36+", "Android TV izlemeye devam et ve kanal önizleme satırlarını okur.", "TV Ana Ekran", readTvState, "TV sağlayıcısı olan cihazlarda geçerlidir.", "Uygulama izinlerinden yönetilir."),
        SystemPermissionEntry("accessibility_remote", "Kumanda Köprüsü (Erişilebilirlik)", "BIND_ACCESSIBILITY_SERVICE", PermissionCategory.KUMANDA, "API 26–36+", "Sistem son kullanılanlar, metin gönderme ve zorla durdurma yardımı sağlar.", "HayalOS Kumanda / Uygulama Değiştirici", remoteState, if (remoteEnabled && !remoteConnected) "Ayarlarda açık ancak Android henüz servisi bağlamadı." else "", "Erişilebilirlik > HayalOS Sistem Uygulama Değiştirici.", isSpecialAccess = true),
        SystemPermissionEntry("accessibility_firetv", "Fire TV Ana Ekran Yönlendirme", "BIND_ACCESSIBILITY_SERVICE", PermissionCategory.LAUNCHER, "Fire OS", "Fire TV'de Amazon Home açıldığında HayalOS'a dönmeye yardımcı olur.", "Fire TV", fireState, if (!isFire) "Yalnızca Amazon Fire TV cihazlarında gereklidir." else if (fireEnabled && !fireConnected) "Ayarlarda açık, servis bağlantısı bekleniyor." else "", "Erişilebilirlik > HayalOS Fire TV Ana Ekran Yönlendirme.", isSpecialAccess = true),
        SystemPermissionEntry("overlay", "Ekran Üstünde Gösterme", "SYSTEM_ALERT_WINDOW", PermissionCategory.LAUNCHER, "API 26–36+", "Yüzen sistem penceresi gereksinimi mevcut HayalOS mimarisinde yoktur.", "Kullanılmıyor", overlayState, "Manifest'te talep edilmez.", "Gerekli değildir.", isSpecialAccess = true),
        SystemPermissionEntry("write_settings", "Sistem Ayarlarını Değiştirme", "WRITE_SETTINGS", PermissionCategory.LAUNCHER, "API 26–36+", "Doğrudan sistem ayarı yazma mevcut özellikler için gerekli değildir.", "Kullanılmıyor", writeSettingsState, "Manifest'te talep edilmez.", "Gerekli değildir.", isSpecialAccess = true),
        SystemPermissionEntry("wifi_state", "Wi-Fi Durum ve Yerel Ağ", "ACCESS_WIFI_STATE / CHANGE_WIFI_MULTICAST_STATE", PermissionCategory.HAYCAST, "API 26–36+", "Wi-Fi bağlantısı ve NSD/mDNS çok noktaya yayın kilidi için normal izinlerdir.", "HayCast / Ağ Keşfi", if (wifiState == SystemAccessState.GRANTED && multicastState == SystemAccessState.GRANTED) SystemAccessState.GRANTED else SystemAccessState.DENIED, SystemPermissionPolicy.android17LocalNetworkPlanNote(sdk), "Normal izindir; ayrı onay penceresi gerekmez."),
        SystemPermissionEntry("nearby_wifi", "Yakındaki Wi-Fi Cihazları", "NEARBY_WIFI_DEVICES", PermissionCategory.HAYCAST, "API 33+", "Wi-Fi Direct / tarama kullanılmadığı için şu an istenmiyor.", "Kullanılmıyor", SystemAccessState.NOT_REQUIRED, "NSD/mDNS ve LAN HTTP kullanılır.", "Gerekli değildir."),
        SystemPermissionEntry("bluetooth", "Bluetooth / Yakındaki Cihazlar", "BLUETOOTH_CONNECT / BLUETOOTH_ADVERTISE", PermissionCategory.HAYCAST, "API 26–30: normal, API 31+: runtime", "HayCast BLE köprüsü ve Bluetooth kumanda bağlantıları için kullanılır.", "HayCast BLE", btState, if (!btSupported) "Cihazda Bluetooth donanımı tespit edilemedi." else "", "Yakındaki cihazlar iznini onayla."),
        SystemPermissionEntry("bluetooth_scan", "Bluetooth Tarama", "BLUETOOTH_SCAN", PermissionCategory.HAYCAST, "API 31+", "Doğrudan BLE tarama yapılmadığı için Manifest'te istenmez.", "Kullanılmıyor", SystemAccessState.NOT_REQUIRED, "HayalOS yalnızca bağlantı ve yayın kullanır.", "Gerekli değildir."),
        SystemPermissionEntry("media_projection", "Ekran Yakalama ve Paylaşım", "MediaProjection + FGS", PermissionCategory.HAYCAST, "API 26–36+", "HayCast ekran kaydı ve WebRTC paylaşımı her oturumda Android onayı ister.", "HayCast Ekran Paylaşımı", mediaProjectionState, "Kalıcı izin değildir; Android güvenlik gereği her başlatmada sorulur. DRM içerikler siyah görünebilir.", "HayCast ekran paylaşımını başlattığında sistem penceresini onayla.", isSpecialAccess = true),
        SystemPermissionEntry("camera", "Kamera", "CAMERA", PermissionCategory.HAYCAST, "API 26–36+", "QR kod okuyucu kullanılmadığı için istenmiyor (yalnızca QR üretilir).", "Kullanılmıyor", SystemAccessState.NOT_REQUIRED, if (camSupported) "Kamera donanımı var ancak uygulama kamera izni istemez." else "Cihazda kamera donanımı yok.", "Gerekli değildir."),
        SystemPermissionEntry("usb_host", "USB Aygıt Erişimi", "android.hardware.usb.host (opsiyonel)", PermissionCategory.HAYCAST, "API 26–36+", "Bağlı USB aygıtlarını sayar; dosya erişimi güvenli SAF seçicisiyle yapılır.", "USB / Depolama", if (usbSupported) SystemAccessState.GRANTED else SystemAccessState.UNSUPPORTED, "Bağlı USB aygıt sayısı: $usbCount", "Harici USB dosya erişimi için Dosya/Klasör seçiciyi kullan."),
        SystemPermissionEntry("google_cast", "Google Cast / Chromecast SDK", "Receiver App ID", PermissionCategory.HAYCAST, "API 26–36+", if (HayalCastSender.hasCustomReceiverId()) "Resmi Cast SDK etkin; özel Receiver App ID tanımlı." else "Resmi Cast SDK etkin; Google Varsayılan Medya Alıcısı (${HayalCastSender.DEFAULT_MEDIA_RECEIVER_ID}) kullanılıyor.", "HayCast Chromecast", castState, "${castReadiness.statusLabel} • ${HayalCastSender.receiverModeLabel()}", "İsteğe bağlı özel alıcı arayüzü için Google Cast SDK Console üzerinden Receiver App ID oluşturup HAYALOS_GOOGLE_CAST_RECEIVER_ID tanımlayabilirsiniz."),
        SystemPermissionEntry("microphone", "Mikrofon", "RECORD_AUDIO", PermissionCategory.HAYPLAYER, "API 26–36+", "HayPlayer canlı altyazı, sesli komut ve HayBook sesli özellikler.", "HayPlayer / HayBook / HayCast", micState, "İzin verilmesi tek başına kayıt başlatmaz. API 34+ mikrofonlu kayıt FGS türü korumalıdır.", "Uygulama izinlerinden Mikrofon'u aç."),
        SystemPermissionEntry("media_files", "Fotoğraf, Video ve Ses Dosyaları", "READ_MEDIA_* / READ_EXTERNAL_STORAGE", PermissionCategory.MEDYA, "API 26–32 / 33 / 34+", "Yerel medya dosyalarına erişim. Android 14+ seçili fotoğraf/video (kısmi) erişimi destekler.", "HayPlayer / HayCast / Galeri", mediaState, "$mediaGrantedCount / ${files.size} izin verildi", "Android izin ekranında tam veya seçili medya erişimi seç."),
        SystemPermissionEntry("pip", "Resim İçinde Resim (PiP)", "FEATURE_PICTURE_IN_PICTURE", PermissionCategory.HAYPLAYER, "API 26–36+", "HayPlayer küçük oynatıcı desteği.", "HayPlayer", if (pipSupported) SystemAccessState.GRANTED else SystemAccessState.UNSUPPORTED, "Aktivite PiP desteği Manifest'te açıktır.", "Cihaz destekliyorsa otomatik kullanılır."),
        SystemPermissionEntry("saf_docs", "Kalıcı Belge ve Klasör (SAF)", "Persistable URI Permissions", PermissionCategory.HAYBOOK, "API 26–36+", "HayBook PDF/EPUB içe aktarma ve şifreli yedek klasörleri.", "HayBook / Yedekleme", if (safCount > 0) SystemAccessState.GRANTED else SystemAccessState.AWAITING_USER_APPROVAL, "Kalıcı izinli dosya/klasör sayısı: $safCount", "Dosya veya klasör seç düğmesiyle erişim ver."),
        SystemPermissionEntry("drive_oauth", "Google Drive API v3 (Bulut Yedek)", "drive.appdata OAuth2", PermissionCategory.BULUT, "API 26–36+", "Yalnız drive.appdata kapsamı ile kullanıcı onayı alır; şifreleme cihazda yapılır.", "Bulut Yedekleme", driveState, if (driveState == SystemAccessState.GRANTED) "OAuth istemci kimliği tanımlı; hesap onayı ilk kullanımda istenir." else "Google Cloud Drive API/OAuth istemci yapılandırması gerekli; SAF yedekleme çalışmaya devam eder.", "Google Cloud Drive API'yi etkinleştir; Android istemcisine paket adı ve imza SHA-1 değerlerini ekle; HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID tanımla."),
        SystemPermissionEntry("exact_alarm", "Kesin Alarm", "SCHEDULE_EXACT_ALARM", PermissionCategory.ARKA_PLAN, "API 31+ özel erişim", "Namaz/ezan vakitleri ve zamanlanmış yayın hatırlatmaları.", "Namaz / Zamanlanmış Kayıt", exactAlarmState, if (sdk >= 31 && exactAlarmState != SystemAccessState.GRANTED) "İzin kapalıysa Android esnek zamanlama kullanır ve kesin zaman garanti edilemez." else "", "Özel erişim > Alarmlar ve hatırlatıcılar > HayalOS.", isSpecialAccess = true),
        SystemPermissionEntry("battery", "Pil Optimizasyonu İstisnası", "IGNORE_BATTERY_OPTIMIZATIONS", PermissionCategory.ARKA_PLAN, "API 26–36+", "Arka plan servis kesintilerini azaltabilir; zorunlu değildir.", "Arka Plan / Ezan / HayCast", batteryState, "Üreticiye göre (Xiaomi/Fire OS) arka plan garantisi değişir.", "Pil optimizasyonu ayarlarından HayalOS'u seç.", isSpecialAccess = true),
        SystemPermissionEntry("install_packages", "Bilinmeyen Kaynak APK Yükleme", "REQUEST_INSTALL_PACKAGES", PermissionCategory.GUNCELLEME, "API 26–36+", "İmzalı HayalOS güncellemeleri ve isteğe bağlı bileşenler. Her APK onay ister.", "Güncelleme Merkezi", installState, "APK imza doğrulaması ve PackageInstaller onayı zorunludur.", "Bilinmeyen uygulamaları yükle > HayalOS.", isSpecialAccess = true),
        SystemPermissionEntry("post_notifications", "HayalOS Bildirimleri", "POST_NOTIFICATIONS", PermissionCategory.BILDIRIM, "API 33+ runtime", "Güncelleme, indirme, ezan ve kayıt bildirimleri.", "Bildirim Sistemi", notificationState, "Tanımlı kanal sayısı: $channelCount", "Android 13+ izin penceresinden veya bildirim ayarlarından aç."),
        SystemPermissionEntry("notif_listener", "Bildirim Dinleme Hizmeti", "BIND_NOTIFICATION_LISTENER_SERVICE", PermissionCategory.BILDIRIM, "API 26–36+", "Bildirim merkezi ve Şu An Ne Çalıyor (MediaSession) köprüsü.", "Bildirim Merkezi / Medya", listenerState, if (listenerEnabled && !listenerConnected) "İzin verildi ancak Android servisi henüz bağlamadı." else "", "Bildirim erişimi > HayalOS Bildirim Köprüsü.", isSpecialAccess = true),
        SystemPermissionEntry("dnd_policy", "Rahatsız Etmeyin Erişimi", "ACCESS_NOTIFICATION_POLICY", PermissionCategory.BILDIRIM, "API 26–36+", "Bildirim sessizliği ayarlarına hızlı erişim sağlar.", "Bildirimler", dndState, "İsteğe bağlı özel erişimdir.", "Özel erişim > Rahatsız Etmeyin erişimi.", isSpecialAccess = true)
    )

    return SystemPermissionReport(
        deviceFamily = family,
        isTvDevice = isTv,
        isFireTv = isFire,
        networkConnected = networkConnected,
        wifiState = wifiState,
        multicastState = multicastState,
        homeState = homeState,
        postNotifGranted = postNotifGranted,
        appNotificationsEnabled = appNotificationsEnabled,
        notificationState = notificationState,
        notificationChannelCount = channelCount,
        dndState = dndState,
        listenerState = listenerState,
        listenerConnected = listenerConnected,
        remoteAccessibilityState = remoteState,
        remoteAccessibilityConnected = remoteConnected,
        fireTvAccessibilityState = fireState,
        fireTvAccessibilityConnected = fireConnected,
        bluetoothSupported = btSupported,
        bluetoothState = btState,
        micSupported = micSupported,
        micState = micState,
        locationSupported = locSupported,
        locationState = locState,
        cameraSupported = camSupported,
        pipSupported = pipSupported,
        usbSupported = usbSupported,
        usbDeviceCount = usbCount,
        mediaState = mediaState,
        mediaGrantedCount = mediaGrantedCount,
        mediaTotalCount = files.size,
        exactAlarmState = exactAlarmState,
        batteryState = batteryState,
        usageAccessState = usageAccessState,
        installState = installState,
        overlayState = overlayState,
        writeSettingsState = writeSettingsState,
        writeSecureSettingsState = writeSecureState,
        readTvListingsState = readTvState,
        mediaProjectionState = mediaProjectionState,
        driveState = driveState,
        castState = castState,
        adbEnabled = adbEnabled,
        shizukuInstalled = shizukuInstalled,
        shizukuBinderAvailable = shizukuBinderAvailable,
        shizukuPermissionGranted = shizukuPermissionGranted,
        shizukuState = shizukuState,
        suBinaryPresent = suPresent,
        safPersistedCount = safCount,
        requestedPermissions = requested,
        entries = entries
    )
}

internal fun safeStartIntentCandidates(context: Context, candidates: List<Intent>): Boolean {
    val pm = context.packageManager
    for (raw in candidates) {
        val intent = Intent(raw).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val resolvable = runCatching { intent.resolveActivity(pm) != null }.getOrDefault(false)
        if (!resolvable) continue
        val started = runCatching {
            context.startActivity(intent)
            true
        }.getOrElse { error ->
            if (error is ActivityNotFoundException || error is SecurityException) false else false
        }
        if (started) return true
    }
    return false
}

/**
 * Mi Box, Mi Stick, Google TV, Fire TV ve telefonlarda "Bu işlemi gerçekleştirecek uygulama bulunamadı"
 * hatasını önlemek için alternatif sistem ekranlarını sırayla dener; hiçbiri açılmazsa Türkçe uyarı gösterir.
 */
internal fun openSystemSettingsSafe(
    context: Context,
    primaryAction: String,
    packageUri: Boolean = false,
    extraActions: List<String> = emptyList(),
    helpOnFailure: String = "Bu cihazda ilgili sistem ayar ekranı bulunamadı. Cihaz Ayarları menüsünden manuel olarak kontrol edin."
): Boolean {
    val pkgUri = Uri.parse("package:${context.packageName}")
    val candidates = mutableListOf<Intent>()
    if (packageUri) {
        candidates.add(Intent(primaryAction, pkgUri))
    }
    candidates.add(Intent(primaryAction))
    if (primaryAction == Settings.ACTION_APP_NOTIFICATION_SETTINGS) {
        candidates.add(Intent(primaryAction).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }
    extraActions.forEach { action ->
        if (packageUri) candidates.add(Intent(action, pkgUri))
        candidates.add(Intent(action))
    }
    candidates.add(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri))
    candidates.add(Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS))
    candidates.add(Intent(Settings.ACTION_SETTINGS))

    val opened = safeStartIntentCandidates(context, candidates)
    if (!opened) {
        Toast.makeText(context, helpOnFailure, Toast.LENGTH_LONG).show()
    }
    return opened
}

internal fun statusLabelFor(state: SystemAccessState): String = state.label

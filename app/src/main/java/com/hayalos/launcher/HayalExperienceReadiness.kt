package com.hayalos.launcher

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class ExperienceState(val label: String) {
    READY("Hazır"), ACTIVE("Aktif"), ACTION("İşlem gerekli"), DISABLED("Kapalı")
}

internal data class ExperienceFacts(
    val castEnabled: Boolean, val localServer: Boolean, val relayConnected: Boolean, val localNetwork: Boolean,
    val pairedCount: Int, val remoteScope: Boolean, val mediaScope: Boolean, val screenScope: Boolean,
    val tvSending: Boolean, val tvReceiving: Boolean, val externalInput: Boolean, val usageAccess: Boolean,
    val privilegedStop: Boolean, val installAllowed: Boolean, val guest: Boolean
)

internal data class ExperienceCard(
    val id: String, val title: String, val state: ExperienceState, val detail: String,
    val route: String, val action: String
)

/** Pure readiness policy: authorization, hardware support and current activity are deliberately distinct. */
internal object ExperienceReadinessPolicy {
    fun cards(f: ExperienceFacts): List<ExperienceCard> {
        fun remoteCard(id: String, title: String, state: ExperienceState, detail: String) =
            ExperienceCard(id, title, if (f.castEnabled) state else ExperienceState.DISABLED,
                if (f.castEnabled) detail else "HayCast modülü ayarlarda kapalı.", "phone_edit", "HayCast")
        return listOf(
            remoteCard("local", "Yerel TV bağlantısı", if (f.localServer && f.localNetwork) ExperienceState.READY else ExperienceState.ACTION,
                if (f.localServer && f.localNetwork) "Yerel sunucu açık; telefonun aynı güvenilir ağda olması gerekir." else "HayCast merkezinden yerel eşleştirmeyi başlat."),
            remoteCard("relay", "HTTPS internet rölesi", if (f.relayConnected) ExperienceState.ACTIVE else ExperienceState.ACTION,
                if (f.relayConnected) "TV röleye bağlı; telefon oturumu ayrıca onaylanır." else "Röle bağlı değil. Yerel bağlantı internet olmadan ayrı çalışabilir."),
            remoteCard("paired", "Eşleştirilmiş cihazlar", if (f.pairedCount > 0) ExperienceState.READY else ExperienceState.ACTION,
                if (f.pairedCount > 0) "${f.pairedCount} yetkili cihaz kaydı; şu anda çevrimiçi oldukları anlamına gelmez." else "Henüz TV tarafından onaylanmış cihaz yok."),
            remoteCard("remote", "Kumanda ve klavye", if (f.remoteScope) ExperienceState.READY else ExperienceState.ACTION,
                if (!f.remoteScope) "Telefona kumanda kapsamı ver." else if (f.externalInput) "Kumanda kapsamı ve Android giriş servisi hazır; uygulama desteği değişebilir." else "Launcher kumandası hazır; başka uygulamalarda metin ve dokunma için erişilebilirlik gerekebilir."),
            remoteCard("media", "İki yönlü dosya paylaşımı", if (f.mediaScope) ExperienceState.READY else ExperienceState.ACTION,
                if (f.mediaScope) "En az bir cihaz medya iznine sahip. Her aktarımda dosya ve hedef seçilir." else "Medya kapsamı henüz verilmemiş."),
            remoteCard("tv_to_phone", "TV ekranı → Telefon", if (f.tvSending) ExperienceState.ACTIVE else ExperienceState.ACTION,
                if (f.tvSending) "TV ekran aktarım servisi çalışıyor." else if (f.screenScope) "Ekran kapsamı hazır; Android ekran paylaşımı onayı gerekir." else "Ekran kapsamı henüz verilmemiş."),
            remoteCard("phone_to_tv", "Telefon ekranı → TV", if (f.tvReceiving) ExperienceState.ACTIVE else ExperienceState.ACTION,
                if (f.tvReceiving) "Telefon ekranı alıcı oturumu açık." else if (f.screenScope) "Telefon ve tarayıcı ekran paylaşımını destekliyorsa, iki cihazda onay ver." else "Ekran kapsamı henüz verilmemiş."),
            ExperienceCard("apps", "Arka plan uygulama yönetimi",
                if (f.guest) ExperienceState.DISABLED else if (f.privilegedStop) ExperienceState.READY else ExperienceState.ACTION,
                if (f.guest) "Misafir ve çocuk profilinde yönetim işlemleri sınırlı." else if (f.privilegedStop) "Yetkili sistem köprüsü hazır; sadece uygun uygulamalar, onay ve doğrulamayla kapatılabilir." else if (f.usageAccess) "Kullanım geçmişi okunabilir; tüm çalışan süreçler ve zorla durdurma için yetki gerekebilir." else "Geçmiş için kullanım erişimi, manuel kapatma için Android uygulama bilgisi ekranı.", "recent", "Uygulamalar"),
            ExperienceCard("apk", "APK kurulum izni",
                if (f.guest) ExperienceState.DISABLED else if (f.installAllowed) ExperienceState.READY else ExperienceState.ACTION,
                if (f.guest) "Kurulum yönetimi ana kullanıcıya ait." else if (f.installAllowed) "Android yükleyici açılabilir; her APK yine kullanıcı onayı gerektirir." else "İzin yalnız ihtiyaç halinde Android ayarlarından verilir.", "permissions", "İzinler")
        )
    }
}

private fun readExperienceFacts(ctx: Context, guest: Boolean): ExperienceFacts {
    val report = evaluateSystemPermissions(ctx)
    val network = readNetworkSnapshot(ctx)
    val paired = if (guest) emptyList() else HayTvPhoneRemote.pairedDevices()
    val castEnabled = HayalSections.enabled(ctx, "cast")
    return ExperienceFacts(
        castEnabled = castEnabled, localServer = HayTvPhoneRemote.currentConnectionUrl().isNotBlank(),
        relayConnected = HayCastRelayClient.isConnected(),
        localNetwork = network.connected && network.transportLabel in setOf("Wi-Fi", "Ethernet") &&
            network.localIpv4.isNotBlank() && network.localIpv4 != "Yok",
        pairedCount = paired.size, remoteScope = paired.any { "remote" in it.scopes },
        mediaScope = paired.any { "media" in it.scopes }, screenScope = paired.any { "screen" in it.scopes },
        tvSending = HayCastWebRtcCaptureService.isStreaming(ctx),
        tvReceiving = HayCastPhoneShareActivity.isActive(),
        externalInput = report.remoteAccessibilityConnected,
        usageAccess = report.usageAccessState == SystemAccessState.GRANTED,
        privilegedStop = report.shizukuPermissionGranted,
        installAllowed = report.installState == SystemAccessState.GRANTED,
        guest = guest
    )
}

@Composable
internal fun HayalExperienceReadinessPanel(ui: UiCtx, refreshTick: Int) {
    val ctx = LocalContext.current
    val theme = LocalTheme.current
    val restricted = ui.store.guestMode || AdvancedPrefs.get(ctx).profile != HayalProfile.MAIN
    var manualRefresh by remember { mutableIntStateOf(0) }
    val facts by produceState<ExperienceFacts?>(null, refreshTick, manualRefresh, restricted) {
        value = runCatching { withContext(Dispatchers.IO) { readExperienceFacts(ctx, restricted) } }.getOrNull()
    }
    Panel(Modifier.fillMaxWidth(), "Cihaz hazırlık merkezi", pad = 14.dp) {
        Text("TV, telefon, izinler ve gerçek özellik durumları • hiçbir izin otomatik verilmez.", color = homeMuted(theme), fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        GlassButton("Durumu yenile", Icons.Rounded.Refresh, onClick = { manualRefresh++ })
        val snapshot = facts
        if (snapshot == null) {
            Text("Cihaz durumu henüz okunamadı. Yenileme ile tekrar deneyebilirsin.", color = homeMuted(theme), fontSize = 11.sp)
        } else {
            val cards = ExperienceReadinessPolicy.cards(snapshot)
            Text("${cards.count { it.state == ExperienceState.READY || it.state == ExperienceState.ACTIVE }} / ${cards.size} kontrol hazır veya aktif",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = homeInk(theme))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 700.dp) 3 else if (maxWidth >= 450.dp) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in cards.chunked(columns)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (card in row) {
                                val accent = when(card.state) {
                                    ExperienceState.ACTIVE, ExperienceState.READY -> if (theme.light) Color(0xFF246B41) else Color(0xFF76DDA1)
                                    ExperienceState.ACTION -> if (theme.light) Color(0xFF945B12) else Color(0xFFE6BF7D)
                                    ExperienceState.DISABLED -> homeMuted(theme)
                                }
                                val shape = premiumControlShape(theme, 12.dp)
                                Column(Modifier.weight(1f).background(homePanel(theme), shape).border(1.dp, hayalOutline(theme), shape).padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(card.state.label.uppercase(java.util.Locale.forLanguageTag("tr")), color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(card.title, color = homeInk(theme), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(card.detail, color = homeMuted(theme), fontSize = 11.sp, lineHeight = 15.sp)
                                    if (!restricted && card.state != ExperienceState.DISABLED) {
                                        GlassButton(card.action, Icons.Rounded.ArrowForward, onClick = { ui.go(card.route) })
                                    }
                                }
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            if (restricted) Text("Yönetim kısayolları bu profilde gösterilmiyor.", color = homeMuted(theme), fontSize = 10.sp)
        }
    }
}

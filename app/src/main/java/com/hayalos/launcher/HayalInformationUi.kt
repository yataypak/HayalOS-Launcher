package com.hayalos.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class InfoAction(val label: String, val onClick: () -> Unit)

internal fun launchHayalInfoLink(context: Context, address: String): Boolean {
    // Keep this entry point limited to the fixed public project destinations.
    val official = setOf(HayalInformationContent.WEBSITE, HayalInformationContent.REPOSITORY,
        HayalInformationContent.RELEASES, HayalInformationContent.ISSUES, HayalInformationContent.NEW_ISSUE,
        HayalInformationContent.GUIDE, HayalInformationContent.PROMOTION, HayalInformationContent.PWA, "mailto:" + HayalInformationContent.EMAIL,
        "https://creativecommons.org/licenses/by/3.0/")
    if (address !in official) return false
    return runCatching {
        val action = if (address.startsWith("mailto:")) Intent.ACTION_SENDTO else Intent.ACTION_VIEW
        context.startActivity(Intent(action, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrElse {
        Toast.makeText(context, "Bu bağlantıyı açabilecek uygulama bulunamadı. Adresi kopyalayarak başka cihazda açabilirsin.", Toast.LENGTH_LONG).show()
        false
    }
}

private fun copyInfo(context: Context, label: String, value: String) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(context, "$label kopyalandı.", Toast.LENGTH_SHORT).show()
    }.onFailure { Toast.makeText(context, "Kopyalama tamamlanamadı.", Toast.LENGTH_SHORT).show() }
}

@Composable
internal fun InformationScreen(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val theme = LocalTheme.current
    BoxWithConstraints(Modifier.fillMaxSize().background(homeBackgroundBrush(theme))) {
        val compact = maxWidth < 620.dp
        val shortScreen = maxHeight < 400.dp
        Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 10.dp else 24.dp, vertical = if (shortScreen) 6.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (shortScreen) 6.dp else 12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HLogo(if (shortScreen) 34.dp else 44.dp)
                Column(Modifier.weight(1f)) {
                    Text(title, color = homeInk(theme), fontSize = if (compact) 17.sp else 23.sp,
                        fontWeight = FontWeight.Black, fontFamily = artTitleFont(theme), maxLines = 2,
                        overflow = TextOverflow.Ellipsis)
                    Text(subtitle, color = homeMuted(theme), fontSize = if (shortScreen) 10.sp else 12.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                InfoActionButton("Geri", Modifier.width(74.dp), onClick = onBack)
            }
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)) {
                content()
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
internal fun InformationCard(title: String, modifier: Modifier = Modifier.fillMaxWidth(), content: @Composable ColumnScope.() -> Unit) {
    val theme = LocalTheme.current
    val shape = premiumControlShape(theme, 16.dp)
    Column(modifier.clip(shape).background(hayalSurfaceBrush(theme))
        .border(1.dp, hayalOutline(theme), shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = homeInk(theme), fontSize = 16.sp, fontFamily = artTitleFont(theme),
            fontWeight = FontWeight.Bold)
        Box(Modifier.width(52.dp).height(3.dp).clip(RoundedCornerShape(3.dp)).background(theme.hues.a))
        content()
    }
}

@Composable
internal fun InfoText(value: String, muted: Boolean = false) {
    val theme = LocalTheme.current
    Text(value, color = if (muted) homeMuted(theme) else homeInk(theme), fontSize = 13.sp, lineHeight = 19.sp,
        modifier = Modifier.fillMaxWidth())
}

@Composable
internal fun InfoActionButton(label: String, modifier: Modifier = Modifier, selected: Boolean = false,
                              enabled: Boolean = true, onClick: () -> Unit) {
    val theme = LocalTheme.current
    val shape = premiumControlShape(theme, 10.dp)
    FocusBox(modifier.heightIn(min = 48.dp), shape, selected = selected, enabled = enabled,
        scaleOnFocus = false, onClick = onClick) { focused ->
        Box(Modifier.fillMaxWidth().clip(shape).background(hayalSurfaceBrush(theme, focused || selected))
            .border(if (focused) 2.dp else 1.dp, hayalOutline(theme, focused || selected), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, color = if (enabled) homeInk(theme) else homeMuted(theme), fontSize = 12.sp,
                fontWeight = if (focused || selected) FontWeight.Bold else FontWeight.Medium, maxLines = 2)
        }
    }
}

@Composable
internal fun InfoActionStrip(actions: List<InfoAction>, tag: String = "info-actions") {
    if (actions.isEmpty()) return
    LazyRow(Modifier.fillMaxWidth().testTag(tag), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(actions, key = { it.label }) { action ->
            InfoActionButton(action.label, Modifier.widthIn(min = 140.dp, max = 190.dp), onClick = action.onClick)
        }
    }
}

@Composable
private fun InformationFact(label: String, value: String) {
    val theme = LocalTheme.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top) {
        Text(label, color = homeMuted(theme), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = homeInk(theme), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.25f))
    }
}

@Composable
internal fun HayalInformationAbout(onBack: () -> Unit) {
    val context = LocalContext.current
    val theme = LocalTheme.current
    val ui = LocalUiCtx.current
    val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Bilinmiyor"
    var pwaVersion by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(context) {
        pwaVersion = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("haycast/sw.js").bufferedReader().use { reader ->
                    HayalInformationContent.parsePwaCacheVersion(reader.readText())
                }
            }.getOrNull()
        }
    }
    var section by rememberSaveable { mutableStateOf("Genel bakış") }
    InformationScreen("HAKKIMIZDA", "HayalOS Launcher • sürüm, yetenekler ve destek", onBack) {
        InformationCard("HayalOS Launcher") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                HLogo(62.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("HayalOS Launcher", color = homeInk(theme), fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text(BuildConfig.VERSION_NAME + " • kod " + BuildConfig.VERSION_CODE,
                        color = theme.hues.a, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(if (BuildConfig.DEBUG) "Geliştirme derlemesi" else "Dağıtım derlemesi",
                        color = homeMuted(theme), fontSize = 12.sp)
                }
            }
            InfoText("Android TV, Google TV, TV Box ve telefon için kumanda ve dokunmatik odaklı açık kaynak launcher. Kendi uygulamalarını, kişisel kitaplığını, medya kaynaklarını ve bağlı cihazlarını tek bir arayüzden yönet.")
            InformationFact("Etkin tema", theme.title)
            InformationFact("Yüklü tema seçenekleri", Themes.size.toString())
            InformationFact("Cihazın birincil ABI'si", primaryAbi)
            InformationFact("Paketli HayCast PWA", pwaVersion ?: "Sürüm bilgisi okunamadı")
            if (ui != null) InfoActionStrip(listOf(
                InfoAction("Kullanım kılavuzu") { ui.go("guide") },
                InfoAction("Güncellemeler") { ui.go("update") },
                InfoAction("İletişim") { ui.go("contact") },
                InfoAction("Temaları keşfet") { section = "Temalar ve tanıtım" }
            ), "about-quick-links")
        }
        InfoActionStrip(listOf("Genel bakış", "Temalar ve tanıtım", "Cihaz ve bileşenler", "İletişim ve destek", "Lisans ve gizlilik")
            .map { label -> InfoAction((if (section == label) "✓ " else "") + label) { section = label } }, "about-sections")
        when (section) {
            "Cihaz ve bileşenler" -> InformationCard("Cihaz ve isteğe bağlı bileşenler") {
                val manager = remember(context) { context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager }
                InformationFact("Paket adı", BuildConfig.APPLICATION_ID)
                InformationFact("Cihaz", "${Build.MANUFACTURER} ${Build.MODEL}")
                InformationFact("Android", "${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}")
                InformationFact("Desteklenen cihaz ABI'leri", Build.SUPPORTED_ABIS.joinToString().ifBlank { "Bilinmiyor" })
                InformationFact("Çalışan işlem", if (android.os.Process.is64Bit()) "64 bit" else "32 bit")
                InformationFact("Bellek sınıfı", manager?.let { "${it.memoryClass} MB" + if (it.isLowRamDevice) " • düşük RAM" else "" } ?: "Bilinmiyor")
                listOf("Ses tanıma" to HayalComponent.SPEECH, "Çeviri" to HayalComponent.TRANSLATION,
                    "OCR" to HayalComponent.OCR, "PDF metin çıkarma" to HayalComponent.PDF).forEach { (label, component) ->
                    InformationFact(label, if (HayalComponents.isInstalled(context, component)) "Kurulu" else "İsteğe bağlı / kurulu değil")
                }
                InformationFact("HayBook isteğe bağlı baskılar", HayalComponentCatalog.hayBookEditionCount(context).toString())
                InfoText("Kurulu bileşen durumu işlevin her cihazda çalıştığını garanti etmez. Dil paketi, cihaz, izin ve dosya türü gereksinimleri ayrıca geçerlidir.", muted = true)
                if (ui != null) InfoActionStrip(listOf(InfoAction("Modüller") { ui.go("modules") },
                    InfoAction("İzin merkezi") { ui.go("permissions") }, InfoAction("Performans") { ui.go("perf") }))
            }
            "Temalar ve tanıtım" -> {
                InformationCard("Tema koleksiyonu • ${Themes.size}") {
                    InfoText("Kurulu paketteki gerçek tema kimlikleri ve renkleri. Doğrulanmış APK görüntüleri kullanım kılavuzu galerisinde görünür.", muted = true)
                    Themes.forEach { item ->
                        val themeShape = premiumControlShape(item, 10.dp)
                        Row(Modifier.fillMaxWidth().clip(themeShape).background(item.panelFill)
                            .border(1.dp, item.border1, themeShape).padding(10.dp).testTag("about-theme-${item.id}"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            SetupHomePreview(item, Modifier.width(128.dp).height(72.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, color = homeInk(item), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(item.tagline, color = homeMuted(item), fontSize = 11.sp)
                            }
                            listOf(item.hues.a, item.panelFill, item.border1).forEach { swatch ->
                                Box(Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(swatch)
                                    .border(1.dp, item.border1, RoundedCornerShape(6.dp)))
                            }
                        }
                    }
                    if (ui != null) InfoActionStrip(listOf(
                        InfoAction("Doğrulanmış ekran galerisi") { ui.go("guide") },
                    ), "about-theme-guide")
                }
                InformationCard("Onaylı tasarım referansları") {
                    InfoText("Konsept görselleri tasarım hedefini gösterir; gerçek APK ekranı değildir.", muted = true)
                    val concepts = listOf(
                        "Kuzey Işığı Camı" to R.drawable.hayal_concept_aurora_glass,
                        "Obsidyen Sinema" to R.drawable.hayal_concept_obsidian_cinema,
                        "Güneş Işıltısı" to R.drawable.hayal_concept_solar_luxe,
                        "Yıldız Komuta" to R.drawable.hayal_concept_nova_command,
                        "Mozaik" to R.drawable.hayal_concept_mosaic_pro,
                        "Fildişi Salonu" to R.drawable.hayal_concept_ivory_lounge,
                        "Kuzey Işığı TV" to R.drawable.hayal_concept_aurora_tv,
                        "Altın Manzara" to R.drawable.hayal_concept_gold_vista,
                        "Kuzey Işığı Deneyimi (web konsepti)" to R.drawable.hayal_concept_web_aurora_experience,
                        "İmza Stüdyosu (web konsepti)" to R.drawable.hayal_concept_web_signature_studio
                    )
                    LazyRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                        items(concepts){(name,res)->
                            Column(Modifier.width(200.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                                Image(painterResource(res),name,Modifier.fillMaxWidth().height(124.dp).clip(RoundedCornerShape(8.dp)),contentScale=ContentScale.Fit)
                                Text(name,color=homeInk(theme),fontSize=12.sp,maxLines=2)
                            }
                        }
                    }
                }
                InformationCard("HayCast • telefon kumandası"){
                    InfoText("HayCast v77 gerçek Chromium testinden önceki arayüz örnekleri. Kurulu PWA sürümü yukarıda ayrıca gösterilir.",muted=true)
                    val remotes=listOf("Aurora Yörünge" to R.drawable.hayal_pwa_ref_orbit,"Mozaik" to R.drawable.hayal_pwa_ref_mosaic,
                        "Solar Buzlu Cam" to R.drawable.hayal_pwa_ref_frost,"Yıldız Komuta" to R.drawable.hayal_pwa_ref_nova_command,
                        "Mozaik" to R.drawable.hayal_pwa_ref_mosaic_pro,"Fildişi Salonu" to R.drawable.hayal_pwa_ref_ivory_lounge)
                    LazyRow(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        items(remotes){(name,res)->
                            Column(Modifier.width(112.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                                Image(painterResource(res),name,Modifier.fillMaxWidth().height(224.dp),contentScale=ContentScale.Fit)
                                Text(name,color=homeInk(theme),fontSize=11.sp,maxLines=2)
                            }
                        }
                    }
                }
                InformationCard("HayPlayer ve HayRadio") {
                    InfoText("Klasik, Cinema Glass, Canlı Merkez, Atlas, Prism, Signature ve İçeriğe Özel. TV, film ve dizi kontrolleri gerçek içerik bilgisine göre uyarlanır.")
                    InfoText("HayRadio Mini, dört konum, gece modu, uyku zamanlayıcı ve desteklenen sesli komutları sunar. HayalOS dışında gizli oynatma yapmaz.")
                    InfoActionStrip(listOf(
                        InfoAction("Resmî tanıtım") { launchHayalInfoLink(context, HayalInformationContent.PROMOTION) },
                        InfoAction("APK sürümleri") { launchHayalInfoLink(context, HayalInformationContent.RELEASES) },
                        InfoAction("HayCast PWA") { launchHayalInfoLink(context, HayalInformationContent.PWA) },
                        InfoAction("Destek") { launchHayalInfoLink(context, HayalInformationContent.ISSUES) }
                    ), "about-promotion-links")
                }
            }
            "İletişim ve destek" -> HayalSupportCards()
            "Lisans ve gizlilik" -> HayalLegalInformation()
            else -> {
                InformationCard("Neler yapabilirsin?") {
                    InfoText("ANA EKRAN • Tema, üst menü, dock, widget, raf ve uygulama görünümünü kişiselleştir.")
                    InfoText("HAYPLAYER • Kullanım yetkisine sahip olduğun TV, radyo ve medya kaynaklarını oynat; uygun akışlarda zamanlı kayıt ve zaman kaydırmayı kullan.")
                    InfoText("HAYBOOK • Kitaplığını, yer imlerini ve desteklenen okuma, PDF, çeviri ve sesli anlatım araçlarını yönet.")
                    InfoText("HAYCAST • Telefonu eşleştir; yetkilerine göre kumanda, klavye, medya aktarımı ve ekran paylaşımını kullan.")
                    InfoText("Kullanılabilirlik; Android sürümüne, üreticiye, donanıma, kaynağa, bağlantıya ve verilen izinlere bağlıdır.", muted = true)
                }
                InformationCard("Güvenli kullanım") {
                    InfoText("HayalOS yayın veya ücretli abonelik sağlayıcısı değildir. Özel kaynaklarını, hesaplarını ve eşleştirme anahtarlarını kendine sakla.")
                    InfoActionButton("Lisans ve gizlilik", Modifier.fillMaxWidth()) { section = "Lisans ve gizlilik" }
                    InfoActionButton("Destek ve tanılama", Modifier.fillMaxWidth()) { section = "İletişim ve destek" }
                }
            }
        }
    }
}

@Composable
internal fun HayalInformationContact(onBack: () -> Unit) {
    InformationScreen("İLETİŞİM VE DESTEK", "Resmî bağlantılar • yardım • yerel tanılama", onBack) {
        HayalSupportCards()
    }
}

@Composable
private fun HayalSupportCards() {
    val context = LocalContext.current
    val ui = LocalUiCtx.current
    val info = HayalInformationContent
    InformationCard("Resmî iletişim ve proje bağlantıları") {
        InfoText("HayalOS için genel sorular, hata bildirimleri ve geliştirme önerileri için aşağıdaki resmî adresleri kullan. GitHub Issues herkese açık olabilir; kişisel veri ekleme.")
        InformationFact("Web sitesi", info.WEBSITE)
        InformationFact("E-posta", info.EMAIL)
        InformationFact("GitHub", "yataypak/HayalOS-Launcher")
        InfoActionStrip(listOf(
            InfoAction("Web sitesini aç") { launchHayalInfoLink(context, info.WEBSITE) },
            InfoAction("E-posta gönder") { launchHayalInfoLink(context, "mailto:" + info.EMAIL) },
            InfoAction("E-postayı kopyala") { copyInfo(context, "E-posta adresi", info.EMAIL) },
            InfoAction("GitHub deposu") { launchHayalInfoLink(context, info.REPOSITORY) },
            InfoAction("Sürümler") { launchHayalInfoLink(context, info.RELEASES) },
            InfoAction("Hata bildir / öneri") { launchHayalInfoLink(context, info.NEW_ISSUE) },
            InfoAction("Mevcut sorunlar") { launchHayalInfoLink(context, info.ISSUES) }
        ), "support-official-links")
        InfoActionButton("Proje bağlantısını kopyala", Modifier.fillMaxWidth()) { copyInfo(context, "GitHub bağlantısı", info.REPOSITORY) }
    }
    InformationCard("Destek istemeden önce") {
        InfoText("1. Kurulu HayalOS sürümünü, cihaz modelini, Android sürümünü ve kullandığın temayı not et.")
        InfoText("2. Sorunu tekrar oluşturmak için izlediğin adımları ve beklediğin sonucu yaz. Bir ekran görüntüsü ekleyeceksen kişisel bilgileri kapat.")
        InfoText("3. Parola, erişim tokenı, IPTV URL'si, eşleştirme PIN'i, özel IP veya telefon numarası paylaşma. Aşağıdaki tanılama önizlemesini kontrol edebilirsin.")
        if (ui != null) InfoActionStrip(listOf(InfoAction("Kullanım kılavuzu") { ui.go("guide") },
            InfoAction("İzin merkezi") { ui.go("permissions") },
            InfoAction("Güncellemeler") { ui.go("update") }, InfoAction("Performans") { ui.go("perf") }))
    }
    InformationCard("Yerel tanılama ve hata raporları") { HayalDiagnosticsReview() }
}

@Composable
private fun HayalLegalInformation() {
    val context = LocalContext.current
    InformationCard("Yayın hakları ve içerik kullanımı") {
        InfoText("HayalOS bir başlatıcı ve oynatıcıdır. Üçüncü taraf yayınlar, kitaplar, logolar ve diğer içerikler ilgili hak sahiplerine aittir. Herkese açık bir bağlantı, yeniden yayımlama veya kaydetme izni anlamına gelmez.")
        InfoText("Yalnız yasal erişim ve kullanım hakkına sahip olduğun kaynakları ekle; kayıt ve paylaşım için gereken ayrı izinlere dikkat et. Topluluk dizinlerini kullanma onayı yayıncı lisansı yerine geçmez.")
        InfoText("Big Buck Bunny ve Tears of Steel gibi Blender Foundation açık lisanslı örneklerinde eser sahibinin ve CC BY 3.0 koşullarının korunması gerekir.", muted = true)
        InfoActionButton("CC BY 3.0 lisansı", Modifier.fillMaxWidth()) {
            launchHayalInfoLink(context, "https://creativecommons.org/licenses/by/3.0/")
        }
    }
    InformationCard("Gizlilik ve izinler") {
        InfoText("Tanılama kayıtları ve uygulama tercihleri cihazda tutulur. Bir dosyayı veya raporu paylaşmadan önce içeriğini incele; gönderme hedefini Android paylaşım ekranında kendin seç.")
        InfoText("HayCast cihaz eşleştirmesi için tanınan yetkiler ayrı ayrı yönetilir. Yerel HTTP bağlantısını güvenilir ağda kullan; ihtiyacın olmayan yetkileri iptal et.")
        InfoText("Hak sahibi bildirimleri veya gizlilik soruları için resmî e-posta adresini kullan. Bu bilgiler hukuki tavsiye veya üçüncü taraf yayın lisansı değildir.", muted = true)
        InfoActionButton("Resmî e-posta", Modifier.fillMaxWidth()) { launchHayalInfoLink(context, "mailto:" + HayalInformationContent.EMAIL) }
    }
}

/** A reviewable, masked draft; no network upload is performed by this screen. */
@Composable
internal fun HayalDiagnosticsReview() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reportAvailable by remember { mutableStateOf(HayalDiagnostics.hasCrashReport(context)) }
    var draft by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var reviewed by remember { mutableStateOf(false) }
    var clearConfirm by rememberSaveable { mutableStateOf(false) }
    InfoText(if (reportAvailable) "Cihazda yerel çökme veya Android süreç çıkış kaydı bulunuyor. Normal sistem çıkışları da kaydedilebilir." else "Henüz kayıtlı uygulama çökmesi veya süreç çıkışı yok. İstersen cihazın sınırlı tanılama özetini inceleyebilirsin.")
    InfoText("Rapor yereldir. Paylaşım için önizleme ve açık onay gerekir; HayalOS kendiliğinden rapor yüklemez.", muted = true)
    InfoActionStrip(listOf(InfoAction(if (busy) "Rapor hazırlanıyor…" else "Raporu incele") {
        if (!busy) {
            busy = true
            scope.launch {
                val result = withContext(Dispatchers.IO) { runCatching { HayalDiagnostics.sharePreview(context) } }
                result.onSuccess { draft = it; reviewed = false }.onFailure {
                    Toast.makeText(context, "Tanılama raporu hazırlanamadı.", Toast.LENGTH_SHORT).show()
                }
                busy = false
            }
        }
    }) + if (reportAvailable) listOf(InfoAction("Yerel raporu temizle") { clearConfirm = true }) else emptyList(), "diagnostics-actions")
    draft?.let { report ->
        HayalDialogFocusGuard("diagnostics_preview")
        AlertDialog(onDismissRequest = { draft = null; reviewed = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(.92f).widthIn(max = 760.dp),
            title = { Text("Tanılama raporu önizlemesi") },
            text = {
                Column(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Hassas bilgi desenleri maskelendi ancak tüm özel içerikler otomatik tanınamayabilir. Raporun tamamını incele.")
                    SelectionContainer(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        Text(report, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = reviewed, onCheckedChange = { reviewed = it })
                        Text("İçeriği inceledim ve paylaşmak istiyorum.")
                    }
                }
            },
            confirmButton = { TextButton(enabled = reviewed, onClick = {
                val previousConsent = HayalDiagnostics.shareConsent(context)
                try {
                    HayalDiagnostics.setShareConsent(context, true)
                    context.startActivity(HayalDiagnostics.createShareIntent(context, report))
                    draft = null
                    reviewed = false
                } catch (_: Exception) {
                    Toast.makeText(context, "Paylaşım ekranı açılamadı.", Toast.LENGTH_SHORT).show()
                } finally { HayalDiagnostics.setShareConsent(context, previousConsent) }
            }) { Text("Paylaşım ekranını aç") } },
            dismissButton = { TextButton(onClick = { draft = null; reviewed = false }) { Text("Vazgeç") } })
    }
    if (clearConfirm) {
        HayalDialogFocusGuard("diagnostics_clear")
        AlertDialog(onDismissRequest = { clearConfirm = false }, title = { Text("Yerel raporlar silinsin mi?") },
            text = { Text("HayalOS'un sakladığı çökme ve süreç çıkış dosyaları silinir. Uygulamalar, kişisel kaynaklar, ayarlar ve güvenli mod etkilenmez. Android'in kendi geçmişi sonraki başlangıçta yeniden okunabilir.") },
            confirmButton = { TextButton(onClick = {
                clearConfirm = false
                scope.launch {
                    val success = withContext(Dispatchers.IO) { HayalDiagnostics.clearLocalReports(context) }
                    reportAvailable = HayalDiagnostics.hasCrashReport(context)
                    Toast.makeText(context, if (success) "Yerel raporlar temizlendi." else "Bazı raporlar temizlenemedi.", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Yerel raporları sil") } },
            dismissButton = { TextButton(onClick = { clearConfirm = false }) { Text("Vazgeç") } })
    }
}

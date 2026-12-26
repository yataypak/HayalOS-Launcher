@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.hayalos.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.content.pm.PackageManager
import android.widget.Toast
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import androidx.compose.material3.OutlinedTextField
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File

@Composable
internal fun PhoneEditCenterPage(onBack: () -> Unit, onOpenMedia: (String) -> Unit = {}) {
    val context = LocalContext.current
    val theme = LocalTheme.current
    val approvedLayout = HayCastApprovedLayout.forTheme(theme.id)
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600
    val uiScope = rememberCoroutineScope()
    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            onOpenMedia(uri.toString())
        }
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull() ?: "application/octet-stream"
            if (mime.startsWith("video/") || mime.startsWith("audio/") || HayBookLibrary.isBookUri(context,uri)) onOpenMedia(uri.toString())
            else runCatching { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), "Dosyayı aç")) }
                .onFailure { Toast.makeText(context, "Bu dosya türünü açacak uygulama bulunamadı.", Toast.LENGTH_SHORT).show() }
        }
    }
    var connectionUrl by remember { mutableStateOf(HayTvPhoneRemote.currentConnectionUrl()) }
    var errorMessage by remember { mutableStateOf("") }
    var pairingPin by remember { mutableStateOf(HayTvPhoneRemote.currentPairingPin()) }
    val discoveredDevices by HayCastDiscovery.peers.collectAsState()
    val discoveryStatus by HayCastDiscovery.status.collectAsState()
    DisposableEffect(Unit) { onDispose { HayCastDiscovery.stopScan() } }
    var pendingPairings by remember { mutableStateOf<List<HayCastPairingRequest>>(emptyList()) }
    var pairedDevices by remember { mutableStateOf(HayTvPhoneRemote.pairedDevices()) }
    var editingDevice by remember { mutableStateOf<HayCastPairedDevice?>(null) }
    var relayUrl by remember { mutableStateOf(HayCastRelayClient.currentPairingUrl()) }
    var relayStatus by remember { mutableStateOf(HayCastRelayClient.status()) }
    var relayRunning by remember { mutableStateOf(HayCastRelayClient.isConnected()) }
    val previewPrefs=remember(context){HayCastPreviewPrefs.read(context)}
    var allowLivePreview by remember { mutableStateOf(previewPrefs.enabled) }
    var previewQuality by remember { mutableStateOf(previewPrefs.quality.toFloat()) }
    var previewInterval by remember { mutableStateOf(previewPrefs.intervalSeconds.toFloat()) }
    var bleStatus by remember { mutableStateOf(HayCastBleBridge.status()) }
    var bleRunning by remember { mutableStateOf(HayCastBleBridge.isRunning()) }
    var microphoneEnabled by remember { mutableStateOf(false) }
    var systemAudioEnabled by remember { mutableStateOf(false) }
    var captureRunning by remember { mutableStateOf(HayCastCaptureService.isRecording(context)) }
    var captureStatus by remember { mutableStateOf(if (captureRunning) "Ekran kaydı sürüyor." else "Henüz kayıt başlatılmadı.") }
    val microphonePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        microphoneEnabled = granted
        if (!granted) captureStatus = "Mikrofon izni verilmedi; sessiz ekran kaydı yine kullanılabilir."
    }
    val systemAudioPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        systemAudioEnabled = granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        if (!granted) captureStatus = "Sistem sesi için ses yakalama izni verilmedi."
    }
    val projectionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data
        if (result.resultCode == android.app.Activity.RESULT_OK && data != null) {
            runCatching {
                HayCastCaptureService.start(context, result.resultCode, data, microphoneEnabled, systemAudioEnabled)
            }.onSuccess {
                captureRunning = true
                captureStatus = if (microphoneEnabled) "Ekran ve mikrofon kaydı başlatıldı." else "Ekran kaydı başlatıldı."
            }.onFailure {
                captureStatus = it.message ?: "Ekran kaydı başlatılamadı."
            }
        } else {
            captureStatus = "Ekran kaydı için sistem izni verilmedi."
        }
    }
    val blePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.all { it }) {
            bleStatus = HayCastBleBridge.start(context)
            bleRunning = HayCastBleBridge.isRunning()
        } else {
            bleStatus = "BLE için Bluetooth yayın ve bağlantı izinleri verilmedi."
        }
    }
    val pairingFocus = remember { FocusRequester() }
    val mediaFocus = remember { FocusRequester() }
    val deviceAnchor = remember { BringIntoViewRequester() }
    val castAnchor = remember { BringIntoViewRequester() }
    val relayAnchor = remember { BringIntoViewRequester() }
    val recordAnchor=remember{BringIntoViewRequester()}
    val transferAnchor=remember{BringIntoViewRequester()}
    val storage=remember(context){
        fun info(file:File,label:String):HayCastStorageInfo?=runCatching{
            val stat=android.os.StatFs(file.absolutePath)
            HayCastStorageInfo(label,(stat.totalBytes-stat.availableBytes).coerceAtLeast(0L),stat.totalBytes)
        }.getOrNull()
        listOfNotNull(info(context.filesDir,"Dahili Depolama"))+
            context.getExternalFilesDirs(null).filterNotNull().filter{runCatching{android.os.Environment.isExternalStorageRemovable(it)}.getOrDefault(false)}
                .mapNotNull{info(it,"Harici Depolama")}
    }
    fun openPicker(types:Array<String>,media:Boolean=false){
        runCatching{if(media)mediaPicker.launch(types)else documentPicker.launch(types)}
            .onFailure{Toast.makeText(context,"Android dosya seçicisi açılamadı.",Toast.LENGTH_SHORT).show()}
    }
    val pairedFocus = remember { FocusRequester() }
    var restoreDeviceFocus by remember { mutableStateOf(false) }
    LaunchedEffect(restoreDeviceFocus,pairedDevices.size) {
        if(restoreDeviceFocus) {
            restoreDeviceFocus=false
            androidx.compose.runtime.withFrameNanos { }
            if(!runCatching{pairedFocus.requestFocus()}.isSuccess) runCatching{pairingFocus.requestFocus()}
        }
    }
    val themedRelayUrl = HayCastApprovedLayout.pairingUrl(relayUrl, theme.id)
    val themedLocalUrl = HayCastApprovedLayout.pairingUrl(connectionUrl, theme.id)
    val primaryQrUrl=themedRelayUrl.ifBlank{themedLocalUrl}
    val qrBitmap = remember(primaryQrUrl) {
        if (primaryQrUrl.isBlank()) null else runCatching { HayTvPhoneRemote.qrCode(primaryQrUrl, 480) }.getOrNull()
    }
    val relayQrBitmap = remember(themedRelayUrl) {
        if (themedRelayUrl.isBlank()) null else runCatching { HayTvPhoneRemote.qrCode(themedRelayUrl, 360) }.getOrNull()
    }

    LaunchedEffect(Unit) {
        launch {
            HayTvPhoneRemote.pairingRequests.collect { request ->
                pendingPairings = (pendingPairings + request).distinctBy { it.id }
            }
        }
        while (true) {
            pairedDevices = HayTvPhoneRemote.pairedDevices()
            val currentPending = HayTvPhoneRemote.pendingPairings()
            val currentPendingIds = currentPending.map { it.id }.toSet()
            pendingPairings = (pendingPairings.filter { it.id in currentPendingIds } + currentPending).distinctBy { it.id }
            relayRunning = HayCastRelayClient.isConnected()
            relayStatus = HayTvPhoneRemote.relayStatus()
            connectionUrl = HayTvPhoneRemote.currentConnectionUrl()
            pairingPin = HayTvPhoneRemote.currentPairingPin()
            relayUrl = HayCastRelayClient.currentPairingUrl()
            delay(1200)
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalFocusSection provides "haycast") {
    Column(
        Modifier.fillMaxSize().background(homeBackgroundBrush(theme)).verticalScroll(rememberHayalScrollState("haycast_scroll")).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if(!compact&&PremiumHomeLayout.forWindow(theme.id,context.resources.configuration.screenWidthDp.toFloat(),context.resources.configuration.screenHeightDp.toFloat()).htmlReference)
            HtmlModuleHeader(theme,"haycast",Modifier.height(49.dp),onBack)
        else PageHeader("HayCast", "HayalOS  •  hayalos.tech  •  info@hayalos.tech", onBack)
        if(compact&&approvedLayout!=null)Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            // On a small phone all seven dashboard cards require scrolling. Keep direct
            // media/document actions in the first viewport without duplicating the TV grid.
            GlassButton("Video / müzik aç",Icons.Rounded.PlayArrow,Modifier.weight(1f).focusRequester(mediaFocus)){
                openPicker(arrayOf("video/*","audio/*","application/ogg","audio/flac","audio/x-wav","audio/mp4","audio/mpeg","audio/aac","audio/opus"),true)
            }
            GlassButton("Dosyalar / USB",Icons.Rounded.FolderOpen,Modifier.weight(1f)){openPicker(arrayOf("*/*"))}
        }
        if (approvedLayout != null) {
            HayCastApprovedPanel(
                layout = approvedLayout, compact = compact, localReady = connectionUrl.isNotBlank(),
                relayReady = relayRunning, deviceCount = pairedDevices.size, pairingQr = qrBitmap?.asImageBitmap(),
                onPair = { runCatching { pairingFocus.requestFocus() } },
                onMirror = { uiScope.launch { castAnchor.bringIntoView() } },
                onPwa = { uiScope.launch { relayAnchor.bringIntoView() } },
                onDevices = { uiScope.launch { deviceAnchor.bringIntoView(); runCatching { pairedFocus.requestFocus() } } },
                deviceNames=pairedDevices.map{it.deviceName},storage=storage,
                onRecord={uiScope.launch{recordAnchor.bringIntoView()}},onUsb={openPicker(arrayOf("*/*"))},
                onFiles={openPicker(arrayOf("*/*"))},onTransfer={uiScope.launch{transferAnchor.bringIntoView()}},
                onPhoto={openPicker(arrayOf("image/*"))},onVideo={openPicker(arrayOf("video/*"),true)},onMusic={openPicker(arrayOf("audio/*"),true)},onMedia={openPicker(arrayOf("video/*","audio/*","application/ogg"),true)}
            )
        } else {
        HayCastConnectionHero(theme, connectionUrl.isNotBlank(), relayRunning, pairedDevices.size)
        Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            GlassButton("Eşleştir",Icons.Rounded.QrCodeScanner,Modifier.weight(1f)) { runCatching{pairingFocus.requestFocus()} }
            GlassButton("Yansıt",Icons.Rounded.Cast,Modifier.weight(1f)) { uiScope.launch{castAnchor.bringIntoView()} }
            GlassButton("PWA",Icons.Rounded.PhoneAndroid,Modifier.weight(1f)) { uiScope.launch{relayAnchor.bringIntoView()} }
            GlassButton("Cihazlar",Icons.Rounded.Devices,Modifier.weight(1f)) { uiScope.launch{deviceAnchor.bringIntoView();runCatching{pairedFocus.requestFocus()}} }
        }
        }
        if(approvedLayout==null)Row(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                runCatching {
                    mediaPicker.launch(
                        arrayOf(
                            "video/*",
                            "audio/*",
                            "application/ogg",
                            "audio/flac",
                            "audio/x-wav",
                            "audio/mp4",
                            "audio/mpeg",
                            "audio/aac",
                            "audio/opus"
                        )
                    )
                }
                    .onFailure { Toast.makeText(context, "Android dosya seçicisi açılamadı.", Toast.LENGTH_SHORT).show() }
            }, modifier = Modifier.weight(1f).focusRequester(mediaFocus)) { Text("Video / müzik aç") }
            OutlinedButton(onClick = {
                runCatching { documentPicker.launch(arrayOf("*/*")) }
                    .onFailure { Toast.makeText(context, "Dosya veya USB seçicisi açılamadı.", Toast.LENGTH_SHORT).show() }
            }, modifier = Modifier.weight(1f)) { Text("Dosyalar / USB") }
        }
        if(approvedLayout==null)Text("Yerel ve USB dosyalarını Android dosya seçicisinden aç. Video ve müzik HayPlayer ile oynatılır.", color = homeMuted(LocalTheme.current), fontSize = 11.sp)
        val pairingPanel: @Composable (Modifier) -> Unit = { panelModifier ->
            Column(
                panelModifier.background(hayalSurfaceBrush(theme), premiumControlShape(theme,10.dp)).border(1.dp, hayalOutline(theme), premiumControlShape(theme,10.dp)).artFrame(theme).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("HAYCAST EŞLEŞTİRME", color = if (theme.isArtReferenceTheme()) homeInk(theme) else homeCardOutline(theme), fontSize = 11.sp, fontFamily = artTitleFont(theme), fontWeight = FontWeight.Bold)
                Text(
                    if (connectionUrl.isBlank()) "Bağlantı kapalı. QR kod oluşturmak için başlat." else "HayCast hazır. Telefon kamerasıyla QR kodu okut.",
                    color = homeInk(theme), fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Telefon ve TV aynı Wi-Fi veya yerel Ethernet ağına bağlı olmalı. VPN adresleri eşleştirme için kullanılmaz. QR ve PIN 10 dakika geçerlidir. İnternet rölesi isteğe bağlıdır.",
                    color = homeMuted(theme), fontSize = 12.sp
                )
                if (pairingPin.isNotBlank() && connectionUrl.isNotBlank()) {
                    Text("Eşleştirme PIN’i", color = homeMuted(theme), fontSize = 11.sp)
                    Text(pairingPin, color = homeInk(theme), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(connectionUrl.substringBefore("#").substringBefore("?").trimEnd('/').removeSuffix("/pair") + "/pair", color = homeMuted(theme), fontSize = 11.sp)
                    Text("PIN ve QR 10 dakika geçerlidir. Yerel HTTP şifrelenmez; yalnız güvendiğin özel ağda kullan. Ortak Wi-Fi ve PWA kurulumu için HTTPS rölesini tercih et.", color = homeMuted(theme), fontSize = 11.sp)
                }
                Button(onClick={
                    errorMessage=""
                    runCatching{
                        if(HayTvPhoneRemote.currentConnectionUrl().isBlank())connectionUrl=HayTvPhoneRemote.start(context).first
                        HayTvPhoneRemote.enableRelay(context)
                        relayStatus="HTTPS PWA kurulum bağlantısı hazırlanıyor…"
                    }.onFailure{errorMessage="PWA bağlantısı başlatılamadı."}
                },enabled=relayUrl.isBlank(),modifier=Modifier.fillMaxWidth()){Text("Telefon / tablet • PWA kurulum QR kodu")}
                Text(if(relayUrl.isNotBlank())"HTTPS kurulum QR hazır. Telefonda HayCast Yükle düğmesine bas." else "PWA kurulumu için HTTPS düğmesini kullan. Yerel QR sadece kumanda bağlantısıdır.",color=homeMuted(theme),fontSize=11.sp)
                if (errorMessage.isNotBlank()) Text(errorMessage, color = Color(0xFFFF9B9B), fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(modifier=Modifier.weight(1f).focusRequester(pairingFocus),onClick = {
                        errorMessage = ""
                        pendingPairings = emptyList()
                        runCatching {
                            HayTvPhoneRemote.stop()
                            HayCastRelayClient.stop()
                            relayUrl = ""
                            relayRunning = false
                            relayStatus = HayCastRelayClient.status()
                            HayTvPhoneRemote.configureTransferStore(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir)
                            HayTvPhoneRemote.start(context).first
                        }.onSuccess {
                            connectionUrl = it
                        }.onFailure {
                            connectionUrl = ""
                            errorMessage = it.message ?: "HayCast bağlantısı başlatılamadı."
                        }
                    }) {
                        Text(if (connectionUrl.isBlank()) "HayCast'ı Başlat" else "QR Kodunu Yenile")
                    }
                    OutlinedButton(onClick = {
                        HayTvPhoneRemote.stop()
                        HayCastRelayClient.stop()
                        relayUrl = ""
                        relayRunning = false
                        relayStatus = HayCastRelayClient.status()
                        connectionUrl = ""
                        pendingPairings = emptyList()
                        errorMessage = ""
                    }, modifier=Modifier.weight(1f),enabled = connectionUrl.isNotBlank()) {
                        Text("Bağlantıyı Kapat")
                    }
                }
            }
        }
        val pairingQr: @Composable () -> Unit = {
            Column(
                Modifier.size(if (compact) 190.dp else 220.dp).background(if(qrBitmap==null) homePanel(theme) else Color.White, RoundedCornerShape(18.dp)).border(1.dp,homeFocus(theme).copy(alpha=.55f),RoundedCornerShape(18.dp)).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        qrBitmap.asImageBitmap(),
                        contentDescription = if(relayUrl.isNotBlank())"HayCast HTTPS PWA kurulum QR kodu" else "HayCast yerel telefon eşleştirme QR kodu",
                        modifier = Modifier.size(if (compact) 160.dp else 190.dp)
                    )
                } else {
                    Text("QR", color = homeFocus(theme), fontSize = if (compact) 25.sp else 42.sp, fontWeight = FontWeight.Black)
                    Text("HayCast başlatılınca burada görünür", color = homeMuted(theme), fontSize = 10.sp)
                }
            }
        }
        if(compact)Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){
            pairingPanel(Modifier.fillMaxWidth())
            pairingQr()
        }else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.Top){
            pairingPanel(Modifier.weight(1f))
            pairingQr()
        }
        Column(
            Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("YEREL AĞ • CİHAZ KEŞFİ", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Aynı ağdaki HayCast cihazlarını ara. Bağlanmak için karşı cihazın PIN’i ve onayı gerekir.", color = homeMuted(theme), fontSize = 12.sp)
            Text(discoveryStatus, color = homeInk(theme), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { HayCastDiscovery.scan(context) }) { Text("Cihazları ara") }
                OutlinedButton(onClick = { HayCastDiscovery.stopScan() }) { Text("Aramayı durdur") }
            }
            discoveredDevices.forEach { peer ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(peer.name, color = homeInk(theme), fontWeight = FontWeight.SemiBold)
                        Text(peer.host + ":" + peer.port, color = homeMuted(theme), fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(peer.pairingUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                            .onFailure { errorMessage = "Eşleştirme sayfasını açacak tarayıcı bulunamadı." }
                    }) { Text("PIN ile bağlan") }
                }
            }
        }
        val castController = rememberHayalCastController()
        Column(Modifier.fillMaxWidth().bringIntoViewRequester(castAnchor)){
            HayalCastPanel(controller=castController,theme=theme)
        }
        Column(
            Modifier.fillMaxWidth().bringIntoViewRequester(relayAnchor).background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("GÜVENLİ HTTPS • CLOUDFLARE İNTERNET RÖLESİ", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("TV ile telefon farklı Wi-Fi ağlarında veya mobil internetteyken de bağlantı kurabilmek için HTTPS rölesi. QR kodu 10 dakika geçerlidir; her telefon/tablet ayrı istek ve izinlerle eşleştirilir.", color = homeMuted(theme), fontSize = 11.sp, lineHeight = 17.sp)
            Text(relayStatus, color = if (relayRunning) (if (theme.light) Color(0xFF146C3A) else Color(0xFF8FE0B0)) else homeInk(theme), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    HayTvPhoneRemote.enableRelay(context)
                    relayStatus = "HTTPS rölesi başlatılıyor…"
                }, enabled = connectionUrl.isNotBlank() && !relayRunning) { Text("HTTPS / PWA Kurulum QR Oluştur") }
                OutlinedButton(onClick = {
                    HayTvPhoneRemote.disableRelay()
                    relayUrl = ""
                    relayRunning = false
                    relayStatus = HayCastRelayClient.status()
                }, enabled = connectionUrl.isNotBlank()) { Text("Röleyi Kapat") }
            }
            if (relayUrl.isNotBlank()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (relayQrBitmap != null) Image(relayQrBitmap.asImageBitmap(), contentDescription = "HayCast HTTPS röle eşleştirme QR kodu", modifier = Modifier.size(150.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PWA KURULUM QR KODU • HTTPS", color = homeInk(theme), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(relayUrl, color = homeMuted(theme), fontSize = 9.sp, lineHeight = 12.sp)
                        OutlinedButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("HayCast HTTPS röle", themedRelayUrl))
                            Toast.makeText(context, "HTTPS bağlantısı kopyalandı.", Toast.LENGTH_SHORT).show()
                        }) { Text("HTTPS adresini kopyala") }
                    }
                }
            }
            Text("Not: Dosyalar HTTPS üzerinden parça parça aktarılır. DRM koruması, Android izinleri ve desteklenmeyen Bluetooth donanımı aşılamaz; çok yavaş ağlarda uzun aktarımlar kesilebilir.", color = homeMuted(theme), fontSize = 10.sp, lineHeight = 15.sp)
        }
        Column(
            Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("BLUETOOTH • BLE CİHAZ KEŞFİ", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                "Önce HTTPS rölesini başlat, sonra telefon TV'yi BLE üzerinden keşfedebilir. Bağlantı adresi ve eşleştirme kodu yalnızca Bluetooth üzerinden şifreli eşleştirilmiş telefona verilir. BLE kumanda izni vermez; web oturumu yine TV'de ayrıca onaylanır. TV donanımı BLE peripheral yayınını desteklemelidir.",
                color = homeMuted(theme), fontSize = 11.sp, lineHeight = 17.sp
            )
            Text(bleStatus, color = if (bleRunning) (if (theme.light) Color(0xFF146C3A) else Color(0xFF8FE0B0)) else homeInk(theme), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val needed = HayCastBleBridge.requiredRuntimePermissions()
                    if (needed.isEmpty() || HayCastBleBridge.hasPermissions(context)) {
                        bleStatus = HayCastBleBridge.start(context)
                        bleRunning = HayCastBleBridge.isRunning()
                    } else {
                        blePermissionLauncher.launch(needed)
                    }
                }) { Text(if (bleRunning) "BLE Durumunu Yenile" else "BLE Keşfini Başlat") }
                OutlinedButton(onClick = {
                    HayCastBleBridge.stop()
                    bleRunning = false
                    bleStatus = HayCastBleBridge.status()
                }, enabled = bleRunning) { Text("BLE'yi Kapat") }
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                Text("Bu Android sürümünde BLE izinleri sistem tarafından farklı yönetilir.", color = homeMuted(theme), fontSize = 10.sp)
            }
        }
        Column(
            Modifier.fillMaxWidth().bringIntoViewRequester(recordAnchor).background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("GERÇEK EKRAN KAYDI • MEDIAPROJECTION", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                "Bu özellik Android'in kendi ekran paylaşımı onay penceresini açar. Onay verildiğinde TV ekranı MP4 olarak kaydedilir. Güvenli/DRM pencereleri Android tarafından siyah gösterilebilir.",
                color = homeMuted(theme), fontSize = 11.sp, lineHeight = 17.sp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Mikrofon sesini videoya ekle", color = homeInk(theme), fontSize = 13.sp)
                    Text("Açarsan Android ayrıca mikrofon izni ister.", color = homeMuted(theme), fontSize = 10.sp)
                }
                Switch(checked = microphoneEnabled, onCheckedChange = { enabled ->
                    if (!enabled) {
                        microphoneEnabled = false
                    } else if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        microphoneEnabled = true
                    } else {
                        microphonePermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Desteklenen uygulamaların sistem sesini yakala", color = homeInk(theme), fontSize = 13.sp)
                    Text("Android 10+; kaynak uygulama ses yakalamaya izin vermelidir. Ayrı WAV dosyası oluşturulur.", color = homeMuted(theme), fontSize = 10.sp)
                }
                Switch(
                    checked = systemAudioEnabled,
                    enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
                    onCheckedChange = { enabled ->
                        if (!enabled) systemAudioEnabled = false
                        else if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            systemAudioEnabled = true
                        } else systemAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    }
                )
            }
            Text(captureStatus, color = if (captureRunning) (if (theme.light) Color(0xFF146C3A) else Color(0xFF8FE0B0)) else homeInk(theme), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                    projectionLauncher.launch(manager.createScreenCaptureIntent())
                }, enabled = !captureRunning) { Text("Ekran Kaydını Başlat") }
                OutlinedButton(onClick = {
                    HayCastCaptureService.stop(context)
                    captureRunning = false
                    captureStatus = "Ekran kaydı durduruldu. Son kayıt: " + HayCastCaptureService.lastRecording(context).substringAfterLast('/')
                }, enabled = captureRunning) { Text("Kaydı Durdur") }
            }
            Text("Video MP4, mikrofon sesi seçilirse videoya eklenir. Desteklenen uygulamaların sistem sesi ayrı WAV dosyasına kaydedilir; DRM, telefon görüşmeleri ve ses yakalamayı engelleyen uygulamalar kaydedilemez.", color = homeMuted(theme), fontSize = 10.sp, lineHeight = 15.sp)
        }
        Column(
            Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("HAYCAST GÖRÜNTÜ VE KUMANDA AYARLARI", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Otomatik ekran karesi önizlemesi", color = homeInk(theme), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("WebRTC kullanılamadığında telefon panelindeki ekran karelerini otomatik yeniler.", color = homeMuted(theme), fontSize = 11.sp)
                }
                Switch(checked = allowLivePreview, onCheckedChange = { allowLivePreview = it; HayCastPreviewPrefs.setEnabled(context,it) })
            }
            Text("Görüntü kalitesi: ${previewQuality.toInt()}%", color = homeInk(theme), fontSize = 12.sp)
            Slider(value = previewQuality, onValueChange = { previewQuality = it }, onValueChangeFinished = { HayCastPreviewPrefs.setQuality(context,previewQuality.toInt()) }, valueRange = 35f..85f)
            Text("Yenileme aralığı: ${previewInterval.toInt()} sn", color = homeInk(theme), fontSize = 12.sp)
            Slider(value = previewInterval, onValueChange = { previewInterval = it }, onValueChangeFinished = { HayCastPreviewPrefs.setInterval(context,previewInterval.toInt()) }, valueRange = 1f..8f, steps = 6, enabled = allowLivePreview)
            Text("Kare kalitesi manuel ekran görüntülerini de etkiler. WebRTC canlı video ve Android ekran kaydı kendi kalite ayarlarını kullanır.",color=homeMuted(theme),fontSize=10.sp)
            Text("DRM korumalı içerikler Android tarafından gizlenebilir.", color = homeMuted(theme), fontSize = 10.sp)
        }
        if (connectionUrl.isNotBlank()) {
            Row(
                Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(connectionUrl.substringBefore("#").substringBefore("?"), color = homeMuted(theme), fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("HayCast bağlantısı", themedLocalUrl))
                    Toast.makeText(context, "Güvenli HayCast bağlantısı kopyalandı.", Toast.LENGTH_SHORT).show()
                }) { Text("Adres + QR anahtarını kopyala") }
            }
        }
        Column(
            Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("BAĞLANTI İZİNLERİ", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                "Telefon QR kodunu açtığında TV'de izin onayı görünür. Temel kumanda, ekran görüntüsü, uygulamalar, Player kontrolü, içerik seçimi ve medya aktarımını ayrı ayrı açabilirsin. İzin vermediğin özellikler telefonda kullanılamaz.",
                color = homeMuted(theme), fontSize = 12.sp, lineHeight = 19.sp
            )
            Text(
                "Güvenlik: Her QR yenilemede eski erişim anahtarı iptal edilir. Bağlantıyı kapatmak aktif oturumu ve erişim izinlerini sonlandırır. Blank Studio bağlantısı bu merkezden bağımsızdır.",
                color = homeMuted(theme), fontSize = 11.sp, lineHeight = 17.sp
            )
        }
        Column(
            Modifier.fillMaxWidth().bringIntoViewRequester(deviceAnchor).background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("EŞLEŞTİRİLMİŞ CİHAZLAR", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (pairedDevices.isEmpty()) {
                Text("Henüz izin verilmiş telefon veya tablet yok.", color = homeMuted(theme), fontSize = 12.sp)
            } else {
                pairedDevices.forEachIndexed { index, device -> androidx.compose.runtime.key(device.id) {
                    Row(
                        Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(device.deviceName + if (device.isRelay) " • HTTPS" else " • Yerel ağ", color = homeInk(theme), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("İzinler: " + device.scopes.sorted().joinToString(", "), color = homeMuted(theme), fontSize = 10.sp)
                            Text("Eşleşme: " + java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(device.connectedAt)), color = homeMuted(theme), fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(modifier=if(index==0)Modifier.focusRequester(pairedFocus)else Modifier,onClick = { editingDevice = device }) { Text("İzinleri düzenle") }
                            var revoking by remember(device.id) { mutableStateOf(false) }
                            TextButton(enabled = !revoking, onClick = {
                                revoking = true
                                uiScope.launch {
                                    val revoked = withContext(Dispatchers.IO) { HayTvPhoneRemote.revokePairedDevice(device.id) }
                                    revoking = false
                                    pairedDevices = HayTvPhoneRemote.pairedDevices()
                                    restoreDeviceFocus=true
                                    Toast.makeText(context, if (revoked) "Cihaz izni kaldırıldı." else "İptal doğrulanamadı; HTTPS bağlantısını kontrol edip tekrar dene.", Toast.LENGTH_LONG).show()
                                }
                            }) { Text(if (revoking) "İptal ediliyor…" else "İzni kaldır") }
                        }
                    }
                }}
            }
            Text("Bir cihazın iznini kaldırmak yalnızca o cihazın bağlantısını kapatır; diğer eşleştirilmiş cihazlar çalışmaya devam eder.", color = homeMuted(theme), fontSize = 10.sp, lineHeight = 15.sp)
        }
        Column(Modifier.fillMaxWidth().bringIntoViewRequester(transferAnchor)){HayCastTransferPanel(context,pairedDevices)}
        Spacer(Modifier.height(4.dp))
    }

    editingDevice?.let { device ->
        var allowRemote by remember(device.id) { mutableStateOf("remote" in device.scopes) }
        var allowScreen by remember(device.id) { mutableStateOf("screen" in device.scopes) }
        var allowApps by remember(device.id) { mutableStateOf("apps" in device.scopes) }
        var allowPlayer by remember(device.id) { mutableStateOf("player" in device.scopes) }
        var allowContent by remember(device.id) { mutableStateOf("content" in device.scopes) }
        var allowMedia by remember(device.id) { mutableStateOf("media" in device.scopes) }
        HayalDialogFocusGuard("haycast_edit_${device.id}")
        AlertDialog(
            onDismissRequest = { editingDevice = null },
            title = { Text("Cihaz izinlerini düzenle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(device.deviceName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    listOf(
                        "remote" to ("Temel kumanda" to allowRemote),
                        "screen" to ("Ekran önizleme" to allowScreen),
                        "apps" to ("Uygulamalar" to allowApps),
                        "player" to ("Player kontrolü" to allowPlayer),
                        "content" to ("İçerik seçimi" to allowContent),
                        "media" to ("Dosya ve medya aktarımı" to allowMedia)
                    ).forEach { (scope, entry) ->
                        val onToggle: (Boolean) -> Unit = { checked ->
                            when (scope) {
                                "remote" -> allowRemote = checked
                                "screen" -> allowScreen = checked
                                "apps" -> allowApps = checked
                                "player" -> allowPlayer = checked
                                "content" -> allowContent = checked
                                "media" -> allowMedia = checked
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(
                                    value = entry.second,
                                    role = Role.Checkbox,
                                    onValueChange = onToggle
                                )
                                .padding(horizontal = 4.dp)
                        ) {
                            Checkbox(
                                checked = entry.second,
                                onCheckedChange = null
                            )
                            Text(entry.first, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val scopes = buildSet {
                        if (allowRemote) add("remote")
                        if (allowScreen) add("screen")
                        if (allowApps) add("apps")
                        if (allowPlayer) add("player")
                        if (allowContent) add("content")
                        if (allowMedia) add("media")
                    }
                    if (scopes.isEmpty()) {
                        Toast.makeText(context, "En az bir izin açık kalmalı. Cihazı tamamen kapatmak için iznini kaldır.", Toast.LENGTH_LONG).show()
                    } else {
                        uiScope.launch {
                            val updated = withContext(Dispatchers.IO) {
                                HayTvPhoneRemote.updatePairedDeviceScopes(device.id, scopes)
                            }
                            if (updated) {
                                pairedDevices = HayTvPhoneRemote.pairedDevices()
                                editingDevice = null
                                Toast.makeText(context, "Cihaz izinleri güncellendi.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Cihaz izinleri güncellenemedi. HTTPS bağlantısını kontrol et.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { editingDevice = null }) { Text("Vazgeç") }
            }
        )
    }

    pendingPairings.firstOrNull()?.let { pairing ->
        val deviceName = pairing.deviceName
        var allowRemote by remember(pairing.id) { mutableStateOf(true) }
        var allowScreen by remember(pairing.id) { mutableStateOf(false) }
        var allowApps by remember(pairing.id) { mutableStateOf(false) }
        var allowPlayer by remember(pairing.id) { mutableStateOf(false) }
        var allowContent by remember(pairing.id) { mutableStateOf(false) }
        var allowMedia by remember(pairing.id) { mutableStateOf(false) }
        HayalDialogFocusGuard("haycast_pair_${pairing.id}")
        AlertDialog(
            onDismissRequest = {
                HayTvPhoneRemote.rejectPairing(pairing.id)
                pendingPairings = pendingPairings.filterNot { it.id == pairing.id }
            },
            title = { Text("HayCast cihaz bağlantı izinleri") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("$deviceName cihazı bağlanmak istiyor. Yalnızca gerekli izinleri aç.", fontSize = 13.sp)
                    listOf(
                        Triple("Temel kumanda ve metin girişi", allowRemote) { v: Boolean -> allowRemote = v },
                        Triple("TV ekran görüntüsünü paylaşma", allowScreen) { v: Boolean -> allowScreen = v },
                        Triple("Uygulamalar ve son uygulamalar", allowApps) { v: Boolean -> allowApps = v },
                        Triple("Player kontrolleri ve durum bilgisi", allowPlayer) { v: Boolean -> allowPlayer = v },
                        Triple("TV içerik listesini görme ve seçme", allowContent) { v: Boolean -> allowContent = v },
                        Triple("Telefon bağlantısı ve dosya aktarımı", allowMedia) { v: Boolean -> allowMedia = v }
                    ).forEach { (label, checked, onToggle) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                    onValueChange = onToggle
                                )
                                .padding(horizontal = 4.dp)
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Text(label, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val scopes = buildSet {
                        if (allowRemote) add("remote")
                        if (allowScreen) add("screen")
                        if (allowApps) add("apps")
                        if (allowPlayer) add("player")
                        if (allowContent) add("content")
                        if (allowMedia) add("media")
                    }
                    if (scopes.isEmpty()) {
                        HayTvPhoneRemote.rejectPairing(pairing.id)
                    } else {
                        HayTvPhoneRemote.approvePairing(pairing.id, scopes)
                    }
                    pendingPairings = pendingPairings.filterNot { it.id == pairing.id }
                }) { Text("Seçilen izinlerle bağlan") }
            },
            dismissButton = {
                TextButton(onClick = {
                    HayTvPhoneRemote.rejectPairing(pairing.id)
                    pendingPairings = pendingPairings.filterNot { it.id == pairing.id }
                }) { Text("Reddet") }
            }
        )
    }
    }
}

/** Live connection status, not a simulated casting session. */
@Composable
private fun HayCastConnectionHero(theme: AppTheme, localReady: Boolean, relayReady: Boolean, deviceCount: Int) {
    val accent = homeFocus(theme)
    val shape = premiumControlShape(theme,18.dp)
    Column(Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme),shape).border(1.dp,accent.copy(alpha=.60f),shape).padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
        Text("BAĞLANTI MERKEZİ",color=accent,fontSize=11.sp,fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically) {
            androidx.compose.foundation.Canvas(Modifier.weight(1f).height(92.dp)) {
                val w=size.width; val h=size.height
                if(w<1f||h<1f)return@Canvas
                val center=androidx.compose.ui.geometry.Offset(w*.5f,h*.5f)
                drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(accent.copy(alpha=.28f),Color.Transparent),center,h*.75f),h*.75f,center)
                fun device(x:Float,y:Float,ww:Float,hh:Float) {
                    val pos=androidx.compose.ui.geometry.Offset(w*x,h*y)
                    val dimensions=androidx.compose.ui.geometry.Size(w*ww,h*hh)
                    drawRoundRect(Color(0xFF111C32),pos,dimensions,androidx.compose.ui.geometry.CornerRadius(h*.055f))
                    drawRoundRect(accent,pos,dimensions,androidx.compose.ui.geometry.CornerRadius(h*.055f),style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                }
                device(.29f,.15f,.42f,.56f);device(.12f,.47f,.15f,.46f);device(.73f,.53f,.22f,.31f)
                drawLine(accent,androidx.compose.ui.geometry.Offset(w*.5f,h*.71f),androidx.compose.ui.geometry.Offset(w*.5f,h*.83f),2.dp.toPx())
                drawLine(accent,androidx.compose.ui.geometry.Offset(w*.40f,h*.83f),androidx.compose.ui.geometry.Offset(w*.60f,h*.83f),2.dp.toPx())
                drawLine(accent.copy(alpha=.6f),androidx.compose.ui.geometry.Offset(w*.27f,h*.59f),androidx.compose.ui.geometry.Offset(w*.29f,h*.48f),2.dp.toPx())
                drawLine(accent.copy(alpha=.6f),androidx.compose.ui.geometry.Offset(w*.71f,h*.48f),androidx.compose.ui.geometry.Offset(w*.73f,h*.63f),2.dp.toPx())
            }
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text(if(localReady) "Bağlantıya hazır" else "Cihazını bağla",color=homeInk(theme),fontSize=20.sp,fontWeight=FontWeight.Bold)
                Text("Ekran yansıtma • medya paylaşımı • PWA kumanda",color=homeMuted(theme),fontSize=11.sp)
                Text("Yerel ağ: "+if(localReady)"Hazır" else "Kapalı",color=if(localReady)Color(0xFF7BCFA9) else homeMuted(theme),fontSize=12.sp)
                Text("HTTPS: "+if(relayReady)"Bağlı" else "Kapalı",color=if(relayReady)Color(0xFF7BCFA9) else homeMuted(theme),fontSize=12.sp)
                Text("$deviceCount eşleştirilmiş cihaz",color=homeMuted(theme),fontSize=11.sp)
            }
        }
    }
}

@Composable
private fun HayCastTransferPanel(context: Context, devices: List<HayCastPairedDevice>) {
    val theme = LocalTheme.current
    val scope = rememberCoroutineScope()
    val eligible = devices.filter { "media" in it.scopes }
    var selected by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("TV’den telefona dosya veya bağlantı gönder.") }
    var link by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    var files by remember { mutableStateOf(HayTvPhoneRemote.transferFiles()) }
    var openFile by remember { mutableStateOf<File?>(null) }
    var deleteFile by remember { mutableStateOf<File?>(null) }
    val target = eligible.firstOrNull { it.id == selected }
    LaunchedEffect(eligible) { if (target == null) selected = eligible.firstOrNull()?.id.orEmpty() }
    LaunchedEffect(Unit) {
        while (true) {
            files = withContext(Dispatchers.IO) { HayTvPhoneRemote.transferFiles() }
            delay(1500)
        }
    }
    val sharePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && selected.isNotBlank() && job?.isActive != true) {
            val deviceId = selected
            job = scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        val resolver = context.contentResolver
                        val (name, size) = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                            require(cursor.moveToFirst() && !cursor.isNull(1)) { "Dosya boyutu belirlenemedi." }
                            cursor.getString(0) to cursor.getLong(1)
                        } ?: error("Dosya bilgisi okunamadı.")
                        val mime = resolver.getType(uri) ?: "application/octet-stream"
                        val ioContext = coroutineContext
                        resolver.openInputStream(uri)?.use { input ->
                            HayTvPhoneRemote.shareFileWithPhone(deviceId, name, mime, size, input) { sent, total ->
                                ioContext.ensureActive()
                                message = "$name • ${sent * 100 / total}%"
                            }
                        } ?: error("Dosya açılamadı.")
                    }
                    message = "${result.name.substringAfter('-')} seçili telefona hazır."
                } catch (error: kotlinx.coroutines.CancellationException) {
                    message = "Aktarım iptal edildi."
                    throw error
                } catch (error: Exception) { message = error.message ?: "Dosya aktarılamadı." }
                finally { job = null }
            }
        }
    }
    Column(
        Modifier.fillMaxWidth().background(hayalSurfaceBrush(theme), RoundedCornerShape(10.dp)).border(1.dp, hayalOutline(theme), RoundedCornerShape(10.dp)).artFrame(theme).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text("HAYCAST • DOSYA VE İÇERİK PAYLAŞIMI", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("Sadece seçili cihaz • Her dosya en fazla 512 MB. Film, müzik, resim, belge ve APK dosyaları özel alanda tutulur. Tanımadığınız dosyaları açmayın.", color = homeMuted(theme), fontSize = 12.sp)
        if (eligible.isEmpty()) Text("Önce telefona Medya aktarımı izni verin.", color = homeMuted(theme), fontSize = 12.sp)
        eligible.forEach { device ->
            OutlinedButton(enabled = job?.isActive != true, onClick = { selected = device.id }) {
                Text((if (selected == device.id) "✓ " else "") + device.deviceName + if (device.isRelay) " • HTTPS" else " • Yerel ağ")
            }
        }
        OutlinedButton(enabled = target != null && job?.isActive != true, onClick = { sharePicker.launch(arrayOf("video/*", "audio/*", "image/*", "application/pdf", "text/*", "application/vnd.android.package-archive", "application/msword", "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/octet-stream")) }) {
            Text("TV’den dosya seç ve paylaş")
        }
        if (job?.isActive == true) OutlinedButton(onClick = { job?.cancel() }) { Text("Aktarımı iptal et") }
        OutlinedTextField(value = link, onValueChange = { if (it.length <= 2048) link = it }, label = { Text("HTTP(S) bağlantısı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedButton(enabled = target != null && link.isNotBlank() && job?.isActive != true, onClick = {
            val deviceId = selected; val raw = link
            job = scope.launch {
                try {
                    withContext(Dispatchers.IO) { HayTvPhoneRemote.shareLinkWithPhone(deviceId, raw) }
                    message = "Bağlantı seçili telefona hazır."; link = ""
                } catch (error: Exception) { message = error.message ?: "Bağlantı gönderilemedi." }
                finally { job = null }
            }
        }) { Text("Bağlantıyı paylaş") }
        Text(message, color = homeInk(theme), fontSize = 12.sp)
        Text("TV AKTARIM DEPOSU", color = homeCardOutline(theme), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        if (files.isEmpty()) Text("Aktarım deposu boş.", color = homeMuted(theme), fontSize = 12.sp)
        files.forEach { file ->
            Column(Modifier.fillMaxWidth().border(1.dp, hayalOutline(theme), RoundedCornerShape(8.dp)).padding(8.dp)) {
                Text(file.name.substringAfter('-') + " • " + (file.length() / 1024) + " KB", color = homeInk(theme), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { openFile = file }) { Text(if (file.extension.equals("apk", true)) "APK’yı incele / kur" else "Aç") }
                    TextButton(onClick = { deleteFile = file }) { Text("Sil") }
                    TextButton(enabled = target != null && job?.isActive != true, onClick = {
                        val deviceId = selected
                        job = scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    val ioContext = coroutineContext
                                    val mime = if (file.extension.equals("url", true)) "text/plain" else android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension.lowercase()) ?: "application/octet-stream"
                                    file.inputStream().use { input ->
                                        HayTvPhoneRemote.shareFileWithPhone(deviceId, file.name.substringAfter('-'), mime, file.length(), input) { sent, total ->
                                            ioContext.ensureActive()
                                            message = "Paylaşılıyor • ${sent * 100 / total}%"
                                        }
                                    }
                                }
                                message = "Dosya seçili telefona hazır."
                            } catch (error: kotlinx.coroutines.CancellationException) { message = "Aktarım iptal edildi."; throw error }
                            catch (error: Exception) { message = error.message ?: "Paylaşım başarısız." }
                            finally { job = null }
                        }
                    }) { Text("Telefona paylaş") }
                }
            }
        }
    }
    openFile?.let { file ->
        val apk = file.extension.equals("apk", true)
        AlertDialog(onDismissRequest = { openFile = null }, title = { Text(if (apk) "APK güvenlik onayı" else "Dosya açılsın mı?") },
            text = { Text(if (apk) "Yalnızca kaynağına güvendiğiniz APK’yı açın. Android izin ve Package Installer onayı gerektirir; otomatik kurulum yapılmaz." else file.name.substringAfter('-')) },
            confirmButton = { TextButton(onClick = {
                openFile = null
                runCatching {
                    if (apk && Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
                        context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + context.packageName)))
                        message = "İzin verildikten sonra APK’yı tekrar seçin."
                    } else if (file.extension.equals("url", true)) {
                        require(file.length() in 1..2048)
                        val url = java.net.URI(file.readText().trim())
                        require(url.scheme in listOf("http", "https") && url.host != null && url.userInfo == null)
                        context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url.toASCIIString())))
                    } else {
                        val uri = FileProvider.getUriForFile(context, context.packageName + ".haycastfiles", file)
                        val mime = if (apk) "application/vnd.android.package-archive" else android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension.lowercase()) ?: "application/octet-stream"
                        context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                    }
                }.onFailure { message = it.message ?: "Dosya açılamadı." }
            }) { Text("Onayla") } },
            dismissButton = { TextButton(onClick = { openFile = null }) { Text("Vazgeç") } })
    }
    deleteFile?.let { file ->
        AlertDialog(onDismissRequest = { deleteFile = null }, title = { Text("Dosya silinsin mi?") },
            text = { Text(file.name.substringAfter('-')) }, confirmButton = { TextButton(onClick = {
                deleteFile = null
                scope.launch {
                    withContext(Dispatchers.IO) { HayTvPhoneRemote.deleteReceivedMediaFile(file.name) }
                    files = HayTvPhoneRemote.transferFiles()
                }
            }) { Text("Sil") } }, dismissButton = { TextButton(onClick = { deleteFile = null }) { Text("Vazgeç") } })
    }
}

class HayCastTransferFileProvider : FileProvider()

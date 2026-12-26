package com.hayalos.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class HayCastApprovedLayout(val themeId: String, val pwaStyle: String, val label: String) {
    LEGACY("midnight","3d","HayalOS"),
    NOVA("skin-nova-command", "nova-command", "Yıldız Komuta"),
    MOSAIC("skin-mosaic-pro", "mosaic-pro", "Mozaik"),
    IVORY("skin-ivory-lounge", "ivory-lounge", "Fildişi Salonu"),
    AURORA_TV("skin-aurora-tv", "mosaic-pro", "Kuzey Işığı TV"),
    GOLD_VISTA("skin-gold-vista", "nova-command", "Altın Manzara"),
    NATURE("skin-nature", "mosaic-pro", "Doğa"),
    ISLAMIC("skin-islamic", "nova-command", "İslami"),
    SPACE("skin-space", "orbit", "Uzay"),
    AURORA_GLASS("skin-aurora-glass", "orbit", "Kuzey Işığı Camı"),
    OBSIDIAN("skin-obsidian-cinema", "3d", "Obsidyen Sinema"),
    SOLAR("skin-solar-luxe", "frost", "Güneş Işıltısı"),
    WEB_AURORA("skin-web-aurora-experience", "mosaic-pro", "Kuzey Işığı Deneyimi"),
    WEB_SIGNATURE("skin-web-signature-studio", "nova-command", "İmza Stüdyosu"),
    ECLIPSE("skin-eclipse-orbit", "orbit", "Tutulma Yörüngesi"),
    TERRA("skin-terra-atelier", "ivory-lounge", "Toprak Atölyesi"),
    GOLD_AURORA("skin-gold-aurora", "nova-command", "Altın Şafak"),
    SKY("skin-sky-cloud", "frost", "Bulut Gökyüzü"),
    NEON("skin-neon-circuit", "orbit", "Neon Devre"),
    THEATER("skin-grand-theater", "3d", "Büyük Perde");

    companion object {
        fun forTheme(themeId: String) = entries.firstOrNull { it.themeId == themeId }

        /** Theme hint is public presentation metadata; pairing credentials stay unchanged. */
        fun pairingUrl(raw: String, themeId: String): String {
            if(themeId=="midnight")return raw
            val style = forTheme(themeId)?.pwaStyle ?: return raw
            if (raw.isBlank()) return raw
            val base = raw.substringBefore('#')
            val fragment = if ('#' in raw) "#" + raw.substringAfter('#') else ""
            val query = base.substringAfter('?', "").split('&').filter { it.isNotBlank() && it.substringBefore('=') != "style" }
            return base.substringBefore('?') + "?" + (query + "style=$style").joinToString("&") + fragment
        }
    }
}

private data class HayCastConceptPalette(
    val surface: Color, val key: Color, val accent: Color, val line: Color, val ink: Color,
    val muted: Color, val selectedInk: Color
)

private fun HayCastApprovedLayout.palette() = when (this) {
    HayCastApprovedLayout.NOVA -> HayCastConceptPalette(
        Color(0xFF111E2E), Color(0xFF22374E), Color(0xFFE6C47E), Color(0xFF59728D),
        Color(0xFFF7F0DC), Color(0xFFB7C7D6), Color(0xFF172335))
    HayCastApprovedLayout.MOSAIC -> HayCastConceptPalette(
        Color(0xFF142D24), Color(0xFF264638), Color(0xFF86F54C), Color(0xFF548D70),
        Color(0xFFF0FFF2), Color(0xFFC2DCCA), Color(0xFF12301D))
    HayCastApprovedLayout.AURORA_TV -> HayCastConceptPalette(
        Color(0xFF031822), Color(0xFF123541), Color(0xFF28E4F1), Color(0xFF4A8E9D),
        Color(0xFFE9F9FF), Color(0xFF94C4CD), Color(0xFF062B34))
    HayCastApprovedLayout.GOLD_VISTA -> HayCastConceptPalette(
        Color(0xFF17130E), Color(0xFF2B241A), Color(0xFFFFC95B), Color(0xFF947345),
        Color(0xFFFFF2D8), Color(0xFFD6BA91), Color(0xFF241A0C))
    HayCastApprovedLayout.IVORY -> HayCastConceptPalette(
        Color(0xFFFFF8ED), Color(0xFFF0E1CF), Color(0xFF781B35), Color(0xFFC7AC98),
        Color(0xFF3B1823), Color(0xFF70525F), Color(0xFFFFF9EF))
    else -> {
        val theme=Themes.first { it.id == themeId }
        HayCastConceptPalette(tvThemeBackground(theme.id).base, theme.panelFill, theme.hues.a, theme.border1,
            homeInk(theme), homeMuted(theme), if(theme.light) Color.White else Color(0xFF102027))
    }
}

internal data class HayCastStorageInfo(val label:String,val used:Long,val total:Long)

private data class HayCastConceptAction(
    val key: String, val title: String, val description: String, val icon: ImageVector, val invoke: () -> Unit
)

@Composable
internal fun HayCastApprovedPanel(
    layout: HayCastApprovedLayout, compact: Boolean, localReady: Boolean, relayReady: Boolean,
    deviceCount: Int, pairingQr: ImageBitmap?, onPair: () -> Unit, onMirror: () -> Unit, onPwa: () -> Unit, onDevices: () -> Unit,
    deviceNames:List<String>,storage:List<HayCastStorageInfo>,onRecord:()->Unit,onUsb:()->Unit,onFiles:()->Unit,onTransfer:()->Unit,
    onPhoto:()->Unit,onVideo:()->Unit,onMusic:()->Unit,onMedia:()->Unit
) {
    val p = layout.palette()
    val context=LocalContext.current
    val actions=listOf(
        HayCastConceptAction("pwa","Kumanda","PWA • HTTPS",Icons.Rounded.PhoneAndroid,onPwa),
        HayCastConceptAction("pair","Cihaz Eşleştir","QR ve PIN",Icons.Rounded.QrCodeScanner,onPair),
        HayCastConceptAction("mirror","Ekran Yansıt","İzinli aktarım",Icons.Rounded.Cast,onMirror),
        HayCastConceptAction("record","Ekran Kaydı","Android izni",Icons.Rounded.Videocam,onRecord),
        HayCastConceptAction("usb","USB","Harici depolama",Icons.Rounded.Usb,onUsb),
        HayCastConceptAction("files","Dosya Yönetimi","Yerel dosyalar",Icons.Rounded.FolderOpen,onFiles),
        HayCastConceptAction("transfer","Medya Aktarımı","Cihazlar arası",Icons.Rounded.SyncAlt,onTransfer)
    )
    val radius = when (layout) {
        HayCastApprovedLayout.NOVA -> 9.dp
        HayCastApprovedLayout.MOSAIC -> 14.dp
        HayCastApprovedLayout.IVORY -> 18.dp
        HayCastApprovedLayout.AURORA_TV -> 14.dp
        HayCastApprovedLayout.GOLD_VISTA -> 10.dp
        else -> premiumControlRadius(Themes.first { it.id == layout.themeId },12.dp)
    }
    val shape = RoundedCornerShape(radius)
    val tileShape = if (layout == HayCastApprovedLayout.IVORY) RoundedCornerShape(24.dp) else shape
    val local = if (localReady) "hazır" else "kapalı"
    val relay = if (relayReady) "bağlı" else "kapalı"
    val status = "Yerel ağ $local  •  HTTPS $relay  •  $deviceCount cihaz"

    @Composable fun statusLine() {
        Text(status, color = p.muted, fontSize = 12.sp, lineHeight = 17.sp)
    }

    @Composable fun actionRows(columns: Int, tileHeight: Dp, showDescription: Boolean, horizontal:Boolean=false) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            actions.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().focusGroup(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { action ->
                        FocusBox(
                            modifier = Modifier.weight(1f).height(tileHeight),
                            shape = tileShape, bareSurface = true, showFocusBorder = false,
                            focusKey = "haycast_concept_" + action.key, onClick = action.invoke
                        ) { focused ->
                            val tileModifier=Modifier.fillMaxSize().background(if(focused)Brush.verticalGradient(listOf(p.accent,p.accent))else Brush.verticalGradient(listOf(p.key,p.surface)),tileShape)
                                .border(if(focused)2.dp else 1.dp,if(focused)p.accent else p.line,tileShape).padding(horizontal=8.dp,vertical=5.dp)
                            val color=if(focused)p.selectedInk else p.ink
                            if(horizontal)Row(tileModifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                                Icon(action.icon,null,tint=if(focused)color else p.accent,modifier=Modifier.size(24.dp))
                                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                                    Text(action.title,color=color,fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                    if(showDescription)Text(action.description,color=if(focused)color else p.muted,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                            }else Column(tileModifier,verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                                Icon(action.icon,null,tint=if(focused)color else p.accent,modifier=Modifier.size(if(compact)25.dp else 35.dp))
                                Spacer(Modifier.height(3.dp))
                                Text(action.title,color=color,fontWeight=FontWeight.Bold,fontSize=if(compact)12.sp else 13.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                                if(showDescription)Text(action.description,color=if(focused)color else p.muted,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable fun pairingCard(modifier: Modifier) {
        Column(modifier.background(p.key, tileShape).border(1.dp,p.line,tileShape).padding(10.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text("TELEFONLA BAĞLAN",color=p.accent,fontSize=11.sp,fontWeight=FontWeight.Bold)
            if(pairingQr!=null) Image(pairingQr,"HayCast eşleştirme QR kodu",Modifier.size(if(compact) 112.dp else 136.dp).background(Color.White).padding(6.dp))
            else {
                Icon(Icons.Rounded.QrCodeScanner,null,tint=p.accent,modifier=Modifier.size(55.dp))
                Text("Eşleştirmeyi başlatınca QR kod oluşturulur.",color=p.muted,fontSize=11.sp)
            }
            FocusBox(Modifier.fillMaxWidth().height(35.dp),tileShape,bareSurface=true,focusKey="haycast_pair_shortcut",onClick=onPair){ focused ->
                Box(Modifier.fillMaxSize().background(if(focused)p.accent else p.surface,tileShape).border(1.dp,p.line,tileShape),contentAlignment=Alignment.Center){
                    Text(if(pairingQr==null)"Eşleştirmeyi aç" else "Eşleştirme ayarları",color=if(focused)p.selectedInk else p.ink,fontSize=12.sp)
                }
            }
        }
    }
    @Composable fun titleBlock() {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
            Icon(Icons.Rounded.Cast,null,tint=p.accent,modifier=Modifier.size(if(compact)45.dp else 76.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Text("HayCast",color=p.accent,fontSize=if(compact)30.sp else 42.sp,fontWeight=FontWeight.Black)
                Text("Bağlantı ve Paylaşım Merkezi  •  "+layout.label,color=p.ink,fontSize=if(compact)12.sp else 17.sp,fontWeight=FontWeight.SemiBold)
                statusLine()
            }
        }
        if(!compact)Text("Kumanda  •  İzinli ekran aktarımı  •  Dosya paylaşımı  •  Çoklu cihaz",color=p.muted,fontSize=12.sp)
    }
    Column(
        Modifier.fillMaxWidth().testTag("haycast-layout-"+layout.themeId).background(p.surface, shape)
            .border(1.dp, if (layout == HayCastApprovedLayout.NOVA) p.accent else p.line, shape)
            .padding(if (compact) 12.dp else 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val panel:Modifier=Modifier.background(p.key,tileShape).border(1.dp,p.line,tileShape).padding(12.dp)
        val devices:@Composable (Modifier)->Unit={m->
            Column(m.then(panel).testTag("haycast-reference-devices"),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Text("Bağlı Cihazlar",color=p.ink,fontWeight=FontWeight.Bold,fontSize=16.sp)
                if(deviceNames.isEmpty())Text("Henüz eşleştirilmiş cihaz yok.",color=p.muted,fontSize=12.sp)
                else deviceNames.take(3).forEach{name->
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                        Icon(Icons.Rounded.Devices,null,tint=p.accent,modifier=Modifier.size(22.dp))
                        Text(name,color=p.ink,fontSize=12.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                }
                FocusBox(Modifier.fillMaxWidth().height(35.dp),tileShape,onClick=onDevices){focused->
                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Cihazları yönet ($deviceCount)",color=if(focused)p.accent else p.ink,fontSize=12.sp)}
                }
            }
        }
        val disk:@Composable (Modifier)->Unit={m->
            Column(m.then(panel).testTag("haycast-reference-storage"),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Text("Dosya Depolama",color=p.ink,fontWeight=FontWeight.Bold,fontSize=16.sp)
                if(storage.isEmpty())Text("Depolama verisi alınamadı.",color=p.muted,fontSize=12.sp)
                storage.take(2).forEach{item->
                    Text(item.label,color=p.ink,fontWeight=FontWeight.Bold,fontSize=12.sp)
                    Text(android.text.format.Formatter.formatFileSize(context,item.used)+" / "+android.text.format.Formatter.formatFileSize(context,item.total),color=p.muted,fontSize=12.sp)
                    LinearProgressIndicator(progress={(item.used.toFloat()/item.total.coerceAtLeast(1L)).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth(),color=p.accent,trackColor=p.surface)
                }
            }
        }
        val quick:@Composable (Modifier)->Unit={m->
            Column(m.then(panel).testTag("haycast-reference-quick"),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Text("Hızlı İşlemler",color=p.ink,fontWeight=FontWeight.Bold,fontSize=16.sp)
                listOf(Triple("Fotoğraflar",Icons.Rounded.PhotoLibrary,onPhoto),Triple("Videolar",Icons.Rounded.Movie,onVideo),Triple("Müzikler",Icons.Rounded.MusicNote,onMusic),Triple("Tüm Dosyalar",Icons.Rounded.FolderOpen,onFiles))
                    .chunked(2).forEach{row->Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        row.forEach{(label,icon,action)->FocusBox(Modifier.weight(1f).height(55.dp),tileShape,onClick=action){focused->
                            Column(Modifier.fillMaxSize().padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                                Icon(icon,null,tint=p.accent,modifier=Modifier.size(24.dp))
                                Text(label,color=if(focused)p.accent else p.ink,fontSize=10.sp,maxLines=1)
                            }
                        }}
                    }}
            }
        }
        val allActions:@Composable (Modifier,Int,Dp,Boolean)->Unit={m,columns,height,horizontal->
            Column(m.testTag("haycast-reference-seven-actions")){actionRows(columns,height,true,horizontal)}
        }
        val hero:@Composable (Modifier)->Unit={m->
            Column(m.background(Brush.horizontalGradient(listOf(p.surface,p.key)),tileShape).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){titleBlock()}
        }
        when {
            compact->{
                titleBlock();pairingCard(Modifier.fillMaxWidth());allActions(Modifier.fillMaxWidth(),2,78.dp,false)
                devices(Modifier.fillMaxWidth());disk(Modifier.fillMaxWidth());quick(Modifier.fillMaxWidth())
            }
            layout in setOf(HayCastApprovedLayout.ECLIPSE,HayCastApprovedLayout.TERRA,HayCastApprovedLayout.GOLD_AURORA,HayCastApprovedLayout.SKY,HayCastApprovedLayout.NEON,HayCastApprovedLayout.THEATER)->{
                val left=layout in setOf(HayCastApprovedLayout.ECLIPSE,HayCastApprovedLayout.GOLD_AURORA,HayCastApprovedLayout.NEON)
                val columns=if(layout in setOf(HayCastApprovedLayout.TERRA,HayCastApprovedLayout.SKY))2 else 3
                val pairFraction=when(layout){HayCastApprovedLayout.NEON->.209f;HayCastApprovedLayout.THEATER->.251f;HayCastApprovedLayout.TERRA->.291f;else->.267f}
                val stageHeight=(context.resources.configuration.screenHeightDp*(558f/720f)).dp.coerceIn(280.dp,510.dp)
                val tileHeight=(stageHeight-7.dp*(6/columns-1))/(6/columns)
                val refActions=listOf(
                    HayCastConceptAction("pwa","Telefon kumandası","İzinli TV kontrolü",Icons.Rounded.PhoneAndroid,onPwa),
                    HayCastConceptAction("mirror","Ekran yansıtma","Ekran paylaşımı",Icons.Rounded.Cast,onMirror),
                    HayCastConceptAction("transfer","Dosya aktarımı","Cihazlar arası",Icons.Rounded.FolderOpen,onTransfer),
                    HayCastConceptAction("keyboard","Klavye / fare","PWA giriş denetimi",Icons.Rounded.Keyboard,onPwa),
                    HayCastConceptAction("media","Video ve müzik","Yerel medya aç",Icons.Rounded.PlayArrow,onMedia),
                    HayCastConceptAction("devices","Bağlı cihazlar","$deviceCount eşleşmiş cihaz",Icons.Rounded.Link,onDevices)
                )
                Row(Modifier.fillMaxWidth().testTag("haycast-html-"+layout.name.lowercase()),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.Top){
                    val devicePanel:@Composable (Modifier)->Unit={m->
                        Column(m.height(stageHeight).then(panel),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween){
                            Text("HAYCAST • BAĞLANTI",color=p.muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                            Column(Modifier.fillMaxWidth().weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                                if(pairingQr!=null)Image(pairingQr,"HayCast eşleştirme QR kodu",Modifier.size(112.dp).background(Color.White).padding(5.dp))
                                else Icon(Icons.Rounded.PhoneAndroid,null,tint=p.accent,modifier=Modifier.size(58.dp))
                                Text("Telefonu bağla",color=p.ink,fontSize=20.sp,fontWeight=FontWeight.Bold)
                                Text(status,color=p.muted,fontSize=10.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
                            }
                            FocusBox(Modifier.fillMaxWidth().height(37.dp),tileShape,onClick=onPair){
                                Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Eşleştirme",color=p.ink,fontWeight=FontWeight.Bold,fontSize=12.sp)}
                            }
                            Text("QR veya PIN ile eşleştirin; TV'den izin verin.",color=p.muted,fontSize=10.sp)
                        }
                    }
                    if(left)devicePanel(Modifier.weight(pairFraction))
                    Column(Modifier.weight(1f-pairFraction).testTag("haycast-reference-six-actions"),verticalArrangement=Arrangement.spacedBy(7.dp)){
                        refActions.chunked(columns).forEach{row->Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                            row.forEach{action->FocusBox(Modifier.weight(1f).height(tileHeight).testTag("haycast-html-action-"+action.key),tileShape,scaleOnFocus=false,onClick=action.invoke){
                                focused->Column(Modifier.fillMaxSize().background(if(focused)p.accent.copy(alpha=.28f)else p.key).padding(12.dp),verticalArrangement=Arrangement.SpaceBetween){
                                    Icon(action.icon,null,tint=p.accent,modifier=Modifier.size(25.dp))
                                    Text(action.title,color=p.ink,fontSize=16.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                                    Text(action.description,color=p.muted,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                            }}
                        }}
                    }
                    if(!left)devicePanel(Modifier.weight(pairFraction))
                }
                // Extra features are on the next scroll region, not over the reference's six-card grid.
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){devices(Modifier.weight(1f));disk(Modifier.weight(1f))}
                allActions(Modifier.fillMaxWidth(),3,65.dp,true)
                quick(Modifier.fillMaxWidth())
            }
            layout==HayCastApprovedLayout.NOVA||layout==HayCastApprovedLayout.WEB_SIGNATURE||layout==HayCastApprovedLayout.OBSIDIAN->{
                Row(Modifier.fillMaxWidth().testTag("haycast-reference-command-layout"),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.Top){
                    allActions(Modifier.weight(.27f),1,44.dp,true)
                    Column(Modifier.weight(.73f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        hero(Modifier.fillMaxWidth())
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Top){
                            pairingCard(Modifier.weight(.45f))
                            Column(Modifier.weight(.55f),verticalArrangement=Arrangement.spacedBy(6.dp)){devices(Modifier.fillMaxWidth());disk(Modifier.fillMaxWidth())}
                        }
                        quick(Modifier.fillMaxWidth())
                    }
                }
            }
            layout==HayCastApprovedLayout.MOSAIC||layout==HayCastApprovedLayout.NATURE->{
                Row(Modifier.fillMaxWidth().testTag("haycast-reference-bento-layout"),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Top){
                    Column(Modifier.weight(.70f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Row(Modifier.fillMaxWidth().background(p.key,tileShape).padding(9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                            Icon(Icons.Rounded.Cast,null,tint=p.accent,modifier=Modifier.size(30.dp))
                            Column(Modifier.weight(1f)){Text("HayCast",color=p.accent,fontSize=22.sp,fontWeight=FontWeight.Bold);statusLine()}
                        }
                        allActions(Modifier.fillMaxWidth(),3,77.dp,true)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){devices(Modifier.weight(1f));disk(Modifier.weight(1f))}
                    }
                    Column(Modifier.weight(.30f),verticalArrangement=Arrangement.spacedBy(8.dp)){pairingCard(Modifier.fillMaxWidth());quick(Modifier.fillMaxWidth())}
                }
            }
            layout==HayCastApprovedLayout.IVORY||layout==HayCastApprovedLayout.SOLAR->{
                Row(Modifier.fillMaxWidth().testTag("haycast-reference-ivory-layout"),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.Top){
                    Column(Modifier.weight(.34f),verticalArrangement=Arrangement.spacedBy(7.dp)){pairingCard(Modifier.fillMaxWidth());devices(Modifier.fillMaxWidth())}
                    Column(Modifier.weight(.66f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                            Icon(Icons.Rounded.Cast,null,tint=p.accent,modifier=Modifier.size(34.dp))
                            Column{Text("HayCast",color=p.accent,fontSize=24.sp,fontWeight=FontWeight.Bold);statusLine()}
                        }
                        allActions(Modifier.fillMaxWidth(),2,52.dp,true)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){disk(Modifier.weight(1f));quick(Modifier.weight(1f))}
                    }
                }
            }
            else->{
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){
                    val leftQr=layout in setOf(HayCastApprovedLayout.GOLD_VISTA,HayCastApprovedLayout.ISLAMIC)
                    if(leftQr)pairingCard(Modifier.width(190.dp))
                    hero(Modifier.weight(1f))
                    if(!leftQr)pairingCard(Modifier.width(190.dp))
                }
                allActions(Modifier.fillMaxWidth(),7,112.dp,false)
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Top){
                    devices(Modifier.weight(1f));disk(Modifier.weight(1.15f));quick(Modifier.weight(1.12f))
                }
            }
        }

    }
}

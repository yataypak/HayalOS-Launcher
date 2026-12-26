package com.hayalos.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import android.provider.Settings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class ReferenceSettingsLayout { NOVA, MOSAIC, IVORY, HTML_LEFT, HTML_RIGHT, CATALOG;
    companion object {
        fun forTheme(id:String,wide:Boolean)=if(!wide)CATALOG else when(id){
            "skin-nova-command","skin-web-signature-studio"->NOVA
            "skin-mosaic-pro"->MOSAIC
            "skin-ivory-lounge","skin-solar-luxe"->IVORY
            "skin-eclipse-orbit","skin-neon-circuit","skin-gold-aurora","skin-grand-theater"->HTML_LEFT
            "skin-terra-atelier","skin-sky-cloud"->HTML_RIGHT
            else->CATALOG
        }
    }
}
private data class ReferenceSettingAction(val label:String,val detail:String,val icon:ImageVector,val open:()->Unit)
@Composable internal fun ReferenceSettingsLanding(kind:ReferenceSettingsLayout,theme:AppTheme,ui:UiCtx,modifier:Modifier=Modifier,onGroup:(Int)->Unit,onAll:()->Unit){
    // These shortcuts invoke the same real Settings destinations; no duplicate stored
    // preferences and no capture of the large SettingsPage rowsForTab closure.
    val ctx=LocalContext.current
    val rows=listOf(
        SRow("Dil ve bölge","Android dil ve bölge", "Aç"){ui.system(Settings.ACTION_LOCALE_SETTINGS)},
        SRow("Tarih ve saat","Sistem saati ve saat dilimi","Aç"){ui.system(Settings.ACTION_DATE_SETTINGS)},
        SRow("Ekran koruyucu ayarları","Android ekran koruyucu","Aç"){ui.system(Settings.ACTION_DREAM_SETTINGS)},
        SRow("Varsayılan ana ekran uygulaması","Home uygulamasını seç","Seç"){requestHayalOsHomeRole(ctx)},
        SRow("Pil tasarrufu","Enerji tasarrufu ayarları","Aç"){ui.system(Settings.ACTION_BATTERY_SAVER_SETTINGS)},
        SRow("Güncelleme Merkezi","Yeni HayalOS sürümleri","Aç"){ui.go("update")},
        SRow("Android ağ ayarları","Wi-Fi ve Ethernet","Aç"){ui.system(Settings.ACTION_WIFI_SETTINGS)},
        SRow("Android görüntü ayarları","Ekran çözünürlüğü ve görüntü","Aç"){ui.system(Settings.ACTION_DISPLAY_SETTINGS)},
        SRow("Hesap eşitleme","Cihaz hesapları","Aç"){ui.system(Settings.ACTION_SYNC_SETTINGS)},
        SRow("Depolama yönetimi","Dahili depolama","Aç"){ui.system(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)},
        SRow("Güvenlik ve ekran kilidi","Android güvenlik seçenekleri","Aç"){ui.system(Settings.ACTION_SECURITY_SETTINGS)},
        SRow("İzinler ve sistem erişimleri","İzinler ve güvenli erişimler","Yönet"){ui.go("permissions")}
    )
    fun action(label:String,title:String,icon:ImageVector):ReferenceSettingAction?=rows.firstOrNull{it.title==title}?.let{ReferenceSettingAction(label,it.value+" · "+it.desc,icon,it.onClick)}
    val language=action("Dil ve Bölge","Dil ve bölge",Icons.Rounded.Language)
    val date=action("Tarih ve Saat","Tarih ve saat",Icons.Rounded.Schedule)
    val dream=action("Ekran Koruyucu","Ekran koruyucu ayarları",Icons.Rounded.Image)
    val home=action("Başlangıç Ekranı","Varsayılan ana ekran uygulaması",Icons.Rounded.Home)
    val power=action("Enerji ve Uyku","Pil tasarrufu",Icons.Rounded.PowerSettingsNew)
    val update=action("Sistem Güncellemesi","Güncelleme Merkezi",Icons.Rounded.Refresh)
    val network=action("Ağ ve İnternet","Android ağ ayarları",Icons.Rounded.Wifi)
    val display=action("Görüntü ve Ses","Android görüntü ayarları",Icons.Rounded.Tv)
    val account=action("Hesaplar","Hesap eşitleme",Icons.Rounded.Person)
    val storage=action("Depolama","Depolama yönetimi",Icons.Rounded.Storage)
    val security=action("Güvenlik","Güvenlik ve ekran kilidi",Icons.Rounded.Lock)
    val permissions=action("Erişilebilirlik ve İzinler","İzinler ve sistem erişimleri",Icons.Rounded.AccessibilityNew)
    val apps=ReferenceSettingAction("Uygulamalar","Yönetim ve uygulama tercihleri",Icons.Rounded.Apps){onGroup(2)}
    val accessories=ReferenceSettingAction("Cihaz Tercihleri","Aksesuarlar ve bağlantılar",Icons.Rounded.Devices){onGroup(5)}
    val audio=ReferenceSettingAction("Ses","Kumanda ve medya tercihleri",Icons.Rounded.VolumeUp){onGroup(3)}
    val system=ReferenceSettingAction("Sistem","Tüm sistem ve bakım seçenekleri",Icons.Rounded.Settings){onGroup(6)}
    val all=ReferenceSettingAction("Tüm Ayarlar","Bütün kategorileri ve gelişmiş seçenekleri aç",Icons.Rounded.Tune,onAll)
    Column(modifier.fillMaxWidth().testTag("settings-reference-"+kind.name.lowercase()),verticalArrangement=Arrangement.spacedBy(6.dp)){
        when(kind){
            ReferenceSettingsLayout.HTML_LEFT,ReferenceSettingsLayout.HTML_RIGHT->Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
                val navWeight=if(theme.id=="skin-terra-atelier").264f else .235f
                val shell=Modifier.background(hayalSurfaceBrush(theme),theme.shape()).border(1.dp,hayalOutline(theme),theme.shape()).padding(10.dp)
                val nav:@Composable (Modifier)->Unit={m->Column(m.fillMaxHeight().then(shell).testTag("html-settings-menu").verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    Text("AYARLAR MERKEZİ",color=homeMuted(theme),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    listOf(ReferenceSettingAction("Görünüm","Tema ayarları",Icons.Rounded.Tune){onGroup(0)},
                        ReferenceSettingAction("Ana ekran","Ana ekran bileşenleri",Icons.Rounded.Home){onGroup(0)},
                        ReferenceSettingAction("HayPlayer","Oynatıcı",Icons.Rounded.PlayArrow){onGroup(1)},
                        ReferenceSettingAction("HayCast","Bağlantılar",Icons.Rounded.Cast){onGroup(7)},
                        ReferenceSettingAction("Ses ve ekran","Kumanda ve medya",Icons.Rounded.VolumeUp){onGroup(3)},
                        system,all).forEachIndexed{i,a->ReferenceSettingTile(a,theme,Modifier.fillMaxWidth().height(39.dp),false,i==0)}
                }}
                if(kind==ReferenceSettingsLayout.HTML_LEFT)nav(Modifier.weight(navWeight))
                Column(Modifier.weight(1f-navWeight).fillMaxHeight().then(shell).testTag("html-settings-view").verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    val look=ThemeElementAppearancePrefs.get(ctx,theme.id,"html.cards")
                    Text("Görünüm",color=homeInk(theme),fontSize=24.sp,fontWeight=FontWeight.Bold)
                    Text("Tema ayarları • "+theme.title,color=homeMuted(theme),fontSize=13.sp)
                    ReferenceAppearanceToggle("3B animasyonlar","Arka plan ve ekran geçişleri",ui.cfg.anim.value,theme){ui.cfg.flip("anim",ui.cfg.anim)}
                    ReferenceAppearanceToggle("Derinlik ve gölgeler","Ana ekran içerik ve uygulama kartları",look.shadow>0,theme){ThemeElementAppearancePrefs.set(ctx,theme.id,"html.cards",look.copy(shadow=if(look.shadow>0)0 else 2),explicitProperties=setOf("shadow"))}
                    ReferenceAppearanceToggle("Büyük kartlar","İçerik ve uygulama kartlarının boyutu",look.width>2,theme){ThemeElementAppearancePrefs.set(ctx,theme.id,"html.cards",look.copy(width=if(look.width>2)2 else 3),explicitProperties=setOf("width"))}
                    ReferenceSettingTile(ReferenceSettingAction("Ayrıntılı görünüm ayarları","Renk, ikon, raf, dock ve tüm tema tercihleri",Icons.Rounded.Palette){onGroup(0)},theme,Modifier.fillMaxWidth().height(45.dp),true)
                    listOfNotNull(language,date,dream,home,power,update,permissions,security,storage).forEach{ReferenceSettingTile(it,theme,Modifier.fillMaxWidth().height(45.dp),false)}
                }
                if(kind==ReferenceSettingsLayout.HTML_RIGHT)nav(Modifier.weight(navWeight))
            }
            ReferenceSettingsLayout.NOVA->Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Column(Modifier.weight(.33f).fillMaxHeight().background(hayalSurfaceBrush(theme),RoundedCornerShape(10.dp))
                    .border(1.dp,hayalOutline(theme),RoundedCornerShape(10.dp)).padding(7.dp).verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    val nav=listOfNotNull(ReferenceSettingAction("Genel","Genel Ayarlar",Icons.Rounded.Settings){onGroup(6)},network,display,apps,account,accessories,ReferenceSettingAction("HayPlayer Ayarları","Oynatıcı",Icons.Rounded.PlayArrow){onGroup(1)},ReferenceSettingAction("HayCast Ayarları","Bağlantılar",Icons.Rounded.Cast){onGroup(7)},all)
                    nav.forEachIndexed{i,item->ReferenceSettingTile(item,theme,Modifier.fillMaxWidth().height(39.dp),false,i==0)}
                }
                Column(Modifier.weight(.67f).fillMaxHeight().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
                    Text("Genel Ayarlar",color=homeInk(theme),fontSize=19.sp,fontWeight=FontWeight.Bold)
                    listOfNotNull(language,date,dream,home,power,update).chunked(2).forEach{row->
                        Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                            row.forEach{ReferenceSettingTile(it,theme,Modifier.weight(1f).height(82.dp),true)}
                            repeat(2-row.size){Spacer(Modifier.weight(1f))}
                        }
                    }
                }
            }
            ReferenceSettingsLayout.MOSAIC->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
                listOf(listOfNotNull(network,display,apps),listOfNotNull(account,accessories,storage),listOfNotNull(date,language,security,system)).forEachIndexed{i,row->
                    Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                        row.forEachIndexed{j,item->ReferenceSettingTile(item,theme,Modifier.weight(1f).height(57.dp),true,i==0&&j==0)}
                        repeat((if(i==2)4 else 3)-row.size){Spacer(Modifier.weight(1f))}
                    }
                }
                network?.let{ReferenceSettingTile(it.copy(detail="Wi-Fi, Ethernet ve bağlantı durumunu Android ayarlarında yönet"),theme,Modifier.fillMaxWidth().height(66.dp),true,true)}
                ReferenceSettingTile(all,theme,Modifier.fillMaxWidth().height(45.dp),false)
            }
            ReferenceSettingsLayout.IVORY->Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(6.dp)){
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                    listOfNotNull(ReferenceSettingAction("Genel","Genel tercihler",Icons.Rounded.Settings){onGroup(6)},display?.copy(label="Görüntü"),audio,network?.copy(label="Ağ"),apps,system).forEachIndexed{i,item->
                        ReferenceSettingTile(item,theme,Modifier.width(99.dp).height(45.dp),false,i==0)
                    }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(4.dp)){
                    listOfNotNull(language,date,dream,power,permissions,security,account,all).forEach{ReferenceSettingTile(it,theme,Modifier.fillMaxWidth().height(46.dp),false)}
                }
            }
            ReferenceSettingsLayout.CATALOG->Unit
        }
    }
}
@Composable private fun ReferenceSettingTile(item:ReferenceSettingAction,theme:AppTheme,modifier:Modifier,details:Boolean,selected:Boolean=false){
    val shape=RoundedCornerShape(9.dp)
    FocusBox(modifier,shape,selected=selected,bareSurface=true,showFocusBorder=false,focusKey="reference_setting_"+item.label,onClick=item.open){focused->
        Row(Modifier.fillMaxSize().background(hayalSurfaceBrush(theme,focused||selected),shape).border(if(focused||selected)2.dp else 1.dp,hayalOutline(theme,focused||selected),shape).padding(7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Icon(item.icon,null,tint=if(focused||selected)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(if(details)25.dp else 18.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                Text(item.label,color=homeInk(theme),fontSize=if(details)13.sp else 12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                if(details)Text(item.detail,color=homeMuted(theme),fontSize=10.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
            }
            if(!details)Icon(Icons.Rounded.ChevronRight,null,tint=homeMuted(theme),modifier=Modifier.size(15.dp))
        }
    }
}


@Composable private fun ReferenceAppearanceToggle(label:String,detail:String,value:Boolean,theme:AppTheme,onToggle:()->Unit){
    FocusBox(Modifier.fillMaxWidth().height(46.dp).testTag("html-setting-"+label),theme.shape(),bareSurface=true,scaleOnFocus=false,onClick=onToggle){focused->
        Row(Modifier.fillMaxSize().background(hayalSurfaceBrush(theme,focused),theme.shape()).border(1.dp,hayalOutline(theme,focused),theme.shape()).padding(horizontal=9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Column(Modifier.weight(1f)){Text(label,color=homeInk(theme),fontWeight=FontWeight.Bold,fontSize=13.sp);Text(detail,color=homeMuted(theme),fontSize=10.sp)}
            androidx.compose.material3.Switch(checked=value,onCheckedChange=null,colors=androidx.compose.material3.SwitchDefaults.colors(checkedThumbColor=androidx.compose.ui.graphics.Color.White,checkedTrackColor=homeFocus(theme),checkedBorderColor=homeFocus(theme),uncheckedThumbColor=homeMuted(theme),uncheckedTrackColor=homePanel(theme)))
        }
    }
}

package com.hayalos.launcher

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Reference dimensions from the approved 1280 x 720 HTML files. All content is native.
 * The available canvas is scaled as a unit; no fixed physical pixel assumptions. */
internal data class HtmlHomeMetrics(val rows: List<Int>, val gap: Int, val mainColumns: List<Int>)
internal fun PremiumHomeLayout.htmlMetrics(): HtmlHomeMetrics = when(this) {
    PremiumHomeLayout.ECLIPSE -> HtmlHomeMetrics(listOf(354, 190, 56), 10, listOf(800,340))
    PremiumHomeLayout.TERRA -> HtmlHomeMetrics(listOf(308, 236, 56), 10, listOf(365,719))
    PremiumHomeLayout.GOLD_AURORA -> HtmlHomeMetrics(listOf(206, 108, 88), 12, listOf(552,648))
    PremiumHomeLayout.SKY -> HtmlHomeMetrics(listOf(190,111,128,127,36), 8, listOf(1212))
    PremiumHomeLayout.NEON -> HtmlHomeMetrics(listOf(111,188,128,128,39), 7, listOf(1212))
    PremiumHomeLayout.THEATER -> HtmlHomeMetrics(listOf(254,188,118,38), 9, listOf(1212))
    else -> error("HTML layout required")
}

@Composable
internal fun ApprovedHtmlHome(
    layout: PremiumHomeLayout, viewport: Dp,
    hero: @Composable ()->Unit, history: @Composable ()->Unit,
    catalog: @Composable ()->Unit, posters: @Composable ()->Unit,
    apps: @Composable ()->Unit, radio: @Composable ()->Unit,
    showHero:Boolean,showHistory:Boolean,showApps:Boolean,showRadio:Boolean,showMedia:Boolean
){
    val m=layout.htmlMetrics()
    val unit=(viewport.value/(m.rows.sum()+m.gap*(m.rows.size-1)).coerceAtLeast(1)).coerceAtLeast(.01f)
    val gap=(m.gap*unit).dp
    @Composable fun Slot(px:Int,name:String,enabled:Boolean=true,content:@Composable ()->Unit){
        if(enabled)Box(Modifier.fillMaxWidth().height((px*unit).dp).testTag("html-home-"+name)){content()}
    }
    Column(Modifier.fillMaxWidth().testTag("html-native-"+layout.themeId),verticalArrangement=Arrangement.spacedBy(gap)){
        when(layout){
            PremiumHomeLayout.ECLIPSE -> {
                Slot(354,"stage",showHero||showHistory||showRadio){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHero)Box(Modifier.weight(800f).fillMaxHeight()){hero()}
                        if(showHistory||showRadio)Column(Modifier.weight(340f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHistory)Box(Modifier.weight(2f).fillMaxWidth()){history()}
                            if(showRadio)Box(Modifier.weight(1f).fillMaxWidth()){radio()}
                        }
                    }
                }
                Slot(190,"catalog",showMedia){catalog()}
                Slot(56,"apps",showApps){apps()}
            }
            PremiumHomeLayout.TERRA -> {
                Slot(554,"atelier",showHero||showHistory||showRadio||showMedia){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHistory||showRadio)Column(Modifier.weight(365f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHistory)Box(Modifier.weight(3f).fillMaxWidth()){history()}
                            if(showRadio)Box(Modifier.weight(2f).fillMaxWidth()){radio()}
                        }
                        if(showHero||showMedia)Column(Modifier.weight(719f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHero)Box(Modifier.weight(308f).fillMaxWidth()){hero()}
                            if(showMedia)Box(Modifier.weight(236f).fillMaxWidth()){catalog()}
                        }
                    }
                }
                Slot(56,"apps",showApps){apps()}
            }
            PremiumHomeLayout.GOLD_AURORA -> {
                Slot(206,"stage",showHero||showMedia){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHero)Box(Modifier.weight(552f).fillMaxHeight()){hero()}
                        if(showMedia)Box(Modifier.weight(648f).fillMaxHeight()){posters()}
                    }
                }
                Slot(108,"history",showHistory){history()}
                Slot(88,"apps",showApps){apps()}
            }
            PremiumHomeLayout.SKY -> {
                Slot(190,"hero",showHero){hero()}
                Slot(111,"apps",showApps){apps()}
                Slot(128,"history",showHistory){Box(Modifier.fillMaxWidth().height((121*unit).dp)){history()}}
                Slot(127,"catalog",showMedia){catalog()}
                Slot(36,"radio",showRadio){radio()}
            }
            PremiumHomeLayout.NEON -> {
                Slot(111,"apps",showApps){apps()}
                Slot(188,"hero",showHero){hero()}
                Slot(128,"catalog",showMedia){catalog()}
                Slot(128,"history",showHistory){Box(Modifier.fillMaxWidth().height((108*unit).dp)){history()}}
                Slot(39,"radio",showRadio){radio()}
            }
            PremiumHomeLayout.THEATER -> {
                Slot(254,"hero",showHero){hero()}
                Slot(188,"catalog",showMedia){catalog()}
                Slot(118,"apps",showApps){apps()}
                Slot(38,"radio",showRadio){radio()}
            }
            else -> Unit
        }
    }
}

/** Real mini player; short Android TV bars never require a second tall panel. */
@Composable
internal fun HtmlHomeRadio(ui:UiCtx,theme:AppTheme,onExpand:()->Unit){
    val context=LocalContext.current
    val entry=HayRadioMini.entry
    val open={
        if(entry!=null)onExpand() else {
            IptvHomeContentRepository.requestOpen(context,"hayalos-builtin-radio-tr","__browse_radio__")
            ui.go("haytv")
        }
    }
    val shape=theme.shape()
    BoxWithConstraints(Modifier.fillMaxSize().clip(shape).background(hayalSurfaceBrush(theme))
        .border(1.dp,hayalOutline(theme),shape).padding(horizontal=5.dp,vertical=2.dp).testTag("html-home-radio")){
        val side=maxHeight>65.dp
        val title:@Composable (Modifier)->Unit={m->
            FocusBox(m,shape,onClick=open,onLongClick=open){focused->
                Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    Icon(Icons.Rounded.Radio,null,tint=homeFocus(theme),modifier=Modifier.size(20.dp))
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.Center){
                        Text(entry?.name?:"Hayal Radyo",color=homeInk(theme),fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
                        if(side)Text(if(entry==null)"İstasyon seç" else HayRadioMini.status,color=homeMuted(theme),fontSize=10.sp,maxLines=1)
                    }
                }
            }
        }
        val keys:@Composable ()->Unit={
            listOf(Triple(Icons.Rounded.SkipPrevious,"Önceki",{HayRadioMini.step(-1)}),
                Triple(if(HayRadioMini.requested)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,"Başlat / Duraklat",{if(entry==null)open()else HayRadioMini.toggle()}),
                Triple(Icons.Rounded.SkipNext,"Sonraki",{HayRadioMini.step(1)}),
                Triple(Icons.Rounded.Stop,"Durdur",{HayRadioMini.close()})).forEach{(icon,label,action)->
                FocusBox(Modifier.width(if(side)40.dp else 30.dp).fillMaxHeight(),RoundedCornerShape(6.dp),enabled=entry!=null||label=="Başlat / Duraklat",onClick=action){
                    focused->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Icon(icon,label,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(19.dp))}
                }
            }
        }
        if(side)Column(Modifier.fillMaxSize()){
            title(Modifier.fillMaxWidth().weight(1f))
            Row(Modifier.fillMaxWidth().height(30.dp),horizontalArrangement=Arrangement.Center){keys()}
        }else Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically){
            title(Modifier.weight(1f).fillMaxHeight());keys()
        }
    }
}

/** Dedicated reference navigator: icons are stacked on Terra and horizontal on TV themes. */
@Composable
internal fun HtmlThemeNavigation(ui:UiCtx,theme:AppTheme,modifier:Modifier,vertical:Boolean,onEdit:()->Unit){
    val context=LocalContext.current
    data class Item(val route:String,val name:String,val icon:androidx.compose.ui.graphics.vector.ImageVector,val panel:String?=null)
    val actions=listOf(Item("home","Ana Sayfa",Icons.Rounded.Home),
        Item("haytv","Canlı TV",Icons.Rounded.LiveTv,"live"),
        Item("haytv","Filmler",Icons.Rounded.Movie,"movie"),Item("haytv","Diziler",Icons.Rounded.VideoLibrary,"series"),
        Item("apps","Uygulamalar",Icons.Rounded.Apps),Item("haybook","HayBook",Icons.Rounded.MenuBook),
        Item("haycast","HayCast",Icons.Rounded.Cast),Item("settings","Ayarlar",Icons.Rounded.Settings))
        .filter{HayalSections.pageEnabled(context,it.route)}
    val key:@Composable (Item,Modifier)->Unit={item,m->
        FocusBox(m,theme.shape(),selected=item.route=="home",focusKey="html_nav_"+item.name,onLongClick=onEdit,onClick={
            if(item.panel!=null){
                IptvHomeContentRepository.requestOpen(context,"__browse_mode__",item.panel);ui.go("haytv")
            }else if(item.route=="apps")ui.goApps("Tümü")else ui.go(item.route)
        }){focused->
            if(vertical)Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                Icon(item.icon,item.name,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(19.dp))
                Text(item.name,color=homeInk(theme),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }else Row(Modifier.fillMaxSize().padding(horizontal=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp,Alignment.CenterHorizontally)){
                Icon(item.icon,null,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(14.dp))
                Text(item.name,color=homeInk(theme),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
    }
    if(vertical)Column(modifier.clip(theme.shape()).background(hayalSurfaceBrush(theme)).padding(3.dp).verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(5.dp)){
        actions.forEach{key(it,Modifier.fillMaxWidth().height(42.dp))}
    }else Row(modifier.horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically){
        actions.forEach{key(it,Modifier.width(if(it.name.length>9)93.dp else 75.dp).height(32.dp))}
    }
}

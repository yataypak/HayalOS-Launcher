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
internal data class HtmlHomeMetrics(val rows: List<Int>, val gap: Int, val mainColumns: List<Int>, val finalGapExtra:Int=0)
internal fun PremiumHomeLayout.htmlMetrics(): HtmlHomeMetrics = when(this) {
    PremiumHomeLayout.ECLIPSE -> HtmlHomeMetrics(listOf(354, 188, 56), 16, listOf(839,357))
    PremiumHomeLayout.TERRA -> HtmlHomeMetrics(listOf(556, 56), 14, listOf(365,753))
    PremiumHomeLayout.GOLD_AURORA -> HtmlHomeMetrics(listOf(248, 118, 99), 16, listOf(552,651))
    PremiumHomeLayout.SKY -> HtmlHomeMetrics(listOf(190,111,130,103,36), 8, listOf(1212),22)
    PremiumHomeLayout.NEON -> HtmlHomeMetrics(listOf(111,188,102,117,39), 7, listOf(1212),37)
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
    val unit=(viewport.value/(m.rows.sum()+m.gap*(m.rows.size-1)+m.finalGapExtra).coerceAtLeast(1)).coerceAtLeast(.01f)
    val gap=(m.gap*unit).dp
    @Composable fun Slot(px:Int,name:String,enabled:Boolean=true,content:@Composable ()->Unit){
        if(enabled)Box(Modifier.fillMaxWidth().height(((px+if(name=="radio")m.finalGapExtra else 0)*unit).dp),
            contentAlignment=Alignment.BottomCenter){
            Box(Modifier.fillMaxWidth().height((px*unit).dp).testTag("html-home-"+name)){content()}
        }
    }
    Column(Modifier.fillMaxWidth().testTag("html-native-"+layout.themeId),verticalArrangement=Arrangement.spacedBy(gap)){
        when(layout){
            PremiumHomeLayout.ECLIPSE -> {
                Slot(354,"stage",showHero||showHistory||showRadio){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHero)Box(Modifier.weight(839f).fillMaxHeight()){hero()}
                        if(showHistory||showRadio)Column(Modifier.weight(357f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHistory)Box(Modifier.weight(2f).fillMaxWidth()){history()}
                            if(showRadio)Box(Modifier.weight(1f).fillMaxWidth()){radio()}
                        }
                    }
                }
                Slot(188,"catalog",showMedia){catalog()}
                Slot(56,"apps",showApps){apps()}
            }
            PremiumHomeLayout.TERRA -> {
                Slot(556,"atelier",showHero||showHistory||showRadio||showMedia){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHistory||showRadio)Column(Modifier.weight(365f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHistory)Box(Modifier.weight(3f).fillMaxWidth()){history()}
                            if(showRadio)Box(Modifier.weight(2f).fillMaxWidth()){radio()}
                        }
                        if(showHero||showMedia)Column(Modifier.weight(753f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(gap)){
                            if(showHero)Box(Modifier.weight(308f).fillMaxWidth()){hero()}
                            if(showMedia)Box(Modifier.weight(234f).fillMaxWidth()){catalog()}
                        }
                    }
                }
                Slot(56,"apps",showApps){apps()}
            }
            PremiumHomeLayout.GOLD_AURORA -> {
                Slot(248,"stage",showHero||showMedia){
                    Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap)){
                        if(showHero)Box(Modifier.weight(552f).fillMaxHeight()){hero()}
                        if(showMedia)Box(Modifier.weight(651f).fillMaxHeight(.70f).align(Alignment.CenterVertically)){posters()}
                    }
                }
                Slot(118,"history",showHistory){history()}
                Slot(99,"apps",showApps){apps()}
            }
            PremiumHomeLayout.SKY -> {
                Slot(190,"hero",showHero){hero()}
                Slot(111,"apps",showApps){apps()}
                Slot(130,"history",showHistory){history()}
                Slot(103,"catalog",showMedia){catalog()}
                Slot(36,"radio",showRadio){radio()}
            }
            PremiumHomeLayout.NEON -> {
                Slot(111,"apps",showApps){apps()}
                Slot(188,"hero",showHero){hero()}
                Slot(102,"catalog",showMedia){catalog()}
                Slot(117,"history",showHistory){history()}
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
internal fun HtmlThemeNavigation(ui:UiCtx,theme:AppTheme,modifier:Modifier,vertical:Boolean,onEdit:()->Unit,activeRoute:String="home"){
    val context=LocalContext.current
    data class Item(val route:String,val name:String,val icon:androidx.compose.ui.graphics.vector.ImageVector,val panel:String?=null)
    val actions=listOf(Item("home","Ana Sayfa",Icons.Rounded.Home),
        Item("haytv","HayPlayer",Icons.Rounded.LiveTv),
        Item("haybook","HayBook",Icons.Rounded.MenuBook),Item("haycast","HayCast",Icons.Rounded.Cast),
        Item("apps","Uygulamalar",Icons.Rounded.Apps),Item("settings","Ayarlar",Icons.Rounded.Settings))
        .filter{HayalSections.pageEnabled(context,it.route)}
    val key:@Composable (Item,Modifier,Boolean)->Unit={item,m,tight->
        FocusBox(m.testTag("html-nav-"+item.name),theme.shape(),selected=item.route==activeRoute,scaleOnFocus=false,focusKey="html_nav_"+item.name,onLongClick=onEdit,onClick={
            if(item.route==activeRoute)Unit
            else if(item.panel!=null){
                IptvHomeContentRepository.requestOpen(context,"__browse_mode__",item.panel);ui.go("haytv")
            }else if(item.route=="apps")ui.goApps("Tümü")else ui.go(item.route)
        }){focused->
            if(vertical)Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                Icon(item.icon,item.name,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(19.dp))
                Text(item.name,color=homeInk(theme),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }else if(tight)Column(Modifier.fillMaxSize().padding(horizontal=2.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                Icon(item.icon,item.name,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(14.dp))
                Text(item.name,color=homeInk(theme),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }else Row(Modifier.fillMaxSize().padding(horizontal=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp,Alignment.CenterHorizontally)){
                Icon(item.icon,null,tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(14.dp))
                Text(item.name,color=homeInk(theme),fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
    }
    if(vertical)Column(modifier.clip(theme.shape()).background(hayalSurfaceBrush(theme)).padding(3.dp).verticalScroll(rememberScrollState()).focusGroup(),verticalArrangement=Arrangement.spacedBy(5.dp)){
        actions.forEach{key(it,Modifier.fillMaxWidth().height(42.dp),false)}
    }else BoxWithConstraints(modifier.focusGroup()){
        val gap=3.dp
        val minKey=38.dp
        val required=if(actions.isEmpty())0.dp else minKey*actions.size+gap*(actions.size-1)
        val tight=maxWidth < 78.dp*actions.size
        if(maxWidth>=required)Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(gap),verticalAlignment=Alignment.CenterVertically){
            actions.forEach{key(it,Modifier.weight(1f).height(32.dp),tight)}
        }else Row(Modifier.fillMaxSize().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(gap),verticalAlignment=Alignment.CenterVertically){
            actions.forEach{key(it,Modifier.width(46.dp).height(32.dp),true)}
        }
    }
}


/** Reusable top navigation for all six approved modules. Content uses actual routes.
 * A standalone playback preview without UiCtx only exposes its real Back action. */
@Composable internal fun HtmlModuleHeader(theme:AppTheme,activeRoute:String,modifier:Modifier=Modifier,onBack:()->Unit,onTools:(()->Unit)?=null){
    val ui=LocalUiCtx.current
    val now=rememberNow(30_000L)
    val clock=java.text.SimpleDateFormat("HH:mm",java.util.Locale.forLanguageTag("tr-TR")).format(java.util.Date(now))
    Row(modifier.fillMaxWidth().testTag("html-module-header").background(hayalSurfaceBrush(theme)).padding(horizontal=8.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
        HLogo(28.dp)
        Column(Modifier.width(100.dp)){
            Text("HAYALOS",color=homeInk(theme),fontSize=15.sp,fontWeight=FontWeight.Black,maxLines=1)
            Text(theme.title,color=homeMuted(theme),fontSize=8.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
        if(ui!=null)HtmlThemeNavigation(ui,theme,Modifier.weight(1f).fillMaxHeight(),false,{ui.go("settings")},activeRoute)
        else{
            Spacer(Modifier.weight(1f))
            FocusBox(Modifier.width(88.dp).height(30.dp),theme.shape(),onClick=onBack){focused->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Ana ekran",color=if(focused)homeFocus(theme)else homeInk(theme),fontSize=12.sp)}}
        }
        if(onTools!=null)FocusBox(Modifier.size(31.dp),theme.shape(),onClick=onTools){focused->Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Icon(Icons.Rounded.Tune,"Arama ve araçlar",tint=if(focused)homeFocus(theme)else homeInk(theme),modifier=Modifier.size(17.dp))}}
        Text(clock,color=homeInk(theme),fontSize=17.sp,fontWeight=FontWeight.Bold)
    }
}


@Composable internal fun HtmlModuleDock(modifier:Modifier=Modifier){
    val ui=LocalUiCtx.current
    if(ui!=null&&ui.cfg.wDock.value&&!LocalHideDock.current)
        DockBar(ui,modifier.testTag("html-module-dock"),size=24.dp,referenceModules=true,colorfulTiles=true)
}

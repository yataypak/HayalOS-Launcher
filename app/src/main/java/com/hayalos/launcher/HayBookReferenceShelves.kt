package com.hayalos.launcher

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage

private val shelfGold:Color
    @Composable get()=homeFocus(LocalTheme.current)
private val shelfInk:Color
    @Composable get()=homeInk(LocalTheme.current)

internal data class ReferenceShelfBook(
    val title:String,val author:String,val cover:Any?,val badge:String="",
    val selected:Boolean=false,val open:()->Unit
)

@Composable private fun ShelfWood(modifier:Modifier=Modifier,edge:Boolean=false){
    val accent=shelfGold
    val panel=LocalTheme.current.panelFill
    val dark=lerp(Color(0xFF100C09),panel,.64f)
    val mid=lerp(Color(0xFF43301E),panel,.68f)
    Canvas(modifier){
        val w=size.width;val h=size.height
        if(w<=0f||h<=0f)return@Canvas
        if(edge){
            drawRect(Brush.verticalGradient(listOf(lerp(mid,accent,.75f),mid,dark,lerp(mid,accent,.28f),dark)))
            repeat(18){i->
                val y=h*(i+1)/19f
                drawLine(if(i%4==0)Color(0x66FFE1A2)else Color(0x60300D03),Offset(0f,y),Offset(w,y),if(i%3==0)1.3f else .6f)
            }
            drawLine(accent.copy(alpha=.65f),Offset(0f,1f),Offset(w,1f),1.4f)
            drawLine(Color(0xFF140804),Offset(0f,h-1f),Offset(w,h-1f),2f)
        }else{
            drawRect(Brush.horizontalGradient(listOf(dark,mid,dark,mid,dark)))
            val rng=kotlin.random.Random(122)
            repeat(90){
                val x=rng.nextFloat()*w
                val bend=(rng.nextFloat()-.5f)*13f
                val line=Path().apply{moveTo(x,0f);cubicTo(x+bend,h*.25f,x-bend,h*.75f,x+bend*.5f,h)}
                drawPath(line,if(it%3==0)accent.copy(alpha=.035f)else Color.Black.copy(alpha=.06f),style=androidx.compose.ui.graphics.drawscope.Stroke(.6f+rng.nextFloat()*1.3f))
            }
            for(frac in listOf(.28f,.55f,.80f)){
                val center=Offset(w*frac,0f)
                drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.14f),accent.copy(alpha=.035f),Color.Transparent),center=center,radius=h*1.1f),radius=h*1.1f,center=center)
                drawOval(accent.copy(alpha=.4f),Offset(center.x-14f,1f),Size(28f,3f))
            }
            drawRect(Brush.verticalGradient(listOf(Color(0x70000000),Color.Transparent,Color.Transparent,Color(0x88000000))))
        }
    }
}

@Composable internal fun rememberShelfDecor():ImageBitmap?{
    val ctx=LocalContext.current
    return remember(ctx){runCatching{
        val encoded=ctx.assets.open("haybook/shelf_decor.b64").bufferedReader().use{it.readText()}
        val bytes=Base64.decode(encoded,Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes,0,bytes.size)?.asImageBitmap()
    }.getOrNull()}
}

@Composable private fun ShelfDecorImage(atlas:ImageBitmap?,row:Int,right:Boolean,modifier:Modifier){
    if(atlas==null||row !in 0..4)return
    val tint=LocalTheme.current.panelFill
    Canvas(modifier){
        val sw=atlas.width/2;val sh=atlas.height/5
        drawImage(atlas,srcOffset=IntOffset(if(right)sw else 0,row*sh),srcSize=IntSize(sw,sh),dstSize=IntSize(size.width.toInt().coerceAtLeast(1),size.height.toInt().coerceAtLeast(1)),filterQuality=FilterQuality.High,alpha=.66f)
        drawRect(Brush.horizontalGradient(if(right)listOf(tint.copy(alpha=.8f),tint.copy(alpha=.15f),tint.copy(alpha=.25f))else listOf(tint.copy(alpha=.25f),tint.copy(alpha=.15f),tint.copy(alpha=.8f))))
    }
}

@Composable private fun ReferenceBook(b:ReferenceShelfBook,index:Int,width:Dp,height:Dp,firstFocus:FocusRequester?=null){
    val tint=listOf(Color(0xFF5C2316),Color(0xFF264443),Color(0xFF49321A),Color(0xFF243855),Color(0xFF642F34))[index%5]
    FocusBox(
        Modifier.width(width).height(height).then(if(firstFocus!=null)Modifier.focusRequester(firstFocus)else Modifier),
        RoundedCornerShape(3.dp),
        selected=false,
        bareSurface=true,
        showFocusBorder=false,
        focusKey="book_ref",
        contentId="${b.title}|${b.author}",
        focusIndex=index,
        onClick=b.open
    ){focused->
        Box(Modifier.fillMaxSize().padding(horizontal=3.dp,vertical=3.dp).graphicsLayer{
            rotationY=if(focused)0f else if(index%3==1)-12f else 8f
            rotationZ=if(focused)0f else if(index%4==0)-2.5f else if(index%4==3)2f else 0f
            cameraDistance=22f*density
            scaleX=if(focused)1.035f else 1f;scaleY=if(focused)1.035f else 1f
        }.shadow(if(focused)12.dp else 6.dp,RoundedCornerShape(3.dp),ambientColor=if(focused)shelfGold else Color.Black,spotColor=if(focused)shelfGold else Color.Black)){
            Canvas(Modifier.fillMaxSize()){
                val w=size.width;val h=size.height
                val paper=Path().apply{moveTo(w*.84f,h*.015f);lineTo(w*.98f,h*.035f);lineTo(w*.98f,h*.965f);lineTo(w*.84f,h*.99f);close()}
                drawPath(paper,Brush.horizontalGradient(listOf(Color(0xFF866E50),Color(0xFFFFE5B0),Color(0xFF9A7C50))))
                for(i in 0..6){val x=w*(.85f+i*.018f);drawLine(Color(0x55795B3A),Offset(x,h*.04f),Offset(x,h*.96f),.55f)}
            }
            Box(Modifier.fillMaxHeight().fillMaxWidth(.91f).clip(RoundedCornerShape(3.dp)).background(tint)){
                BookCover(HayBookRecord("cover",b.title,b.author,"txt",""),Modifier.fillMaxSize())
                if(b.cover!=null)AsyncImage(model=b.cover,contentDescription=b.title,modifier=Modifier.fillMaxSize(),contentScale=ContentScale.Fit)
                Box(Modifier.fillMaxHeight().width(9.dp).background(Brush.horizontalGradient(listOf(Color(0xC8000000),Color(0x35F8D596),Color.Transparent))))
                Box(Modifier.fillMaxSize().border(1.dp,Color(0x88D9B36A),RoundedCornerShape(3.dp)))
                if(b.badge.isNotBlank())Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xD51A120B)).padding(horizontal=4.dp,vertical=2.dp)){
                    Text(b.badge,color=Color.White,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
            }
            if(focused)Box(Modifier.fillMaxSize().border(2.dp,shelfGold,RoundedCornerShape(3.dp)))
        }
    }
}

@Composable internal fun ReferenceLibraryShelf(
    title:String,icon:ImageVector,books:List<ReferenceShelfBook>,row:Int,
    height:Dp,wide:Boolean,atlas:ImageBitmap?,hint:String="",firstFocus:FocusRequester?=null,onMore:()->Unit
){
    val layout=LocalHayBookLayout.current
    if(layout.topCategories || layout.readingSidebar || layout.posterShelf){
        ModernReferenceShelf(title,icon,books,wide,hint,firstFocus,onMore,layout)
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth().height(height).background(Color(0xFF180B05))){
        val w=maxWidth
        val ledge=if(wide)9.dp else 10.dp
        val left=if(wide&&row in 0..4)w*.085f else 0.dp
        val right=if(wide&&row in 0..4)w*.085f else 0.dp
        val hero=row==0
        val bookHeight=(height-ledge-(if(wide)24.dp else 32.dp)).coerceAtLeast(48.dp)
        val available=(w-left-right-10.dp).coerceAtLeast(80.dp)
        val count=if(hero)4 else 6
        val tileWidth=if(wide)minOf((available-12.dp*(count-1))/count,bookHeight*.72f).coerceAtLeast(65.dp) else 100.dp
        ShelfWood(Modifier.fillMaxSize())
        if(wide&&row in 0..4){
            ShelfDecorImage(atlas,row,false,Modifier.align(Alignment.BottomStart).padding(bottom=ledge).width(left).height((height-26.dp-ledge).coerceAtLeast(20.dp)))
            ShelfDecorImage(atlas,row,true,Modifier.align(Alignment.BottomEnd).padding(bottom=ledge).width(right).height((height-13.dp-ledge).coerceAtLeast(20.dp)))
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start=left+4.dp,end=right+4.dp,bottom=ledge+1.dp).height(bookHeight+2.dp).horizontalScroll(rememberScrollState()).focusGroup(),horizontalArrangement=Arrangement.spacedBy(12.dp,Alignment.Start),verticalAlignment=Alignment.Bottom){
            books.forEachIndexed{i,b->ReferenceBook(b,i,tileWidth,bookHeight,if(i==0)firstFocus else null)}
        }
        FocusBox(Modifier.align(Alignment.TopStart).then(if(books.isEmpty()&&firstFocus!=null)Modifier.focusRequester(firstFocus)else Modifier).padding(start=if(wide)w*.06f else 7.dp,top=2.dp).width(if(wide)w*.60f else w*.94f).height(if(wide)30.dp else 30.dp),RoundedCornerShape(4.dp),bareSurface=true,onClick=onMore){focused->
            Row(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xC41D0D04),Color(0x401D0D04),Color.Transparent))).then(if(focused)Modifier.border(1.dp,shelfGold,RoundedCornerShape(4.dp))else Modifier).padding(horizontal=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                Icon(icon,null,tint=shelfGold,modifier=Modifier.size(if(wide)17.dp else 19.dp))
                Text(title,color=shelfInk,fontSize=if(wide)16.sp else 16.sp,fontWeight=FontWeight.Bold,fontFamily=FontFamily.Serif,maxLines=1,overflow=TextOverflow.Ellipsis)
                Icon(Icons.Rounded.ChevronRight,null,tint=shelfGold,modifier=Modifier.size(15.dp))
            }
        }
        if(hint.isNotBlank()&&books.isEmpty())Text(hint,color=shelfGold,fontSize=9.sp,maxLines=1,modifier=Modifier.align(Alignment.BottomStart).padding(start=7.dp,bottom=ledge+2.dp).background(Color(0xB0201008)).padding(3.dp))
        ShelfWood(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(ledge),edge=true)

    }
}

/** The launcher themes share real shelf data and the original book-open action. */
@Composable private fun ModernReferenceShelf(
    title:String,icon:ImageVector,books:List<ReferenceShelfBook>,wide:Boolean,hint:String,
    firstFocus:FocusRequester?,onMore:()->Unit,layout:HayBookLayout
){
    val palette=LocalHayBookPalette.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.surface)
        .border(1.dp,palette.edge,RoundedCornerShape(12.dp)).padding(8.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
        if(layout==HayBookLayout.IVORY)FocusBox(Modifier.fillMaxWidth().height(30.dp)
            .then(if(books.isEmpty()&&firstFocus!=null)Modifier.focusRequester(firstFocus)else Modifier),RoundedCornerShape(6.dp),
            bareSurface=true,focusKey="ivory_shelf_$title",onClick=onMore){focused->
            Row(Modifier.fillMaxSize(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                Text(title,color=if(focused)palette.accent else palette.ink,fontSize=17.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f),maxLines=1)
                Icon(Icons.Rounded.ChevronRight,"Tümünü gör",tint=palette.accent,modifier=Modifier.size(20.dp))
            }
        }else BookKey(title,icon,Modifier.fillMaxWidth().then(if(books.isEmpty()&&firstFocus!=null)Modifier.focusRequester(firstFocus) else Modifier),contentId="modern_shelf_$title",action=onMore)
        if(books.isEmpty()){
            Text(hint.ifBlank{"Bu bölümde henüz kitap yok."},color=palette.muted,fontSize=12.sp,modifier=Modifier.padding(6.dp))
        } else if(layout.topCategories || layout.posterShelf){
            val columns=layout.gridColumns(wide)
            BoxWithConstraints(Modifier.fillMaxWidth()){
            val posterCardHeight=(((maxWidth-7.dp*(columns-1))/columns)*1.55f).coerceIn(112.dp,246.dp)
            Column(verticalArrangement=Arrangement.spacedBy(7.dp)){
            books.chunked(columns).forEachIndexed{rowIndex,row->
                Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    row.forEachIndexed{columnIndex,book->
                        ModernBookCard(book,Modifier.weight(1f).height(if(wide&&layout.posterShelf)posterCardHeight else if(wide)174.dp else 158.dp)
                            .then(if(rowIndex==0&&columnIndex==0&&firstFocus!=null)Modifier.focusRequester(firstFocus) else Modifier),false,"$title|$rowIndex|$columnIndex")
                    }
                    repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                }
            }
            }
            }
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberHayalScrollState("haybook_ivory_$title")).focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                books.forEachIndexed{i,book->
                    ModernBookCard(book,Modifier.width(if(wide)210.dp else 178.dp).height(124.dp)
                        .then(if(i==0&&firstFocus!=null)Modifier.focusRequester(firstFocus) else Modifier),true,"$title|$i")
                }
            }
        }
    }
}

/** Mosaic's reference is a full cover wall, not generic shelf cards. */
@Composable internal fun MosaicReferenceBookGrid(books:List<ReferenceShelfBook>,wide:Boolean,viewport:Dp,firstFocus:FocusRequester?,wideColumns:Int=5){
    val palette=LocalHayBookPalette.current
    val columns=if(wide)wideColumns else 2
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("haybook-mosaic-cover-grid")){
        val cardWidth=(maxWidth-7.dp*(columns-1))/columns
        val cardHeight=minOf(cardWidth*1.46f,(viewport-16.dp)/2).coerceAtLeast(105.dp)
        Column(verticalArrangement=Arrangement.spacedBy(7.dp)){
            books.chunked(columns).forEachIndexed{rowIndex,row->
                Row(Modifier.fillMaxWidth().focusGroup(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    row.forEachIndexed{columnIndex,book->
                        val shape=RoundedCornerShape(8.dp)
                        FocusBox(Modifier.weight(1f).height(cardHeight).testTag("haybook-mosaic-cover_${rowIndex}_${columnIndex}")
                            .then(if(rowIndex==0&&columnIndex==0&&firstFocus!=null)Modifier.focusRequester(firstFocus)else Modifier),
                            shape,bareSurface=true,showFocusBorder=false,selected=book.selected,focusKey="mosaic_cover",contentId=book.title+"|"+book.author,onClick=book.open){focused->
                            Box(Modifier.fillMaxSize().clip(shape).background(palette.panel).border(if(focused)2.dp else 1.dp,if(focused||book.selected)palette.accent else palette.edge,shape)){
                                if(LocalHayBookLayout.current.htmlReference)HtmlBookFallbackCover(book.title,Modifier.fillMaxSize())
                                else BookCover(HayBookRecord("cover",book.title,book.author,"txt",""),Modifier.fillMaxSize())
                                if(book.cover!=null)AsyncImage(book.cover,book.title,Modifier.fillMaxSize().padding(2.dp),contentScale=ContentScale.Fit)
                                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Black.copy(alpha=.88f)))).padding(5.dp)){
                                    Text(book.title,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                                    if(LocalHayBookLayout.current.htmlReference)Text(book.author,color=Color(0xFFE1E1E1),fontSize=9.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                }
            }
        }
    }
}

@Composable private fun ModernBookCard(book:ReferenceShelfBook,modifier:Modifier,horizontal:Boolean,identity:String){
    val palette=LocalHayBookPalette.current
    val shape=RoundedCornerShape(if(horizontal)10.dp else 13.dp)
    FocusBox(modifier,shape,selected=book.selected,bareSurface=true,showFocusBorder=false,
        focusKey="book_ref",contentId="modern_$identity|${book.title}|${book.author}",onClick=book.open){focused->
        val cardModifier=Modifier.fillMaxSize().clip(shape).background(if(focused)lerp(palette.panel,palette.accent,.12f) else palette.panel)
            .border(if(focused)2.dp else 1.dp,if(focused||book.selected)palette.accent else palette.edge,shape).padding(7.dp)
        val cover:@Composable (Modifier)->Unit={m->
            Box(m.clip(RoundedCornerShape(5.dp))){
                BookCover(HayBookRecord("cover",book.title,book.author,"txt",""),Modifier.fillMaxSize())
                if(book.cover!=null)AsyncImage(book.cover,book.title,Modifier.fillMaxSize(),contentScale=ContentScale.Fit)
            }
        }
        val labels:@Composable (Modifier)->Unit={m->
            Column(m,verticalArrangement=Arrangement.spacedBy(4.dp)){
                Text(book.title,color=palette.ink,fontSize=13.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
                if(book.author.isNotBlank())Text(book.author,color=palette.muted,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                if(book.badge.isNotBlank())Text(book.badge,color=palette.accent,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
        if(horizontal)Row(cardModifier,horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
            cover(Modifier.width(70.dp).fillMaxHeight());labels(Modifier.weight(1f))
        }else Column(cardModifier,verticalArrangement=Arrangement.spacedBy(4.dp)){
            cover(Modifier.weight(1f).fillMaxWidth());labels(Modifier.fillMaxWidth())
        }
    }
}


/** Original geometric jacket for books without supplied artwork; the real title and author remain above it. */
@Composable private fun HtmlBookFallbackCover(title:String,modifier:Modifier){
    val palette=listOf(Color(0xFF7069C5),Color(0xFF9B7050),Color(0xFF337E91),Color(0xFFAD775E),Color(0xFF996DD2),Color(0xFF4C7D70))
    val index=Math.floorMod(title.hashCode(),palette.size)
    val accent=palette[index]
    Canvas(modifier){
        val w=size.width;val h=size.height
        drawRect(Brush.verticalGradient(listOf(accent,lerp(accent,Color(0xFF10202D),.57f),Color(0xFF101A25))))
        drawCircle(Color.White.copy(alpha=.18f),radius=w*.39f,center=Offset(w*.68f,h*.22f))
        if(index%2==0){
            drawOval(Color.White.copy(alpha=.10f),topLeft=Offset(-w*.30f,h*.12f),size=Size(w*1.35f,h*.56f))
            drawOval(Color.White.copy(alpha=.18f),topLeft=Offset(-w*.13f,h*.28f),size=Size(w*1.22f,h*.40f),style=androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }else{
            val peaks=Path().apply{moveTo(0f,h*.62f);lineTo(w*.45f,h*.29f);lineTo(w*.75f,h*.48f);lineTo(w,h*.37f);lineTo(w,h);lineTo(0f,h);close()}
            drawPath(peaks,Color(0xFF101A25).copy(alpha=.57f))
        }
        drawLine(Color.White.copy(alpha=.20f),Offset(w*.05f,0f),Offset(w*.05f,h),2f)
    }
}

package com.hayalos.launcher
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.*

@Composable internal fun HayBookCatalogShelf(wide:Boolean,books:List<HayBookRecord>,onDownload:(HayBookCatalog)->Unit,onInstall:(HayBookCatalog)->Unit=onDownload){
    val ctx=LocalContext.current
    val layout=LocalHayBookLayout.current
    val palette=LocalHayBookPalette.current
    val gold=palette.accent;val ink=palette.ink;val muted=palette.muted
    var local by remember{mutableStateOf<List<HayBookCatalog>>(emptyList())}
    var online by remember{mutableStateOf<List<HayBookCatalog>>(emptyList())}
    var remote by rememberSaveable{mutableStateOf(true)}
    var wiki by rememberSaveable{mutableStateOf(true)}
    var query by rememberSaveable{mutableStateOf("")}
    var submitted by rememberSaveable{mutableStateOf("")}
    var category by rememberSaveable{mutableStateOf("Tümü")}
    var lang by rememberSaveable{mutableStateOf("Türkçe")}
    var page by rememberSaveable{mutableIntStateOf(1)}
    var count by remember{mutableIntStateOf(0)}
    var refresh by remember{mutableIntStateOf(0)}
    var status by remember{mutableStateOf("")}
    LaunchedEffect(Unit){try{local=withContext(Dispatchers.IO){(hayBookCatalog+HayBookDiscovery.bundled(ctx)).distinctBy{it.id}}}catch(c:CancellationException){throw c}catch(e:Exception){local=hayBookCatalog;status=e.message.orEmpty()}}
    LaunchedEffect(remote,wiki,submitted,lang,page,refresh){if(remote){status="Katalog okunuyor…";online=emptyList();count=0;try{val result=withContext(Dispatchers.IO){if(wiki)HayBookDiscovery.wikiSearch(submitted,page)else HayBookDiscovery.online(submitted,lang,page)};online=result.first;count=result.second;status=if(online.isEmpty())"Bu sayfada indirilebilir metin bulunamadı." else ""}catch(c:CancellationException){throw c}catch(e:Exception){status="Çevrimiçi katalog açılamadı. "+e.message.orEmpty().take(100)}}}
    val availableCount=remember(local,books){local.count{HayBookLibrary.findInstalledMatch(books,it)!=null}}
    Text("Kitap keşfi • "+local.size+" katalog kaydı",color=gold,fontSize=15.sp)
    Text("Cihazda eşleşen: "+availableCount+" • Diğer kayıtlar indirme adayıdır",color=muted,fontSize=12.sp)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){BookKey("Hazır katalog",Icons.Rounded.LibraryBooks,Modifier.weight(1f),!remote){remote=false;page=1};BookKey("Türkçe Vikikaynak",Icons.Rounded.MenuBook,Modifier.weight(1f),remote&&wiki){remote=true;wiki=true;page=1};BookKey("Dünya kitapları",Icons.Rounded.Public,Modifier.weight(1f),remote&&!wiki){remote=true;wiki=false;page=1}}
    OutlinedTextField(
        value = query,
        onValueChange = { query = it.take(120); if (!remote) page = 1 },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Kitap / yazar ara", fontSize = 10.sp) },
        textStyle = TextStyle(color = ink, fontSize = 12.sp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { submitted = query.trim(); page = 1; refresh++ })
    )
    if(remote){if(!wiki)listOf("Türkçe","Tümü","İngilizce","Arapça","Almanca","Fransızca","İspanyolca").forEach{v->BookKey(v,Icons.Rounded.Language,Modifier.fillMaxWidth(),v==lang){lang=v;page=1}};BookKey("Ara",Icons.Rounded.Search,Modifier.fillMaxWidth()){submitted=query.trim();page=1;refresh++};Text((if(wiki)"Vikikaynak" else "Gutendex")+" • sonuç: "+count,color=muted,fontSize=11.sp)}
    else {val categories=listOf("Tümü")+local.map{it.category}.distinct().sorted();categories.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{v->BookKey(v,Icons.Rounded.MenuBook,Modifier.weight(1f),category==v){category=v;page=1}}}}}
    val filtered=local.sortedBy{if(it.language=="tr")0 else 1}.filter{(category=="Tümü"||it.category==category)&&(query.isBlank()||(it.title+" "+it.author).contains(query,true))}
    val pageSize=if(wide)12 else 16;val maxPages=if(remote){val n=if(wiki)24 else 32;((count+n-1)/n).coerceAtLeast(1)} else ((filtered.size+pageSize-1)/pageSize).coerceAtLeast(1)
    val currentPage=if(remote)page else page.coerceIn(1,maxPages)
    val shown=if(remote)online else filtered.drop((currentPage-1)*pageSize).take(pageSize)
    val columns=if(layout==HayBookLayout.MOSAIC)layout.gridColumns(wide) else if(wide)3 else 2
    Text((if(remote)"Çevrimiçi sonuçlar" else filtered.size.toString()+" kayıt")+" • Sayfa "+currentPage+" / "+maxPages,color=muted,fontSize=11.sp)
    if(status.isNotBlank())Text(status,color=muted,fontSize=11.sp)
    if(shown.isEmpty()&&status.isBlank())Text("Eşleşen kitap kaydı yok. Aramayı veya filtreyi değiştir.",color=muted,fontSize=12.sp)
    shown.chunked(columns).forEach{row->Column(Modifier.fillMaxWidth().background(if(layout==HayBookLayout.LEGACY)Color(0xFF3B2517) else palette.panel,RoundedCornerShape(5.dp))){
        Row(Modifier.fillMaxWidth().padding(4.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)){row.forEach{item->
            val installed=HayBookLibrary.findInstalledMatch(books,item)!=null
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
            FocusBox(Modifier.fillMaxWidth().height(if(wide)136.dp else 150.dp),RoundedCornerShape(4.dp),bareSurface=true,onClick={onDownload(item)}){focused->
                Column(Modifier.fillMaxSize().border(if(focused)2.dp else 1.dp,gold,RoundedCornerShape(4.dp)).padding(3.dp)){
                    Box(Modifier.weight(1f).fillMaxWidth()){BookCover(HayBookRecord("catalog",item.title,item.author,"txt",""),Modifier.fillMaxSize());HayBookLibrary.coverUrl(item)?.let{url->AsyncImage(model=url,contentDescription=item.title,modifier=Modifier.fillMaxSize(),contentScale=ContentScale.Fit)}}
                    Text(item.title,color=ink,fontSize=10.sp,maxLines=2);Text(item.author,color=muted,fontSize=9.sp,maxLines=1)
                    Text((if(item.language=="tr")"TR" else item.language.uppercase())+" • "+if(installed)"Aç" else "İndir",color=gold,fontSize=9.sp)
                }
            }
            BookKey(if(installed)"OKU" else "İNDİRMEYİ DENE",if(installed)Icons.Rounded.MenuBook else Icons.Rounded.Download,Modifier.fillMaxWidth()){if(installed)onDownload(item)else onInstall(item)}
            }
        };repeat(columns-row.size){Spacer(Modifier.weight(1f))}}
        Box(Modifier.fillMaxWidth().height(if(layout==HayBookLayout.LEGACY||layout==HayBookLayout.NOVA)6.dp else 3.dp).background(Brush.verticalGradient(if(layout==HayBookLayout.LEGACY||layout==HayBookLayout.NOVA)listOf(Color(0xFFC1884B),Color(0xFF704420),Color(0xFF2D160C)) else listOf(palette.edge,palette.surface))))
    }}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){BookKey("Önceki",Icons.Rounded.SkipPrevious,Modifier.weight(1f)){page=(currentPage-1).coerceAtLeast(1)};BookKey("Sonraki",Icons.Rounded.SkipNext,Modifier.weight(1f)){page=(currentPage+1).coerceAtMost(maxPages)}}
    Text("Kitaplar seçildiğinde indirilir. Gutenberg kamu malı durumu ABD'ye göredir; yerel telif koşullarını kontrol edin. Hazır katalog kategorileri başlık ve yazara göre eşleştirilmiştir.",color=muted,fontSize=10.sp)
    Text("Türkçe Vikikaynak sonuçları uygulama içinden EPUB olarak indirilir; dış tarayıcı gerekmez. Kaynakta tamamlanmamış metinler bulunabilir.",color=muted,fontSize=10.sp)
}

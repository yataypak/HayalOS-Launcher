package com.hayalos.launcher

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

internal object HayBookTranslation {
    suspend fun languages(ctx: Context) = withContext(Dispatchers.IO) {
        HayalBinding.translation(ctx).use { it.api.languages().filterNot { code -> code == "tr" } }
    }

    suspend fun prepareLanguages(ctx: Context, all: Boolean, onProgress: suspend (Int,Int,String)->Unit) = withContext(Dispatchers.IO) {
        HayalBinding.translation(ctx).use { service ->
            val popular = setOf("en","ar","de","fr","es","ru","it","fa","az")
            val sources = service.api.languages().distinct().filter { it != "tr" && (all || it in popular) }
            val failures = mutableListOf<String>()
            sources.forEachIndexed { i, code ->
                coroutineContext.ensureActive()
                onProgress(i, sources.size, code)
                try { service.api.prepare(code, "tr", true) }
                catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                catch (e: Exception) { failures += code }
            }
            onProgress(sources.size, sources.size, "")
            failures.toList()
        }
    }

    suspend fun translate(ctx:Context,book:HayBookRecord,language:String,firstPage:Int=0,lastPage:Int=-1,onProgress:suspend (Int,Int)->Unit):HayBookRecord = withContext(Dispatchers.IO){
        val source = java.util.Locale.forLanguageTag(language).language
        require(source != "tr") { "Kitap zaten Türkçe." }
        val content=HayBookLibrary.load(book)
        require(content.pages.isNotEmpty()){"Bu kitapta çıkarılabilir metin yok. Taranmış PDF ve çizgi romanlar için önce OCR gerekir."}
        val first=firstPage.coerceIn(0,content.pages.lastIndex)
        val last=if(lastPage<0)content.pages.lastIndex else lastPage.coerceIn(first,content.pages.lastIndex)
        val selected=content.pages.subList(first,last+1)
        HayalBinding.translation(ctx).use { service ->
            require(source in service.api.languages()) { "Bu kaynak dil çevrimdışı çeviride desteklenmiyor." }
            onProgress(0,selected.size)
            service.api.prepare(source, "tr", false)
            val output=StringBuilder()
            output.append(book.title).append("\n").append(book.author).append("\n\nOtomatik Türkçe çeviri; kaynak baskı korunmuştur.\n\n")
            selected.forEachIndexed{i,page->
                coroutineContext.ensureActive()
                val translated=service.api.translate(source, "tr", page)
                coroutineContext.ensureActive()
                require(translated.isNotBlank()){"Çeviri boş döndü: "+(i+1)}
                output.append("Kaynak sayfa ").append(first+i+1).append("\n").append(translated).append("\n\n")
                onProgress(i+1,selected.size)
            }
            coroutineContext.ensureActive()
            HayBookLibrary.saveTranslation(ctx,book,output.toString(),first,if(first==0&&last==content.pages.lastIndex)-1 else last)
        }
    }
}

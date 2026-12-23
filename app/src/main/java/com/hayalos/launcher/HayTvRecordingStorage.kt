package com.hayalos.launcher

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object HayTvRecordingStorage {
    private fun safe(value:String)=value.replace(Regex("[^\\p{L}\\p{N} ._-]"),"_").trim('.',' ').take(80).ifBlank{"Bilinmiyor"}
    fun root(context:Context)=File(context.filesDir,"haytv_recordings")
    fun validId(id:String)=id.matches(Regex("haytv-dvr-[0-9a-fA-F-]{36}"))
    fun folder(context:Context,id:String,title:String,meta:HayRecordingMeta):File{
        require(validId(id))
        val date=SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(Date())
        val parts=when(meta.kind){
            "movie"->listOf("Filmler",safe(title))
            "episode"->listOf("Diziler",safe(meta.series.ifBlank{title}),"Sezon "+safe(meta.season),safe(meta.episode.ifBlank{title}))
            else->listOf("TV",safe(meta.channel.ifBlank{title}),safe(title))
        }
        return (parts+date+id).fold(root(context)){dir,part->File(dir,part)}
    }
    fun find(context:Context,id:String):File?=if(!validId(id))null else root(context).walkTopDown().maxDepth(8).firstOrNull{it.isDirectory&&it.name==id}
    private fun doc(tree:Uri,id:String)=DocumentsContract.buildDocumentUriUsingTree(tree,id)
    @Synchronized private fun directory(ctx:Context,tree:Uri,parent:Uri,name:String):Uri{
        val r=ctx.contentResolver
        val children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getDocumentId(parent))
        val columns=arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE)
        r.query(children,columns,null,null,null)?.use{c->while(c.moveToNext())if(c.getString(1)==name&&c.getString(2)==DocumentsContract.Document.MIME_TYPE_DIR)return doc(tree,c.getString(0))}?:error("Hedef klasör okunamadı.")
        return DocumentsContract.createDocument(r,parent,DocumentsContract.Document.MIME_TYPE_DIR,name)?:error("Hedef klasör oluşturulamadı.")
    }
    suspend fun copyToTree(ctx:Context,address:String,id:String)=withContext(Dispatchers.IO){
        if(address.isBlank())return@withContext
        if(address.startsWith(HayTvDriveRecording.PREFIX)){
            HayTvDriveRecording.copy(ctx,address.removePrefix(HayTvDriveRecording.PREFIX),id)
            return@withContext
        }
        val tree=Uri.parse(address);val r=ctx.contentResolver
        require(tree.scheme=="content"&&DocumentsContract.isTreeUri(tree)&&r.persistedUriPermissions.any{it.uri==tree&&it.isWritePermission}){"Hedef yazma izni geçersiz."}
        val local=find(ctx,id)?:error("Yerel kayıt bulunamadı.")
        require(File(local,"title.txt").isFile){"Kayıt tamamlanmadı."}
        val parts=local.relativeTo(root(ctx)).invariantSeparatorsPath.split("/")
        var dest=directory(ctx,tree,doc(tree,DocumentsContract.getTreeDocumentId(tree)),"HayalOS Kayıtlar")
        parts.dropLast(1).forEach{dest=directory(ctx,tree,dest,it)}
        val leaf=DocumentsContract.createDocument(r,dest,DocumentsContract.Document.MIME_TYPE_DIR,id)?:error("Hedef açılamadı.")
        try{
            for(file in local.listFiles().orEmpty().filter{it.isFile}.sortedBy{it.name=="title.txt"}){
                coroutineContext.ensureActive()
                val mime=when(file.extension){"m3u8"->"application/vnd.apple.mpegurl";"ts"->"video/mp2t";"mp4"->"video/mp4";"mkv"->"video/x-matroska";"mov"->"video/quicktime";"webm"->"video/webm";"json"->"application/json";else->"text/plain"}
                val output=DocumentsContract.createDocument(r,leaf,mime,file.name)?:error("Dosya oluşturulamadı.")
                val actual=r.query(output,arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),null,null,null)?.use{if(it.moveToFirst())it.getString(0)else null}
                require(actual==file.name){"Hedef dosya adını değiştirdi."}
                r.openOutputStream(output,"w")?.use{out->file.inputStream().use{input->
                    val buffer=ByteArray(128*1024)
                    while(true){coroutineContext.ensureActive();val n=input.read(buffer);if(n<0)break;out.write(buffer,0,n)}
                }}?:error("Dosya yazılamadı.")
            }
        }catch(error:Throwable){runCatching{DocumentsContract.deleteDocument(r,leaf)};throw error}
    }
}

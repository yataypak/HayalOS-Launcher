package com.hayalos.launcher

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import com.android.apksig.ApkVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

internal data class HayalPreparedPackage(val folder:File,val apks:List<File>,val label:String,val packageName:String,val version:String)

internal object HayalPackageInstall {
    private const val LIMIT=1024L*1024*1024
    private const val MAX_APKS=64
    private const val MAX_ENTRIES=2048
    internal const val STATUS_ACTION="com.hayalos.launcher.PACKAGE_INSTALL_STATUS"

    suspend fun prepare(context:Context,uri:Uri):HayalPreparedPackage=withContext(Dispatchers.IO){
        require(uri.scheme=="content"){"Android dosya seçiciden paket seç."}
        val name=context.contentResolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)
            ?.use{if(it.moveToFirst())it.getString(0)else null}.orEmpty()
        val extension=name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        require(extension in setOf("apk","apks","apkm","xapk","zip")){"APK veya desteklenen APK arşivi seç."}
        val root=File(context.cacheDir,"hayal-package-install").apply{mkdirs()}
        root.listFiles()?.filter{System.currentTimeMillis()-it.lastModified()>24*60*60*1000L}?.forEach{it.deleteRecursively()}
        val folder=File(root,UUID.randomUUID().toString()).apply{check(mkdir())}
        val files=mutableListOf<File>()
        var total=0L
        suspend fun extract(input:InputStream,file:File){
            file.outputStream().use{out->
                val buffer=ByteArray(128*1024)
                while(true){
                    coroutineContext.ensureActive()
                    val count=input.read(buffer)
                    if(count<0)break
                    total+=count
                    require(total<=LIMIT){"Paket boyutu 1 GB sınırını aşıyor."}
                    out.write(buffer,0,count)
                }
            }
        }
        try{
            context.contentResolver.openInputStream(uri)?.use{input->
                if(extension=="apk"){
                    val file=File(folder,"base.apk");extract(input,file);files.add(file)
                }else ZipInputStream(input.buffered()).use{zip->
                    var entries=0
                    while(true){
                        coroutineContext.ensureActive()
                        val entry=zip.nextEntry?:break
                        require(++entries<=MAX_ENTRIES){"Arşivde çok fazla dosya var."}
                        val leaf=entry.name.substringAfterLast('/').lowercase(Locale.ROOT)
                        require(!leaf.endsWith(".obb")){"OBB içeren XAPK bu yükleyiciyle desteklenmiyor."}
                        if(!entry.isDirectory&&leaf.endsWith(".apk")){
                            require(files.size<MAX_APKS){"Çok fazla APK parçası var."}
                            // Never use an archive-controlled path on disk.
                            val file=File(folder,if(leaf=="base.apk"&&files.none{it.name=="base.apk"})"base.apk" else "part-${files.size}.apk")
                            extract(zip,file);files.add(file)
                        }else{
                            // Consume non-APK entries with the same expanded size bound.
                            val buffer=ByteArray(32768)
                            while(true){
                                coroutineContext.ensureActive()
                                val count=zip.read(buffer);if(count<0)break
                                total+=count;require(total<=LIMIT){"Arşiv boyutu sınırı aşıldı."}
                            }
                        }
                        zip.closeEntry()
                    }
                }
            }?:error("Dosya açılamadı.")
            require(files.isNotEmpty()){"Arşivde APK bulunamadı."}
            var signers:Set<String>?=null
            for(file in files){
                coroutineContext.ensureActive()
                val result=ApkVerifier.Builder(file).setMinCheckedPlatformVersion(26).build().verify()
                require(result.isVerified&&result.signerCertificates.isNotEmpty()){"APK imzası doğrulanamadı."}
                val current=result.signerCertificates.map{cert->android.util.Base64.encodeToString(cert.encoded,android.util.Base64.NO_WRAP)}.toSet()
                require(signers==null||signers==current){"APK parçalarının imzaları farklı."}
                signers=current
            }
            val pm=context.packageManager
            val info=files.sortedBy{it.name!="base.apk"}.firstNotNullOfOrNull{file->
                runCatching{pm.getPackageArchiveInfo(file.absolutePath,0)}.getOrNull()
            }?:error("Temel APK bilgileri okunamadı.")
            require(info.packageName!=context.packageName){"HayalOS güncellemesi için Güncelleme Merkezi'ni kullan."}
            val label=info.applicationInfo?.let{ai->runCatching{pm.getApplicationLabel(ai).toString()}.getOrNull()}.orEmpty().ifBlank{info.packageName}
            HayalPreparedPackage(folder,files.toList(),label,info.packageName,info.versionName.orEmpty())
        }catch(error:Throwable){folder.deleteRecursively();throw error}
    }

    suspend fun install(context:Context,prepared:HayalPreparedPackage)=withContext(Dispatchers.IO){
        require(context.packageManager.canRequestPackageInstalls()){"Önce APK yükleme izni ver."}
        val installer=context.packageManager.packageInstaller
        val params=PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply{
            setAppPackageName(prepared.packageName)
            setSize(prepared.apks.sumOf{it.length()})
            if(Build.VERSION.SDK_INT>=31)setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
        }
        var id=-1
        try{
            id=installer.createSession(params)
            installer.openSession(id).use{session->
                for((index,file) in prepared.apks.withIndex()){
                    coroutineContext.ensureActive()
                    session.openWrite("part-$index.apk",0,file.length()).use{out->
                        file.inputStream().use{input->
                            val buffer=ByteArray(128*1024)
                            while(true){coroutineContext.ensureActive();val n=input.read(buffer);if(n<0)break;out.write(buffer,0,n)}
                        }
                        session.fsync(out)
                    }
                }
                val callback=Intent(context,HayalPackageStatusReceiver::class.java).setAction(STATUS_ACTION)
                val flags=PendingIntent.FLAG_UPDATE_CURRENT or if(Build.VERSION.SDK_INT>=31)PendingIntent.FLAG_MUTABLE else 0
                session.commit(PendingIntent.getBroadcast(context,id,callback,flags).intentSender)
            }
        }catch(error:Throwable){if(id>=0)runCatching{installer.abandonSession(id)};throw error}
        finally{prepared.folder.deleteRecursively()}
    }
}

class HayalPackageStatusReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent){
        if(intent.action!=HayalPackageInstall.STATUS_ACTION)return
        when(intent.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE)){
            PackageInstaller.STATUS_PENDING_USER_ACTION->{
                @Suppress("DEPRECATION")
                val confirmation=intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                if(confirmation!=null){
                    runCatching{context.startActivity(confirmation.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
                        .onFailure{Toast.makeText(context,"Android kurulum onayı açılamadı. Uygulama yöneticisinden tekrar dene.",Toast.LENGTH_LONG).show()}
                }else Toast.makeText(context,"Android kurulum onayı bulunamadı.",Toast.LENGTH_LONG).show()
            }
            PackageInstaller.STATUS_SUCCESS->Toast.makeText(context,"Android paket kurulumunu doğruladı.",Toast.LENGTH_LONG).show()
            else->Toast.makeText(context,"Paket kurulamadı veya iptal edildi. İmza, sürüm ve cihaz uyumluluğunu kontrol et.",Toast.LENGTH_LONG).show()
        }
    }
}

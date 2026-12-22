package com.hayalos.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Only device-local user-initiated package operations; no app data or account secrets are exported. */
internal object HayalAppTools {
    @Suppress("DEPRECATION")
    fun disabledLauncherApps(context:Context):List<TvApp>{
        val pm=context.packageManager
        return listOf(Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER).flatMap{category->
            runCatching{pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category),PackageManager.MATCH_DISABLED_COMPONENTS)}.getOrDefault(emptyList())
        }.distinctBy{it.activityInfo.packageName}.mapNotNull{ri->
            runCatching{
                val ai=pm.getApplicationInfo(ri.activityInfo.packageName,PackageManager.MATCH_DISABLED_COMPONENTS)
                if(ai.enabled||ai.packageName==context.packageName||ai.flags and ApplicationInfo.FLAG_SYSTEM!=0)return@runCatching null
                val label=pm.getApplicationLabel(ai).toString()
                TvApp(label,ai.packageName,pm.getApplicationIcon(ai).toBitmap(96,96).asImageBitmap(),kindOf(ai,label),false)
            }.getOrNull()
        }
    }

    fun apkFiles(context:Context,pkg:String):List<File>{
        require(ShizukuCommandPolicy.acceptsPackageName(pkg))
        val info=context.packageManager.getApplicationInfo(pkg,PackageManager.MATCH_DISABLED_COMPONENTS)
        return (listOf(info.sourceDir)+info.splitSourceDirs.orEmpty().toList()).map(::File).distinctBy{it.absolutePath}
            .also{require(it.isNotEmpty()&&it.all{file->file.isFile&&file.canRead()}){"Paket dosyaları okunamıyor."}}
    }

    /** Export single APK as APK, split package as ZIP of original signed APKs (not a merged APK). */
    suspend fun export(context:Context,pkg:String,uri:Uri,split:Boolean)=withContext(Dispatchers.IO){
        val files=apkFiles(context,pkg)
        require(split==(files.size>1)){"Paket değişti; tekrar dışa aktar."}
        val output=context.contentResolver.openOutputStream(uri,"w")?:error("Hedef açılamadı.")
        fun copy(file:File,out:java.io.OutputStream){
            file.inputStream().use{input->
                val buffer=ByteArray(128*1024)
                while(true){coroutineContext.ensureActive();val n=input.read(buffer);if(n<0)break;out.write(buffer,0,n)}
            }
        }
        if(split)ZipOutputStream(output.buffered()).use{zip->
            zip.setLevel(0)
            files.forEachIndexed{index,file->
                val name=if(index==0)"base.apk" else "split-"+index+"-"+file.name.replace(Regex("[^A-Za-z0-9_.-]"),"_")
                zip.putNextEntry(ZipEntry(name));copy(file,zip);zip.closeEntry()
            }
        }else output.use{copy(files.single(),it)}
    }
}

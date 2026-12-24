package com.hayalos.launcher

import android.accounts.Account
import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.HttpUrl
import java.io.IOException
import java.io.RandomAccessFile
import java.security.MessageDigest
import androidx.work.*
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.os.Build
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.io.File
import kotlin.coroutines.coroutineContext

/** Drive file scope: recordings only, never access arbitrary files or store OAuth tokens. */
internal object HayTvDriveRecording {
    const val PREFIX="drive:"
    private const val SCOPE="https://www.googleapis.com/auth/drive.file"
    private val jsonType="application/json; charset=utf-8".toMediaType()
    private val client=OkHttpClient.Builder().connectTimeout(20,TimeUnit.SECONDS)
        .readTimeout(120,TimeUnit.SECONDS).writeTimeout(120,TimeUnit.SECONDS)
        .followRedirects(false).followSslRedirects(false).build()

    fun authorization(account:String):AuthorizationRequest=AuthorizationRequest.builder()
        .setAccount(Account(account,"com.google")).setRequestedScopes(listOf(Scope(SCOPE))).build()

    fun granted(result:AuthorizationResult):Boolean = !result.accessToken.isNullOrBlank() && SCOPE in result.grantedScopes

    private fun token(ctx:Context,account:String):String{
        val result=Tasks.await(Identity.getAuthorizationClient(ctx).authorize(authorization(account)),30,TimeUnit.SECONDS)
        require(!result.hasResolution()){"Google Drive hesabını tekrar yetkilendir."}
        require(granted(result)){"Google Drive dosya izni verilmedi."}
        return result.accessToken!!
    }

    private fun retryableHttp(code:Int)=code==408||code==429||code in 500..599
    private fun request(url:String,access:String)=Request.Builder().url(url).header("Authorization","Bearer "+access)
    private fun escaped(value:String)=value.replace("\\","\\\\").replace("'","\\'")
    @Synchronized private fun folder(access:String,parent:String,name:String):String{
        val q="'"+escaped(parent)+"' in parents and name = '"+escaped(name)+"' and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
        val url="https://www.googleapis.com/drive/v3/files".toHttpUrl().newBuilder()
            .addQueryParameter("q",q).addQueryParameter("fields","files(id)").addQueryParameter("pageSize","100").build()
        client.newCall(Request.Builder().url(url).header("Authorization","Bearer "+access).build()).execute().use{response->
            if(retryableHttp(response.code))throw IOException("Drive klasör sorgusu geçici olarak başarısız.")
            check(response.isSuccessful){"Drive klasörü sorgulanamadı ("+response.code+")."}
            val files=JSONObject(response.body?.string().orEmpty()).optJSONArray("files")
            val existing=files?.optJSONObject(0)?.optString("id").orEmpty()
            if(existing.isNotBlank())return existing
        }
        val metadata=JSONObject().put("name",name).put("mimeType","application/vnd.google-apps.folder").put("parents",org.json.JSONArray().put(parent))
        return client.newCall(request("https://www.googleapis.com/drive/v3/files?fields=id",access).post(metadata.toString().toRequestBody(jsonType)).build()).execute().use{response->
            if(retryableHttp(response.code))throw IOException("Drive klasörü geçici olarak oluşturulamadı.")
            check(response.isSuccessful){"Drive klasörü oluşturulamadı ("+response.code+")."}
            JSONObject(response.body?.string().orEmpty()).getString("id")
        }
    }
    private fun digest(file:File):String {
        val md=MessageDigest.getInstance("MD5")
        file.inputStream().use{input->
            val buffer=ByteArray(128*1024)
            while(true){val n=input.read(buffer);if(n<0)break;md.update(buffer,0,n)}
        }
        return md.digest().joinToString(""){"%02x".format(it.toInt() and 255)}
    }
    private fun alreadyUploaded(access:String,parent:String,file:File,md5:String):Boolean{
        val query="'"+escaped(parent)+"' in parents and name = '"+escaped(file.name)+"' and trashed = false"
        val url="https://www.googleapis.com/drive/v3/files".toHttpUrl().newBuilder().addQueryParameter("q",query)
            .addQueryParameter("fields","files(id,size,md5Checksum)").addQueryParameter("pageSize","100").build()
        return client.newCall(Request.Builder().url(url).header("Authorization","Bearer "+access).build()).execute().use{r->
            if(retryableHttp(r.code))throw IOException("Drive geçici olarak erişilemiyor.")
            check(r.isSuccessful){"Drive dosya kontrolü başarısız ("+r.code+")."}
            val files=JSONObject(r.body?.string().orEmpty()).optJSONArray("files")?:return@use false
            (0 until files.length()).any{index->files.optJSONObject(index)?.let{it.optLong("size")==file.length()&&it.optString("md5Checksum").equals(md5,true)}==true}
        }
    }
    private data class UploadProgress(val code:Int,val range:String?,val body:String)
    private fun putChunk(url:HttpUrl,access:String,bytes:ByteArray,mime:String,range:String?):UploadProgress{
        val builder=Request.Builder().url(url).header("Authorization","Bearer "+access)
            .put(bytes.toRequestBody(mime.toMediaType()))
        if(range!=null)builder.header("Content-Range",range)
        return client.newCall(builder.build()).execute().use{r->UploadProgress(r.code,r.header("Range"),r.body?.string().orEmpty())}
    }
    private fun acceptedOffset(progress:UploadProgress,total:Long):Long{
        val range=progress.range?:return 0L
        val end=Regex("^bytes=0-([0-9]+)$").matchEntire(range)?.groupValues?.get(1)?.toLongOrNull()
            ?:error("Drive aktarım aralığı geçersiz.")
        require(end in 0 until total){"Drive aktarım aralığı dosya sınırını aşıyor."}
        return end+1
    }
    private fun verifyComplete(progress:UploadProgress,total:Long,md5:String){
        val data=JSONObject(progress.body)
        check(data.optString("id").isNotBlank()&&data.optLong("size",-1L)==total&&data.optString("md5Checksum").equals(md5,true)){
            "Drive dosya bütünlüğü doğrulanamadı."
        }
    }
    internal fun isValidResumableUrl(rawUrl: String): Boolean = runCatching {
        val url = rawUrl.toHttpUrl()
        url.isHttps && url.host in setOf("www.googleapis.com", "upload.googleapis.com") &&
            url.username.isEmpty() && url.password.isEmpty()
    }.getOrDefault(false)

    internal fun shouldClearResumableSession(httpCode: Int): Boolean =
        httpCode in 200..299 || httpCode == 404 || httpCode == 410

    internal fun shouldRefreshAuth(code: Int, hasRefresher: Boolean, alreadyRetried: Boolean): Boolean =
        code == 401 && hasRefresher && !alreadyRetried

    private const val SESSION_TTL_MS = 24L * 60L * 60L * 1000L

    private fun sessionKey(parent: String, fileName: String, total: Long, md5: String): String =
        "session_${(parent + "|" + fileName + "|" + total + "|" + md5).hashCode().toUInt().toString(16)}"

    private fun readSavedSession(ctx: Context?, key: String, nowMs: Long = System.currentTimeMillis()): String? {
        ctx ?: return null
        return runCatching {
            val raw = prefs(ctx).getString(key, null) ?: return null
            val parts = raw.split('|', limit = 2)
            val savedAt = parts.getOrNull(0)?.toLongOrNull() ?: return null
            val url = parts.getOrNull(1).orEmpty()
            if (nowMs - savedAt in 0..SESSION_TTL_MS && isValidResumableUrl(url)) url else null
        }.getOrNull()
    }

    private fun saveSession(ctx: Context?, key: String, url: String, nowMs: Long = System.currentTimeMillis()) {
        ctx ?: return
        if (!isValidResumableUrl(url)) return
        prefs(ctx).edit().putString(key, "$nowMs|$url").apply()
    }

    private fun clearSession(ctx: Context?, key: String) {
        ctx ?: return
        prefs(ctx).edit().remove(key).apply()
    }

    private suspend fun upload(
        ctx: Context?,
        access: String,
        parent: String,
        file: File,
        refreshAccess: (() -> String)? = null,
        onProgress: (Long) -> Unit
    ) {
        var currentAccess = access
        var retriedAuth = false
        val md5 = digest(file)
        val total = file.length()
        val sKey = sessionKey(parent, file.name, total, md5)
        if (alreadyUploaded(currentAccess, parent, file, md5)) {
            clearSession(ctx, sKey)
            onProgress(total)
            return
        }
        val mime = when (file.extension) {
            "m3u8" -> "application/vnd.apple.mpegurl"
            "ts" -> "video/mp2t"
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "mov" -> "video/quicktime"
            "webm" -> "video/webm"
            "json" -> "application/json"
            else -> "text/plain"
        }
        val savedLocation = readSavedSession(ctx, sKey)
        val location = if (savedLocation != null) {
            savedLocation
        } else {
            val metadata = JSONObject().put("name", file.name).put("parents", org.json.JSONArray().put(parent))
            var created: String? = null
            while (created == null) {
                val (code, headerLocation, ok) = client.newCall(
                    request("https://www.googleapis.com/upload/drive/v3/files?uploadType=resumable&fields=id,size,md5Checksum", currentAccess)
                        .header("X-Upload-Content-Type", mime)
                        .header("X-Upload-Content-Length", total.toString())
                        .post(metadata.toString().toRequestBody(jsonType)).build()
                ).execute().use { response ->
                    Triple(response.code, response.header("Location"), response.isSuccessful)
                }
                if (shouldRefreshAuth(code, refreshAccess != null, retriedAuth)) {
                    currentAccess = refreshAccess!!.invoke()
                    retriedAuth = true
                    continue
                }
                if (retryableHttp(code)) throw IOException("Drive geçici olarak erişilemiyor.")
                check(ok) { "Drive aktarımı başlatılamadı ($code)." }
                created = headerLocation ?: error("Drive aktarım adresi yok.")
            }
            require(isValidResumableUrl(created)) { "Geçersiz Drive aktarım adresi." }
            saveSession(ctx, sKey, created)
            created
        }
        val url = location.toHttpUrl()
        var offset = 0L
        var failures = 0
        var probe = savedLocation != null
        RandomAccessFile(file, "r").use { input ->
            while (true) {
                coroutineContext.ensureActive()
                if (failures >= 5) throw IOException("Drive aktarımı kesildi; yeniden denenecek.")
                val progress = try {
                    if (probe) putChunk(url, currentAccess, ByteArray(0), mime, "bytes */$total")
                    else {
                        val count = minOf(4L * 1024 * 1024, total - offset).toInt()
                        val bytes = ByteArray(count)
                        input.seek(offset)
                        input.readFully(bytes)
                        putChunk(url, currentAccess, bytes, mime, if (total == 0L) null else "bytes $offset-${offset + count - 1}/$total")
                    }
                } catch (error: IOException) {
                    failures++
                    probe = true
                    delay(1000L shl failures.coerceAtMost(4))
                    continue
                }
                when {
                    progress.code in 200..299 -> {
                        clearSession(ctx, sKey)
                        verifyComplete(progress, total, md5)
                        onProgress(total)
                        return
                    }
                    progress.code == 308 -> {
                        retriedAuth = false
                        val next = acceptedOffset(progress, total)
                        require(next >= offset) { "Drive aktarım konumu geri gitti." }
                        if (next > offset) failures = 0 else if (!probe) failures++
                        offset = next
                        onProgress(offset)
                        probe = offset == total
                        if (probe) { failures++; delay(1000L) }
                    }
                    progress.code == 401 -> {
                        if (shouldRefreshAuth(progress.code, refreshAccess != null, retriedAuth)) {
                            currentAccess = refreshAccess!!.invoke()
                            retriedAuth = true
                            probe = true
                            continue
                        }
                        throw IOException("Google Drive oturumu yenilenmeli; yeniden denenecek.")
                    }
                    retryableHttp(progress.code) -> {
                        failures++
                        probe = true
                        delay(1000L shl failures.coerceAtMost(4))
                    }
                    shouldClearResumableSession(progress.code) -> {
                        clearSession(ctx, sKey)
                        throw IOException("Drive aktarım oturumu sona erdi.")
                    }
                    else -> error("Drive aktarımı tamamlanamadı (${progress.code}).")
                }
            }
        }
    }
    suspend fun copy(ctx:Context,account:String,id:String)=withContext(Dispatchers.IO){
        require(account.isNotBlank()&&account.length<=320)
        val local=HayTvRecordingStorage.find(ctx,id)?:error("Yerel kayıt bulunamadı.")
        require(File(local,"title.txt").isFile){"Kayıt tamamlanmadı."}
        val parts=local.relativeTo(HayTvRecordingStorage.root(ctx)).invariantSeparatorsPath.split("/")
        var access=token(ctx,account)
        var dest=folder(access,"root","HayalOS Kayıtlar")
        for(part in parts){coroutineContext.ensureActive();dest=folder(access,dest,part)}
        // Individual files stay together, including the relative HLS playlist.
        val files=local.listFiles().orEmpty().filter{it.isFile}.sortedBy{it.name=="title.txt"}
        val totalBytes=files.sumOf{it.length()}.coerceAtLeast(1L)
        var completedBytes=0L
        var lastPercent=-1
        files.forEachIndexed{index,file->
            coroutineContext.ensureActive()
            access=token(ctx,account)
            upload(ctx,access,dest,file,refreshAccess = { token(ctx, account) }){accepted->
                // Server-confirmed offsets, not bytes merely written to the socket.
                // 100% is reserved for the worker's verified completion message.
                val percent=(((completedBytes+accepted).toDouble()/totalBytes)*100).toInt().coerceIn(0,99)
                if(percent!=lastPercent){
                    status(ctx,id,"Google Drive aktarılıyor: %"+percent+" · "+(index+1)+"/"+files.size+" dosya")
                    lastPercent=percent
                }
            }
            completedBytes+=file.length()
        }
    }

    private fun prefs(ctx:Context)=ctx.getSharedPreferences("haytv_drive_uploads",Context.MODE_PRIVATE)
    fun status(ctx:Context,id:String):String=prefs(ctx).getString(id,"").orEmpty()
    fun status(ctx:Context,id:String,value:String){prefs(ctx).edit().putString(id,value).apply()}

    fun enqueue(ctx:Context,account:String,id:String){
        require(account.isNotBlank()&&account.length<=320&&HayTvRecordingStorage.validId(id))
        val request=OneTimeWorkRequestBuilder<HayTvDriveUploadWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS)
            .setInputData(workDataOf("account" to account,"recordId" to id)).build()
        status(ctx,id,"Google Drive aktarımı sırada.")
        WorkManager.getInstance(ctx).enqueueUniqueWork("haytv-drive-"+id,ExistingWorkPolicy.KEEP,request)
    }
}

/** Upload only a completed local recording after explicit account authorization. */
class HayTvDriveUploadWorker(ctx:Context,params:WorkerParameters):CoroutineWorker(ctx,params){
    override suspend fun doWork():Result {
        val ctx=applicationContext
        val recordId=inputData.getString("recordId").orEmpty()
        val account=inputData.getString("account").orEmpty()
        if(!HayTvRecordingStorage.validId(recordId)||account.isBlank())return Result.failure()
        return try {
            val nm=ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("haytv_drive","HayPlayer bulut kayıtları",NotificationManager.IMPORTANCE_LOW))
            val note=Notification.Builder(ctx,"haytv_drive").setSmallIcon(android.R.drawable.stat_sys_upload)
                .setContentTitle("HayPlayer • Google Drive").setContentText("Kayıt buluta aktarılıyor").setOngoing(true).build()
            val notificationId=10000+(id.hashCode() and 0x3fffffff)
            setForeground(if(Build.VERSION.SDK_INT>=29)ForegroundInfo(notificationId,note,ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)else ForegroundInfo(notificationId,note))
            HayTvDriveRecording.status(ctx,recordId,"Google Drive aktarılıyor…")
            HayTvDriveRecording.copy(ctx,account,recordId)
            HayTvDriveRecording.status(ctx,recordId,"Google Drive aktarımı doğrulandı.")
            Result.success()
        }catch(cancel:CancellationException){
            HayTvDriveRecording.status(ctx,recordId,"Aktarım kesildi; yerel kayıt korundu.");throw cancel
        }catch(io:IOException){
            val retry=runAttemptCount<3
            HayTvDriveRecording.status(ctx,recordId,if(retry)"Ağ hatası; yeniden denenecek." else "Aktarım başarısız; Drive'a aktar düğmesiyle tekrar dene.")
            if(retry)Result.retry() else Result.failure()
        }catch(error:Exception){
            HayTvDriveRecording.status(ctx,recordId,"Drive aktarımı başarısız. Hesabı yeniden yetkilendir; yerel kayıt korundu.")
            Result.failure()
        }
    }
}

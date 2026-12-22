package com.hayalos.launcher

import android.accounts.Account
import android.content.Context
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.io.File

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

    private fun token(ctx:Context,account:String):String{
        require(BuildConfig.GOOGLE_DRIVE_OAUTH_CLIENT_ID.isNotBlank()){"Google Drive OAuth yapılandırması eksik."}
        val result=Tasks.await(Identity.getAuthorizationClient(ctx).authorize(authorization(account)),30,TimeUnit.SECONDS)
        require(!result.hasResolution()){"Google Drive hesabını tekrar yetkilendir."}
        return result.accessToken?.takeIf{it.isNotBlank()}?:error("Drive erişimi alınamadı.")
    }

    private fun request(url:String,access:String)=Request.Builder().url(url).header("Authorization","Bearer "+access)
    private fun escaped(value:String)=value.replace("\\","\\\\").replace("'","\\'")
    private fun folder(access:String,parent:String,name:String):String{
        val q="'"+escaped(parent)+"' in parents and name = '"+escaped(name)+"' and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
        val url="https://www.googleapis.com/drive/v3/files".toHttpUrl().newBuilder()
            .addQueryParameter("q",q).addQueryParameter("fields","files(id)").addQueryParameter("pageSize","100").build()
        client.newCall(Request.Builder().url(url).header("Authorization","Bearer "+access).build()).execute().use{response->
            check(response.isSuccessful){"Drive klasörü sorgulanamadı ("+response.code+")."}
            val files=JSONObject(response.body?.string().orEmpty()).optJSONArray("files")
            val existing=files?.optJSONObject(0)?.optString("id").orEmpty()
            if(existing.isNotBlank())return existing
        }
        val metadata=JSONObject().put("name",name).put("mimeType","application/vnd.google-apps.folder").put("parents",org.json.JSONArray().put(parent))
        return client.newCall(request("https://www.googleapis.com/drive/v3/files?fields=id",access).post(metadata.toString().toRequestBody(jsonType)).build()).execute().use{response->
            check(response.isSuccessful){"Drive klasörü oluşturulamadı ("+response.code+")."}
            JSONObject(response.body?.string().orEmpty()).getString("id")
        }
    }
    private fun upload(access:String,parent:String,file:File){
        val mime=when(file.extension){"m3u8"->"application/vnd.apple.mpegurl";"ts"->"video/mp2t";"mp4"->"video/mp4";"mkv"->"video/x-matroska";"mov"->"video/quicktime";"webm"->"video/webm";"json"->"application/json";else->"text/plain"}
        val metadata=JSONObject().put("name",file.name).put("parents",org.json.JSONArray().put(parent))
        val location=client.newCall(request("https://www.googleapis.com/upload/drive/v3/files?uploadType=resumable&fields=id",access)
            .header("X-Upload-Content-Type",mime).header("X-Upload-Content-Length",file.length().toString())
            .post(metadata.toString().toRequestBody(jsonType)).build()).execute().use{response->
                check(response.isSuccessful){"Drive aktarımı başlatılamadı ("+response.code+")."}
                response.header("Location")?:error("Drive aktarım adresi yok.")
            }
        val url=location.toHttpUrl()
        require(url.isHttps&&url.host in setOf("www.googleapis.com","upload.googleapis.com")){"Geçersiz Drive aktarım adresi."}
        client.newCall(Request.Builder().url(url).header("Authorization","Bearer "+access)
            .put(file.asRequestBody(mime.toMediaType())).build()).execute().use{response->
                check(response.isSuccessful){"Drive dosya aktarımı tamamlanamadı ("+response.code+")."}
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
        for(file in local.listFiles().orEmpty().filter{it.isFile}.sortedBy{it.name=="title.txt"}){
            coroutineContext.ensureActive()
            access=token(ctx,account)
            upload(access,dest,file)
        }
    }
}

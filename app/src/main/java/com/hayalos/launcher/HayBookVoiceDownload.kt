package com.hayalos.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.android.apksig.ApkVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.coroutineContext

/**
 * Publisher-verified Sherpa-ONNX Turkish TTS voice pack downloader.
 * Only HTTPS requests to explicitly allowlisted hosts are permitted; every APK is
 * checked via streaming SHA-256 and cryptographic APK signature verification
 * (ApkVerifier + installed-signer match when upgrading) both on download and
 * immediately before opening Android's package installer.
 */
internal object HayBookVoiceDownload {
    private const val PREFS = "haybook_voice_verification"
    private const val MAX_BYTES = 250L * 1024L * 1024L
    private const val DEFAULT_VERSION = "2.0.3"
    private const val EXPECTED_PACKAGE_PREFIX = "com.k2fsa.sherpa.onnx.tts.engine"

    private val allowedHosts = setOf(
        "huggingface.co",
        "cdn-lfs.hf.co",
        "cdn-lfs-us-1.hf.co",
        "cdn-lfs-eu-1.hf.co"
    )

    private val supportedAbis = listOf("arm64-v8a", "armeabi-v7a", "x86")

    data class VoicePackSpec(
        val id: String,
        val displayName: String,
        val modelId: String,
        val version: String,
        val packagePrefix: String,
        val sha256ByAbi: Map<String, String> = emptyMap(),
        val expectedSignerSha256: String? = null
    ) {
        fun filenameFor(abi: String): String =
            "sherpa-onnx-$version-$abi-tur-tts-engine-vits-piper-$modelId.apk"

        fun urlFor(abi: String): String =
            "https://huggingface.co/csukuangfj2/sherpa-onnx-apk/resolve/main/tts-engine-new/$version/${filenameFor(abi)}"

        fun expectedSha256For(abi: String): String? = sha256ByAbi[abi]
    }

    data class VerificationResult(
        val packId: String,
        val packageName: String,
        val versionName: String,
        val sha256: String,
        val signerSha256: String,
        val verifiedAt: Long,
        val pinnedDigestMatched: Boolean,
        val pinnedSignerMatched: Boolean
    )

    // Official publisher X.509 signing cert SHA-256 (CN=k2-fsa, OU=k2-fsa, O=k2-fsa, L=Peking, ST=Peking, C=cn),
    // verified with apksigner across all 9 official sherpa-onnx 2.0.3 Turkish TTS APKs.
    private const val VERIFIED_PUBLISHER_SHA256 =
        "030a90bdd6e4c5eef1e161acfa6455a912c45cb2423b64df449ca88fdee097bb"

    // Exact per-ABI SHA-256 digests verified against HuggingFace LFS OIDs and downloaded signed APKs.
    val catalog: List<VoicePackSpec> = listOf(
        VoicePackSpec(
            id = "tr_dfki_medium",
            displayName = "Türkçe DFKI (Sherpa-ONNX v$DEFAULT_VERSION)",
            modelId = "tr_TR-dfki-medium",
            version = DEFAULT_VERSION,
            packagePrefix = EXPECTED_PACKAGE_PREFIX,
            sha256ByAbi = mapOf(
                "arm64-v8a" to "8e7673ab1bdac8ceef27ced7097ea15f8de811400255419a07f15ef7551ca8f1",
                "armeabi-v7a" to "fb9c071e0d66c79ce688a4a9172ada7b2e91a54b33d2a03589756aa10e4173a3",
                "x86" to "815b3e99caf3d2db108e0865fc03ccadab4007e0f172f699efcab96085e4f789"
            ),
            expectedSignerSha256 = VERIFIED_PUBLISHER_SHA256
        ),
        VoicePackSpec(
            id = "tr_fahrettin_medium",
            displayName = "Türkçe Fahrettin (Sherpa-ONNX v$DEFAULT_VERSION)",
            modelId = "tr_TR-fahrettin-medium",
            version = DEFAULT_VERSION,
            packagePrefix = EXPECTED_PACKAGE_PREFIX,
            sha256ByAbi = mapOf(
                "arm64-v8a" to "ba4502766dce8d73b965099955f13e08bf3028f1177999622a60cbad3b880ea1",
                "armeabi-v7a" to "d954881670f43eedace201cc06a4e7caf7d455bf894b2a1b45bfff29007b9b19",
                "x86" to "7cc6656e00069db1cfce48fda0bea7728c37229840839d4500b382318ac30677"
            ),
            expectedSignerSha256 = VERIFIED_PUBLISHER_SHA256
        ),
        VoicePackSpec(
            id = "tr_fettah_medium",
            displayName = "Türkçe Fettah (Sherpa-ONNX v$DEFAULT_VERSION)",
            modelId = "tr_TR-fettah-medium",
            version = DEFAULT_VERSION,
            packagePrefix = EXPECTED_PACKAGE_PREFIX,
            sha256ByAbi = mapOf(
                "arm64-v8a" to "4ccbc2a9ede3db5ed62d38f457f6fd1e053b1bf97d6213de867f914c11a633d3",
                "armeabi-v7a" to "4326eb6b479599803984f2b9b09c03c51cf930b8caa9c99914900f7c02e36f4f",
                "x86" to "6f0174686837a2d7cc03377f53d52b3a9aff139236c854a91fe00d96976cce66"
            ),
            expectedSignerSha256 = VERIFIED_PUBLISHER_SHA256
        )
    )

    private fun isAllowedHost(host: String): Boolean {
        val normalized = host.lowercase(Locale.US)
        return normalized in allowedHosts ||
            normalized.endsWith(".hf.co") ||
            normalized.endsWith(".huggingface.co")
    }

    private fun openVerifiedHttpsConnection(initialUrl: String): HttpURLConnection {
        var current = URL(initialUrl)
        var redirects = 0
        while (redirects < 6) {
            require(current.protocol.equals("https", ignoreCase = true)) {
                "Güvenli olmayan (HTTPS dışı) ses paketi bağlantısı engellendi."
            }
            require(isAllowedHost(current.host)) {
                "İzin verilmeyen ses paketi sunucusu engellendi: ${current.host}"
            }
            val conn = (current.openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 40_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/vnd.android.package-archive,application/octet-stream,*/*")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location").orEmpty()
                conn.disconnect()
                require(location.isNotBlank()) { "Yönlendirme adresi boş döndü." }
                current = URL(current, location)
                redirects++
                continue
            }
            if (code != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                error("Ses paketi indirilemedi (HTTP $code)")
            }
            return conn
        }
        error("Ses paketi indirme yönlendirme sınırı aşıldı.")
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private fun fileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(65_536)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("DEPRECATION")
    private fun installedSignerSha256(ctx: Context, packageName: String): String? = runCatching {
        val pm = ctx.packageManager
        val pkg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
        }
        val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkg.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
                ?: pkg.signingInfo?.signingCertificateHistory?.firstOrNull()?.toByteArray()
        } else {
            pkg.signatures?.firstOrNull()?.toByteArray()
        }
        certBytes?.let(::sha256Hex)
    }.getOrNull()

    @Suppress("DEPRECATION")
    private fun extractArchiveInfo(ctx: Context, file: File): PackageInfo {
        val info = ctx.packageManager.getPackageArchiveInfo(
            file.absolutePath,
            PackageManager.GET_SERVICES
        )
        require(info != null) { "İndirilen dosya geçerli bir Android APK paketi değil." }
        return info
    }

    private fun verifyArchive(
        ctx: Context,
        file: File,
        spec: VoicePackSpec,
        computedSha256: String,
        abi: String? = null
    ): VerificationResult {
        require(file.isFile && file.length() in 1L..MAX_BYTES) {
            "Ses paketi dosyası geçersiz veya boyut sınırı dışında."
        }
        val expectedSha = abi?.let { spec.expectedSha256For(it) }
        val pinnedDigestMatched = if (!expectedSha.isNullOrBlank()) {
            require(computedSha256.equals(expectedSha, ignoreCase = true)) {
                "Ses paketi SHA-256 özeti beklenen değerle eşleşmiyor."
            }
            true
        } else {
            false
        }

        val info = extractArchiveInfo(ctx, file)
        val pkgName = info.packageName.orEmpty()
        require(pkgName.startsWith(spec.packagePrefix)) {
            "Beklenen Sherpa Türkçe ses motoru doğrulanamadı."
        }
        val hasTtsService = info.services.orEmpty().any {
            it.permission == "android.permission.BIND_TEXT_SERVICE" ||
                it.name.contains("Tts", ignoreCase = true) ||
                it.name.contains("Speech", ignoreCase = true)
        }
        require(hasTtsService) { "APK içinde ses hizmeti bulunamadı." }

        val minSdk = info.applicationInfo?.minSdkVersion?.takeIf { it > 0 } ?: 21
        val apkCheck = runCatching {
            ApkVerifier.Builder(file)
                .setMinCheckedPlatformVersion(minSdk)
                .build()
                .verify()
        }.getOrElse { err ->
            error("APK kriptografik imza doğrulaması başarısız: ${err.message ?: err.javaClass.simpleName}")
        }
        require(apkCheck.isVerified) {
            val reasons = apkCheck.errors.joinToString("; ") { it.toString() }.ifBlank { "geçersiz imza" }
            "Ses paketi imzası doğrulanamadı: $reasons"
        }
        val signerCert: X509Certificate = apkCheck.signerCertificates.firstOrNull()
            ?: error("Ses paketi yayıncı sertifikası bulunamadı.")
        val signerSha256 = sha256Hex(signerCert.encoded)

        val pinnedSignerMatched = if (!spec.expectedSignerSha256.isNullOrBlank()) {
            require(signerSha256.equals(spec.expectedSignerSha256, ignoreCase = true)) {
                "Ses paketi yayıncı imzası beklenen sertifikayla eşleşmiyor."
            }
            true
        } else {
            false
        }

        val existingSigner = installedSignerSha256(ctx, pkgName)
        if (!existingSigner.isNullOrBlank()) {
            require(existingSigner.equals(signerSha256, ignoreCase = true)) {
                "Bu cihazda kurulu ses motorunun yayıncı imzası farklı. Güncelleme güvenlik nedeniyle engellendi."
            }
        }

        return VerificationResult(
            packId = spec.id,
            packageName = pkgName,
            versionName = info.versionName.orEmpty().ifBlank { spec.version },
            sha256 = computedSha256,
            signerSha256 = signerSha256,
            verifiedAt = System.currentTimeMillis(),
            pinnedDigestMatched = pinnedDigestMatched,
            pinnedSignerMatched = pinnedSignerMatched
        )
    }

    private fun saveVerification(ctx: Context, result: VerificationResult) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("${result.packId}_pkg", result.packageName)
            .putString("${result.packId}_version", result.versionName)
            .putString("${result.packId}_sha256", result.sha256)
            .putString("${result.packId}_signer", result.signerSha256)
            .putLong("${result.packId}_at", result.verifiedAt)
            .putBoolean("${result.packId}_pinned_digest", result.pinnedDigestMatched)
            .putBoolean("${result.packId}_pinned_signer", result.pinnedSignerMatched)
            .putString("last_pack_id", result.packId)
            .apply()
    }

    fun lastVerificationSummary(ctx: Context, packId: String = ""): String? {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val id = packId.ifBlank { prefs.getString("last_pack_id", null).orEmpty() }
        if (id.isBlank()) return null
        val sha = prefs.getString("${id}_sha256", null) ?: return null
        val signer = prefs.getString("${id}_signer", null) ?: return null
        val at = prefs.getLong("${id}_at", 0L)
        val pinnedDigest = prefs.getBoolean("${id}_pinned_digest", false)
        val pinnedSigner = prefs.getBoolean("${id}_pinned_signer", false)
        val dateText = if (at > 0L) {
            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(at))
        } else ""
        val trustNote = when {
            pinnedDigest && pinnedSigner -> "Sabit özet ve imza doğrulandı"
            pinnedSigner -> "Yayıncı imzası doğrulandı"
            pinnedDigest -> "SHA-256 özeti doğrulandı"
            else -> "APK imzası geçerli (yayıncı özeti sabitlenmemiş)"
        }
        return "$trustNote • SHA-256: ${sha.take(12)}… • İmza: ${signer.take(12)}…" +
            if (dateText.isNotBlank()) " ($dateText)" else ""
    }

    private fun resolveSpecForFile(file: File): VoicePackSpec =
        catalog.firstOrNull { spec ->
            supportedAbis.any { abi -> file.name == spec.filenameFor(abi) }
        } ?: catalog.first()

    suspend fun download(
        ctx: Context,
        onProgress: suspend (Int) -> Unit
    ): File = download(ctx, catalog.first(), onProgress)

    suspend fun download(
        ctx: Context,
        spec: VoicePackSpec,
        onProgress: suspend (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val abi = Build.SUPPORTED_ABIS.firstOrNull { it in supportedAbis }
            ?: error("Bu cihaz mimarisi için Türkçe ses motoru bulunamadı.")
        val filename = spec.filenameFor(abi)
        val dir = File(ctx.cacheDir, "components").apply { mkdirs() }
        val target = File(dir, filename)
        val tmp = File(dir, "$filename.part")
        val conn = openVerifiedHttpsConnection(spec.urlFor(abi))
        try {
            val total = conn.contentLengthLong
            require(total < MAX_BYTES) { "Ses paketi çok büyük." }
            val digest = MessageDigest.getInstance("SHA-256")
            var count = 0L
            var last = -2
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(65_536)
                    while (true) {
                        coroutineContext.ensureActive()
                        val n = input.read(buf)
                        if (n < 0) break
                        count += n
                        require(count <= MAX_BYTES) { "Ses paketi boyut sınırı aşıldı." }
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                        val progress = if (total > 0) (count * 100 / total).toInt().coerceIn(0, 100) else -1
                        if (progress != last) {
                            last = progress
                            onProgress(progress)
                        }
                    }
                }
            }
            require(count > 0 && (total < 0 || total == count)) { "Ses paketi eksik indirildi." }
            val computedSha = digest.digest().joinToString("") { "%02x".format(it) }
            val verification = verifyArchive(ctx, tmp, spec, computedSha, abi)
            if (target.exists()) target.delete()
            require(tmp.renameTo(target)) { "Ses paketi kaydedilemedi." }
            saveVerification(ctx, verification)
            target
        } finally {
            conn.disconnect()
            tmp.delete()
        }
    }

    fun install(ctx: Context, file: File) {
        require(file.isFile) { "Ses paketi dosyası bulunamadı." }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ctx.packageManager.canRequestPackageInstalls()) {
            runCatching {
                ctx.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${ctx.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            error("Önce bu uygulama için bilinmeyen uygulama kurulum iznini verin.")
        }
        val spec = resolveSpecForFile(file)
        val matchedAbi = supportedAbis.firstOrNull { abi -> file.name == spec.filenameFor(abi) }
        val computedSha = fileSha256(file)
        val verification = verifyArchive(ctx, file, spec, computedSha, matchedAbi)
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val savedSha = prefs.getString("${spec.id}_sha256", null)
        val savedSigner = prefs.getString("${spec.id}_signer", null)
        if (!savedSha.isNullOrBlank()) {
            require(savedSha.equals(verification.sha256, ignoreCase = true)) {
                "Ses paketi dosyası doğrulama sonrasında değişmiş. Kurulum engellendi."
            }
        }
        if (!savedSigner.isNullOrBlank()) {
            require(savedSigner.equals(verification.signerSha256, ignoreCase = true)) {
                "Ses paketi yayıncı imzası doğrulama sonrasında değişmiş. Kurulum engellendi."
            }
        }
        saveVerification(ctx, verification)

        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".components", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }
            .getOrElse { error("Bu cihazda APK kurulum ekranı açılamadı.") }
    }
}

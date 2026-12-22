import java.security.KeyStore
import java.security.MessageDigest
import java.net.URI
import java.io.File
import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val ciRunNumber = System.getenv("GITHUB_RUN_NUMBER")
val hayalSigningReady = listOf("HAYALOS_KEYSTORE_PATH", "HAYALOS_STORE_PASSWORD", "HAYALOS_KEY_ALIAS", "HAYALOS_KEY_PASSWORD").all { !System.getenv(it).isNullOrBlank() }
val googleDriveAndroidClientId = System.getenv("HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID")
    ?: providers.gradleProperty("HAYALOS_GOOGLE_DRIVE_OAUTH_CLIENT_ID").orNull.orEmpty()
val googleCastReceiverId = System.getenv("HAYALOS_GOOGLE_CAST_RECEIVER_ID")
    ?: providers.gradleProperty("HAYALOS_GOOGLE_CAST_RECEIVER_ID").orNull.orEmpty()

android {
    namespace = "com.hayalos.launcher"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.hayalos.launcher"
        minSdk = 26
        targetSdk = 34
        versionCode = 9 + (ciRunNumber?.toIntOrNull() ?: 0)
        versionName = "4.4.0"
        buildConfigField("String", "GOOGLE_DRIVE_OAUTH_CLIENT_ID", "\"${googleDriveAndroidClientId.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
        buildConfigField("String", "GOOGLE_CAST_RECEIVER_ID", "\"${googleCastReceiverId.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
    }

    splits {
        abi {
            isEnable = providers.gradleProperty("hayalAbiSplits").orNull == "true"
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    signingConfigs {
        val rootDebugKeystore = file("${rootDir}/debug.keystore")
        val rootDebugBase64 = file("${rootDir}/debug.keystore.base64")
        if (!hayalSigningReady) {
            fun debugKeystoreReadable(): Boolean = rootDebugKeystore.isFile && rootDebugKeystore.length() > 0L && runCatching {
                KeyStore.getInstance(rootDebugKeystore, "android".toCharArray()).containsAlias("androiddebugkey")
            }.getOrDefault(false)

            if (!debugKeystoreReadable() && rootDebugBase64.isFile && rootDebugBase64.length() > 0L) {
                runCatching {
                    val bytes = Base64.getMimeDecoder().decode(rootDebugBase64.readText().trim())
                    if (bytes.isNotEmpty()) rootDebugKeystore.writeBytes(bytes)
                }
            }
            if (debugKeystoreReadable()) {
                create("debugConfig") {
                    storeFile = rootDebugKeystore
                    storePassword = "android"
                    keyAlias = "androiddebugkey"
                    keyPassword = "android"
                }
            }
        }
        if (hayalSigningReady) create("release") {
            storeFile = file(System.getenv("HAYALOS_KEYSTORE_PATH")!!)
            storePassword = System.getenv("HAYALOS_STORE_PASSWORD")!!
            keyAlias = System.getenv("HAYALOS_KEY_ALIAS")!!
            keyPassword = System.getenv("HAYALOS_KEY_PASSWORD")!!
            enableV1Signing = true
            enableV2Signing = true
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug.${ciRunNumber ?: "local"}"
            // Keep CI debug updates installable over one another when the persistent signing key is configured.
            signingConfig = when {
                hayalSigningReady -> signingConfigs.getByName("release")
                signingConfigs.findByName("debugConfig") != null -> signingConfigs.getByName("debugConfig")
                else -> signingConfigs.getByName("debug")
            }
        }
        release {
            versionNameSuffix = ciRunNumber?.let { "-ci.$it" } ?: ""
            if (hayalSigningReady) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    lint {
        ignoreTestSources = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    sourceSets["main"].java.srcDir(rootProject.file("component-api/src/main/java"))
    sourceSets["main"].assets.srcDir(layout.buildDirectory.dir("generated/voskAssets"))
    sourceSets["main"].aidl.srcDir(rootProject.file("component-api/src/main/aidl"))
    buildFeatures { compose = true; buildConfig = true; aidl = true }
    packaging {
        resources {
            excludes += listOf("/META-INF/{AL2.0,LGPL2.1}", "org/bouncycastle/pqc/**")
        }
        jniLibs {
            useLegacyPackaging = true
            // JNA also ships obsolete ABIs which the other native engines do not support.
            excludes += setOf("**/armeabi/libjnidispatch.so", "**/mips/libjnidispatch.so", "**/mips64/libjnidispatch.so")
        }
    }
}

dependencies {
    // Resumable GitHub release downloads and system-installer handoff are maintained in :updater.
    implementation(project(":updater"))
    implementation(platform("androidx.compose:compose-bom:2025.01.00"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    implementation("androidx.datastore:datastore-preferences:1.1.2")
    implementation("androidx.room:room-runtime:2.8.5")
    implementation("androidx.room:room-ktx:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    // Verify APK signer certificates directly; Android TV vendor PackageManager APIs can omit archive signatures.
    implementation("com.android.tools.build:apksig:8.7.3")
    implementation("com.google.android.gms:play-services-auth:22.0.0")
    implementation("com.google.android.gms:play-services-cast-framework:22.0.0")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation("com.alphacephei:vosk-android:0.3.47")
    implementation("net.java.dev.jna:jna:5.13.0@aar")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Apache-2.0 prebuilt WebRTC core used for consent-based HayCast screen streaming.
    implementation("io.getstream:stream-webrtc-android:1.3.9")
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("com.google.zxing:core:3.5.3")
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    implementation("io.github.michaldvorak-gemalto:jp2-android:1.0.5")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.1")
    implementation("androidx.media3:media3-exoplayer-smoothstreaming:1.11.1")
    implementation("androidx.media3:media3-exoplayer-rtsp:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")
    implementation("com.pierfrancescosoffritti.androidyoutubeplayer:core:13.1.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.01.00"))
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}

val prepareBundledSpeechModel by tasks.registering {
    val archive = layout.buildDirectory.file("generated/voskAssets/vosk-model-small-tr-0.3.zip")
    outputs.file(archive)
    doLast {
        val target = archive.get().asFile
        target.parentFile.mkdirs()
        val temp = File(target.parentFile, "model.partial")
        val expected = "8c8d07cec1bce31add14967c16891c84152cdf76d391e33c08278119b9ea96e5"
        try {
            val connection = URI("https://alphacephei.com/vosk/models/vosk-model-small-tr-0.3.zip").toURL().openConnection().apply { connectTimeout = 20000; readTimeout = 120000 }
            val digest = MessageDigest.getInstance("SHA-256")
            connection.getInputStream().use { input -> temp.outputStream().use { output ->
                val buffer = ByteArray(65536)
                var total = 0L
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    check(total <= 64L * 1024 * 1024)
                    digest.update(buffer, 0, n); output.write(buffer, 0, n)
                }
            } }
            check(digest.digest().joinToString("") { "%02x".format(it) } == expected) { "Türkçe ses modeli SHA-256 uyuşmuyor." }
            temp.copyTo(target, overwrite = true)
        } finally { temp.delete() }
    }
}
tasks.named("preBuild") { dependsOn(prepareBundledSpeechModel) }

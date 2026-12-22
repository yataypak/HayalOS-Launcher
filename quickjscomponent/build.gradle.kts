plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val signingReady = listOf("HAYALOS_KEYSTORE_PATH", "HAYALOS_STORE_PASSWORD", "HAYALOS_KEY_ALIAS", "HAYALOS_KEY_PASSWORD").all { !System.getenv(it).isNullOrBlank() }
android {
    namespace = "com.hayalos.components.quickjs"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.hayalos.launcher.component.quickjs"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    signingConfigs {
        if (signingReady) create("release") {
            storeFile = file(System.getenv("HAYALOS_KEYSTORE_PATH")!!)
            storePassword = System.getenv("HAYALOS_STORE_PASSWORD")!!
            keyAlias = System.getenv("HAYALOS_KEY_ALIAS")!!
            keyPassword = System.getenv("HAYALOS_KEY_PASSWORD")!!
            enableV1Signing = true
            enableV2Signing = true
        }
    }
    buildTypes {
        release {
            if (signingReady) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
    buildFeatures { aidl = true }
    sourceSets["main"].aidl.srcDir(rootProject.file("component-api/src/main/aidl"))
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
        jniLibs { useLegacyPackaging = true }
    }
}
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("io.github.dokar3:quickjs-kt-android:1.0.0-alpha13")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}

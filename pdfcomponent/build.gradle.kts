plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val signingReady = listOf("HAYALOS_KEYSTORE_PATH", "HAYALOS_STORE_PASSWORD", "HAYALOS_KEY_ALIAS", "HAYALOS_KEY_PASSWORD").all { !System.getenv(it).isNullOrBlank() }
android {
    namespace = "com.hayalos.components.pdf"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.hayalos.launcher.component.pdf"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "2.0"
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
        resources { excludes += listOf("/META-INF/{AL2.0,LGPL2.1}", "org/bouncycastle/pqc/**") }
        jniLibs { useLegacyPackaging = true }
    }
}
dependencies {
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    // PDFBox JPXFilter uses this real JPEG2000 decoder.
    implementation("io.github.michaldvorak-gemalto:jp2-android:1.0.5")
}

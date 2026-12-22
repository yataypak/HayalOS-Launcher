# Binary contracts outside R8's view (speech APK, Shizuku user service, native callbacks).
-keep class com.hayalos.components.api.** { *; }
-keep class com.hayalos.launcher.HayalShizukuUserService { *; }
-keep class org.webrtc.** { *; }
-keep class com.dokar.quickjs.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keep class * extends com.google.gson.reflect.TypeToken
-keep class com.google.gson.reflect.TypeToken
-keep class com.hayalos.launcher.**RemoteProfile** { *; }

# JPEG2000 JNI callbacks and PDFBox JPX decoder.
-keep class com.gemalto.jp2.** { *; }

# Target R8 optimization exceptions for HayTvPlayer / player classes to prevent register verification errors (VerifyError)
-keep class com.hayalos.launcher.HayTvPlayerKt { *; }
-keepclassmembers class com.hayalos.launcher.HayTvPlayerKt { *; }
-keep class com.hayalos.launcher.HayTv** { *; }
-keepclassmembers class com.hayalos.launcher.HayTv** { *; }
-keepattributes SourceFile,LineNumberTable,LocalVariableTable

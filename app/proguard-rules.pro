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

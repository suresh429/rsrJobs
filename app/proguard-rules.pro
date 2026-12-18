# ── Stack traces: keep file names and line numbers ───────────────────────────
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Kotlin metadata (needed for reflection) ───────────────────────────────────
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }
-dontwarn kotlin.**

# ── Firestore POJO field names ────────────────────────────────────────────────
# Firestore deserializes by field name — keep fields but allow class/method obfuscation
-keepclassmembers class com.suresh.rsr.data.model.** { <fields>; }
# Keep @DocumentId annotated fields
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
}

# ── App entry points (Activity, Service, BroadcastReceiver) ───────────────────
# Android framework instantiates these by name via AndroidManifest
-keep class com.suresh.rsr.MainActivity { *; }
-keep class com.suresh.rsr.RsrMessagingService { *; }
-keep class com.suresh.rsr.receiver.ConnectivityReceiver { *; }
-keep class com.suresh.rsr.singleton.AppController { *; }

# ── Suppress warnings for libs that bundle their own rules ────────────────────
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.compose.**
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn kotlinx.coroutines.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ── Stack traces: keep file names and line numbers ───────────────────────────
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Kotlin metadata (needed for reflection) ───────────────────────────────────
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }
-dontwarn kotlin.**

# ── Firestore data model classes ─────────────────────────────────────────────
# Firestore's BeanMapper uses reflection to find public getter methods (getXxx/isXxx).
# R8 renames those methods and the class itself, so Firestore sees "no properties to
# serialize" on the obfuscated class (e.g. "ui1"). Keep everything so reflection works.
-keep class com.suresh.rsr.data.model.** { *; }
# Keep @DocumentId annotated fields (belt-and-suspenders)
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

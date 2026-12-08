# MindRush Release R8 / ProGuard Rules

# Preserve line numbers for readable crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database & Entities
-keep class me.mindrush.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Cloud Models & Domain Models (Firestore / Serialization)
-keep class me.mindrush.data.cloud.** { *; }
-keep class me.mindrush.model.** { *; }

# Jetpack Credential Manager & Google Identity Services
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Kotlin Metadata & Coroutines
-keepattributes *Annotation*,InnerClasses,Signature
-dontwarn kotlinx.coroutines.**

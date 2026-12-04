# MindRush Offline v1.0 R8 / ProGuard Rules

# Preserve line numbers for readable crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database & Entities
-keep class me.mindrush.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Kotlin Metadata & Coroutines
-keepattributes *Annotation*,InnerClasses,Signature
-dontwarn kotlinx.coroutines.**

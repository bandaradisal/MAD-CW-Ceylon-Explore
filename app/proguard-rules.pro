# Ceylon Explorer ProGuard / R8 Rules

# Kotlin Coroutines
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepclassmembers class kotlinx.coroutines.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep class com.ceylonexplorer.tourism.data.local.entities.** { *; }
-keep class com.ceylonexplorer.tourism.data.local.dao.** { *; }

# Gson & Data Transfer Objects
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class com.ceylonexplorer.tourism.data.remote.dto.** { *; }
-keep class com.ceylonexplorer.tourism.domain.model.** { *; }

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Firebase & Play Services
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Coil Image Loading
-keep class coil.** { *; }

# WorkManager
-keep class * extends androidx.work.Worker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }

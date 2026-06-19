# ProGuard / R8 — règles spécifiques à TourismUp RCA
#
# CORRECTION : ce fichier était référencé dans app/build.gradle.kts
# (proguardFiles ... "proguard-rules.pro") mais absent du pack original.
# Sans lui, un build "release" avec isMinifyEnabled = true échoue car Gradle
# ne trouve pas le fichier de règles déclaré.

# Kotlinx Serialization — conserver les classes de données utilisées avec @Serializable
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Conserver les entités Room et DTOs Retrofit (sérialisés en JSON)
-keep,includedescriptorclasses class com.tourismup.rca.data.local.entity.**$$serializer { *; }
-keepclassmembers class com.tourismup.rca.data.local.entity.** {
    *** Companion;
}
-keepclasseswithmembers class com.tourismup.rca.data.local.entity.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.tourismup.rca.data.remote.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Retrofit / OkHttp (règles standard recommandées par la documentation officielle)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes Signature, Exceptions
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Hilt / Dagger génère son propre code, ne pas l'obscurcir
-dontwarn com.google.errorprone.annotations.**

# Mapbox
-keep class com.mapbox.** { *; }
-dontwarn com.mapbox.**

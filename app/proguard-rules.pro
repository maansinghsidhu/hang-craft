# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.hangcraft.**$$serializer { *; }
-keepclassmembers class com.northfield.hangcraft.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.hangcraft.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep class com.northfield.hangcraft.data.local.** { *; }
-dontwarn androidx.room.**

# Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.** { *; }
-keepclassmembers class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# CameraX
-keep class androidx.camera.** { *; }
-keepclassmembers class * implements androidx.camera.core.impl.ConfigProvider { *; }

# Jetpack Glance Widgets
-keep class com.northfield.hangcraft.widget.** { *; }
-keep class androidx.glance.** { *; }

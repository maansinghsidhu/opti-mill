# OptiMill R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.optimill.**$$serializer { *; }
-keepclassmembers class com.northfield.optimill.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.optimill.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class com.northfield.optimill.** { <init>(...); }
-keepclassmembers class com.northfield.optimill.** {
    @androidx.room.Embedded <fields>;
    @androidx.room.Relation <fields>;
}

# Play Billing Library v8
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepclassmembers class com.northfield.optimill.data.remote.** { *; }
-dontwarn com.google.firebase.**

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.optimill.widget.** { *; }

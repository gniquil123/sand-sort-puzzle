# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.sandsort.puzzle.**$$serializer { *; }
-keepclassmembers class com.sandsort.puzzle.** {
    *** Companion;
}
-keepclasseswithmembers class com.sandsort.puzzle.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Kotlinx Serialization generated classes for type-safe navigation routes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.chemstudio.md3.ui.navigation.**$$serializer { *; }
-keepclassmembers class com.chemstudio.md3.ui.navigation.** {
    *** Companion;
}

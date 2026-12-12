# Keep kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.arrowpuzzle.offline.engine.**$$serializer { *; }
-keepclassmembers class com.arrowpuzzle.offline.engine.** {
    *** Companion;
}
-keepclasseswithmembers class com.arrowpuzzle.offline.engine.** {
    kotlinx.serialization.KSerializer serializer(...);
}

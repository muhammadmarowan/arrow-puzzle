# Keep transparent open-source symbol names for clean Play Protect static analysis while shrinking unused code
-dontobfuscate
-keepattributes *Annotation*, InnerClasses, SourceFile, LineNumberTable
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

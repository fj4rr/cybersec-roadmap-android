# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers @kotlinx.serialization.Serializable class id.malquest.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class id.malquest.app.data.Progress { *; }
-keep class id.malquest.app.data.Progress$$serializer { *; }

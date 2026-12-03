# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers @kotlinx.serialization.Serializable class id.bedahmalware.app.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class id.bedahmalware.app.data.Progress { *; }
-keep class id.bedahmalware.app.data.Progress$$serializer { *; }

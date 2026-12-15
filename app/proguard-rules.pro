###############################################################################
# Unlock Docs — R8 / ProGuard rules for Android release
###############################################################################

# --- App entry points --------------------------------------------------------
-keep class com.unlock.docs.unlockdocs.MainActivity { *; }
-keep class com.unlock.docs.core.** { *; }
-keep class com.unlock.docs.core.format.** { *; }
-keep class com.unlock.docs.utils.** { *; }
-keep class com.unlock.docs.i18n.** { *; }
-keep class com.unlock.docs.ui.** { *; }

# --- Compose -----------------------------------------------------------------
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.tooling.preview.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keep class unlockdocs.composeapp.generated.resources.** { *; }
-keep class org.jetbrains.compose.resources.** { *; }

# --- Kotlin / Coroutines / datetime ------------------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**
-keep class kotlinx.datetime.** { *; }
-keepclassmembers class * {
    @org.jetbrains.annotations.NotNull <fields>;
    @org.jetbrains.annotations.Nullable <fields>;
}
-keepclasseswithmembernames class * {
    native <methods>;
}
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeInvisibleAnnotations, AnnotationDefault
-keepattributes *Annotation*

# --- Zip4j -------------------------------------------------------------------
-keep class net.lingala.zip4j.** { *; }
-dontwarn net.lingala.zip4j.**

# --- Apache POI / OOXML / XMLBeans / Commons ---------------------------------
# Runtime unlock path: POIFS encryption (Decryptor/EncryptionInfo) + Zip4j.
-keep class org.apache.poi.** { *; }
-keep class org.apache.xmlbeans.** { *; }
-keep class org.openxmlformats.** { *; }
-keep class schemasMicrosoftComOfficeExcel.** { *; }
-keep class schemasMicrosoftComOfficeOffice.** { *; }
-keep class schemasMicrosoftComOfficePowerpoint.** { *; }
-keep class schemasMicrosoftComVml.** { *; }
-keep class com.microsoft.schemas.** { *; }
-keep class org.etsi.uri.** { *; }
-keep class org.w3.** { *; }
-keep class com.graphbuilder.** { *; }
-keep class com.zaxxer.sparsebits.** { *; }
-keep class org.apache.commons.compress.** { *; }
-keep class org.apache.commons.collections4.** { *; }
-keep class org.apache.commons.io.** { *; }
-keep class org.apache.commons.math3.** { *; }
-keep class org.apache.commons.codec.** { *; }
-keep class org.apache.logging.log4j.** { *; }
-keep class org.apache.commons.logging.** { *; }
-keep class * extends org.apache.poi.poifs.crypt.Decryptor { *; }
-keep class * extends org.apache.poi.poifs.crypt.Encryptor { *; }
-keep class * extends org.apache.poi.poifs.crypt.EncryptionInfoBuilder { *; }

###############################################################################
# Genuinely absent optional classes referenced by POI / Commons Compress /
# Log4j / XMLBeans bytecode. Not used by ZIP/Office password verification.
###############################################################################
-dontwarn aQute.bnd.annotation.**
-dontwarn com.github.javaparser.**
-dontwarn com.github.luben.**
-dontwarn com.microsoft.schemas.**
-dontwarn de.rototor.pdfbox.**
-dontwarn edu.umd.cs.**
-dontwarn javax.xml.crypto.**
-dontwarn kotlinx.serialization.**
-dontwarn net.sf.saxon.**
-dontwarn org.apache.batik.**
-dontwarn org.apache.jcp.**
-dontwarn org.apache.maven.**
-dontwarn org.apache.pdfbox.**
-dontwarn org.apache.tools.**
-dontwarn org.apache.xml.security.**
-dontwarn org.apache.xml.serializer.**
-dontwarn org.apache.xerces.**
-dontwarn org.brotli.dec.**
-dontwarn org.etsi.uri.**
-dontwarn org.objectweb.asm.**
-dontwarn org.openxmlformats.**
-dontwarn org.osgi.**
-dontwarn org.tukaani.xz.**
-dontwarn org.w3.**
-dontwarn schemasMicrosoftCom**
-dontwarn org.apache.xmlbeans.impl.schema.PathResourceLoader
-dontwarn org.apache.logging.log4j.**
-dontwarn org.apache.commons.compress.archivers.sevenz.**
-dontwarn org.apache.commons.compress.compressors.xz.**
-dontwarn org.apache.commons.compress.compressors.lzma.**
-dontwarn org.apache.commons.compress.compressors.brotli.**
-dontwarn org.apache.commons.compress.harmony.**
-dontwarn com.graphbuilder.**
-dontwarn com.zaxxer.sparsebits.**

# Desktop / JEE APIs not present on Android
-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn javax.imageio.**
-dontwarn javax.xml.bind.**
-dontwarn javax.xml.stream.**
-dontwarn javax.activation.**
-dontwarn jakarta.xml.bind.**
-dontwarn jakarta.activation.**
-dontwarn org.ietf.jgss.**
-dontwarn sun.misc.**
-dontwarn sun.security.**
-dontwarn com.sun.**
-dontwarn org.w3c.dom.**
-dontwarn org.xml.sax.**
-dontwarn org.apache.log4j.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn org.bouncycastle.**

# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Preserve stack trace readability for crash debugging
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*

# Sherpa-ONNX offline neural TTS (JNI bindings & native config structs must not be stripped)
-keep class com.k2fsa.sherpa.onnx.** { *; }
-keepclassmembers class com.k2fsa.sherpa.onnx.** {
    native <methods>;
    *;
}

# Apache Commons Compress (used for one-time .tar.bz2 voice pack extraction)
-dontwarn org.apache.commons.compress.**
-dontwarn com.github.luben.zstd.**
-dontwarn org.tukaani.xz.**
-dontwarn org.brotli.**

# Coil GIF / Image decoding safety
-keep class coil.** { *; }
-dontwarn coil.**

# Lottie animations
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# Reminder broadcast receivers
-keep public class com.example.reminder.** { *; }

# Firebase optional libraries (safe when google-services.json is absent)
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Add project specific ProGuard rules here.
# Keep PULSO domain models and codec intact if minification/R8 is enabled for release builds.
-keep class com.example.domain.** { *; }
-keep class com.example.data.PulsoJsonCodec { *; }
-keep class com.example.data.PulsoJsonCodec$* { *; }

# Preserve source file & line numbers for readable crash diagnostics.
-keepattributes SourceFile,LineNumberTable

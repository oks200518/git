# Codex ProGuard Rules

# Keep Room entities
-keep class com.codex.app.data.db.entities.** { *; }

# Keep data classes used with Gson/serialization
-keepattributes Signature
-keepattributes *Annotation*

# General Android
-keep class androidx.** { *; }
-dontwarn androidx.**

# Keep Firestore models and annotations intact when R8/ProGuard minification is enabled
-keepattributes *Annotation*
-keepclassmembers class com.example.data.model.** { *; }
-keep class com.example.data.model.** { *; }

# Keep Firestore models and annotations intact when R8/ProGuard minification is enabled
-keepattributes *Annotation*
-keepclassmembers class com.aistudio.aethelgard.kxrqzp.data.model.** { *; }
-keep class com.aistudio.aethelgard.kxrqzp.data.model.** { *; }

# TryOn ProGuard Rules
-keepattributes *Annotation*,InnerClasses,Signature
-keep class com.tryon.app.domain.model.** { *; }
-keep class com.tryon.app.data.api.** { *; }
-dontwarn javax.annotation.**

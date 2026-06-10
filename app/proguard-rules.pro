# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.foodieai.app.data.model.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**

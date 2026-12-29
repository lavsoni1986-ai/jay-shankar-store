# Preserve generic type signatures and inner/enclosing class metadata for Retrofit & Gson
-keepattributes Signature, InnerClasses, EnclosingMethod

# Keep Gson SerializedName annotation and any fields annotated with it
-keepattributes *Annotation*
-keep class com.google.gson.annotations.SerializedName { *; }
-keepclassmembers,allowshrinking,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep Store API DTOs and Retrofit service interface intact for Gson reflection
-keep class com.bharatos.jayshankarstore.data.remote.** { *; }
-keepclassmembers class com.bharatos.jayshankarstore.data.remote.** { *; }

# Keep generic TypeToken subclasses used by Gson
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

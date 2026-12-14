-keepattributes Signature
-keep class com.ajkeramolnama.app.data.remote.** { *; }
-keep class com.ajkeramolnama.app.data.model.** { *; }
-keep class com.ajkeramolnama.app.update.** { *; }
-keep class com.ajkeramolnama.app.util.AmolFirebaseMessagingService { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

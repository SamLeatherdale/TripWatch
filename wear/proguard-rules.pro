# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# https://stackoverflow.com/questions/78489838/unable-to-get-route-object-from-currentbackstackentry-in-compose-navigation-outs
-keepnames class com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
-keepnames class * extends com.samleatherdale.tripwatch.wear.ui.activity.main.MainActivityRoute
-keepnames class com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
-keepnames class * extends com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsScreenRoute
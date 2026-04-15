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

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile


#PRZED OBFUSKACJĄ
# 1. Zachowanie modeli danych dla Firebase
#-keep class com.example.mypets.data.** { *; }

# 2. Zachowanie klasy Pet
#-keep class com.example.mypets.domain.Pet { *; }

# 3. Zachowanie adnotacji i sygnatur
-keepattributes Signature, *Annotation*

# 4. Ignorowanie ostrzeżeń z bibliotek zewnętrznych
-dontwarn com.google.firebase.**
-dontwarn androidx.room.**

# 5. Dla Room DB
-keep class * extends androidx.room.RoomDatabase








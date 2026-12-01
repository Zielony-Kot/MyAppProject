# Firestore mapuje dokumenty na klasy modelu przez refleksję – nie wolno ich zaciemniać
-keep class com.example.mypets.domain.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

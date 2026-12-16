# R8 rules for OxyBeat release builds.
# Room, Hilt, WorkManager, Compose and CameraX ship their own consumer rules.

-keepattributes Signature, *Annotation*, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

# Entry points referenced from the manifest or from system services by name.
-keep class com.example.breathing.service.** { *; }
-keep class com.example.breathing.widget.** { *; }
-keep class com.example.breathing.logic.SleepReceiver { *; }

# Wear OS message listener is bound by the Play Services Wearable runtime.
-keep class * extends com.google.android.gms.wearable.WearableListenerService { *; }

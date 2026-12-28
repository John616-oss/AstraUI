# AstraUI ProGuard / R8 Keep Rules

# Preserve source file & line numbers for readable release crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room entities and generated database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep NotificationListenerService component referenced by AndroidManifest
-keep class com.example.core.platform.AstraNotificationListenerService { *; }

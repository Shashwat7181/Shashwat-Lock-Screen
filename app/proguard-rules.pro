# Developed & Coded by Shashwat Mishra
# ProGuard / R8 optimization rules for Shashwat Lock Screen (Release APK)

# Preserve Compose & Activity entry points
-keep class com.shashwatmishra.lockscreen.MainActivity { *; }
-keep class com.shashwatmishra.lockscreen.LockScreenActivity { *; }
-keep class com.shashwatmishra.lockscreen.LockGuardianService { *; }
-keep class com.shashwatmishra.lockscreen.GlanceDailySyncJobService { *; }
-keep class com.shashwatmishra.lockscreen.ScreenStateReceiver { *; }
-keep class com.shashwatmishra.lockscreen.BootReceiver { *; }

# Keep enum values for preference persistence
-keepclassmembers enum com.shashwatmishra.lockscreen.model.ClockStyle {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.shashwatmishra.lockscreen.model.QuickAction {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.shashwatmishra.lockscreen.model.StoryCategory {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve line numbers for clean crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

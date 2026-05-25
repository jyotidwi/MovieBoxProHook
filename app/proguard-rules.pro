# Keep the Xposed module entry point
-adaptresourcefilecontents META-INF/xposed/java_init.list
-keepattributes RuntimeVisibleAnnotations
-keep,allowobfuscation,allowoptimization public class * extends io.github.libxposed.api.XposedModule {
    public <init>(...);
    public void onPackageLoaded(...);
    public void onSystemServerLoaded(...);
}
-keep,allowoptimization,allowobfuscation @io.github.libxposed.api.annotations.* class * {
    @io.github.libxposed.api.annotations.BeforeInvocation <methods>;
    @io.github.libxposed.api.annotations.AfterInvocation <methods>;
}

# Kotlin: strip all null/param checks (saves ~10KB)
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void check*(...);
    public static void throw*(...);
    public static void checkNotNull*(...);
    public static void checkParameterIsNotNull*(...);
    public static void checkNotNullParameter*(...);
    public static void checkExpressionValueIsNotNull*(...);
    public static void checkFieldIsNotNull*(...);
}
-assumenosideeffects class java.util.Objects {
    public static ** requireNonNull(...);
}

# Strip all log calls in release
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

# Kotlin metadata annotations not needed at runtime
-dontwarn kotlin.Metadata
-dontwarn kotlin.**
-dontwarn kotlinx.**

# Aggressive R8/ProGuard optimization
-optimizationpasses 10
-mergeinterfacesaggressively
-allowaccessmodification
-repackageclasses ""
-overloadaggressively
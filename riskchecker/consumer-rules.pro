# Consumer ProGuard rules for riskchecker library
# Preserves the library's public API classes, data classes, and methods

-keep class com.example.riskchecker.RiskChecker {
    public <init>(android.content.Context);
    public com.example.riskchecker.PermissionResult getAppsByPermissions(java.util.List);
    public boolean openAppSettings(java.lang.String);
    public void scan(kotlin.jvm.functions.Function1);
}

-keep class com.example.riskchecker.PermissionResult { *; }
-keep class com.example.riskchecker.AppInfo { *; }
-keep class com.example.riskchecker.Finding { *; }
-keep class com.example.riskchecker.RiskReport { *; }

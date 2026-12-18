package io.github.libxposed.api;

// 仅用于 HOOMPC2 本地编译的最小 API 桩，运行时不打包进 APK
public interface XposedModuleInterface {
    interface ModuleLoadedParam {
        boolean isSystemServer();
        String getProcessName();
    }

    interface PackageLoadedParam {
        String getPackageName();
        android.content.pm.ApplicationInfo getApplicationInfo();
        boolean isFirstPackage();
        ClassLoader getDefaultClassLoader();
    }

    interface SystemServerStartingParam {
        ClassLoader getClassLoader();
    }
}
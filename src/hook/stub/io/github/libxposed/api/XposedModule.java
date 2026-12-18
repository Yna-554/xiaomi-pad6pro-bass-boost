package io.github.libxposed.api;

// 仅用于 HOOMPC2 本地编译的最小 API 桩，运行时不打包进 APK
public abstract class XposedModule {
    public XposedModule() {}

    public XposedInterface.HookBuilder hook(java.lang.reflect.Executable origin) {
        return new XposedInterface.HookBuilder() {
            @Override public XposedInterface.HookBuilder setPriority(int priority) { return this; }
            @Override public XposedInterface.HookHandle intercept(XposedInterface.Hooker hooker) { return new XposedInterface.HookHandle() {}; }
        };
    }

    public void log(int priority, String tag, String msg) {}
    public void log(int priority, String tag, String msg, Throwable tr) {}

    public void onModuleLoaded(XposedModuleInterface.ModuleLoadedParam param) {}
    public void onSystemServerStarting(XposedModuleInterface.SystemServerStartingParam param) {}
    public void onPackageLoaded(XposedModuleInterface.PackageLoadedParam param) {}
}
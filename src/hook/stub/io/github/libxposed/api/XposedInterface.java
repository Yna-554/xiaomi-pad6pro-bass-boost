package io.github.libxposed.api;

// 仅用于 HOOMPC2 本地编译的最小 API 桩，运行时不打包进 APK
public interface XposedInterface {
    interface Chain {
        java.lang.reflect.Executable getExecutable();
        Object getThisObject();
        java.util.List<Object> getArgs();
        Object getArg(int index);
        Object proceed() throws Throwable;
        Object proceed(Object[] args) throws Throwable;
    }

    interface Hooker {
        Object intercept(Chain chain) throws Throwable;
    }

    interface HookHandle {}

    interface HookBuilder {
        HookBuilder setPriority(int priority);
        HookHandle intercept(Hooker hooker);
    }
}
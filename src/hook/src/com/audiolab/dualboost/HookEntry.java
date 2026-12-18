package com.audiolab.dualboost;

import android.content.Context;
import android.media.AudioManager;
import android.provider.Settings;
import io.github.libxposed.api.XposedInterface.Chain;
import io.github.libxposed.api.XposedInterface.Hooker;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam;
import io.github.libxposed.api.XposedModuleInterface.PackageLoadedParam;
import io.github.libxposed.api.XposedModuleInterface.SystemServerStartingParam;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

public class HookEntry extends XposedModule {
    private static final String TAG = "AudioLabBB";
    private static final String KEY = "audio_lab_bassboost";
    private static final String KEY_READY = "audio_lab_bb_ready";
    private static final String VAL_BB = "bassboost";
    private static final String TYPE_UUID = "ec7178ec-e5e1-4432-a3f4-4657e6795210";
    private static final String IMPL_UUID = "9d4921da-8225-4f29-aefa-39537a04bcaa";
    private static final String EXTRA_FILE = "/data/vendor/dolby/dax-extra.xml";
    private static HookEntry INSTANCE;

    /** OEM extra tuning 是否可用：优先读 Settings.Global ready 标记（MiSound 无权访问 vendor 目录），
     *  其次尝试直接读文件（system_server 可读）。不可用时自动退回原厂两选项逻辑 */
    private static boolean extraAvail(Context ctx) {
        if (ctx != null) {
            try { if (Settings.Global.getInt(ctx.getContentResolver(), KEY_READY, 0) == 1) return true; }
            catch (Throwable ignore) {}
        }
        try {
            java.io.File f = new java.io.File(EXTRA_FILE);
            return f.isFile() && f.length() > 1000;
        } catch (Throwable t) { return false; }
    }

    public HookEntry() { INSTANCE = this; }

    private static void logi(String s) {
        try { android.util.Log.i(TAG, s); } catch (Throwable ignore) {}
        try { if (INSTANCE != null) INSTANCE.log(android.util.Log.INFO, TAG, s); } catch (Throwable ignore) {}
    }

    private static void loge(String s, Throwable t) {
        try { android.util.Log.e(TAG, s, t); } catch (Throwable ignore) {}
        try { if (INSTANCE != null) INSTANCE.log(android.util.Log.ERROR, TAG, s, t); } catch (Throwable ignore) {}
    }

    private static String mapBass(String dev) {
        if (dev == null) return "speaker_bb";
        if ("speaker_volume_low".equals(dev)) return "speaker_bb_low";
        if ("speaker_volume_high".equals(dev)) return "speaker_bb_high";
        if ("speaker_portrait".equals(dev)) return "speaker_bb_portrait";
        if (dev.startsWith("speaker_bb")) return dev;
        return "speaker_bb";
    }

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        logi("onModuleLoaded sys=" + param.isSystemServer() + " proc=" + param.getProcessName());
    }

    @Override
    public void onSystemServerStarting(SystemServerStartingParam param) {
        logi("onSystemServerStarting");
        try { hookSystem(param.getClassLoader()); } catch (Throwable t) { loge("hookSystem fail", t); }
    }

    @Override
    public void onPackageLoaded(PackageLoadedParam param) {
        String pkg = param.getPackageName();
        logi("onPackageLoaded pkg=" + pkg + " first=" + param.isFirstPackage());
        try {
            if ("com.miui.misound".equals(pkg)) {
                String vc = null;
                try {
                    Object ai = param.getApplicationInfo();
                    Method m = ai.getClass().getMethod("getLongVersionCode");
                    vc = String.valueOf(m.invoke(ai));
                } catch (Throwable t) {
                    try { vc = String.valueOf(getField(param.getApplicationInfo(), "versionCode")); } catch (Throwable ignore) {}
                }
                logi("misound versionCode=" + vc);
                if (!"251117".equals(vc)) { logi("misound version mismatch, skip hook"); return; }
                ClassLoader cl = param.getDefaultClassLoader();
                try { hookMiSound(cl); } catch (Throwable t) { loge("hookMiSound fail", t); }
                try { hookMiSoundFW(cl); } catch (Throwable t) { loge("hookMiSoundFW fail", t); }
            }
        } catch (Throwable t) { loge("onPackageLoaded hook fail", t); }
    }

    // ================= system_server =================
    private void hookSystem(ClassLoader cl) throws Throwable {
        Class<?> aec = Class.forName("android.media.audiofx.AudioEffectCenter", false, cl);
        Method m = findMethod(aec, "setSelectedTuningDevice", new Class<?>[]{int.class, String.class});
        if (m == null) { logi("AudioEffectCenter.setSelectedTuningDevice not found"); return; }
        try { m.setAccessible(true); } catch (Throwable ignore) {}
        hook(m).intercept(new Hooker() {
            @Override public Object intercept(Chain chain) throws Throwable {
                try {
                    int port = (Integer) chain.getArg(0);
                    String dev = (String) chain.getArg(1);
                    if (port == 0) {
                        Context ctx = systemCtx(chain.getThisObject());
                        if (isBB(ctx) && extraAvail(ctx)) {
                            String mapped = mapBass(dev);
                            if (!mapped.equals(dev)) {
                                logi("system remap " + dev + " -> " + mapped);
                                return chain.proceed(new Object[]{port, mapped});
                            }
                        }
                    }
                } catch (Throwable t) { loge("system hook err", t); }
                return chain.proceed();
            }
        });
        logi("system hook installed");
    }

    private static Context systemCtx(Object thisObj) {
        Context ctx = null;
        try { ctx = (Context) getField(thisObj, "mContext"); } catch (Throwable ignore) {}
        if (ctx == null) {
            try {
                Class<?> at = Class.forName("android.app.ActivityThread");
                Method cur = at.getMethod("currentActivityThread");
                Object th = cur.invoke(null);
                Method gs = th.getClass().getMethod("getSystemContext");
                ctx = (Context) gs.invoke(th);
            } catch (Throwable ignore) {}
        }
        return ctx;
    }

    // ================= com.miui.misound : t.h (HeadsetSettings) =================
    private void hookMiSound(ClassLoader cl) throws Throwable {
        Class<?> th;
        try { th = Class.forName("t.h", false, cl); } catch (Throwable t) { logi("t.h not present: " + t); return; }
        Method v0 = findMethod(th, "V0", new Class<?>[0]);
        Method k0 = findMethod(th, "K0", new Class<?>[0]);
        Method i0 = findMethod(th, "I0", new Class<?>[]{Object.class});
        if (v0 == null || i0 == null) { logi("t.h methods missing v0=" + (v0 != null) + " i0=" + (i0 != null)); return; }
        for (Method m : new Method[]{v0, k0, i0}) { try { if (m != null) m.setAccessible(true); } catch (Throwable ignore) {} }

        if (v0 != null) {
            hook(v0).intercept(new Hooker() {
                @Override public Object intercept(Chain chain) throws Throwable {
                    Object r = chain.proceed();
                    try { afterV0(chain.getThisObject()); } catch (Throwable t) { loge("V0 after err", t); }
                    return r;
                }
            });
        }
        if (k0 != null) {
            hook(k0).intercept(new Hooker() {
                @Override public Object intercept(Chain chain) throws Throwable {
                    Object r = chain.proceed();
                    try { afterK0(chain.getThisObject()); } catch (Throwable t) { loge("K0 after err", t); }
                    return r;
                }
            });
        }
        hook(i0).intercept(new Hooker() {
            @Override public Object intercept(Chain chain) throws Throwable {
                Object self = chain.getThisObject();
                Object[] args = chain.getArgs().toArray();
                boolean wantBB = false;
                Context ctx = getCtx(self);
                try {
                    String arg = String.valueOf(args[0]);
                    if (VAL_BB.equals(arg)) {
                        if (!extraAvail(ctx)) {
                            args[0] = "dolby";
                            if (ctx != null) setBB(ctx, false);
                            logi("H select bassboost but extra missing -> fallback dolby");
                        } else {
                            wantBB = true;
                            args[0] = "dolby";
                            if (ctx != null) setBB(ctx, true);
                            logi("H select bassboost -> enable dolby");
                        }
                    } else {
                        if (ctx != null) setBB(ctx, false);
                    }
                } catch (Throwable t) { loge("I0 before err", t); }
                Object r = chain.proceed(args);
                try { afterI0(self, ctx, wantBB); } catch (Throwable t) { loge("I0 after err", t); }
                return r;
            }
        });
        logi("t.h hooks installed");
    }

    private static void afterV0(Object self) throws Exception {
        Context ctx = getCtx(self);
        Object pref = getField(self, "B");
        if (pref == null || ctx == null) return;
        if (!extraAvail(ctx)) { return; }
        ensureBassEntry(pref);
        if (isBB(ctx)) {
            call(pref, "setValue", new Object[]{ VAL_BB });
            // 刷新界面时确保 Bass Boost 调音真正下发（也顺便触发 DMS 重建 DAX 库）
            try { setTuningDevice(self, 0, chooseDevice(ctx, true)); } catch (Throwable t) { loge("V0 setTuning err", t); }
        }
    }

    private static void afterK0(Object self) throws Exception {
        Object pref = getField(self, "B");
        if (pref == null) return;
        Object val = call(pref, "getValue", new Object[0]);
        if (!VAL_BB.equals(val)) return;
        Object d = getField(self, "D");
        if (d != null) {
            call(d, "setVisible", new Object[]{ Boolean.TRUE });
            call(d, "setTitle", new Object[]{ (CharSequence) "Bass Boost" });
        }
        Object s = getField(self, "S");
        if (s != null) call(s, "setVisible", new Object[]{ Boolean.TRUE });
    }

    private static void afterI0(Object self, Context ctx, boolean wantBB) throws Exception {
        if (ctx == null) return;
        if (wantBB) {
            Object pref = getField(self, "B");
            if (pref != null) call(pref, "setValue", new Object[]{ VAL_BB });
            String dev = chooseDevice(ctx, true);
            boolean ok = setTuningDevice(self, 0, dev);
            logi("H BassBoost ON -> " + dev + " ok=" + ok);
            try { call(self, "K0", new Object[0]); } catch (Throwable t) { loge("K0 call err", t); }
        } else {
            String dev = chooseDevice(ctx, false);
            boolean ok = setTuningDevice(self, 0, dev);
            logi("H BassBoost OFF -> " + dev + " ok=" + ok);
        }
    }

    // ================= com.miui.misound : t.l (HeadsetSettingsFW) =================
    private void hookMiSoundFW(ClassLoader cl) throws Throwable {
        Class<?> tl;
        try { tl = Class.forName("t.l", false, cl); } catch (Throwable t) { logi("t.l not present: " + t); return; }
        Method h0 = findMethod(tl, "H0", new Class<?>[0]);
        Method g0 = findMethod(tl, "G0", new Class<?>[0]);
        Method z0 = findMethodByCount(tl, "z0", 2);
        if (h0 == null || z0 == null) { logi("t.l methods missing h0=" + (h0 != null) + " z0=" + (z0 != null)); return; }
        logi("t.l cl=" + tl.getClassLoader() + " sameCl=" + (tl.getClassLoader() == cl) + " h0=" + h0);
        for (Method m : new Method[]{h0, g0, z0}) { try { if (m != null) m.setAccessible(true); } catch (Throwable ignore) {} }

        hook(h0).intercept(new Hooker() {
            @Override public Object intercept(Chain chain) throws Throwable {
                Object r = chain.proceed();
                try { afterFWH0(chain.getThisObject()); } catch (Throwable t) { loge("H0 after err", t); }
                return r;
            }
        });
        if (g0 != null) {
            hook(g0).intercept(new Hooker() {
                @Override public Object intercept(Chain chain) throws Throwable {
                    Object r = chain.proceed();
                    try { afterFWG0(chain.getThisObject()); } catch (Throwable t) { loge("G0 after err", t); }
                    return r;
                }
            });
        }
        hook(z0).intercept(new Hooker() {
            @Override public Object intercept(Chain chain) throws Throwable {
                Object self = chain.getThisObject();
                Object[] args = chain.getArgs().toArray();
                Context ctx = getCtx(self);
                boolean wantBB = false;
                boolean isEffectPref = false;
                Object prefField = getField(self, "F");
                if (prefField != null && args.length > 1 && prefField == args[0]) {
                    isEffectPref = true;
                    try {
                        String v = String.valueOf(args[1]);
                        if (VAL_BB.equals(v)) {
                            if (!extraAvail(ctx)) {
                                args[1] = "dolby";
                                if (ctx != null) setBB(ctx, false);
                                logi("FW select bassboost but extra missing -> fallback dolby");
                            } else {
                                wantBB = true;
                                args[1] = "dolby";
                                if (ctx != null) setBB(ctx, true);
                                logi("FW select bassboost -> enable dolby");
                            }
                        } else {
                            if (ctx != null) setBB(ctx, false);
                        }
                    } catch (Throwable t) { loge("z0 before err", t); }
                }
                Object r = chain.proceed(args);
                if (isEffectPref && ctx != null) {
                    try { afterFWSelect(self, ctx, wantBB); } catch (Throwable t) { loge("z0 after err", t); }
                }
                return r;
            }
        });
        logi("t.l hooks installed");
    }

    private static void afterFWH0(Object self) throws Exception {
        Context ctx = getCtx(self);
        Object pref = getField(self, "F");
        if (pref == null || ctx == null) return;
        if (!extraAvail(ctx)) { return; }
        ensureBassEntry(pref);
        if (isBB(ctx)) {
            call(pref, "setValue", new Object[]{ VAL_BB });
            // 刷新界面时确保 Bass Boost 调音真正下发（也顺便触发 DMS 重建 DAX 库）
            try { setTuningDevice(self, 0, chooseDevice(ctx, true)); } catch (Throwable t) { loge("H0 setTuning err", t); }
        }
    }

    private static void afterFWG0(Object self) throws Exception {
        Object pref = getField(self, "F");
        if (pref == null) return;
        Object val = call(pref, "getValue", new Object[0]);
        if (!VAL_BB.equals(val)) return;
        Object cat = getField(self, "G");
        if (cat != null) {
            call(cat, "setVisible", new Object[]{ Boolean.TRUE });
            call(cat, "setTitle", new Object[]{ (CharSequence) "Bass Boost" });
        }
        Object geq = getField(self, "J");
        if (geq != null) call(geq, "setVisible", new Object[]{ Boolean.TRUE });
    }

    private static void afterFWSelect(Object self, Context ctx, boolean wantBB) throws Exception {
        Object pref = getField(self, "F");
        if (wantBB) {
            if (pref != null) call(pref, "setValue", new Object[]{ VAL_BB });
            String dev = chooseDevice(ctx, true);
            boolean ok = setTuningDevice(self, 0, dev);
            logi("FW BassBoost ON -> " + dev + " ok=" + ok);
            try { call(self, "G0", new Object[0]); } catch (Throwable t) { loge("G0 call err", t); }
        } else {
            String dev = chooseDevice(ctx, false);
            boolean ok = setTuningDevice(self, 0, dev);
            logi("FW BassBoost OFF -> " + dev + " ok=" + ok);
        }
    }

    private static CharSequence[] readArr(Object pref, String method, String field) {
        try {
            Object r = call(pref, method, new Object[0]);
            if (r instanceof CharSequence[]) return (CharSequence[]) r;
            if (r instanceof Object[]) {
                Object[] oa = (Object[]) r; CharSequence[] out = new CharSequence[oa.length];
                for (int i = 0; i < oa.length; i++) out[i] = String.valueOf(oa[i]);
                return out;
            }
        } catch (Throwable ignore) {}
        try {
            Object r = getField(pref, field);
            if (r instanceof CharSequence[]) return (CharSequence[]) r;
            if (r instanceof Object[]) {
                Object[] oa = (Object[]) r; CharSequence[] out = new CharSequence[oa.length];
                for (int i = 0; i < oa.length; i++) out[i] = String.valueOf(oa[i]);
                return out;
            }
        } catch (Throwable ignore) {}
        return null;
    }

    private static void ensureBassEntry(Object pref) throws Exception {
        CharSequence[] entries = readArr(pref, "getEntries", "n");
        CharSequence[] values = readArr(pref, "getEntryValues", "o");
        if (entries == null || values == null) { logi("ensureBassEntry: cannot read entries " + entries + "/" + values); return; }
        if (entries == null || values == null) return;
        for (CharSequence v : values) if (VAL_BB.contentEquals(v)) return;
        int n = values.length;
        int pos = n;
        for (int i = 0; i < n; i++) if ("dolby".contentEquals(values[i])) { pos = i + 1; break; }
        CharSequence[] ne = new CharSequence[n + 1];
        CharSequence[] nv = new CharSequence[n + 1];
        for (int i = 0; i < pos; i++) { ne[i] = entries[i]; nv[i] = values[i]; }
        ne[pos] = "Bass Boost"; nv[pos] = VAL_BB;
        for (int i = pos; i < n; i++) { ne[i + 1] = entries[i]; nv[i + 1] = values[i]; }
        call(pref, "setEntries", new Object[]{ ne });
        call(pref, "setEntryValues", new Object[]{ nv });
        logi("injected Bass Boost entry");
    }

    private static boolean isBB(Context ctx) {
        try { return ctx != null && Settings.Global.getInt(ctx.getContentResolver(), KEY, 0) == 1; }
        catch (Throwable t) { loge("isBB err", t); return false; }
    }

    private static void setBB(Context ctx, boolean on) {
        try { Settings.Global.putInt(ctx.getContentResolver(), KEY, on ? 1 : 0); }
        catch (Throwable t) { loge("setBB err", t); }
    }

    private static Context getCtx(Object fragment) {
        try {
            Object a = call(fragment, "getActivity", new Object[0]);
            if (a instanceof Context) return (Context) a;
        } catch (Throwable ignore) {}
        try {
            Object c = call(fragment, "getContext", new Object[0]);
            if (c instanceof Context) return (Context) c;
        } catch (Throwable ignore) {}
        return null;
    }

    private static String chooseDevice(Context ctx, boolean bass) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int threshold = (max * 10) / 15;
            boolean high = cur > threshold;
            logi("volume cur=" + cur + " max=" + max + " threshold=" + threshold + " high=" + high);
            if (bass) return high ? "speaker_bb_high" : "speaker_bb_low";
            return high ? "speaker_volume_high" : "speaker_volume_low";
        } catch (Throwable t) {
            loge("chooseDevice err", t);
            return bass ? "speaker_bb" : "default_internal_speaker";
        }
    }

    private static boolean setTuningDevice(Object fragment, int port, String device) {
        // 注意：不要按字段名反射 t.h/t.l 的成员（混淆短名 d0 可能命中的是父类同名字段），
        // 统一在 MiSound 进程里临时创建 AudioEffect（UUID 固定），下发完立即 release。
        Object fx = null;
        boolean temp = false;
        {
            try {
                ClassLoader cl = fragment != null ? fragment.getClass().getClassLoader() : ClassLoader.getSystemClassLoader();
                Class<?> ae = Class.forName("android.media.audiofx.AudioEffect", false, cl);
                Constructor<?> c = ae.getDeclaredConstructor(UUID.class, UUID.class, int.class, int.class);
                c.setAccessible(true);
                fx = c.newInstance(UUID.fromString(TYPE_UUID), UUID.fromString(IMPL_UUID), 0, 0);
                temp = true;
            } catch (Throwable t) { loge("create fx err", t); }
        }
        if (fx == null) return false;
        try {
            byte[] name = device.getBytes("UTF-8");
            ByteBuffer bb = ByteBuffer.allocate(4 + name.length).order(ByteOrder.LITTLE_ENDIAN);
            bb.putInt(port);
            bb.put(name);
            Method sp = findMethod(fx.getClass(), "setParameter", new Class<?>[]{int.class, byte[].class});
            if (sp == null) { loge("setParameter not found", new RuntimeException("missing")); return false; }
            sp.setAccessible(true);
            Object r = sp.invoke(fx, Integer.valueOf(4), bb.array());
            logi("setParameter(4, port=" + port + ", dev=" + device + ") -> " + r + (temp ? " (temp fx)" : ""));
            return (r instanceof Integer) && ((Integer) r) == 0;
        } catch (Throwable t) {
            loge("setParameter err", t);
            return false;
        } finally {
            if (temp && fx != null) {
                try { call(fx, "release", new Object[0]); } catch (Throwable ignore) {}
            }
        }
    }

    // ================= reflection helpers =================
    private static Method findMethod(Class<?> clazz, String name, Class<?>[] params) {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredMethod(name, params); } catch (NoSuchMethodException ignore) {}
            c = c.getSuperclass();
        }
        return null;
    }

    private static Method findMethodByCount(Class<?> clazz, String name, int count) {
        Class<?> c = clazz;
        while (c != null) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == count) return m;
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredField(name); } catch (NoSuchFieldException ignore) {}
            c = c.getSuperclass();
        }
        return null;
    }

    private static Object getField(Object obj, String name) throws Exception {
        if (obj == null) return null;
        Field f = findField(obj.getClass(), name);
        if (f == null) return null;
        f.setAccessible(true);
        return f.get(obj);
    }

    private static Object call(Object obj, String name, Object[] args) throws Exception {
        if (obj == null) return null;
        Method found = null;
        Class<?> c = obj.getClass();
        while (c != null && found == null) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length != args.length) continue;
                boolean ok = true;
                for (int i = 0; i < pt.length; i++) {
                    if (args[i] == null) { if (pt[i].isPrimitive()) { ok = false; break; } continue; }
                    if (!wrap(pt[i]).isInstance(args[i])) { ok = false; break; }
                }
                if (ok) { found = m; break; }
            }
            c = c.getSuperclass();
        }
        if (found == null) throw new NoSuchMethodException(obj.getClass().getName() + "." + name + "/" + args.length);
        found.setAccessible(true);
        return found.invoke(obj, args);
    }

    private static Class<?> wrap(Class<?> c) {
        if (!c.isPrimitive()) return c;
        if (c == int.class) return Integer.class;
        if (c == boolean.class) return Boolean.class;
        if (c == long.class) return Long.class;
        if (c == float.class) return Float.class;
        if (c == double.class) return Double.class;
        if (c == short.class) return Short.class;
        if (c == byte.class) return Byte.class;
        if (c == char.class) return Character.class;
        return c;
    }
}
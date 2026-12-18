package com.audiolab.trigger;

import android.content.Context;
import android.media.AudioManager;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

/**
 * 无界面触发 Dolby DMS 客户端注册 / 重建 DAX 库并可选下发 tuning 设备。
 *
 * 用法（root）：
 *   app_process -Djava.class.path=/data/adb/modules/audio_lab/tools/dolby-trigger.jar \
 *     /system/bin com.audiolab.trigger.TriggerMain <mode> [timeoutMs]
 * mode:
 *   none              只创建 AudioEffect（触发 DMS 注册 / 重建 dax_sqlite3.db），不下发设备
 *   auto              重建后按当前媒体音量选择 speaker_bb_low / speaker_bb_high
 *   speaker_bb_low    重建后下发指定 tuning 设备
 *
 * 输出（最后一行）：trigger db=ok dev=<dev|none> rc=<0|...> / trigger db=timeout / trigger failed: ...
 */
public class TriggerMain {
    private static final String TYPE_UUID = "ec7178ec-e5e1-4432-a3f4-4657e6795210";
    private static final String IMPL_UUID = "9d4921da-8225-4f29-aefa-39537a04bcaa";
    private static final String DB_PATH = "/data/vendor/dolby/dax_sqlite3.db";

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "none";
        long timeout = 12000L;
        if (args.length > 1) {
            try { timeout = Long.parseLong(args[1]); } catch (Throwable ignore) {}
        }

        Class<?> ae = null;
        Object fx = null;
        try {
            ae = Class.forName("android.media.audiofx.AudioEffect");
            Constructor<?> c = null;
            try {
                c = ae.getDeclaredConstructor(UUID.class, UUID.class, int.class, int.class);
                c.setAccessible(true);
                fx = c.newInstance(UUID.fromString(TYPE_UUID), UUID.fromString(IMPL_UUID),
                        Integer.valueOf(0), Integer.valueOf(0));
            } catch (Throwable uuidErr) {
                c = ae.getDeclaredConstructor(String.class, String.class, int.class, int.class);
                c.setAccessible(true);
                fx = c.newInstance(TYPE_UUID, IMPL_UUID, Integer.valueOf(0), Integer.valueOf(0));
            }
        } catch (Throwable t) {
            System.out.println("trigger failed: create " + t);
            System.exit(2);
            return;
        }

        boolean dbOk = false;
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeout) {
            File f = new File(DB_PATH);
            if (f.isFile() && f.length() > 0) {
                dbOk = true;
                break;
            }
            try { Thread.sleep(150L); } catch (InterruptedException e) { break; }
        }

        String dev = null;
        if ("auto".equals(mode)) dev = chooseBB();
        else if (mode != null && mode.length() > 0 && !"none".equals(mode)) dev = mode;

        int rc = -1;
        if (dbOk && dev != null) {
            rc = setParam(fx, 0, dev);
        }
        try { Thread.sleep(250L); } catch (InterruptedException ignore) {}

        try {
            Method rel = ae.getMethod("release");
            rel.setAccessible(true);
            rel.invoke(fx);
        } catch (Throwable ignore) {}

        if (!dbOk) {
            System.out.println("trigger db=timeout");
            System.exit(1);
            return;
        }
        if (dev != null) {
            System.out.println("trigger db=ok dev=" + dev + " rc=" + rc);
            System.exit(rc == 0 ? 0 : 1);
            return;
        }
        System.out.println("trigger db=ok dev=none");
        System.exit(0);
    }

    private static int setParam(Object fx, int port, String device) {
        try {
            byte[] name = device.getBytes("UTF-8");
            ByteBuffer bb = ByteBuffer.allocate(4 + name.length).order(ByteOrder.LITTLE_ENDIAN);
            bb.putInt(port);
            bb.put(name);
            Method sp = fx.getClass().getMethod("setParameter", int.class, byte[].class);
            sp.setAccessible(true);
            Object r = sp.invoke(fx, Integer.valueOf(4), bb.array());
            return (r instanceof Integer) ? ((Integer) r).intValue() : -99;
        } catch (Throwable t) {
            return -98;
        }
    }

    private static String chooseBB() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method cur = at.getMethod("currentActivityThread");
            Object th = cur.invoke(null);
            if (th == null) {
                Method sm = at.getMethod("systemMain");
                th = sm.invoke(null);
            }
            Method gs = at.getMethod("getSystemContext");
            Context ctx = (Context) gs.invoke(th);
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int vol = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int threshold = (max * 10) / 15;
            boolean high = vol > threshold;
            return high ? "speaker_bb_high" : "speaker_bb_low";
        } catch (Throwable t) {
            return "speaker_bb_low";
        }
    }
}
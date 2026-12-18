package com.folkshell.shell.tuner

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 双杜比 Bass Boost 配套 Hook（Xposed / Vector 模块，包名 com.audiolab.dualboost）。
 * Hook APK 作为 App asset 内置，由调音台用 root 覆盖安装/更新（同签名 debug.jks，保留激活状态）。
 */
object DualBoostHook {
    const val PKG = "com.audiolab.dualboost"
    const val VERSION_CODE = 8
    const val VERSION_NAME = "1.0.0"
    private const val TMP = "/data/local/tmp/audio-lab-dualboost-hook.apk"

    /** 已安装 Hook 的 versionCode；未安装/读取失败返回 0 */
    suspend fun installedVersionCode(): Int {
        val t = Root.run("dumpsys package $PKG 2>/dev/null | grep -m1 'versionCode='")
        return Regex("""versionCode=(\d+)""").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    /** 确保内置 Hook 已安装且为当前版本；返回给 UI 看的状态文案 */
    suspend fun ensureInstalled(context: Context): String {
        val cur = installedVersionCode()
        if (cur >= VERSION_CODE) return "已安装 v$cur ✓"
        val bytes = withContext(Dispatchers.IO) {
            try {
                context.assets.open("dualboost-hook.apk").use { it.readBytes() }
            } catch (e: Exception) {
                null
            }
        } ?: return "内置 APK 缺失"
        if (!Root.writeRootBytes(TMP, bytes)) return "写入临时 APK 失败"
        val r = Root.run("pm install -r -t $TMP 2>&1; rm -f $TMP 2>/dev/null")
        val now = installedVersionCode()
        return if (now >= VERSION_CODE) {
            "已安装 v$now ✓"
        } else {
            "安装失败：" + r.replace("\n", " ").takeLast(100)
        }
    }
}

/** 打开系统「音质音效」设置页（MiSound），让用户把「音效选择」设为 Bass Boost */
fun openSoundEffect(context: Context): Boolean {
    val cn = ComponentName("com.miui.misound", "com.miui.misound.HeadsetSettingsActivity")
    return try {
        val i = Intent().apply {
            component = cn
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(i)
        true
    } catch (t: Throwable) {
        try {
            val i = Intent().apply {
                setClassName("com.miui.misound", "com.miui.misound.HeadsetSettingsActivity")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(i)
            true
        } catch (t2: Throwable) {
            false
        }
    }
}
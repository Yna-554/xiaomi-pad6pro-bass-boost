package com.folkshell.shell.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.folkshell.shell.data.Settings

/**
 * 触感反馈。
 *
 * 统一走 VibrationEffect.createOneShot，振幅可调；
 * 老设备（26+，全部支持振幅控制）无需额外降级，只在系统关闭触感时静默失败。
 */
object Haptics {

    private fun vibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun tap(context: Context, settings: Settings, fromNavBar: Boolean = false) {
        if (!settings.hapticsEnabled) return
        if (!settings.hapticsGlobal && !fromNavBar) return
        val vib = vibrator(context) ?: return
        if (!vib.hasVibrator()) return

        val amplitude = (40 + settings.hapticsIntensity.coerceIn(0f, 1f) * 215f).toInt().coerceIn(1, 255)
        val duration = (8 + settings.hapticsIntensity * 12f).toLong().coerceIn(6L, 24L)
        runCatching {
            vib.vibrate(VibrationEffect.createOneShot(duration, amplitude))
        }
    }
}

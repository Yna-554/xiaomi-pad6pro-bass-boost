package com.folkshell.shell

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.folkshell.shell.theme.FolkTheme
import com.folkshell.shell.theme.resolveDark
import com.folkshell.shell.ui.TunerShell
import com.folkshell.shell.util.LocaleUtil

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleUtil.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 系统原生启动遮罩：图标居中 + 纯色背景，转场用系统自带的淡出。
        // 必须在 super.onCreate 之前安装，系统才会接管这一帧。
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // 关掉系统给系统栏加的对比度底色：浅色主题下那条白色底就是这么来的
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        val state = (application as FolkApp).state

        // 一直盖到「设置读完 + 背景解码完」，并且至少显示 500ms，
        // 否则会看到 UI 先出来、壁纸后贴上去的空白期。
        // 上限 1.5s 是兜底：任何一步卡住都不至于把用户关在启动画面里。
        val startAt = SystemClock.uptimeMillis()
        splash.setKeepOnScreenCondition {
            val elapsed = SystemClock.uptimeMillis() - startAt
            when {
                elapsed < 500L -> true
                elapsed > 1500L -> false
                else -> !(state.loaded.value && state.backgroundReady.value)
            }
        }

        setContent {
            val settings by state.settings.collectAsStateWithLifecycle()
            val loaded by state.loaded.collectAsStateWithLifecycle()
            val typeface by state.typeface.collectAsStateWithLifecycle()
            val background by state.background.collectAsStateWithLifecycle()
            val backgroundStrong by state.backgroundStrong.collectAsStateWithLifecycle()

            // 顶栏是不透明的主题色，系统栏图标必须跟着主题深浅走，
            // 否则浅色主题配白色状态栏图标会看不见
            val dark = resolveDark(settings)
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }

            FolkTheme(settings = settings, typeface = typeface) {
                if (!loaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    )
                } else {
                    TunerShell(
                        settings = settings,
                        background = background,
                        backgroundStrong = backgroundStrong,
                    )
                }
            }
        }
    }
}

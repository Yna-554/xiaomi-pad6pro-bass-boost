package com.folkshell.shell.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.PageTransition

/**
 * 页面切换动效（FolkX 风格）。
 *
 * 五套切换方式共用一套「速度」系数：速度越高，时长越短、弹簧越硬。
 * 滑动类走物理弹簧（有轻微回弹），纯淡入类走 tween。
 * Compose 会自动遵循系统的「动画程序时长缩放」，开发者选项里关掉动画后这里也会立刻完成。
 */
object PageTransitions {

    private const val BASE_DURATION = 340

    fun durationMs(speed: Float): Int =
        (BASE_DURATION / speed.coerceIn(0.4f, 2f)).toInt().coerceIn(120, 900)

    private fun offsetSpec(speed: Float): SpringSpec<IntOffset> {
        val s = speed.coerceIn(0.4f, 2f)
        return spring(dampingRatio = 0.82f, stiffness = (460f * s * s).coerceIn(160f, 1600f))
    }

    private fun scaleSpec(speed: Float): FiniteAnimationSpec<Float> {
        val s = speed.coerceIn(0.4f, 2f)
        return spring(dampingRatio = 0.85f, stiffness = (420f * s * s).coerceIn(160f, 1500f))
    }

    fun enter(settings: Settings): EnterTransition {
        val dur = durationMs(settings.animSpeed)
        return when (settings.pageTransition) {
            PageTransition.SLIDE ->
                slideInHorizontally(offsetSpec(settings.animSpeed)) { it } +
                    fadeIn(tween(dur, delayMillis = dur / 10))

            PageTransition.DIAGONAL ->
                slideInHorizontally(offsetSpec(settings.animSpeed)) { it } +
                    slideInVertically(offsetSpec(settings.animSpeed)) { it / 6 } +
                    fadeIn(tween(dur, delayMillis = dur / 10))

            PageTransition.VERTICAL ->
                slideInVertically(offsetSpec(settings.animSpeed)) { it } +
                    fadeIn(tween(dur, delayMillis = dur / 10))

            PageTransition.FADE ->
                fadeIn(tween(dur))

            PageTransition.SPACE ->
                scaleIn(scaleSpec(settings.animSpeed), initialScale = 0.90f) +
                    fadeIn(tween(dur))
        }
    }

    fun exit(settings: Settings): ExitTransition {
        val dur = durationMs(settings.animSpeed)
        return when (settings.pageTransition) {
            PageTransition.SLIDE ->
                slideOutHorizontally(offsetSpec(settings.animSpeed)) { -it / 6 } +
                    fadeOut(tween(dur / 2))

            PageTransition.DIAGONAL ->
                slideOutHorizontally(offsetSpec(settings.animSpeed)) { -it / 8 } +
                    slideOutVertically(offsetSpec(settings.animSpeed)) { -it / 12 } +
                    fadeOut(tween(dur / 2))

            PageTransition.VERTICAL ->
                slideOutVertically(offsetSpec(settings.animSpeed)) { -it / 8 } +
                    fadeOut(tween(dur / 2))

            PageTransition.FADE ->
                fadeOut(tween(dur / 2))

            PageTransition.SPACE ->
                scaleOut(scaleSpec(settings.animSpeed), targetScale = 1.04f) +
                    fadeOut(tween(dur / 2))
        }
    }

    fun popEnter(settings: Settings): EnterTransition {
        val dur = durationMs(settings.animSpeed)
        return when (settings.pageTransition) {
            PageTransition.SLIDE ->
                slideInHorizontally(offsetSpec(settings.animSpeed)) { -it / 6 } +
                    fadeIn(tween(dur / 2))

            PageTransition.DIAGONAL ->
                slideInHorizontally(offsetSpec(settings.animSpeed)) { -it / 8 } +
                    slideInVertically(offsetSpec(settings.animSpeed)) { -it / 12 } +
                    fadeIn(tween(dur / 2))

            PageTransition.VERTICAL ->
                slideInVertically(offsetSpec(settings.animSpeed)) { -it / 8 } +
                    fadeIn(tween(dur / 2))

            PageTransition.FADE ->
                fadeIn(tween(dur / 2))

            PageTransition.SPACE ->
                scaleIn(scaleSpec(settings.animSpeed), initialScale = 1.04f) +
                    fadeIn(tween(dur / 2))
        }
    }

    fun popExit(settings: Settings): ExitTransition {
        val dur = durationMs(settings.animSpeed)
        return when (settings.pageTransition) {
            PageTransition.SLIDE ->
                slideOutHorizontally(offsetSpec(settings.animSpeed)) { it } +
                    fadeOut(tween(dur / 2))

            PageTransition.DIAGONAL ->
                slideOutHorizontally(offsetSpec(settings.animSpeed)) { it } +
                    slideOutVertically(offsetSpec(settings.animSpeed)) { it / 6 } +
                    fadeOut(tween(dur / 2))

            PageTransition.VERTICAL ->
                slideOutVertically(offsetSpec(settings.animSpeed)) { it } +
                    fadeOut(tween(dur / 2))

            PageTransition.FADE ->
                fadeOut(tween(dur / 2))

            PageTransition.SPACE ->
                scaleOut(scaleSpec(settings.animSpeed), targetScale = 0.90f) +
                    fadeOut(tween(dur / 2))
        }
    }
}

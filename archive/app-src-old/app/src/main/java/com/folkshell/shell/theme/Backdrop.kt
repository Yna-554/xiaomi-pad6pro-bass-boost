package com.folkshell.shell.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * 当前窗口的「背景快照」，用于让面板（卡片 / 顶栏 / 底栏）拥有独立于背景的材质表现。
 *
 * - [normal] 按用户设定的背景模糊度生成的位图
 * - [strong] 更强的模糊版本，供「比背景更模糊」的材质采样
 * - [rootSize] 根布局的像素尺寸，用来把控件坐标映射到背景图上
 *
 * 全部是位图采样，不依赖 RenderEffect，Android 8 以上表现一致。
 */
data class Backdrop(
    val normal: ImageBitmap? = null,
    val strong: ImageBitmap? = null,
    val rootSize: IntSize = IntSize.Zero,
) {
    val hasImage: Boolean
        get() = normal != null && rootSize.width > 0 && rootSize.height > 0
}

val LocalBackdrop = staticCompositionLocalOf { Backdrop() }

/**
 * 把背景位图「裁剪到控件当前位置」画出来。
 *
 * 背景以 ContentScale.Crop 铺满根布局，这里用同一套缩放/居中规则反推源区域，
 * 于是控件看上去就是直接从身后那块背景上抠出来的。
 *
 * [alpha] 用于在两张不同模糊度的位图之间做交叉淡化，得到连续的模糊强度。
 */
fun DrawScope.drawBackdropSlice(
    image: ImageBitmap,
    rootSize: IntSize,
    origin: IntOffset,
    targetSize: IntSize,
    alpha: Float = 1f,
) {
    if (alpha <= 0.01f) return
    if (targetSize.width <= 0 || targetSize.height <= 0) return

    val scale = max(
        rootSize.width / image.width.toFloat(),
        rootSize.height / image.height.toFloat(),
    )
    if (scale <= 0f) return

    val drawnWidth = image.width * scale
    val drawnHeight = image.height * scale
    val originX = (rootSize.width - drawnWidth) / 2f
    val originY = (rootSize.height - drawnHeight) / 2f

    val srcX = (origin.x - originX) / scale
    val srcY = (origin.y - originY) / scale

    val left = srcX.coerceIn(0f, image.width.toFloat())
    val top = srcY.coerceIn(0f, image.height.toFloat())
    val right = (srcX + targetSize.width / scale).coerceIn(0f, image.width.toFloat())
    val bottom = (srcY + targetSize.height / scale).coerceIn(0f, image.height.toFloat())
    if (right <= left || bottom <= top) return

    drawImage(
        image = image,
        srcOffset = IntOffset(left.toInt(), top.toInt()),
        srcSize = IntSize(
            (right - left).toInt().coerceAtLeast(1),
            (bottom - top).toInt().coerceAtLeast(1),
        ),
        dstOffset = IntOffset(
            ((left - srcX) * scale).roundToInt(),
            ((top - srcY) * scale).roundToInt(),
        ),
        dstSize = IntSize(
            ((right - left) * scale).roundToInt().coerceAtLeast(1),
            ((bottom - top) * scale).roundToInt().coerceAtLeast(1),
        ),
        alpha = alpha.coerceIn(0f, 1f),
        filterQuality = FilterQuality.Low,
    )
}

package com.folkshell.shell.ui.components

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import com.folkshell.shell.theme.LocalBackdrop
import com.folkshell.shell.theme.LocalIsDark
import com.folkshell.shell.theme.VenueMaterial
import com.folkshell.shell.theme.drawBackdropSlice
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** 「模糊」材质的色层比毛玻璃更薄，磨砂感才透得出来 */
private fun overlapThin(alpha: Float): Float = alpha * 0.55f

/**
 * 液态玻璃外观的标记位。真折射需要 AGSL（RenderEffect），在部分设备上渲染不出来，
 * v0.15 起所有栏统一走壁纸采样，液态玻璃 = 采样毛玻璃 + 更强的高光/内发光。
 * 保留此常量供设置页判断是否可选。
 */
val supportsLiquidGlass: Boolean
    get() = true

/**
 * 顶栏 / 底栏的材质。
 *
 * 两层结构（v0.16）：
 * 1. **壁纸采样**（与卡片、侧边栏同一套实现）：预模糊位图裁出栏身后那块，
 *    `normal` / `strong` 两档交叉淡化出模糊强度——毛玻璃的底色。
 * 2. **内容透射**：把 ShellApp 每帧实时录制的滚动内容图层，以圆盘均匀分布的
 *    十几个偏移、低透明度重复绘制（「多次偏移叠加」近似磨砂）。内容随滚动
 *    实时更新，列表里的色块滚到栏下能看到颜色透进来。直接给源图层临时设
 *    低 alpha 再 drawLayer（画完恢复）——不新建/嵌套 GraphicsLayer，也不用
 *    RenderEffect：实测该设备上嵌套合成与 RenderEffect 都会丢失内容。
 *
 * 顶栏用 [gradientBlur] 做「越往上越糊」的分段渐变；
 * [showContent]（顶栏「透出下方内容」开关）控制内容透射层是否绘制。
 */
@Composable
fun Modifier.barSurface(
    material: VenueMaterial,
    opacity: Float,
    blur: Float,
    refraction: Float,
    shape: Shape,
    cornerRadius: Dp = 0.dp,
    contentLayer: GraphicsLayer? = null,
    layerOrigin: IntOffset = IntOffset.Zero,
    gradientBlur: Boolean = false,
    showContent: Boolean = true,
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val backdrop = LocalBackdrop.current
    val dark = LocalIsDark.current
    val density = LocalDensity.current

    var origin by remember { mutableStateOf(IntOffset.Zero) }

    val radiusPx = with(density) { cornerRadius.toPx() }
    val blurAmount = blur.coerceIn(0f, 1f)
    val overlayAlpha = opacity.coerceIn(0.05f, 1f)
    val refractionAmount = refraction.coerceIn(0f, 1f)

    val liquidEnabled = material == VenueMaterial.LIQUID
    val sampling = material.samplesBackdrop && backdrop.hasImage
    // 内容透射：有实时内容图层且开关打开时才画（纯色块除外）
    val showThrough = material != VenueMaterial.SOLID && showContent

    val body = this
        .onGloballyPositioned { coordinates ->
            val p = coordinates.positionInRoot()
            origin = IntOffset(p.x.roundToInt(), p.y.roundToInt())
        }
        .clip(shape)
        .drawWithCache {
            val radius = CornerRadius(radiusPx, radiusPx)
            val path = Path().apply {
                addRoundRect(RoundRect(0f, 0f, size.width, size.height, radius))
            }
            val highlightHeight = 30.dp.toPx().coerceAtMost(size.height * 0.55f)
            val glowHeight = 26.dp.toPx().coerceAtMost(size.height * 0.55f)
            val edgeInset = 0.75.dp.toPx()
            val edgeStroke = 1.1.dp.toPx()
            val target = size.toIntSize()
            // 洩进来的内容不是主色调，色层薄一点才看得见（对齐 BLUR 材质的做法）
            val tintAlpha = if (contentLayer != null && showThrough) {
                // 内容透射开启时色层要薄，卡片颜色才透得出来
                when (material) {
                    VenueMaterial.LIQUID -> overlayAlpha * 0.60f
                    else -> overlapThin(overlayAlpha)
                }
            } else {
                when {
                    material == VenueMaterial.SOLID -> 1f
                    liquidEnabled -> overlayAlpha * 0.72f
                    material == VenueMaterial.BLUR -> overlapThin(overlayAlpha)
                    else -> overlayAlpha
                }
            }

            onDrawWithContent {
                clipPath(path) {
                    /* ---------------- 背景层：壁纸采样 ---------------- */
                    if (sampling) {
                        val normal = backdrop.normal
                        val strong = backdrop.strong
                        if (normal != null) {
                            drawBackdropSlice(normal, backdrop.rootSize, origin, target, 1f)
                        }
                        if (strong != null && blurAmount > 0.01f) {
                            drawBackdropSlice(strong, backdrop.rootSize, origin, target, blurAmount)
                        }
                    }

                    /* ---------------- 内容透射层：偏移叠加近似磨砂 ---------------- */
                    val src = contentLayer
                    if (src != null && showThrough) {
                        val relX = (layerOrigin.x - origin.x).toFloat()
                        val relY = (layerOrigin.y - origin.y).toFloat()
                        val maxRadius = 14.dp.toPx()
                        val radius = maxRadius * (0.15f + 0.85f * blurAmount)

                        // 副本透明度：N 份 alpha≈1.7/N 叠加后约等于一层完整内容
                        val samples = if (gradientBlur) 9 else 14
                        val perAlpha = (1.7f / samples).coerceAtMost(0.45f)

                        // 直接给源图层设低 alpha 后反复 drawLayer——
                        // 不新建/嵌套 GraphicsLayer（该设备上嵌套合成会丢失内容，
                        // 与 RenderEffect 失效同类），画完务必恢复原 alpha。
                        val savedAlpha = src.alpha
                        try {
                            src.alpha = perAlpha

                            fun drawCopies(r: Float) {
                                // 圆盘均匀采样（黄金角螺旋），叠加出近似各向同性的晕散
                                val golden = 2.39996323f
                                for (i in 0 until samples) {
                                    val t = (i + 0.5f) / samples
                                    val rr = r * sqrt(t)
                                    val ang = i * golden
                                    translate(relX + rr * cos(ang), relY + rr * sin(ang)) {
                                        drawLayer(src)
                                    }
                                }
                            }

                            if (gradientBlur) {
                                // 顶栏：三段「越往上越糊」
                                val third = size.height / 3f
                                clipRect(0f, 0f, size.width, third) { drawCopies(radius) }
                                clipRect(0f, third, size.width, third * 2f) { drawCopies(radius * 0.62f) }
                                clipRect(0f, third * 2f, size.width, size.height) { drawCopies(radius * 0.30f) }
                            } else {
                                drawCopies(radius)
                            }
                        } finally {
                            src.alpha = savedAlpha
                        }
                    }

                    /* ---------------- 色层 ---------------- */
                    drawRect(
                        scheme.surfaceContainer.copy(
                            alpha = if (material == VenueMaterial.SOLID) 1f else tintAlpha,
                        )
                    )

                    /* ---------------- 高光 ---------------- */
                    if (material.hasGlassEdge) {
                        val strength = when {
                            liquidEnabled -> 0.10f + 0.26f * refractionAmount
                            material == VenueMaterial.LIQUID -> 0.16f
                            else -> 0.14f
                        }
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (dark) strength * 0.55f else strength),
                                    Color.Transparent,
                                ),
                                startY = 0f,
                                endY = highlightHeight,
                            ),
                            size = Size(size.width, highlightHeight),
                        )
                    }

                    /* ---------------- 玻璃厚度 ---------------- */
                    if (material == VenueMaterial.LIQUID) {
                        val r = refractionAmount
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.05f + 0.11f * r),
                                ),
                                startY = size.height - glowHeight,
                                endY = size.height,
                            ),
                            topLeft = Offset(0f, size.height - glowHeight),
                            size = Size(size.width, glowHeight),
                        )
                        val glow = (glowHeight * 1.6f).coerceAtMost(size.height)
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    scheme.primary.copy(alpha = 0.05f + 0.12f * r),
                                ),
                                startY = size.height - glow,
                                endY = size.height,
                            ),
                            topLeft = Offset(0f, size.height - glow),
                            size = Size(size.width, glow),
                        )
                        val edgeAlpha = (if (dark) 0.16f else 0.44f) * (0.45f + 0.55f * r)
                        drawRoundRect(
                            color = Color.White.copy(alpha = edgeAlpha),
                            topLeft = Offset(edgeInset, edgeInset),
                            size = Size(
                                (size.width - edgeInset * 2).coerceAtLeast(0f),
                                (size.height - edgeInset * 2).coerceAtLeast(0f),
                            ),
                            cornerRadius = CornerRadius(
                                (radiusPx - edgeInset).coerceAtLeast(0f),
                                (radiusPx - edgeInset).coerceAtLeast(0f),
                            ),
                            style = Stroke(width = edgeStroke),
                        )
                    }
                }
                drawContent()
            }
        }

    return body.then(
        if (material.hasGlassEdge) {
            Modifier.border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.20f else 0.50f),
                        scheme.onSurface.copy(alpha = 0.05f),
                    ),
                ),
                shape = shape,
            )
        } else {
            Modifier
        },
    )
}

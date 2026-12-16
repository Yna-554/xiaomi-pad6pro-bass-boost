package com.folkshell.shell.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * 根据种子色生成整套 M3 配色。
 *
 * 说明：这里用 CIE LCh 近似 HCT 的色调/彩度行为，只覆盖 UI 实际用到的角色，
 * 不引入 material-color-utilities。两套「色彩规范」的差异体现在彩度放大与
 * 容器层级的取值上，属于可感知但非逐位对齐的近似实现。
 */
object SchemeGenerator {

    private class StyleParams(
        val primaryChroma: Double,
        val secondaryChroma: Double,
        val tertiaryChroma: Double,
        val neutralChroma: Double,
        val neutralVariantChroma: Double,
        val tertiaryHueShift: Double,
        val secondaryHueShift: Double,
        val useSeedChroma: Boolean = false,
    )

    private fun color(argb: Int): Color = Color(argb)

    private fun paramsOf(style: PaletteStyle, seedChroma: Double): StyleParams = when (style) {
        PaletteStyle.TONAL_SPOT -> StyleParams(36.0, 16.0, 24.0, 4.0, 8.0, 60.0, 0.0)
        PaletteStyle.VIBRANT -> StyleParams(72.0, 24.0, 48.0, 6.0, 10.0, 60.0, 0.0)
        PaletteStyle.EXPRESSIVE -> StyleParams(56.0, 24.0, 76.0, 6.0, 10.0, 120.0, -30.0)
        PaletteStyle.FIDELITY -> StyleParams(
            seedChroma.coerceIn(12.0, 60.0), 16.0, 24.0, 4.0, 8.0, 60.0, 0.0, useSeedChroma = true,
        )
        PaletteStyle.CONTENT -> StyleParams(
            seedChroma.coerceIn(10.0, 48.0), seedChroma * 0.5, seedChroma * 0.6, 4.0, 8.0, 60.0, 0.0,
            useSeedChroma = true,
        )
        PaletteStyle.MONOCHROME -> StyleParams(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        PaletteStyle.NEUTRAL -> StyleParams(8.0, 4.0, 6.0, 2.0, 3.0, 60.0, 0.0)
        PaletteStyle.RAINBOW -> StyleParams(48.0, 32.0, 48.0, 4.0, 8.0, 60.0, 120.0)
        PaletteStyle.FRUIT_SALAD -> StyleParams(48.0, 36.0, 40.0, 4.0, 8.0, -110.0, 45.0)
    }

    fun build(
        seed: Int,
        dark: Boolean,
        style: PaletteStyle,
        spec: ColorSpec,
        amoled: Boolean,
    ): ColorScheme {
        val seedLch = ColorMath.lchFromArgb(seed)
        val seedHue = seedLch[2]
        val seedChroma = seedLch[1]
        val p = paramsOf(style, seedChroma)

        val boost = if (spec == ColorSpec.M3E_2025) 1.12 else 1.0
        val pChroma = p.primaryChroma * boost
        val sChroma = p.secondaryChroma * boost
        val tChroma = p.tertiaryChroma * boost
        val nChroma = p.neutralChroma * boost
        val nvChroma = p.neutralVariantChroma * boost

        val pHue = seedHue
        val sHue = (seedHue + p.secondaryHueShift + 360.0) % 360.0
        val tHue = (seedHue + p.tertiaryHueShift + 360.0) % 360.0
        val errorHue = 25.0
        val errorChroma = 84.0

        fun c(hue: Double, chroma: Double, tone: Double): Color =
            Color(ColorMath.argbFromLch(tone, chroma, hue))

        val surfaceTone = when {
            dark -> if (amoled) 0.0 else if (spec == ColorSpec.M3E_2025) 8.0 else 6.0
            else -> if (spec == ColorSpec.M3E_2025) 98.0 else 99.0
        }

        val scheme = if (!dark) {
            lightColorScheme(
                primary = c(pHue, pChroma, 40.0),
                onPrimary = c(pHue, pChroma * 0.15, 100.0),
                primaryContainer = c(pHue, pChroma * 0.85, 90.0),
                onPrimaryContainer = c(pHue, pChroma * 0.9, 10.0),
                inversePrimary = c(pHue, pChroma, 80.0),
                secondary = c(sHue, sChroma, 40.0),
                onSecondary = c(sHue, sChroma * 0.2, 100.0),
                secondaryContainer = c(sHue, sChroma * 0.8, 90.0),
                onSecondaryContainer = c(sHue, sChroma, 10.0),
                tertiary = c(tHue, tChroma, 40.0),
                onTertiary = c(tHue, tChroma * 0.2, 100.0),
                tertiaryContainer = c(tHue, tChroma * 0.8, 90.0),
                onTertiaryContainer = c(tHue, tChroma, 10.0),
                error = c(errorHue, errorChroma, 40.0),
                onError = c(errorHue, 20.0, 100.0),
                errorContainer = c(errorHue, 60.0, 90.0),
                onErrorContainer = c(errorHue, 80.0, 10.0),
                background = c(seedHue, nChroma, surfaceTone),
                onBackground = c(seedHue, nChroma, 10.0),
                surface = c(seedHue, nChroma, surfaceTone),
                onSurface = c(seedHue, nChroma, 10.0),
                surfaceVariant = c(seedHue, nvChroma, 90.0),
                onSurfaceVariant = c(seedHue, nvChroma, 30.0),
                surfaceTint = c(pHue, pChroma, 40.0),
                inverseSurface = c(seedHue, nChroma, 20.0),
                inverseOnSurface = c(seedHue, nChroma, 95.0),
                outline = c(seedHue, nvChroma, 50.0),
                outlineVariant = c(seedHue, nvChroma, 80.0),
                scrim = color(0xFF000000.toInt()),
                surfaceBright = c(seedHue, nChroma, 99.0),
                surfaceDim = c(seedHue, nChroma, 87.0),
                surfaceContainerLowest = c(seedHue, nChroma, 100.0),
                surfaceContainerLow = c(seedHue, nChroma, 97.0),
                surfaceContainer = c(seedHue, nChroma, 95.0),
                surfaceContainerHigh = c(seedHue, nChroma, 93.0),
                surfaceContainerHighest = c(seedHue, nChroma, 91.0),
            )
        } else {
            darkColorScheme(
                primary = c(pHue, pChroma, 80.0),
                onPrimary = c(pHue, pChroma * 0.3, 20.0),
                primaryContainer = c(pHue, pChroma * 0.7, 30.0),
                onPrimaryContainer = c(pHue, pChroma * 0.7, 90.0),
                inversePrimary = c(pHue, pChroma, 40.0),
                secondary = c(sHue, sChroma, 80.0),
                onSecondary = c(sHue, sChroma * 0.3, 20.0),
                secondaryContainer = c(sHue, sChroma * 0.7, 30.0),
                onSecondaryContainer = c(sHue, sChroma * 0.7, 90.0),
                tertiary = c(tHue, tChroma, 80.0),
                onTertiary = c(tHue, tChroma * 0.3, 20.0),
                tertiaryContainer = c(tHue, tChroma * 0.7, 30.0),
                onTertiaryContainer = c(tHue, tChroma * 0.7, 90.0),
                error = c(errorHue, errorChroma * 0.85, 80.0),
                onError = c(errorHue, 20.0, 20.0),
                errorContainer = c(errorHue, 60.0, 30.0),
                onErrorContainer = c(errorHue, 80.0, 90.0),
                background = c(seedHue, nChroma, surfaceTone),
                onBackground = c(seedHue, nChroma, 90.0),
                surface = c(seedHue, nChroma, surfaceTone),
                onSurface = c(seedHue, nChroma, 90.0),
                surfaceVariant = c(seedHue, nvChroma, 30.0),
                onSurfaceVariant = c(seedHue, nvChroma, 80.0),
                surfaceTint = c(pHue, pChroma, 80.0),
                inverseSurface = c(seedHue, nChroma, 90.0),
                inverseOnSurface = c(seedHue, nChroma, 20.0),
                outline = c(seedHue, nvChroma, 60.0),
                outlineVariant = c(seedHue, nvChroma, 30.0),
                scrim = color(0xFF000000.toInt()),
                surfaceBright = c(seedHue, nChroma, if (amoled) 12.0 else 24.0),
                surfaceDim = c(seedHue, nChroma, surfaceTone),
                surfaceContainerLowest = c(seedHue, nChroma, if (amoled) 0.0 else 4.0),
                surfaceContainerLow = c(seedHue, nChroma, if (amoled) 3.0 else 10.0),
                surfaceContainer = c(seedHue, nChroma, if (amoled) 5.0 else 12.0),
                surfaceContainerHigh = c(seedHue, nChroma, if (amoled) 8.0 else 17.0),
                surfaceContainerHighest = c(seedHue, nChroma, if (amoled) 11.0 else 22.0),
            )
        }

        return scheme
    }
}

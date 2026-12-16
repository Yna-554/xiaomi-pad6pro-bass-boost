package com.folkshell.shell.theme

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.folkshell.shell.data.Settings

/** 两套设计语言在尺寸、圆角与分隔线上的差异集中在这里 */
data class FolkTokens(
    val cornerExtraLarge: Dp,
    val cornerLarge: Dp,
    val cornerMedium: Dp,
    val cornerSmall: Dp,
    val screenPadding: Dp,
    val groupGap: Dp,
    val rowMinHeight: Dp,
    val cardElevation: Dp,
    val useDividers: Boolean,
    val sectionTitleStyle: SectionTitleStyle,
    val navBarCorner: Dp,
    val rippleEnabled: Boolean = true,
)

enum class SectionTitleStyle { INSIDE_CARD, OUTSIDE_GROUP }

val LocalTokens = staticCompositionLocalOf {
    FolkTokens(
        cornerExtraLarge = 24.dp,
        cornerLarge = 20.dp,
        cornerMedium = 16.dp,
        cornerSmall = 10.dp,
        screenPadding = 16.dp,
        groupGap = 12.dp,
        rowMinHeight = 60.dp,
        cardElevation = 1.dp,
        useDividers = false,
        sectionTitleStyle = SectionTitleStyle.INSIDE_CARD,
        navBarCorner = 28.dp,
        rippleEnabled = true,
    )
}

val LocalSettings = staticCompositionLocalOf { Settings() }

/** 主题是否处于深色（已结合「跟随系统」） */
val LocalIsDark = staticCompositionLocalOf { false }

/** 系统是否支持动态取色 */
val supportsDynamicColor: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** 系统是否有深色模式开关（Android 10 起） */
val supportsSystemDarkMode: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

/** 系统是否支持预测性返回动画（Android 14 起可见） */
val supportsPredictiveBack: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

@Composable
fun resolveDark(settings: Settings): Boolean = when (settings.themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun FolkTheme(
    settings: Settings,
    typeface: Typeface?,
    content: @Composable () -> Unit,
) {
    val dark = resolveDark(settings)
    val context = LocalContext.current

    // 种子色：开了动态取色且系统支持时取系统主色，否则用预设强调色。
    // 不支持的设备直接回落到默认主题色，而不是让主题失效。
    val seed = if (settings.monet && supportsDynamicColor) {
        runCatching {
            val sys = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            sys.primary.toArgb()
        }.getOrDefault(settings.accent.argb)
    } else {
        settings.accent.argb
    }

    val scheme = SchemeGenerator.build(
        seed = seed,
        dark = dark,
        style = settings.paletteStyle,
        spec = settings.colorSpec,
        amoled = settings.amoled,
    )

    val tokens = tokensFor(settings)
    val family = typeface?.let { FontFamily(it) }
    val typography = baseTypography.withFamily(family)

    val density = LocalDensity.current
    val scaledDensity = Density(
        density = density.density,
        fontScale = density.fontScale * settings.fontScale.coerceIn(0.8f, 1.3f),
    )

    CompositionLocalProvider(
        LocalSettings provides settings,
        LocalIsDark provides dark,
        LocalTokens provides tokens,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = shapesFor(tokens),
            content = content,
        )
    }
}

private val baseTypography = Typography()

private fun Typography.withFamily(family: FontFamily?): Typography {
    if (family == null) return this
    return Typography(
        displayLarge = displayLarge.copy(fontFamily = family),
        displayMedium = displayMedium.copy(fontFamily = family),
        displaySmall = displaySmall.copy(fontFamily = family),
        headlineLarge = headlineLarge.copy(fontFamily = family),
        headlineMedium = headlineMedium.copy(fontFamily = family),
        headlineSmall = headlineSmall.copy(fontFamily = family),
        titleLarge = titleLarge.copy(fontFamily = family),
        titleMedium = titleMedium.copy(fontFamily = family),
        titleSmall = titleSmall.copy(fontFamily = family),
        bodyLarge = bodyLarge.copy(fontFamily = family),
        bodyMedium = bodyMedium.copy(fontFamily = family),
        bodySmall = bodySmall.copy(fontFamily = family),
        labelLarge = labelLarge.copy(fontFamily = family),
        labelMedium = labelMedium.copy(fontFamily = family),
        labelSmall = labelSmall.copy(fontFamily = family),
    )
}

private fun shapesFor(tokens: FolkTokens): Shapes = Shapes(
    extraSmall = RoundedCornerShape(tokens.cornerSmall),
    small = RoundedCornerShape(tokens.cornerSmall + 4.dp),
    medium = RoundedCornerShape(tokens.cornerMedium),
    large = RoundedCornerShape(tokens.cornerLarge),
    extraLarge = RoundedCornerShape(tokens.cornerExtraLarge),
)

private fun tokensFor(settings: Settings): FolkTokens {
    val compactShrink = if (settings.compact) 6.dp else 0.dp
    return FolkTokens(
        cornerExtraLarge = 28.dp - compactShrink,
        cornerLarge = 24.dp - compactShrink,
        cornerMedium = 18.dp - compactShrink,
        cornerSmall = 12.dp - compactShrink,
        screenPadding = if (settings.compact) 12.dp else 16.dp,
        groupGap = if (settings.compact) 8.dp else 12.dp,
        rowMinHeight = if (settings.compact) 52.dp else 60.dp,
        cardElevation = 1.dp,
        useDividers = false,
        sectionTitleStyle = SectionTitleStyle.INSIDE_CARD,
        navBarCorner = 28.dp - compactShrink,
        rippleEnabled = true,
    )
}

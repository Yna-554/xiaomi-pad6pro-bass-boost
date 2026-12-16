package com.folkshell.shell.theme

import androidx.annotation.StringRes
import com.folkshell.shell.R

/** 卡片材质：决定卡片与背景之间的关系（透亮 / 更模糊 / 纯色 / 描边） */
enum class CardStyle(
    @StringRes val labelRes: Int,
    @StringRes val descRes: Int,
) {
    DEFAULT(R.string.card_style_default, R.string.card_style_default_desc),
    SOLID(R.string.card_style_solid, R.string.card_style_solid_desc),
    CLEAR(R.string.card_style_clear, R.string.card_style_clear_desc),
    FROSTED(R.string.card_style_frosted, R.string.card_style_frosted_desc),
    OUTLINE(R.string.card_style_outline, R.string.card_style_outline_desc);

    /** 需要采样背景位图才能呈现的材质 */
    val needsBackdrop: Boolean
        get() = this == CLEAR || this == FROSTED

    companion object {
        fun fromKey(key: String?): CardStyle = entries.firstOrNull { it.name == key } ?: DEFAULT
    }
}

/** 深色模式策略 */
enum class ThemeMode(@StringRes val labelRes: Int) {
    LIGHT(R.string.dark_light),
    DARK(R.string.dark_dark),
    SYSTEM(R.string.dark_system);

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.name == key } ?: SYSTEM
    }
}

/** 色彩规范：MD3 2021 与 M3E 2025 在彩度与容器层级的取值上略有差异 */
enum class ColorSpec(@StringRes val labelRes: Int) {
    MD3_2021(R.string.color_spec_title),
    M3E_2025(R.string.color_spec_title);

    val displayName: String
        get() = when (this) {
            MD3_2021 -> "MD3 2021"
            M3E_2025 -> "M3E 2025"
        }

    companion object {
        fun fromKey(key: String?): ColorSpec = entries.firstOrNull { it.name == key } ?: MD3_2021
    }
}

/** 调色板风格（对应 Material Color Utilities 的 9 种 scheme variant） */
enum class PaletteStyle(@StringRes val labelRes: Int) {
    TONAL_SPOT(R.string.style_tonal_spot),
    VIBRANT(R.string.style_vibrant),
    EXPRESSIVE(R.string.style_expressive),
    FIDELITY(R.string.style_fidelity),
    CONTENT(R.string.style_content),
    MONOCHROME(R.string.style_monochrome),
    NEUTRAL(R.string.style_neutral),
    RAINBOW(R.string.style_rainbow),
    FRUIT_SALAD(R.string.style_fruit_salad);

    companion object {
        fun fromKey(key: String?): PaletteStyle = entries.firstOrNull { it.name == key } ?: TONAL_SPOT
    }
}

/** 预设强调色 */
enum class AccentPreset(val argb: Int, @StringRes val labelRes: Int) {
    BLUE(0xFF2196F3.toInt(), R.string.color_blue),
    INDIGO(0xFF3F51B5.toInt(), R.string.color_indigo),
    CYAN(0xFF00BCD4.toInt(), R.string.color_cyan),
    TEAL(0xFF009688.toInt(), R.string.color_teal),
    GREEN(0xFF4CAF50.toInt(), R.string.color_green),
    LIGHT_GREEN(0xFF8BC34A.toInt(), R.string.color_light_green),
    LIME(0xFFCDDC39.toInt(), R.string.color_lime),
    YELLOW(0xFFFFEB3B.toInt(), R.string.color_yellow),
    AMBER(0xFFFFC107.toInt(), R.string.color_amber),
    ORANGE(0xFFFF9800.toInt(), R.string.color_orange),
    DEEP_ORANGE(0xFFFF5722.toInt(), R.string.color_deep_orange),
    RED(0xFFF44336.toInt(), R.string.color_red),
    SAKURA(0xFFF48FB1.toInt(), R.string.color_sakura),
    PINK(0xFFE91E63.toInt(), R.string.color_pink),
    PURPLE(0xFF9C27B0.toInt(), R.string.color_purple),
    DEEP_PURPLE(0xFF673AB7.toInt(), R.string.color_deep_purple),
    LIGHT_BLUE(0xFF03A9F4.toInt(), R.string.color_light_blue),
    BLUE_GREY(0xFF607D8B.toInt(), R.string.color_blue_grey),
    BROWN(0xFF795548.toInt(), R.string.color_brown),
    INK_WASH(0xFF54585C.toInt(), R.string.color_ink_wash);

    companion object {
        val DEFAULT = BLUE
        fun fromKey(key: String?): AccentPreset = entries.firstOrNull { it.name == key } ?: DEFAULT
    }
}

/** 导航栏布局模式 */
enum class NavMode(@StringRes val labelRes: Int) {
    AUTO(R.string.nav_mode_auto),
    BOTTOM(R.string.nav_mode_bottom),
    FLOATING(R.string.nav_mode_floating),
    RAIL(R.string.nav_mode_rail);

    companion object {
        fun fromKey(key: String?): NavMode = entries.firstOrNull { it.name == key } ?: AUTO
    }
}

/** 顶栏 / 底栏的材质 */
enum class VenueMaterial(@StringRes val labelRes: Int) {
    SOLID(R.string.material_solid),
    FROSTED(R.string.material_frosted),
    BLUR(R.string.material_blur),
    LIQUID(R.string.material_liquid);

    /** 是否需要采样身后的内容（模糊） */
    val samplesBackdrop: Boolean
        get() = this != SOLID

    /** 是否带镜面高光与描边 */
    val hasGlassEdge: Boolean
        get() = this == FROSTED || this == LIQUID

    companion object {
        fun fromKey(key: String?): VenueMaterial = entries.firstOrNull { it.name == key } ?: FROSTED
    }
}

/** 页面切换动画 */
enum class PageTransition(@StringRes val labelRes: Int) {
    SLIDE(R.string.page_transition_slide),
    DIAGONAL(R.string.page_transition_diagonal),
    FADE(R.string.page_transition_fade),
    SPACE(R.string.page_transition_space),
    VERTICAL(R.string.page_transition_vertical);

    companion object {
        fun fromKey(key: String?): PageTransition = entries.firstOrNull { it.name == key } ?: DIAGONAL
    }
}

/** 语言 */
enum class AppLanguage(val tag: String, @StringRes val labelRes: Int) {
    SYSTEM("", R.string.common_system),
    ZH_CN("zh-rCN", R.string.language_zh_cn),
    ZH_TW("zh-rTW", R.string.language_zh_tw),
    EN("en", R.string.language_en);

    companion object {
        fun fromKey(key: String?): AppLanguage = entries.firstOrNull { it.tag == key } ?: SYSTEM
    }
}

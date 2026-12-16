package com.folkshell.shell.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.folkshell.shell.theme.AccentPreset
import com.folkshell.shell.theme.AppLanguage
import com.folkshell.shell.theme.CardStyle
import com.folkshell.shell.theme.ColorSpec
import com.folkshell.shell.theme.NavMode
import com.folkshell.shell.theme.PageTransition
import com.folkshell.shell.theme.PaletteStyle
import com.folkshell.shell.theme.ThemeMode
import com.folkshell.shell.theme.VenueMaterial
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 全量设置。新增字段时只需补默认值与映射，UI 自动跟随。 */
data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoled: Boolean = false,
    val accent: AccentPreset = AccentPreset.DEFAULT,
    val monet: Boolean = false,
    val colorSpec: ColorSpec = ColorSpec.MD3_2021,
    val paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    val navMode: NavMode = NavMode.AUTO,
    val topMaterial: VenueMaterial = VenueMaterial.FROSTED,
    val topOpacity: Float = 0.86f,
    val topBlur: Float = 1f,
    val topRefraction: Float = 0.6f,
    /** 顶栏是否把下方滚动的内容透出来；关掉后只看壁纸 */
    val topShowContent: Boolean = true,
    val navMaterial: VenueMaterial = VenueMaterial.FROSTED,
    val navOpacity: Float = 0.86f,
    val navBlur: Float = 1f,
    val navRefraction: Float = 0.6f,
    val cardStyle: CardStyle = CardStyle.DEFAULT,
    val cardBlur: Float = 0.35f,
    val compact: Boolean = false,
    /** 分组之间是否画一条横条做区隔 */
    val groupDivider: Boolean = false,
    val pageTransition: PageTransition = PageTransition.DIAGONAL,
    val animSpeed: Float = 1f,
    val backgroundPath: String? = null,
    val bgBlur: Float = 0.30f,
    val bgDim: Float = 0.18f,
    val cardOpacity: Float = 1f,
    val fontPath: String? = null,
    val fontScale: Float = 1f,
    val hapticsEnabled: Boolean = true,
    val hapticsIntensity: Float = 0.5f,
    val hapticsGlobal: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM,
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "folkshell_settings")

object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val AMOLED = booleanPreferencesKey("amoled")
    val ACCENT = stringPreferencesKey("accent")
    val MONET = booleanPreferencesKey("monet")
    val COLOR_SPEC = stringPreferencesKey("color_spec")
    val PALETTE_STYLE = stringPreferencesKey("palette_style")
    val NAV_MODE = stringPreferencesKey("nav_mode")
    val TOP_MATERIAL = stringPreferencesKey("top_material")
    val TOP_OPACITY = floatPreferencesKey("top_opacity")
    val TOP_BLUR = floatPreferencesKey("top_blur")
    val TOP_REFRACTION = floatPreferencesKey("top_refraction")
    val TOP_SHOW_CONTENT = booleanPreferencesKey("top_show_content")
    val NAV_MATERIAL = stringPreferencesKey("nav_material")
    val NAV_OPACITY = floatPreferencesKey("nav_opacity")
    val NAV_BLUR = floatPreferencesKey("nav_blur")
    val NAV_REFRACTION = floatPreferencesKey("nav_refraction")
    val CARD_STYLE = stringPreferencesKey("card_style")
    val CARD_BLUR = floatPreferencesKey("card_blur")
    val COMPACT = booleanPreferencesKey("compact")
    val GROUP_DIVIDER = booleanPreferencesKey("group_divider")
    val PAGE_TRANSITION = stringPreferencesKey("page_transition")
    val ANIM_SPEED = floatPreferencesKey("anim_speed")
    val BACKGROUND_PATH = stringPreferencesKey("background_path")
    val BG_BLUR = floatPreferencesKey("bg_blur")
    val BG_DIM = floatPreferencesKey("bg_dim")
    val CARD_OPACITY = floatPreferencesKey("card_opacity")
    val FONT_PATH = stringPreferencesKey("font_path")
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val HAPTICS_INTENSITY = floatPreferencesKey("haptics_intensity")
    val HAPTICS_GLOBAL = booleanPreferencesKey("haptics_global")
    val LANGUAGE = stringPreferencesKey("language")
}

class SettingsStore(private val context: Context) {

    val flow: Flow<Settings> = context.dataStore.data.map { p ->
        val d = Settings()
        Settings(
            themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE]),
            amoled = p[Keys.AMOLED] ?: d.amoled,
            accent = AccentPreset.fromKey(p[Keys.ACCENT]),
            monet = p[Keys.MONET] ?: d.monet,
            colorSpec = ColorSpec.fromKey(p[Keys.COLOR_SPEC]),
            paletteStyle = PaletteStyle.fromKey(p[Keys.PALETTE_STYLE]),
            navMode = NavMode.fromKey(p[Keys.NAV_MODE]),
            topMaterial = VenueMaterial.fromKey(p[Keys.TOP_MATERIAL]),
            topOpacity = p[Keys.TOP_OPACITY] ?: d.topOpacity,
            topBlur = p[Keys.TOP_BLUR] ?: d.topBlur,
            topRefraction = p[Keys.TOP_REFRACTION] ?: d.topRefraction,
            topShowContent = p[Keys.TOP_SHOW_CONTENT] ?: d.topShowContent,
            navMaterial = VenueMaterial.fromKey(p[Keys.NAV_MATERIAL]),
            navOpacity = p[Keys.NAV_OPACITY] ?: d.navOpacity,
            navBlur = p[Keys.NAV_BLUR] ?: d.navBlur,
            navRefraction = p[Keys.NAV_REFRACTION] ?: d.navRefraction,
            cardStyle = CardStyle.fromKey(p[Keys.CARD_STYLE]),
            cardBlur = p[Keys.CARD_BLUR] ?: d.cardBlur,
            compact = p[Keys.COMPACT] ?: d.compact,
            groupDivider = p[Keys.GROUP_DIVIDER] ?: d.groupDivider,
            pageTransition = PageTransition.fromKey(p[Keys.PAGE_TRANSITION]),
            animSpeed = p[Keys.ANIM_SPEED] ?: d.animSpeed,
            backgroundPath = p[Keys.BACKGROUND_PATH],
            bgBlur = p[Keys.BG_BLUR] ?: d.bgBlur,
            bgDim = p[Keys.BG_DIM] ?: d.bgDim,
            cardOpacity = p[Keys.CARD_OPACITY] ?: d.cardOpacity,
            fontPath = p[Keys.FONT_PATH],
            fontScale = p[Keys.FONT_SCALE] ?: d.fontScale,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: d.hapticsEnabled,
            hapticsIntensity = p[Keys.HAPTICS_INTENSITY] ?: d.hapticsIntensity,
            hapticsGlobal = p[Keys.HAPTICS_GLOBAL] ?: d.hapticsGlobal,
            language = AppLanguage.fromKey(p[Keys.LANGUAGE]),
        )
    }

    suspend fun <T> edit(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }

    suspend fun clearBackground() {
        context.dataStore.edit { it.remove(Keys.BACKGROUND_PATH) }
    }

    suspend fun clearFont() {
        context.dataStore.edit { it.remove(Keys.FONT_PATH) }
    }

    suspend fun resetThemeAccent() {
        context.dataStore.edit {
            it[Keys.ACCENT] = AccentPreset.DEFAULT.name
            it[Keys.MONET] = false
            it[Keys.COLOR_SPEC] = ColorSpec.MD3_2021.name
            it[Keys.PALETTE_STYLE] = PaletteStyle.TONAL_SPOT.name
        }
    }

    suspend fun resetNavigation() {
        context.dataStore.edit {
            it[Keys.NAV_MODE] = NavMode.AUTO.name
            it[Keys.NAV_MATERIAL] = VenueMaterial.FROSTED.name
            it[Keys.NAV_OPACITY] = 0.86f
            it[Keys.NAV_BLUR] = 1f
            it[Keys.COMPACT] = false
        }
    }
}

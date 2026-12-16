package com.folkshell.shell.data

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import com.folkshell.shell.theme.AccentPreset
import com.folkshell.shell.theme.AppLanguage
import com.folkshell.shell.theme.CardStyle
import com.folkshell.shell.theme.ColorSpec
import com.folkshell.shell.theme.NavMode
import com.folkshell.shell.theme.PageTransition
import com.folkshell.shell.theme.PaletteStyle
import com.folkshell.shell.theme.ThemeMode
import com.folkshell.shell.theme.VenueMaterial
import com.folkshell.shell.util.ImageUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 迁移到 ViewModel 之前的极简状态容器：挂在 Application 上，
 * 配置变化（旋转/深浅色切换）不会丢状态，也不会闪一下默认主题。
 */
class AppState(private val app: Application) {

    private val store = SettingsStore(app)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _settings = MutableStateFlow(Settings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val _typeface = MutableStateFlow<Typeface?>(null)
    val typeface: StateFlow<Typeface?> = _typeface.asStateFlow()

    private val _background = MutableStateFlow<Bitmap?>(null)
    val background: StateFlow<Bitmap?> = _background.asStateFlow()

    /** 背景图（或「确认没有背景图」）已经就绪，启动遮罩据此决定何时撤掉 */
    private val _backgroundReady = MutableStateFlow(false)
    val backgroundReady: StateFlow<Boolean> = _backgroundReady.asStateFlow()

    /** 强模糊版本，供「卡片比背景更模糊」的材质使用 */
    private val _backgroundStrong = MutableStateFlow<Bitmap?>(null)
    val backgroundStrong: StateFlow<Bitmap?> = _backgroundStrong.asStateFlow()

    init {
        scope.launch {
            store.flow.collect {
                _settings.value = it
                _loaded.value = true
            }
        }
        scope.launch {
            settings.map { it.fontPath }.distinctUntilChanged().collectLatest { path ->
                _typeface.value = withContext(Dispatchers.IO) {
                    if (path == null) null
                    else runCatching { Typeface.createFromFile(path) }.getOrNull()
                }
            }
        }
        scope.launch {
            // 等 DataStore 第一次读完再动手，否则会拿默认值（没有背景）空跑一次，
            // 启动遮罩就会误判「已经就绪」提前撤掉
            _loaded.first { it }
            settings.map { it.backgroundPath to it.bgBlur }.distinctUntilChanged().collectLatest { pair ->
                val path = pair.first
                if (path == null) {
                    _background.value = null
                    _backgroundStrong.value = null
                    _backgroundReady.value = true
                    return@collectLatest
                }
                delay(80)
                val set = runCatching {
                    withContext(Dispatchers.Default) {
                        ImageUtil.loadBackgroundSet(path, pair.second)
                    }
                }.getOrNull()
                _background.value = set?.first
                _backgroundStrong.value = set?.second
                // 解码失败也要放行，不能让启动遮罩挂着
                _backgroundReady.value = true
            }
        }
    }

    // ---- 设置写入 ----
    fun setThemeMode(v: ThemeMode) = scope.launch { store.edit(Keys.THEME_MODE, v.name) }
    fun setAmoled(v: Boolean) = scope.launch { store.edit(Keys.AMOLED, v) }
    fun setAccent(v: AccentPreset) = scope.launch { store.edit(Keys.ACCENT, v.name) }
    fun setMonet(v: Boolean) = scope.launch { store.edit(Keys.MONET, v) }
    fun setColorSpec(v: ColorSpec) = scope.launch { store.edit(Keys.COLOR_SPEC, v.name) }
    fun setPaletteStyle(v: PaletteStyle) = scope.launch { store.edit(Keys.PALETTE_STYLE, v.name) }
    fun setNavMode(v: NavMode) = scope.launch { store.edit(Keys.NAV_MODE, v.name) }
    fun setTopMaterial(v: VenueMaterial) = scope.launch { store.edit(Keys.TOP_MATERIAL, v.name) }
    fun setTopOpacity(v: Float) = scope.launch { store.edit(Keys.TOP_OPACITY, v) }
    fun setTopBlur(v: Float) = scope.launch { store.edit(Keys.TOP_BLUR, v) }
    fun setTopRefraction(v: Float) = scope.launch { store.edit(Keys.TOP_REFRACTION, v) }
    fun setTopShowContent(v: Boolean) = scope.launch { store.edit(Keys.TOP_SHOW_CONTENT, v) }
    fun setNavMaterial(v: VenueMaterial) = scope.launch { store.edit(Keys.NAV_MATERIAL, v.name) }
    fun setNavOpacity(v: Float) = scope.launch { store.edit(Keys.NAV_OPACITY, v) }
    fun setNavBlur(v: Float) = scope.launch { store.edit(Keys.NAV_BLUR, v) }
    fun setNavRefraction(v: Float) = scope.launch { store.edit(Keys.NAV_REFRACTION, v) }
    fun setCardStyle(v: CardStyle) = scope.launch { store.edit(Keys.CARD_STYLE, v.name) }
    fun setCardBlur(v: Float) = scope.launch { store.edit(Keys.CARD_BLUR, v) }
    fun setCompact(v: Boolean) = scope.launch { store.edit(Keys.COMPACT, v) }
    fun setGroupDivider(v: Boolean) = scope.launch { store.edit(Keys.GROUP_DIVIDER, v) }
    fun setPageTransition(v: PageTransition) = scope.launch { store.edit(Keys.PAGE_TRANSITION, v.name) }
    fun setAnimSpeed(v: Float) = scope.launch { store.edit(Keys.ANIM_SPEED, v) }
    fun setBgBlur(v: Float) = scope.launch { store.edit(Keys.BG_BLUR, v) }
    fun setBgDim(v: Float) = scope.launch { store.edit(Keys.BG_DIM, v) }
    fun setCardOpacity(v: Float) = scope.launch { store.edit(Keys.CARD_OPACITY, v) }
    fun setFontScale(v: Float) = scope.launch { store.edit(Keys.FONT_SCALE, v) }
    fun setHapticsEnabled(v: Boolean) = scope.launch { store.edit(Keys.HAPTICS_ENABLED, v) }
    fun setHapticsIntensity(v: Float) = scope.launch { store.edit(Keys.HAPTICS_INTENSITY, v) }
    fun setHapticsGlobal(v: Boolean) = scope.launch { store.edit(Keys.HAPTICS_GLOBAL, v) }
    fun setLanguage(v: AppLanguage) = scope.launch { store.edit(Keys.LANGUAGE, v.tag) }

    fun resetAccent() = scope.launch { store.resetThemeAccent() }
    fun resetNavigation() = scope.launch { store.resetNavigation() }

    // ---- 文件类资源 ----
    fun importBackground(uri: Uri, onResult: (Boolean) -> Unit) = scope.launch {
        val path = withContext(Dispatchers.IO) { ImageUtil.importBackground(app, uri) }
        if (path == null) {
            onResult(false)
        } else {
            store.edit(Keys.BACKGROUND_PATH, path)
            onResult(true)
        }
    }

    fun clearBackground() = scope.launch {
        withContext(Dispatchers.IO) { runCatching { ImageUtil.backgroundFile(app).delete() } }
        store.clearBackground()
    }

    fun importFont(uri: Uri, onResult: (Boolean) -> Unit) = scope.launch {
        val path = withContext(Dispatchers.IO) {
            runCatching {
                val target = FontFile(app)
                app.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
                val tf = Typeface.createFromFile(target)
                if (tf == null) null else target.absolutePath
            }.getOrNull()
        }
        if (path == null) {
            onResult(false)
        } else {
            store.edit(Keys.FONT_PATH, path)
            onResult(true)
        }
    }

    fun clearFont() = scope.launch {
        withContext(Dispatchers.IO) { runCatching { FontFile(app).delete() } }
        store.clearFont()
    }

    private fun FontFile(app: Application) = java.io.File(app.filesDir, "custom.font")
}

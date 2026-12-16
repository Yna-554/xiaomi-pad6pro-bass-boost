package com.folkshell.shell.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.dp
import com.folkshell.shell.R
import com.folkshell.shell.data.AppState
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.Backdrop
import com.folkshell.shell.theme.LocalBackdrop
import com.folkshell.shell.theme.LocalSettings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.NavMode
import com.folkshell.shell.theme.VenueMaterial
import com.folkshell.shell.ui.components.TopBarHeight
import com.folkshell.shell.ui.components.barSurface
import com.folkshell.shell.ui.components.folkClick
import com.folkshell.shell.ui.pages.LanguagePage
import com.folkshell.shell.ui.pages.PersonalizePage
import com.folkshell.shell.ui.pages.PlaceholderPage
import com.folkshell.shell.ui.pages.SettingsHomePage
import com.folkshell.shell.ui.pages.ThemePage
import com.folkshell.shell.util.Haptics
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** 设置里的二级页面 */
object SubRoutes {
    const val THEME = "theme"
    const val PERSONALIZE = "personalize"
    const val LANGUAGE = "language"
}

private data class Tab(val icon: ImageVector, val labelRes: Int)

private val tabs = listOf(
    Tab(Icons.Filled.Home, R.string.nav_home),
    Tab(Icons.Filled.Extension, R.string.nav_modules),
    Tab(Icons.Filled.Settings, R.string.nav_settings),
)

/**
 * 三个一级页面用 HorizontalPager 承载：
 * - 左右拖拽直接跟随手指滚动到相邻页（不是「进场动画」，是真的在滚）
 * - 点底栏标签时用 spring 滚到目标页，带一点回弹
 * 因此方向永远是对的：从设置回首页是往回滚，从首页去设置是往前滚。
 * 设置里的二级页面叠在 Pager 之上，用 [PageTransitions] 里的样式做进场。
 */
@Composable
fun ShellApp(
    state: AppState,
    settings: Settings,
    background: Bitmap?,
    backgroundStrong: Bitmap?,
    onRestart: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var tabJob by remember { mutableStateOf<Job?>(null) }
    var subRoute by rememberSaveable { mutableStateOf<String?>(null) }

    val widthDp = LocalConfiguration.current.screenWidthDp
    val mode = when (settings.navMode) {
        NavMode.AUTO -> if (widthDp >= 600) NavMode.RAIL else NavMode.BOTTOM
        else -> settings.navMode
    }
    val railMode = mode == NavMode.RAIL

    val navInsetBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val contentBottom = if (railMode) navInsetBottom else 96.dp + navInsetBottom

    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    // 页面内容会被录进这个图层，供顶栏 / 底栏透过来
    val contentLayer = rememberGraphicsLayer()
    var layerOrigin by remember { mutableStateOf(IntOffset.Zero) }
    val backdrop = remember(background, backgroundStrong, rootSize) {
        Backdrop(
            normal = background?.asImageBitmap(),
            strong = backgroundStrong?.asImageBitmap(),
            rootSize = rootSize,
        )
    }

    fun selectTab(index: Int) {
        subRoute = null
        if (index == pagerState.currentPage && !pagerState.isScrollInProgress) return
        val speed = settings.animSpeed.coerceIn(0.4f, 2f)
        tabJob?.cancel()
        tabJob = scope.launch {
            pagerState.animateScrollToPage(
                page = index,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = 340f * speed),
            )
        }
    }

    BackHandler(enabled = subRoute != null) { subRoute = null }

    // 顶栏标题只跟「当前是哪一层、第几个标签」有关，与 Pager 的位移无关，
    // 所以横滑时顶栏本身纹丝不动，只有标题文字做切换动画
    val tabIndex = pagerState.currentPage
    val barState = BarState(
        titleRes = subRoute?.let { subTitleOf(it) } ?: tabs[tabIndex].labelRes,
        level = if (subRoute != null) 1 else 0,
        index = tabIndex,
    )

    // 二级页打开时列表立即隐身（保证滑入时两侧只有静止的背景），
    // 返回时再淡入，避免内容还在滑出就直接闪出列表
    val pagerAlpha by animateFloatAsState(
        targetValue = if (subRoute == null) 1f else 0f,
        animationSpec = tween(durationMillis = if (subRoute == null) 220 else 0),
        label = "pagerAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = it }
            .background(MaterialTheme.colorScheme.background),
    ) {
        CompositionLocalProvider(LocalBackdrop provides backdrop) {
            if (background != null) {
                Image(
                    bitmap = background.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    // 模糊后的位图会被放大到全屏，用中等级别的过滤避免出锯齿和色带
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = settings.bgDim.coerceIn(0f, 0.75f))),
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (railMode) {
                    FolkRail(selectedIndex = pagerState.currentPage, onSelect = ::selectTab)
                }
                // 内容区（被录进内容图层）与顶栏是两个兄弟节点：
                // 顶栏如果在内容图层内部，会把自己也录进去，采样到的是上一帧的顶栏，
                // 遮挡链就错了。
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { coordinates ->
                            val p = coordinates.positionInRoot()
                            layerOrigin = IntOffset(p.x.roundToInt(), p.y.roundToInt())
                        }
                        .drawWithContent {
                            contentLayer.record(
                                density = this,
                                layoutDirection = layoutDirection,
                                size = size.toIntSize(),
                            ) {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(contentLayer)
                        },
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = contentBottom)
                            // 二级页面打开时既不可见也不接收触摸，但保持组合，返回时滚动位置还在
                            .alpha(pagerAlpha)
                            .then(if (subRoute != null) Modifier.blockPointerInput() else Modifier),
                        userScrollEnabled = subRoute == null,
                    ) { page ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (page) {
                                0 -> PlaceholderPage(descRes = R.string.placeholder_home_desc)
                                1 -> PlaceholderPage(descRes = R.string.placeholder_modules_desc)
                                else -> SettingsHomePage(
                                    settings = settings,
                                    onOpen = { subRoute = it },
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = subRoute,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            if (targetState != null) {
                                PageTransitions.enter(settings) togetherWith PageTransitions.exit(settings)
                            } else {
                                PageTransitions.popEnter(settings) togetherWith PageTransitions.popExit(settings)
                            }
                        },
                        label = "subPage",
                    ) { route ->
                        if (route == null) {
                            Spacer(modifier = Modifier.fillMaxSize())
                        } else {
                            SubPage(
                                route = route,
                                settings = settings,
                                state = state,
                                onRestart = onRestart,
                            )
                        }
                    }
                }

                TopBar(
                    bar = barState,
                        showBack = subRoute != null,
                        onBack = { subRoute = null },
                        contentLayer = contentLayer,
                        layerOrigin = layerOrigin,
                    )
                }
            }

            if (!railMode) {
                AnimatedVisibility(
                    visible = subRoute == null,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = fadeIn(tween(160)) + expandVertically(tween(200)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                ) {
                    if (mode == NavMode.FLOATING) {
                        FloatingBar(
                            selectedIndex = pagerState.currentPage,
                            onSelect = ::selectTab,
                            contentLayer = contentLayer,
                            layerOrigin = layerOrigin,
                        )
                    } else {
                        BottomBar(
                            selectedIndex = pagerState.currentPage,
                            onSelect = ::selectTab,
                            contentLayer = contentLayer,
                            layerOrigin = layerOrigin,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 二级页面只负责内容，不铺背景：
 * 背景（壁纸 + 暗度）始终由根布局绘制，不参与任何页面动画，
 * 这样滑入滑出时只有 UI 在动，壁纸纹丝不动。
 */
@Composable
private fun SubPage(
    route: String,
    settings: Settings,
    state: AppState,
    onRestart: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (route) {
            SubRoutes.THEME -> ThemePage(settings = settings, state = state)
            SubRoutes.PERSONALIZE -> PersonalizePage(settings = settings, state = state)
            SubRoutes.LANGUAGE -> LanguagePage(
                settings = settings,
                state = state,
                onRestart = onRestart,
            )
        }
    }
}

/** 吃掉所有指针事件，避免不可见的 Pager 被误触 */
private fun Modifier.blockPointerInput(): Modifier = this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            event.changes.forEach { it.consume() }
        }
    }
}

/* ----------------------------- 导航栏 ----------------------------- */

@Composable
private fun BottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    contentLayer: GraphicsLayer,
    layerOrigin: IntOffset,
) {
    val tokens = LocalTokens.current
    val settings = LocalSettings.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .barSurface(
                material = settings.navMaterial,
                opacity = settings.navOpacity,
                blur = settings.navBlur,
                refraction = settings.navRefraction,
                shape = RoundedCornerShape(topStart = tokens.navBarCorner, topEnd = tokens.navBarCorner),
                cornerRadius = tokens.navBarCorner,
                contentLayer = contentLayer,
                layerOrigin = layerOrigin,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, item ->
                BarItem(
                    item = item,
                    selected = selectedIndex == index,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        Haptics.tap(context, settings, fromNavBar = true)
                        onSelect(index)
                    },
                )
            }
        }
    }
}

@Composable
private fun FloatingBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    contentLayer: GraphicsLayer,
    layerOrigin: IntOffset,
) {
    val tokens = LocalTokens.current
    val settings = LocalSettings.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp)
                .barSurface(
                    material = settings.navMaterial,
                    opacity = settings.navOpacity,
                    blur = settings.navBlur,
                    refraction = settings.navRefraction,
                    shape = RoundedCornerShape(tokens.navBarCorner),
                    cornerRadius = tokens.navBarCorner,
                    contentLayer = contentLayer,
                    layerOrigin = layerOrigin,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, item ->
                    BarItem(
                        item = item,
                        selected = selectedIndex == index,
                        compactPill = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            Haptics.tap(context, settings, fromNavBar = true)
                            onSelect(index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BarItem(
    item: Tab,
    selected: Boolean,
    modifier: Modifier = Modifier,
    compactPill: Boolean = false,
    onClick: () -> Unit,
) {
    val tokens = LocalTokens.current
    val label = stringResource(item.labelRes)
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        Color.Transparent
    }

    // 每个标签占一格固定宽度（由外层 weight 决定），内容在格子里居中：
    // 展开文字时总宽度不变，邻居不会被推着抽动，只有自己的图标左移、文字右移
    Box(
        modifier = modifier.padding(vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(tokens.cornerLarge))
                .background(containerColor)
                .folkClick(onClick = onClick)
                .padding(horizontal = if (compactPill) 10.dp else 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = label,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp),
            )
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                exit = fadeOut(tween(110)) + shrinkHorizontally(tween(160)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun FolkRail(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val tokens = LocalTokens.current
    val settings = LocalSettings.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(88.dp)
            .barSurface(
                material = settings.navMaterial,
                opacity = settings.navOpacity,
                blur = settings.navBlur,
                refraction = settings.navRefraction,
                shape = RectangleShape,
            )
            .navigationBarsPadding()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        tabs.forEachIndexed { index, item ->
            val isSelected = selectedIndex == index
            val label = stringResource(item.labelRes)
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(tokens.cornerMedium))
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            Color.Transparent
                        },
                    )
                    .folkClick {
                        Haptics.tap(context, settings, fromNavBar = true)
                        onSelect(index)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = label,
                    tint = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

/* ----------------------------- 顶栏 ----------------------------- */

/** 顶栏当前显示什么：一级看标签，二级看具体页面 */
private data class BarState(
    @androidx.annotation.StringRes val titleRes: Int,
    /** 0 = 一级标签页，1 = 二级页面 */
    val level: Int,
    /** 一级标签序号，二级页沿用进入时的标签 */
    val index: Int,
)

private fun subTitleOf(route: String): Int = when (route) {
    SubRoutes.THEME -> R.string.item_theme
    SubRoutes.PERSONALIZE -> R.string.item_personalize
    SubRoutes.LANGUAGE -> R.string.language_title
    else -> R.string.settings_title
}

/**
 * 固定顶栏。背景、高度、分割线都不参与任何切换动画，
 * 只有标题文字（和二级页的返回键）按方向滑入滑出：
 * - 前进（往右的标签、进入二级页）：旧标题向左滑出淡出，新标题从右侧滑入
 * - 后退：方向相反
 * 滑动用的距离是文字自身宽度的 1/3，比整屏位移更轻快。
 */
@Composable
private fun TopBar(
    bar: BarState,
    showBack: Boolean,
    onBack: () -> Unit,
    contentLayer: GraphicsLayer,
    layerOrigin: IntOffset,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val settings = LocalSettings.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .barSurface(
                material = settings.topMaterial,
                opacity = settings.topOpacity,
                blur = settings.topBlur,
                refraction = settings.topRefraction,
                shape = RectangleShape,
                contentLayer = contentLayer,
                layerOrigin = layerOrigin,
                // 顶栏做「越往上越糊」的渐变；底栏保持均匀毛玻璃
                gradientBlur = true,
                showContent = settings.topShowContent,
            )
            .padding(top = topInset)
            .height(TopBarHeight),
    ) {
        // 纯色块没有材质边缘，用一条细线跟内容分开；玻璃类材质自带描边
        if (settings.topMaterial == VenueMaterial.SOLID) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            )
        }

        AnimatedContent(
            targetState = bar,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 56.dp),
            transitionSpec = { barTransition(initialState, targetState) },
            contentAlignment = Alignment.Center,
            label = "topBarTitle",
        ) { state ->
            Text(
                text = stringResource(state.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AnimatedVisibility(
            visible = showBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp),
            enter = fadeIn(tween(200, delayMillis = 70)) +
                slideInHorizontally(tween(260, delayMillis = 70)) { it / 2 },
            exit = fadeOut(tween(110)) + slideOutHorizontally(tween(150)) { -it / 2 },
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

private fun barTransition(initial: BarState, target: BarState): ContentTransform {
    val forward = when {
        target.level > initial.level -> true
        target.level < initial.level -> false
        else -> target.index >= initial.index
    }
    val dir = if (forward) 1 else -1

    val enter = slideInHorizontally(tween(280)) { width -> width * dir / 3 } +
        fadeIn(tween(220, delayMillis = 50))
    val exit = slideOutHorizontally(tween(190)) { width -> -width * dir / 3 } +
        fadeOut(tween(130))
    return enter togetherWith exit
}

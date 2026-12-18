package com.folkshell.shell.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import com.folkshell.shell.R
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.Backdrop
import com.folkshell.shell.theme.LocalBackdrop
import com.folkshell.shell.theme.LocalSettings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.NavMode
import com.folkshell.shell.theme.VenueMaterial
import com.folkshell.shell.tuner.TunerState
import com.folkshell.shell.tuner.openSoundEffect
import com.folkshell.shell.ui.components.TopBarHeight
import com.folkshell.shell.ui.components.barSurface
import com.folkshell.shell.ui.components.folkClick
import com.folkshell.shell.util.Haptics
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** 三个一级页面：主要调整 / 高级调整 / 其他设置 */
private data class TunerTab(val icon: ImageVector, val labelRes: Int)

private val tunerTabs = listOf(
    TunerTab(Icons.Filled.Tune, R.string.nav_home),
    TunerTab(Icons.Filled.Equalizer, R.string.nav_modules),
    TunerTab(Icons.Filled.Settings, R.string.nav_settings),
)

/**
 * AudioLab 调音台外壳：直接沿用 FolkShell 的 UI 框架（顶栏 barSurface 玻璃材质 +
 * 底栏 / 侧栏 Rail + HorizontalPager 三页 + 壁纸透射），内容换成调音台三页。
 */
@Composable
fun TunerShell(
    settings: Settings,
    background: Bitmap?,
    backgroundStrong: Bitmap?,
) {
    val pagerState = rememberPagerState(pageCount = { tunerTabs.size })
    val scope = rememberCoroutineScope()
    var tabJob by remember { mutableStateOf<Job?>(null) }

    val context = LocalContext.current
    val tuner = remember { TunerState(scope, context.applicationContext) }
    LaunchedEffect(Unit) { tuner.refreshNow() }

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

    val tabIndex = pagerState.currentPage
    val barState = BarState(titleRes = tunerTabs[tabIndex].labelRes, index = tabIndex)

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
                // 内容区（被录进内容图层）与顶栏是两个兄弟节点，避免顶栏把自己录进去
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
                                .padding(bottom = contentBottom),
                        ) { page ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                when (page) {
                                    0 -> MainTunePage(tuner)
                                    1 -> AdvancedTunePage(tuner)
                                    else -> OthersPage(tuner)
                                }
                            }
                        }

                        TopBar(
                            bar = barState,
                            contentLayer = contentLayer,
                            layerOrigin = layerOrigin,
                        )
                    }
                }
            }

            if (!railMode) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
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

        // 正在写入音效：模态加载弹窗（写入参数 / 挂载 / 热重启音频服务期间禁止操作）
        if (tuner.applying) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("正在写入音效") },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                        )
                        Text("正在写入音效，请勿关闭软件")
                    }
                },
                confirmButton = {},
            )
        }

        // 写入完成提示：系统「音效选择」还不是 Bass Boost 时，引导用户去音质音效切换
        if (tuner.showBassBoostHint) {
            val hintText = "要想让音效生效，你需要进行额外的步骤。点击这里进入音质音效并且将音效选择设置为Bass Boost"
            val linkStart = hintText.indexOf("点击这里")
            val linkEnd = linkStart + "点击这里".length
            val annotated = buildAnnotatedString {
                append(hintText)
                addStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    linkStart,
                    linkEnd,
                )
            }
            AlertDialog(
                onDismissRequest = { tuner.showBassBoostHint = false },
                title = { Text("还需要一步") },
                text = {
                    ClickableText(
                        text = annotated,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        onClick = { offset ->
                            if (offset in linkStart until linkEnd) {
                                tuner.showBassBoostHint = false
                                openSoundEffect(context)
                            }
                        },
                    )
                },
                confirmButton = {
                    TextButton(onClick = { tuner.showBassBoostHint = false }) { Text("确定") }
                },
            )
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
            tunerTabs.forEachIndexed { index, item ->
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
                tunerTabs.forEachIndexed { index, item ->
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
    item: TunerTab,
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
        tunerTabs.forEachIndexed { index, item ->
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

private data class BarState(
    val titleRes: Int,
    /** 一级标签序号：标题按序号方向滑入滑出 */
    val index: Int,
)

/**
 * 固定顶栏：背景、高度、分割线不参与切换动画，只有标题文字按方向滑入滑出。
 */
@Composable
private fun TopBar(
    bar: BarState,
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
                gradientBlur = true,
                showContent = settings.topShowContent,
            )
            .padding(top = topInset)
            .height(TopBarHeight),
    ) {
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
    }
}

private fun barTransition(initial: BarState, target: BarState): ContentTransform {
    val forward = target.index >= initial.index
    val dir = if (forward) 1 else -1

    val enter = slideInHorizontally(tween(280)) { width -> width * dir / 3 } +
        fadeIn(tween(220, delayMillis = 50))
    val exit = slideOutHorizontally(tween(190)) { width -> -width * dir / 3 } +
        fadeOut(tween(130))
    return enter togetherWith exit
}
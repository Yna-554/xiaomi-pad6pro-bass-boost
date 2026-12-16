package com.folkshell.shell.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.folkshell.shell.theme.LocalSettings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.SectionTitleStyle

/** 顶栏高度（不含状态栏），页面内容据此让出空间 */
val TopBarHeight = 56.dp

/**
 * 页面容器：只负责滚动与顶栏留白。
 *
 * 标题、返回键都由 ShellApp 里那条固定的顶栏绘制，
 * 所以这里不再画页头——翻页、进二级页时顶栏本身完全不动。
 */
@Composable
fun PageScaffold(
    content: @Composable ColumnScope.() -> Unit,
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val tokens = LocalTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = statusTop + TopBarHeight)
            .padding(bottom = 28.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        content()
        Spacer(Modifier.height(tokens.groupGap))
    }
}

@Composable
fun GroupSectionHeader(title: String) {
    val tokens = LocalTokens.current
    if (tokens.sectionTitleStyle == SectionTitleStyle.OUTSIDE_GROUP) {
        Column {
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = tokens.screenPadding + 4.dp, bottom = 6.dp),
            )
        }
    } else {
        Column {
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = tokens.screenPadding + 8.dp, bottom = 8.dp),
            )
        }
    }
}

/**
 * 分组之间的间隔。
 *
 * 打开「分组横条」后，间隔正中会多出一条贯穿的分界线，
 * 总高度保持不变，所以开关它不会让页面长度跳一下。
 */
@Composable
fun GroupSpacer() {
    val tokens = LocalTokens.current
    val gap = tokens.groupGap
    if (LocalSettings.current.groupDivider) {
        Column {
            Spacer(Modifier.height(gap / 2))
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = tokens.screenPadding),
                thickness = 0.8.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(gap / 2))
        }
    } else {
        Spacer(Modifier.height(gap))
    }
}

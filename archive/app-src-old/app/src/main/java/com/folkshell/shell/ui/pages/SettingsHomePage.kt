package com.folkshell.shell.ui.pages

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.folkshell.shell.R
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.ui.SubRoutes
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.GroupSpacer
import com.folkshell.shell.ui.components.NavRow
import com.folkshell.shell.ui.components.PageScaffold
import com.folkshell.shell.ui.components.RowDivider

private data class Entry(
    @androidx.annotation.StringRes val titleRes: Int,
    @androidx.annotation.StringRes val descRes: Int,
    val icon: ImageVector,
    val route: String,
)

/** 设置首页只保留三项：个性化 / 语言 / 主题 */
private val entries = listOf(
    Entry(R.string.item_personalize, R.string.item_personalize_desc, Icons.Rounded.Tune, SubRoutes.PERSONALIZE),
    Entry(R.string.item_language, R.string.item_language_desc, Icons.Rounded.Language, SubRoutes.LANGUAGE),
    Entry(R.string.item_theme, R.string.item_theme_desc, Icons.Rounded.Palette, SubRoutes.THEME),
)

@Composable
fun SettingsHomePage(
    settings: Settings,
    onOpen: (String) -> Unit,
) {
    val tokens = LocalTokens.current

    PageScaffold {
        Spacer(Modifier.height(4.dp))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            entries.forEachIndexed { index, entry ->
                if (index > 0) RowDivider(true)
                NavRow(
                    title = stringResource(entry.titleRes),
                    summary = stringResource(entry.descRes),
                    icon = entry.icon,
                    onClick = { onOpen(entry.route) },
                )
            }
        }

        GroupSpacer()
        Text(
            text = stringResource(R.string.settings_footer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = tokens.screenPadding + 8.dp),
        )
    }
}

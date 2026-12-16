package com.folkshell.shell.ui.pages

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.folkshell.shell.R
import com.folkshell.shell.data.AppState
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.AppLanguage
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.ui.components.ChoiceRow
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.PageScaffold
import com.folkshell.shell.ui.components.RowDivider
import com.folkshell.shell.util.LocaleUtil

@Composable
fun LanguagePage(
    settings: Settings,
    state: AppState,
    onRestart: () -> Unit,
) {
    val tokens = LocalTokens.current
    val context = LocalContext.current

    PageScaffold {
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            AppLanguage.entries.forEachIndexed { index, language ->
                if (index > 0) RowDivider(true)
                ChoiceRow(
                    title = stringResource(language.labelRes),
                    selected = settings.language == language,
                    onClick = {
                        if (settings.language != language) {
                            state.setLanguage(language)
                            LocaleUtil.setPreferredTag(context, language.tag.takeIf { it.isNotBlank() })
                            onRestart()
                        }
                    },
                )
            }
        }

        Text(
            text = stringResource(R.string.item_language_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = tokens.screenPadding + 8.dp, vertical = 10.dp),
        )
    }
}

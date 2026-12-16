package com.folkshell.shell.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.folkshell.shell.R
import com.folkshell.shell.data.AppState
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.AccentPreset
import com.folkshell.shell.theme.CardStyle
import com.folkshell.shell.theme.ColorSpec
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.PaletteStyle
import com.folkshell.shell.theme.ThemeMode
import com.folkshell.shell.theme.supportsDynamicColor
import com.folkshell.shell.theme.supportsSystemDarkMode
import com.folkshell.shell.ui.components.ChipGrid
import com.folkshell.shell.ui.components.ChoiceRow
import com.folkshell.shell.ui.components.ColorSwatchGrid
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.GroupSectionHeader
import com.folkshell.shell.ui.components.GroupSpacer
import com.folkshell.shell.ui.components.OptionChips
import com.folkshell.shell.ui.components.PageScaffold
import com.folkshell.shell.ui.components.RowDivider
import com.folkshell.shell.ui.components.SliderRow
import com.folkshell.shell.ui.components.SwitchRow

@Composable
fun ThemePage(settings: Settings, state: AppState) {
    val tokens = LocalTokens.current
    val monetSupported = supportsDynamicColor
    val systemDarkSupported = supportsSystemDarkMode

    PageScaffold {
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            ColorPreview()
        }

        /* ------------------------- 明暗 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_dark_mode))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            val modes = if (systemDarkSupported) {
                ThemeMode.entries
            } else {
                ThemeMode.entries.filter { it != ThemeMode.SYSTEM }
            }
            modes.forEachIndexed { index, mode ->
                if (index > 0) RowDivider(true)
                ChoiceRow(
                    title = stringResource(mode.labelRes),
                    selected = settings.themeMode == mode,
                    onClick = { state.setThemeMode(mode) },
                )
            }
            RowDivider(true)
            SwitchRow(
                title = stringResource(R.string.amoled_title),
                summary = stringResource(R.string.amoled_desc),
                checked = settings.amoled,
                onCheckedChange = { state.setAmoled(it) },
            )
        }
        if (!systemDarkSupported) {
            Hint(stringResource(R.string.dark_unsupported_desc))
        }

        /* ------------------------- 颜色 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_color))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            SwitchRow(
                title = stringResource(R.string.monet_title),
                summary = if (monetSupported) {
                    stringResource(R.string.monet_desc)
                } else {
                    stringResource(R.string.monet_requires)
                },
                checked = settings.monet && monetSupported,
                enabled = monetSupported,
                onCheckedChange = { state.setMonet(it) },
            )
            if (!monetSupported) {
                RowDivider(true)
                Text(
                    text = stringResource(R.string.monet_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            RowDivider(true)
            ColorSwatchGrid(
                colors = AccentPreset.entries.map { Color(it.argb) },
                labels = AccentPreset.entries.map { stringResource(it.labelRes) },
                selectedIndex = AccentPreset.entries.indexOf(settings.accent),
                onSelect = { state.setAccent(AccentPreset.entries[it]) },
            )
        }

        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.color_spec_title))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            OptionChips(
                options = ColorSpec.entries.map { it.displayName },
                selectedIndex = ColorSpec.entries.indexOf(settings.colorSpec),
                onSelect = { state.setColorSpec(ColorSpec.entries[it]) },
            )
            RowDivider(true)
            ChipGrid(
                options = PaletteStyle.entries.map { stringResource(it.labelRes) },
                columns = 3,
                selectedIndex = PaletteStyle.entries.indexOf(settings.paletteStyle),
                onSelect = { state.setPaletteStyle(PaletteStyle.entries[it]) },
            )
        }

        /* ------------------------- 卡片材质 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_card))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            ChipGrid(
                options = CardStyle.entries.map { stringResource(it.labelRes) },
                columns = 2,
                selectedIndex = CardStyle.entries.indexOf(settings.cardStyle),
                onSelect = { state.setCardStyle(CardStyle.entries[it]) },
            )
            Text(
                text = stringResource(settings.cardStyle.descRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.card_blur),
                value = settings.cardBlur,
                valueLabel = "${(settings.cardBlur * 100).toInt()}%",
                enabled = settings.cardStyle.needsBackdrop,
                onChange = { state.setCardBlur(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.card_opacity),
                value = settings.cardOpacity,
                valueLabel = "${(settings.cardOpacity * 100).toInt()}%",
                onChange = { state.setCardOpacity(it) },
            )
        }
        Hint(stringResource(R.string.card_hint))

        TextButton(
            onClick = { state.resetAccent() },
            modifier = Modifier.padding(horizontal = tokens.screenPadding, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.restore_default_theme),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = LocalTokens.current.screenPadding + 8.dp,
            end = LocalTokens.current.screenPadding + 8.dp,
            top = 10.dp,
        ),
    )
}

@Composable
private fun ColorPreview() {
    val scheme = MaterialTheme.colorScheme
    val tokens = LocalTokens.current

    Column(modifier = Modifier.padding(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Swatch(scheme.primary, 52.dp)
            Swatch(scheme.primaryContainer, 44.dp)
            Swatch(scheme.secondary, 36.dp)
            Swatch(scheme.tertiary, 30.dp)
            Swatch(scheme.error, 24.dp)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(color = scheme.primary, shape = RoundedCornerShape(tokens.cornerMedium)) {
                Text(
                    text = "Aa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            Surface(color = scheme.primaryContainer, shape = RoundedCornerShape(tokens.cornerMedium)) {
                Text(
                    text = "Container",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                )
            }
            Spacer(Modifier.width(2.dp))
            Surface(color = scheme.surfaceContainerHighest, shape = RoundedCornerShape(tokens.cornerMedium)) {
                Text(
                    text = "Surface",
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                )
            }
        }
    }
}

@Composable
private fun Swatch(color: Color, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

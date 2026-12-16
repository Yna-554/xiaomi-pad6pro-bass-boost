package com.folkshell.shell.ui.pages

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.folkshell.shell.R
import com.folkshell.shell.data.AppState
import com.folkshell.shell.data.Settings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.NavMode
import com.folkshell.shell.theme.PageTransition
import com.folkshell.shell.theme.VenueMaterial
import com.folkshell.shell.ui.components.ChipGrid
import com.folkshell.shell.ui.components.ChoiceRow
import com.folkshell.shell.ui.components.supportsLiquidGlass
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.GroupSectionHeader
import com.folkshell.shell.ui.components.GroupSpacer
import com.folkshell.shell.ui.components.NavRow
import com.folkshell.shell.ui.components.PageScaffold
import com.folkshell.shell.ui.components.RowDivider
import com.folkshell.shell.ui.components.SliderRow
import com.folkshell.shell.ui.components.SwitchRow
import com.folkshell.shell.util.Haptics

@Composable
fun PersonalizePage(settings: Settings, state: AppState) {
    val tokens = LocalTokens.current
    val context = LocalContext.current
    val background by state.background.collectAsStateWithLifecycle()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            state.importBackground(uri) { ok ->
                Toast.makeText(
                    context,
                    context.getString(if (ok) R.string.bg_picked else R.string.bg_fail),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            state.importFont(uri) { ok ->
                Toast.makeText(
                    context,
                    context.getString(if (ok) R.string.font_picked else R.string.font_pick_fail),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    PageScaffold {

        /* ------------------------- 界面 ------------------------- */
        GroupSectionHeader(stringResource(R.string.section_interface))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            SwitchRow(
                title = stringResource(R.string.group_divider),
                summary = stringResource(R.string.group_divider_desc),
                checked = settings.groupDivider,
                onCheckedChange = { state.setGroupDivider(it) },
            )
        }

        /* ------------------------- 导航栏 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_nav))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            NavMode.entries.forEachIndexed { index, mode ->
                if (index > 0) RowDivider(true)
                ChoiceRow(
                    title = stringResource(mode.labelRes),
                    summary = if (mode == NavMode.AUTO) stringResource(R.string.nav_mode_auto_desc) else null,
                    selected = settings.navMode == mode,
                    onClick = { state.setNavMode(mode) },
                )
            }
            RowDivider(true)
            SwitchRow(
                title = stringResource(R.string.compact_title),
                summary = stringResource(R.string.compact_desc),
                checked = settings.compact,
                onCheckedChange = { state.setCompact(it) },
            )
        }

        /* ------------------------- 顶栏 / 底栏 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_top_bar))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            VenueMaterialSection(
                selected = settings.topMaterial,
                onSelect = { state.setTopMaterial(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_opacity),
                value = settings.topOpacity,
                valueLabel = "${(settings.topOpacity * 100).toInt()}%",
                onChange = { state.setTopOpacity(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_blur),
                value = settings.topBlur,
                valueLabel = "${(settings.topBlur * 100).toInt()}%",
                enabled = settings.topMaterial.samplesBackdrop,
                onChange = { state.setTopBlur(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_refraction),
                value = settings.topRefraction,
                valueLabel = "${(settings.topRefraction * 100).toInt()}%",
                enabled = settings.topMaterial == VenueMaterial.LIQUID,
                onChange = { state.setTopRefraction(it) },
            )
            RowDivider(true)
            SwitchRow(
                title = stringResource(R.string.bar_show_content),
                summary = stringResource(R.string.bar_show_content_desc),
                checked = settings.topShowContent,
                enabled = settings.topMaterial != VenueMaterial.SOLID,
                onCheckedChange = { state.setTopShowContent(it) },
            )
        }

        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_bottom_bar))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            VenueMaterialSection(
                selected = settings.navMaterial,
                onSelect = { state.setNavMaterial(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_opacity),
                value = settings.navOpacity,
                valueLabel = "${(settings.navOpacity * 100).toInt()}%",
                onChange = { state.setNavOpacity(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_blur),
                value = settings.navBlur,
                valueLabel = "${(settings.navBlur * 100).toInt()}%",
                enabled = settings.navMaterial.samplesBackdrop,
                onChange = { state.setNavBlur(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bar_refraction),
                value = settings.navRefraction,
                valueLabel = "${(settings.navRefraction * 100).toInt()}%",
                enabled = settings.navMaterial == VenueMaterial.LIQUID,
                onChange = { state.setNavRefraction(it) },
            )
        }
        Text(
            text = stringResource(R.string.bar_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = tokens.screenPadding + 8.dp,
                end = tokens.screenPadding + 8.dp,
                top = 10.dp,
            ),
        )

        /* ------------------------- 动画 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_animation))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            ChipGrid(
                options = PageTransition.entries.map { stringResource(it.labelRes) },
                columns = 3,
                selectedIndex = PageTransition.entries.indexOf(settings.pageTransition),
                onSelect = { state.setPageTransition(PageTransition.entries[it]) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.anim_speed),
                value = settings.animSpeed,
                valueLabel = "${(settings.animSpeed * 100).toInt()}%",
                onChange = { state.setAnimSpeed(it) },
            )
        }
        Text(
            text = stringResource(R.string.anim_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = tokens.screenPadding + 8.dp,
                end = tokens.screenPadding + 8.dp,
                top = 10.dp,
            ),
        )

        /* ------------------------- 背景 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_background))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(140.dp)
                    .clip(RoundedCornerShape(tokens.cornerMedium))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                if (background != null) {
                    Image(
                        bitmap = background!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        filterQuality = androidx.compose.ui.graphics.FilterQuality.Medium,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.bg_none),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            RowDivider(true)
            NavRow(
                title = stringResource(R.string.bg_pick),
                icon = Icons.Rounded.Image,
                onClick = {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )
            RowDivider(true)
            NavRow(
                title = stringResource(R.string.bg_clear),
                enabled = settings.backgroundPath != null,
                onClick = { state.clearBackground() },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bg_blur),
                value = settings.bgBlur,
                valueLabel = "${(settings.bgBlur * 100).toInt()}%",
                enabled = settings.backgroundPath != null,
                onChange = { state.setBgBlur(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.bg_dim),
                value = settings.bgDim,
                valueLabel = "${(settings.bgDim * 100).toInt()}%",
                enabled = settings.backgroundPath != null,
                onChange = { state.setBgDim(it) },
            )
        }

        /* ------------------------- 字体 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.section_font))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            ChoiceRow(
                title = stringResource(R.string.font_system),
                selected = settings.fontPath == null,
                onClick = { state.clearFont() },
            )
            RowDivider(true)
            ChoiceRow(
                title = stringResource(R.string.font_custom),
                selected = settings.fontPath != null,
                onClick = { fontPicker.launch(arrayOf("*/*")) },
            )
            RowDivider(true)
            NavRow(
                title = stringResource(R.string.font_pick),
                icon = Icons.Rounded.TextFields,
                onClick = { fontPicker.launch(arrayOf("*/*")) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.font_scale),
                value = settings.fontScale,
                valueLabel = "${(settings.fontScale * 100).toInt()}%",
                onChange = { state.setFontScale(it) },
            )
            Text(
                text = stringResource(R.string.font_preview_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(18.dp),
            )
        }

        /* ------------------------- 触摸反馈 ------------------------- */
        GroupSpacer()
        GroupSectionHeader(stringResource(R.string.haptics_title))
        FolkCard(modifier = Modifier.padding(horizontal = tokens.screenPadding)) {
            SwitchRow(
                title = stringResource(R.string.haptics_enable),
                summary = stringResource(R.string.haptics_enable_desc),
                checked = settings.hapticsEnabled,
                onCheckedChange = { state.setHapticsEnabled(it) },
            )
            RowDivider(true)
            SliderRow(
                title = stringResource(R.string.haptics_intensity),
                value = settings.hapticsIntensity,
                valueLabel = "${(settings.hapticsIntensity * 100).toInt()}%",
                enabled = settings.hapticsEnabled,
                onChange = { state.setHapticsIntensity(it) },
            )
            RowDivider(true)
            ChoiceRow(
                title = stringResource(R.string.haptics_scope_global),
                selected = settings.hapticsGlobal,
                onClick = { state.setHapticsGlobal(true) },
            )
            RowDivider(true)
            ChoiceRow(
                title = stringResource(R.string.haptics_scope_nav),
                selected = !settings.hapticsGlobal,
                onClick = { state.setHapticsGlobal(false) },
            )
        }

        TextButton(
            onClick = { Haptics.tap(context, settings) },
            enabled = settings.hapticsEnabled,
            modifier = Modifier.padding(horizontal = tokens.screenPadding, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.haptics_test),
                color = if (settings.hapticsEnabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun VenueMaterialSection(
    selected: VenueMaterial,
    onSelect: (VenueMaterial) -> Unit,
) {
    // 真液态玻璃要 RuntimeShader（AGSL），Android 13 以下没有，直接禁用该项
    val liquidAvailable = supportsLiquidGlass
    val enabled = if (liquidAvailable) {
        VenueMaterial.entries.indices.toSet()
    } else {
        VenueMaterial.entries.indices.toSet() - VenueMaterial.entries.indexOf(VenueMaterial.LIQUID)
    }

    ChipGrid(
        options = VenueMaterial.entries.map { stringResource(it.labelRes) },
        columns = 2,
        selectedIndex = VenueMaterial.entries.indexOf(selected),
        enabledIndices = enabled,
        onSelect = { onSelect(VenueMaterial.entries[it]) },
    )
    if (!liquidAvailable) {
        Text(
            text = stringResource(R.string.liquid_requires_a13),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
    }
}

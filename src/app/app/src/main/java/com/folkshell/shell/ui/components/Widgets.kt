package com.folkshell.shell.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toIntSize
import com.folkshell.shell.theme.CardStyle
import com.folkshell.shell.theme.LocalBackdrop
import com.folkshell.shell.theme.LocalIsDark
import com.folkshell.shell.theme.LocalSettings
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.theme.drawBackdropSlice
import com.folkshell.shell.util.Haptics
import kotlin.math.roundToInt

/**
 * 返回一个「点击即触发触感反馈」的动作。
 * clickable 的 onClick 不是 @Composable 上下文，所以必须在组合期先拿到 settings。
 */
@Composable
fun rememberFolkTap(): () -> Unit {
    val context = LocalContext.current
    val settings = LocalSettings.current
    return remember(context, settings) {
        { Haptics.tap(context, settings) }
    }
}

/** 统一的点击行为，跟随主题的涟漪开关 */
@Composable
fun Modifier.folkClick(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val tokens = LocalTokens.current
    val interaction = remember { MutableInteractionSource() }
    return this.clickable(
        enabled = enabled,
        interactionSource = interaction,
        indication = if (tokens.rippleEnabled) LocalIndication.current else null,
        onClick = onClick,
    )
}

/**
 * 分组卡片。
 *
 * 材质不止「一层颜色」，卡片可以：
 * - 独立采样自己身后的背景（[CardStyle.CLEAR] / [CardStyle.FROSTED]），
 *   所以能做到比背景更透亮、或者比背景更模糊；
 * - 完全遮挡背景变成纯色块（[CardStyle.SOLID]）；
 * - 只留一圈描边（[CardStyle.OUTLINE]）。
 *
 * 采样一律走预生成的位图（普通 / 强模糊两份），不使用 RenderEffect，
 * 因此在 Android 8 上也有同样的表现，且滚动时没有实时模糊的开销。
 */
@Composable
fun FolkCard(
    modifier: Modifier = Modifier,
    style: CardStyle? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalTokens.current
    val settings = LocalSettings.current
    val backdrop = LocalBackdrop.current
    val dark = LocalIsDark.current
    val scheme = MaterialTheme.colorScheme
    val cardStyle = style ?: settings.cardStyle
    val shape = RoundedCornerShape(tokens.cornerLarge)
    val radiusPx = with(LocalDensity.current) { tokens.cornerLarge.toPx() }

    var origin by remember { mutableStateOf(IntOffset.Zero) }

    val baseColor = when (cardStyle) {
        CardStyle.DEFAULT -> scheme.surfaceContainer.copy(alpha = settings.cardOpacity.coerceIn(0.35f, 1f))
        CardStyle.SOLID -> if (dark) scheme.surfaceContainerHigh else scheme.surfaceContainerLow
        CardStyle.CLEAR -> scheme.surfaceContainer.copy(alpha = 0.14f)
        CardStyle.FROSTED -> scheme.surfaceContainer.copy(
            alpha = 0.36f + settings.cardBlur.coerceIn(0f, 1f) * 0.42f,
        )
        CardStyle.OUTLINE -> scheme.surface.copy(alpha = 0.05f)
    }

    // 「更透亮」= 在采样背景之上压一层薄白，让卡片区域比周围背景亮一档
    val wash = when (cardStyle) {
        CardStyle.CLEAR -> Color.White.copy(alpha = if (dark) 0.05f else 0.22f)
        CardStyle.FROSTED -> Color.White.copy(alpha = if (dark) 0.02f else 0.10f)
        else -> Color.Transparent
    }

    val sampling = backdrop.hasImage && cardStyle.needsBackdrop
    val bitmap: ImageBitmap? = if (cardStyle == CardStyle.FROSTED) {
        backdrop.strong ?: backdrop.normal
    } else {
        backdrop.normal
    }

    val decorated = modifier
        .fillMaxWidth()
        .then(
            if (cardStyle == CardStyle.DEFAULT || cardStyle == CardStyle.SOLID) {
                Modifier.shadow(tokens.cardElevation, shape, clip = false)
            } else {
                Modifier
            },
        )
        .onGloballyPositioned { origin = it.positionInRoot().let { p -> IntOffset(p.x.roundToInt(), p.y.roundToInt()) } }
        .clip(shape)
        .drawWithCache {
            val path = Path().apply {
                addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radiusPx, radiusPx)))
            }
            onDrawWithContent {
                clipPath(path) {
                    if (sampling && bitmap != null) {
                        drawBackdropSlice(bitmap, backdrop.rootSize, origin, size.toIntSize())
                    }
                    if (wash.alpha > 0f) drawRect(wash)
                    drawRect(baseColor)
                }
                drawContent()
            }
        }
        .then(
            if (cardStyle == CardStyle.OUTLINE) {
                Modifier.border(1.dp, scheme.outlineVariant, shape)
            } else {
                Modifier
            },
        )

    Column(modifier = decorated, content = content)
}

/** 卡片内的行分隔线 */
@Composable
fun RowDivider(visible: Boolean) {
    val tokens = LocalTokens.current
    if (visible && tokens.useDividers) {
        HorizontalDivider(
            modifier = Modifier.padding(start = 16.dp),
            thickness = 0.7.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
fun SettingRow(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val tokens = LocalTokens.current
    val tap = rememberFolkTap()
    val titleColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = tokens.rowMinHeight)
            .then(
                if (onClick != null && enabled) {
                    Modifier.folkClick {
                        tap()
                        onClick()
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else titleColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (enabled) 1f else 0.5f,
                    ),
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun NavRow(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    SettingRow(
        title = title,
        summary = summary,
        icon = icon,
        enabled = enabled,
        onClick = onClick,
        trailing = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp),
            )
        },
    )
}

@Composable
fun SwitchRow(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val tap = rememberFolkTap()
    SettingRow(
        title = title,
        summary = summary,
        icon = icon,
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = {
                    tap()
                    onCheckedChange(it)
                },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
    )
}

@Composable
fun ChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
) {
    val tokens = LocalTokens.current
    val tap = rememberFolkTap()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = tokens.rowMinHeight)
            .folkClick {
                tap()
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            )
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun FolkChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val tap = rememberFolkTap()
    FilterChip(
        selected = selected,
        enabled = enabled,
        onClick = {
            tap()
            onClick()
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        modifier = modifier,
        shape = RoundedCornerShape(LocalTokens.current.cornerSmall),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
        border = null,
    )
}

@Composable
fun OptionChips(
    options: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { index, label ->
            Box(modifier = Modifier.weight(1f)) {
                FolkChip(
                    label = label,
                    selected = index == selectedIndex,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (enabled) onSelect(index) },
                )
            }
        }
    }
}

@Composable
fun ChipGrid(
    options: List<String>,
    columns: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    enabledIndices: Set<Int> = options.indices.toSet(),
    onSelect: (Int) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.chunked(columns).forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEachIndexed { colIndex, label ->
                    val index = rowIndex * columns + colIndex
                    Box(modifier = Modifier.weight(1f)) {
                        FolkChip(
                            label = label,
                            selected = index == selectedIndex,
                            enabled = index in enabledIndices,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onSelect(index) },
                        )
                    }
                }
                repeat(columns - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ColorSwatchGrid(
    colors: List<Color>,
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val tap = rememberFolkTap()
    val columns = 5
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        colors.chunked(columns).forEachIndexed { rowIndex, rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowColors.forEachIndexed { colIndex, color ->
                    val index = rowIndex * columns + colIndex
                    val selected = index == selectedIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(LocalTokens.current.cornerSmall))
                            .folkClick {
                                tap()
                                onSelect(index)
                            }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selected) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (color.luminance() > 0.55f) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = labels.getOrElse(index) { "" },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
                repeat(columns - rowColors.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun SliderRow(
    title: String,
    value: Float,
    valueLabel: String,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    summary: String? = null,
    enabled: Boolean = true,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                },
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!summary.isNullOrEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            valueRange = valueRange,
            onValueChange = onChange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
        )
    }
}

package io.github.japskiddin.sudoku.feature.history.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.japskiddin.sudoku.core.designsystem.theme.SudokuTheme
import io.github.japskiddin.sudoku.core.designsystem.theme.ripple.ripple
import io.github.japskiddin.sudoku.core.feature.utils.getName
import io.github.japskiddin.sudoku.core.model.GameDifficulty
import io.github.japskiddin.sudoku.core.model.GameType
import io.github.japskiddin.sudoku.feature.history.ui.logic.HistoryDuration
import io.github.japskiddin.sudoku.feature.history.ui.logic.HistoryFilters
import io.github.japskiddin.sudoku.feature.history.ui.resources.Res
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_all
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_completed
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_difficulty
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_duration
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_duration_fifteen_or_more
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_duration_five_to_fourteen
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_duration_under_five
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_not_completed
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_size
import io.github.japskiddin.sudoku.feature.history.ui.resources.history_filter_status
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val boardTypes = GameType.entries - GameType.UNSPECIFIED
private val difficulties = GameDifficulty.entries - GameDifficulty.UNSPECIFIED
private val completionOptions = listOf(true, false)
private val menuGap = 4.dp

@Composable
internal fun HistoryFilterBar(
    filters: HistoryFilters,
    onFiltersChange: (HistoryFilters) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(bottom = 8.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            title = stringResource(Res.string.history_filter_size),
            options = boardTypes,
            value = filters.type,
            onSelect = { onFiltersChange(filters.copy(type = it)) },
            optionLabel = { it.title.replace('x', '×') },
        )
        FilterChip(
            title = stringResource(Res.string.history_filter_duration),
            options = HistoryDuration.entries,
            value = filters.duration,
            onSelect = { onFiltersChange(filters.copy(duration = it)) },
            optionLabel = { stringResource(it.labelResource()) },
        )
        FilterChip(
            title = stringResource(Res.string.history_filter_difficulty),
            options = difficulties,
            value = filters.difficulty,
            onSelect = { onFiltersChange(filters.copy(difficulty = it)) },
            optionLabel = { stringResource(it.getName()) },
        )
        FilterChip(
            title = stringResource(Res.string.history_filter_status),
            options = completionOptions,
            value = filters.completed,
            onSelect = { onFiltersChange(filters.copy(completed = it)) },
            optionLabel = {
                stringResource(
                    if (it) Res.string.history_filter_completed else Res.string.history_filter_not_completed
                )
            },
        )
    }
}

@Composable
private fun <T : Any> FilterChip(
    title: String,
    options: List<T>,
    value: T?,
    onSelect: (T?) -> Unit,
    optionLabel: @Composable (T) -> String,
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorBottom by remember { mutableIntStateOf(0) }
    Box(
        modifier = Modifier.onGloballyPositioned {
            anchorBottom = (it.positionInWindow().y + it.size.height).roundToInt()
        },
    ) {
        Chip(
            label = if (value == null) title else optionLabel(value),
            title = title,
            active = value != null,
            onClick = { expanded = true },
        )
        if (expanded) {
            FilterMenu(
                anchorBottom = anchorBottom,
                options = options,
                value = value,
                onDismiss = { expanded = false },
                onSelect = {
                    expanded = false
                    onSelect(it)
                },
                optionLabel = optionLabel,
            )
        }
    }
}

@Composable
private fun Chip(
    label: String,
    title: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = SudokuTheme.colors
    val accent = colors.gameButtonBackgroundNormal
    val foreground = if (active) colors.onGameButton else accent

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (active) accent else colors.card)
            .border(1.dp, accent, CircleShape)
            .semantics { selected = active }
            .clickable(
                onClickLabel = title,
                role = Role.Button,
                interactionSource = null,
                indication = ripple(color = foreground),
                onClick = onClick,
            )
            .heightIn(min = 40.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = label,
            style = SudokuTheme.typography.toolButton.copy(color = foreground),
        )
        Canvas(modifier = Modifier.size(width = 8.dp, height = 4.dp)) {
            val middle = Offset(size.width / 2f, size.height)
            drawLine(foreground, Offset.Zero, middle, strokeWidth = 1.5.dp.toPx())
            drawLine(foreground, middle, Offset(size.width, 0f), strokeWidth = 1.5.dp.toPx())
        }
    }
}

@Composable
private fun <T : Any> FilterMenu(
    anchorBottom: Int,
    options: List<T>,
    value: T?,
    onDismiss: () -> Unit,
    onSelect: (T?) -> Unit,
    optionLabel: @Composable (T) -> String,
) {
    val density = LocalDensity.current
    val gap = with(density) { menuGap.roundToPx() }
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val bottomInset = WindowInsets.safeDrawing.getBottom(density)
    val maxHeight = with(density) {
        (windowHeight - bottomInset - anchorBottom - gap).coerceAtLeast(0).toDp()
    }
    val shape = RoundedCornerShape(12.dp)

    Popup(
        popupPositionProvider = remember(gap) { BelowChipPositionProvider(gap) },
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 128.dp, max = 260.dp)
                .width(IntrinsicSize.Max)
                .heightIn(max = maxHeight)
                .shadow(8.dp, shape)
                .clip(shape)
                .background(SudokuTheme.colors.dialog)
                .padding(4.dp)
                .verticalScroll(rememberScrollState())
                .selectableGroup(),
        ) {
            FilterOption(
                label = stringResource(Res.string.history_filter_all),
                selected = value == null,
                onClick = { onSelect(null) },
            )
            options.forEach { option ->
                FilterOption(
                    label = optionLabel(option),
                    selected = value == option,
                    onClick = { onSelect(option) },
                )
            }
        }
    }
}

@Composable
private fun FilterOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = SudokuTheme.colors
    val foreground = if (selected) colors.onGameButton else colors.onDialog
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.gameButtonBackgroundNormal else colors.dialog)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = null,
                indication = ripple(color = foreground),
                onClick = onClick,
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = label,
            style = SudokuTheme.typography.dialog.copy(
                color = foreground,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            ),
        )
    }
}

private fun HistoryDuration.labelResource() = when (this) {
    HistoryDuration.UNDER_FIVE_MINUTES -> Res.string.history_filter_duration_under_five
    HistoryDuration.FROM_FIVE_TO_FOURTEEN_MINUTES -> Res.string.history_filter_duration_five_to_fourteen
    HistoryDuration.FIFTEEN_MINUTES_OR_MORE -> Res.string.history_filter_duration_fifteen_or_more
}

private class BelowChipPositionProvider(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val start = when (layoutDirection) {
            LayoutDirection.Ltr -> anchorBounds.left
            LayoutDirection.Rtl -> anchorBounds.right - popupContentSize.width
        }
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        return IntOffset(start.coerceIn(0, maxX), anchorBounds.bottom + gap)
    }
}

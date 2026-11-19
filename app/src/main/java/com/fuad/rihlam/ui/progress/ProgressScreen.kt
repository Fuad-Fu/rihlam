package com.fuad.rihlam.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.setup.NeedsPlanCard
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.fill.Moon
import com.adamglin.phosphoricons.fill.Sun
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.setup.DurationSetupSheet
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlin.math.floor
import com.composables.icons.lucide.R as LucideR
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    onBeginNewJourney: () -> Unit,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var durationSheetVisible by rememberSaveable { mutableStateOf(false) }

    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()

    var showNewJourneyDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RihlamSpacing.lg),
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Your progress so far",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1F)
            )
            ThemeToggleButton(
                isDark = isDark,
                onToggle = onToggleTheme,
            )
        }

        Spacer(Modifier.height(10.dp))
        Squiggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            if (state.needsSetup) {
                Spacer(Modifier.height(RihlamSpacing.lg))
                NeedsPlanCard(onSetDuration = { durationSheetVisible = true })
                Spacer(Modifier.height(RihlamSpacing.xxl))
                return@Column
            }

            if (state.isLoading) {
                return@Column
            }

            JourneyProgressCard(
                current = state.currentDay,
                total = state.totalDays,
            )

            Spacer(Modifier.height(RihlamSpacing.xxl))

            Text(
                text = "DAILY PROOF",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(RihlamSpacing.sm))

            Stats(state)

            Spacer(Modifier.height(RihlamSpacing.xl))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = Shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(Modifier.padding(RihlamSpacing.md)) {
                    Heatmap(
                        cells = state.cells,
                        onDayClick = viewModel::onDayClick,
                    )

                    Spacer(Modifier.height(RihlamSpacing.sm))

                    HeatmapLegend()
                }
            }

            Spacer(Modifier.height(RihlamSpacing.xxl))

            if (state.weekMatrix.isNotEmpty()) {
                Text(
                    text = "WEEKLY PROOF",
                    style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(Modifier.height(RihlamSpacing.sm))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = Shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(Modifier.padding(RihlamSpacing.md)) {
                        WeeklyMatrix(
                            matrix = state.weekMatrix,
                            totalWeeks = state.totalWeeks,
                            currentWeek = state.currentWeek,
                        )
                        Spacer(Modifier.height(RihlamSpacing.sm))
                        WeeklyMatrixLegend()
                    }
                }

                Spacer(Modifier.height(RihlamSpacing.xxl))
            }

            if (!state.needsSetup) {
                Spacer(Modifier.height(RihlamSpacing.xxl))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { showNewJourneyDialog = true }
                        .height(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Begin a new journey",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }

    if (durationSheetVisible) {
        DurationSetupSheet(
            onSave = { start, end ->
                viewModel.onSetupDuration(start, end)
                durationSheetVisible = false
            },
            onSkip = { durationSheetVisible = false },
        )
    }

    if (showNewJourneyDialog) {
        AlertDialog(
            onDismissRequest = { showNewJourneyDialog = false },
            title = {
                Text(
                    text = "Begin a new journey?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            },
            text = {
                Text(
                    text = "Your current journey and everything in it plan dates, goals, daily records, weekly commitments will be cleared. You'll start fresh.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNewJourneyDialog = false
                    onBeginNewJourney()
                }) {
                    Text(
                        text = "Begin",
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewJourneyDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }

    val dayDetail = selectedDay
    if (dayDetail != null) {
        DayDetailSheet(
            detail = dayDetail,
            onDismiss = viewModel::onDayDetailDismiss,
        )
    }
}

@Composable
private fun ThemeToggleButton(
    isDark: Boolean,
    onToggle: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (isDark) LucideR.drawable.lucide_ic_sun
           else LucideR.drawable.lucide_ic_moon ),
            contentDescription = if (isDark) {
                "Switch to light mode"
            } else {
                "Switch to dark mode"
            },
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun WeeklyMatrix(
    matrix: List<WeekMatrixRow>,
    totalWeeks: Int,
    currentWeek: Int,
) {
    val primary = MaterialTheme.colorScheme.primary
    val labelWidth = 90.dp
    val dotSize = 14.dp
    val gap = 4.dp
    val rowSpacing = 8.dp

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val labelWidthPx = with(density) { labelWidth.toPx() }
        val dotSizePx = with(density) { dotSize.toPx() }
        val gapPx = with(density) { gap.toPx() }
        val availPx = constraints.maxWidth.toFloat()
        val gridWidthPx = availPx - labelWidthPx - gapPx
        val colsPerPage = floor((gridWidthPx + gapPx) / (dotSizePx + gapPx))
            .toInt()
            .coerceAtLeast(1)

        val pageCount = maxOf(1, (totalWeeks + colsPerPage - 1) / colsPerPage)
        val pagerState = rememberPagerState(pageCount = { pageCount })

        Column {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val startWeek = page * colsPerPage + 1
                WeeklyMatrixPage(
                    matrix = matrix,
                    startWeek = startWeek,
                    colsPerPage = colsPerPage,
                    totalWeeks = totalWeeks,
                    currentWeek = currentWeek,
                    labelWidth = labelWidth,
                    dotSize = dotSize,
                    gap = gap,
                    rowSpacing = rowSpacing,
                    primary = primary,
                )
            }

            if (pageCount > 1) {
                Spacer(Modifier.height(RihlamSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until pageCount) {
                        val isCurrent = i == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 6.dp else 4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) primary
                                    else primary.copy(alpha = 0.25f),
                                ),
                        )
                        if (i < pageCount - 1) Spacer(Modifier.width(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyMatrixPage(
    matrix: List<WeekMatrixRow>,
    startWeek: Int,
    colsPerPage: Int,
    totalWeeks: Int,
    currentWeek: Int,
    labelWidth: Dp,
    dotSize: Dp,
    gap: Dp,
    rowSpacing: Dp,
    primary: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(rowSpacing)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            Spacer(Modifier.width(labelWidth))
            for (col in 0 until colsPerPage) {
                val weekNum = startWeek + col
                Box(
                    modifier = Modifier.size(dotSize),
                    contentAlignment = Alignment.Center,
                ) {
                    if (weekNum <= totalWeeks) {
                        val isCurrent = weekNum == currentWeek
                        Text(
                            text = "$weekNum",
                            style = Mono.copy(fontSize = 8.sp),
                            color = if (isCurrent) primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
        }

        matrix.forEach { row ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                Text(
                    text = row.goalName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(labelWidth),
                )
                for (col in 0 until colsPerPage) {
                    val weekNum = startWeek + col
                    Box(
                        modifier = Modifier.size(dotSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (weekNum <= totalWeeks) {
                            val cellState = row.cells
                                .find { it.weekNumber == weekNum }
                                ?.state
                            MatrixDot(cellState, primary, dotSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixDot(
    state: WeekCellState?,
    primary: Color,
    size: Dp,
) {
    val error = MaterialTheme.colorScheme.error
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    when (state) {
        WeekCellState.Hit -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(primary),
            )
        }
        WeekCellState.Missed -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.5.dp, error, CircleShape),
            )
        }
        WeekCellState.Skipped -> {
            Box(
                modifier = Modifier
                    .size(width = size * 0.5f, height = 1.5.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(muted.copy(alpha = 0.4f)),
            )
        }
        WeekCellState.Unmarked -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.5.dp, primary.copy(alpha = 0.4f), CircleShape),
            )
        }
        WeekCellState.NotSetUp, WeekCellState.Future, null -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(surfaceVariant.copy(alpha = 0.3f)),
            )
        }
    }
}

@Composable
private fun WeeklyMatrixLegend() {
    val primary = MaterialTheme.colorScheme.primary
    val error = MaterialTheme.colorScheme.error
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendItem(
            label = "Hit",
            color = primary,
            isOutlined = false,
        )
        LegendItem(
            label = "Missed",
            color = error,
            isOutlined = true,
        )
        LegendItem(
            label = "Skipped",
            color = muted.copy(alpha = 0.4f),
            isDash = true,
        )
        LegendItem(
            label = "Not yet",
            color = surfaceVariant.copy(alpha = 0.5f),
            isOutlined = false,
        )
    }
}

@Composable
private fun LegendItem(
    label: String,
    color: Color,
    isOutlined: Boolean = false,
    isDash: Boolean = false,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when {
            isDash -> {
                Box(
                    modifier = Modifier
                        .size(width = 7.dp, height = 1.5.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(color),
                )
            }
            isOutlined -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, color, CircleShape),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }
        Text(
            text = label,
            style = Mono.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}
@Composable
private fun JourneyProgressCard(current: Int, total: Int) {
    val completedDays = (current - 1).coerceAtLeast(0)
    val effectiveCompleted = if (current >= total) total else completedDays
    val progress = if (total == 0) 0f else (effectiveCompleted.toFloat() / total).coerceIn(0f, 1f)
    val percent = (progress * 100).toInt()
    val remaining = (total - current).coerceAtLeast(0)
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val stripeColor = primary.copy(alpha = 0.06f)
                    val spacing = 8.dp.toPx()
                    val width = 1.dp.toPx()
                    var x = -size.height
                    while (x < size.width) {
                        drawLine(
                            color = stripeColor,
                            start = Offset(x, 0f),
                            end = Offset(x + size.height, size.height),
                            strokeWidth = width,
                        )
                        x += spacing
                    }
                }
                .padding(horizontal = RihlamSpacing.md, vertical = RihlamSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "THE JOURNEY",
                style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(RihlamSpacing.sm))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Day",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(RihlamSpacing.xs))
                Text(
                    text = "$current",
                    style = MaterialTheme.typography.displayLarge,
                    color = primary,
                )
                Spacer(Modifier.width(RihlamSpacing.sm))
                Text(
                    text = "of",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(RihlamSpacing.xs))
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }

            Spacer(Modifier.height(RihlamSpacing.md))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.CenterStart)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(2.dp)
                        .align(Alignment.CenterStart)
                        .background(primary),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(primary),
                    )
                }
            }

            Spacer(Modifier.height(RihlamSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$percent% complete",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = when (remaining) {
                        0 -> "Completed"
                        1 -> "1 day left"
                        else -> "$remaining days left"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}


@Composable
private fun Stats(state: ProgressUiState) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val error = MaterialTheme.colorScheme.error
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Top,
    ) {
        StatItem("Full Hit", state.fullDays, primary)
        StatItem("Partial", state.partialDays, secondary)
        StatItem("Missed", state.missedDays, error)
        StatItem("Rest", state.restDays, secondary.copy(alpha = 0.7f))
        StatItem("Empty", state.emptyDays, muted.copy(alpha = 0.7f))
    }
}

@Composable
private fun StatItem(
    label: String,
    value: Int,
    color: Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 25.sp),
            color = color,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = Mono.copy(fontSize = 9.sp, letterSpacing = 0.06.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}
@Composable
private fun Heatmap(cells: List<DayCell>, onDayClick: (LocalDate, Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val cellShape = RoundedCornerShape(3.dp)
    val cellSize = 23.dp
    val gap = 3.dp
    val labelWidth = 22.dp

    val weekDayLabels = weekDayLabelsFor(cells.firstOrNull()?.date?.dayOfWeek)
    val displayWeeks = (cells.size + 6) / 7

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val cellSizePx = with(density) { cellSize.toPx() }
        val gapPx = with(density) { gap.toPx() }
        val labelWidthPx = with(density) { labelWidth.toPx() }
        val availPx = constraints.maxWidth.toFloat()
        val gridWidthPx = availPx - labelWidthPx - gapPx
        val columnsPerPage = floor((gridWidthPx + gapPx) / (cellSizePx + gapPx))
            .toInt()
            .coerceAtLeast(1)

        val pageCount = maxOf(1, (displayWeeks + columnsPerPage - 1) / columnsPerPage)
        val pagerState = rememberPagerState(pageCount = { pageCount })

        Column {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val startWeek = page * columnsPerPage + 1
                HeatmapPage(
                    cells = cells,
                    startWeek = startWeek,
                    columnsPerPage = columnsPerPage,
                    displayWeeks = displayWeeks,
                    weekDayLabels = weekDayLabels,
                    cellShape = cellShape,
                    primary = primary,
                    cellSize = cellSize,
                    gap = gap,
                    labelWidth = labelWidth,
                    onDayClick = onDayClick
                )
            }

            if (pageCount > 1) {
                Spacer(Modifier.height(RihlamSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until pageCount) {
                        val isCurrent = i == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 6.dp else 4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) primary else primary.copy(alpha = 0.25f),
                                ),
                        )
                        if (i < pageCount - 1) Spacer(Modifier.width(6.dp))
                    }
                }
            }
        }
    }
}

private fun weekDayLabelsFor(startDay: kotlinx.datetime.DayOfWeek?): List<String> {
    val base = listOf("M", "T", "W", "T", "F", "S", "S")
    val startIndex = (startDay?.isoDayNumber ?: 1) - 1
    return (0 until 7).map { offset -> base[(startIndex + offset) % 7] }
}
@Composable
private fun HeatmapPage(
    cells: List<DayCell>,
    startWeek: Int,
    columnsPerPage: Int,
    displayWeeks: Int,
    weekDayLabels: List<String>,
    cellShape: RoundedCornerShape,
    primary: Color,
    cellSize: Dp,
    gap: Dp,
    labelWidth: Dp,
    onDayClick: (LocalDate, Int) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
        // Weekday labels column
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            // Spacer to align with the week-numbers row above the grid
            Spacer(Modifier.size(labelWidth, cellSize))
            weekDayLabels.forEach { letter ->
                Box(
                    modifier = Modifier.size(labelWidth, cellSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letter,
                        style = Mono.copy(fontSize = 8.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
            }
        }

        // Grid
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            // Week-number row — real weeks only, ghosts get empty space
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until columnsPerPage) {
                    val displayWeek = startWeek + col
                    Box(
                        modifier = Modifier.size(cellSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (displayWeek <= displayWeeks) {
                            Text(
                                text = "$displayWeek",
                                style = Mono.copy(fontSize = 8.5.sp, letterSpacing = 0.02.em),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }

            for (row in 0 until 7) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 0 until columnsPerPage) {
                        val displayWeek = startWeek + col
                        val dayIndex = (displayWeek - 1) * 7 + row
                        val isGhostColumn = displayWeek > displayWeeks
                        val isTrailingCell = !isGhostColumn && dayIndex >= cells.size
                        val cell = if (!isGhostColumn && dayIndex < cells.size) cells[dayIndex] else null

                        when {
                            cell != null -> {
                                HeatCell(
                                    cell = cell,
                                    primary = primary,
                                    cellShape = cellShape,
                                    modifier = Modifier.size(cellSize),
                                    onClick = if (!cell.isFuture) {
                                        { onDayClick(cell.date, cell.dayNumber)}
                                    } else null,
                                )
                            }
                            isGhostColumn || isTrailingCell -> {
                                Box(
                                    modifier = Modifier
                                        .size(cellSize)
                                        .clip(cellShape)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        ),
                                )
                            }
                            else -> Spacer(Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatCell(
    cell: DayCell,
    primary: Color,
    cellShape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val bg = when {
        cell.isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        cell.isRest -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
        cell.pct == null -> MaterialTheme.colorScheme.surfaceVariant
        cell.pct == 0 && cell.finalized -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
        cell.pct >= 90 -> primary
        cell.pct >= 60 -> primary.copy(alpha = 0.75f)
        cell.pct >= 30 -> primary.copy(alpha = 0.5f)
        else -> primary.copy(alpha = 0.25f)
    }

    val borderMod = when {
        cell.isToday -> Modifier.border(1.5.dp, MaterialTheme.colorScheme.onBackground, cellShape)
        !cell.isFuture && !cell.isRest && cell.pct == 0 && cell.finalized ->
            Modifier.border(1.dp, MaterialTheme.colorScheme.error, cellShape)
        else -> Modifier
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(cellShape)
            .background(bg)
            .then(borderMod)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    )
}

@Composable
private fun HeatmapLegend() {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Less",
            style = Mono.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(Modifier.width(6.dp))
        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { alpha ->
            Box(
                Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(primary.copy(alpha = alpha)),
            )
            Spacer(Modifier.width(3.dp))
        }
        Spacer(Modifier.width(3.dp))
        Text(
            text = "More",
            style = Mono.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
    }
}

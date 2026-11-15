package com.fuad.rihlam.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.setup.DurationSetupSheet

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var durationSheetVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RihlamSpacing.lg),
    ) {

        Text(
            text = "How far you've come",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(10.dp))
        Squiggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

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
            text = "SO FAR",
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(RihlamSpacing.sm))

        StatsCard(state)

        Spacer(Modifier.height(RihlamSpacing.xxl))

        Text(
            text = "THE JOURNEY",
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
                Heatmap(
                    cells = state.cells,
                    totalWeeks = state.totalWeeks,
                )

                Spacer(Modifier.height(RihlamSpacing.sm))

                HeatmapLegend()
            }
        }

        Spacer(Modifier.height(RihlamSpacing.xxl))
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
}

@Composable
private fun JourneyProgressCard(current: Int, total: Int) {
    val progress = if (total == 0) 0f else (current.toFloat() / total).coerceIn(0f, 1f)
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
private fun StatsCard(state: ProgressUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(vertical = RihlamSpacing.md),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatCell("Full", state.fullDays, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatCell("Partial", state.partialDays, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            StatCell("Missed", state.missedDays, MaterialTheme.colorScheme.error, Modifier.weight(1f))
            StatCell("Rest", state.restDays, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            StatCell("Empty", state.emptyDays, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.displaySmall,
            color = color,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = Mono.copy(fontSize = 9.sp, letterSpacing = 0.06.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Heatmap(cells: List<DayCell>, totalWeeks: Int) {
    val primary = MaterialTheme.colorScheme.primary
    val cellShape = RoundedCornerShape(3.dp)

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        // Week number labels above columns
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            for (col in 0 until totalWeeks) {
                val showLabel = totalWeeks <= 16 || (col + 1) % 2 == 1
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    if (showLabel) {
                        Text(
                            text = "${col + 1}",
                            style = Mono.copy(fontSize = 8.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        )
                    }
                }
            }
        }

        // 7 rows of cells
        for (row in 0 until 7) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (col in 0 until totalWeeks) {
                    val index = col * 7 + row
                    val cell = cells.getOrNull(index)
                    if (cell != null) {
                        HeatCell(
                            cell = cell,
                            primary = primary,
                            cellShape = cellShape,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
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
) {
    val bg = when {
        cell.isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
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
            .then(borderMod),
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

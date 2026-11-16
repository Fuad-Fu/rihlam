package com.fuad.rihlam.ui.week

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes

@Composable
fun WeekScreen(
    viewModel: WeekViewModel,
    onNavigateToGoal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RihlamSpacing.lg),
    ) {

        Text(
            text = when {
                state.isForced && !state.isEditing -> "Finish this week"
                state.isEditing -> "Edit this week"
                state.isCommitted -> "This week's proof"
                else -> "Commit this week"
            },
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(10.dp))
        Squiggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            when {
                state.isLoading -> Unit
                state.goals.isEmpty() -> NoGoalsHint(onNavigateToGoal = onNavigateToGoal)
                state.isEditing -> SetupMode(
                    state = state,
                    onSkipToggle = viewModel::onSkipToggle,
                    onNoteChange = viewModel::onNoteChange,
                    onCommit = viewModel::onCommitWeek,
                    onCancel = viewModel::onCancelEdit,
                )
                state.isForced -> ForcedMode(
                    state = state,
                    onOutcomeCycle = viewModel::onOutcomeCycle,
                    onEnterEditMode = viewModel::onEnterEditMode,
                )
                state.isCommitted -> CheckMode(
                    state = state,
                    onOutcomeCycle = viewModel::onOutcomeCycle,
                    onEditClick = viewModel::onEnterEditMode,
                )
                else -> SetupMode(
                    state = state,
                    onSkipToggle = viewModel::onSkipToggle,
                    onNoteChange = viewModel::onNoteChange,
                    onCommit = viewModel::onCommitWeek,
                    onCancel = {},
                )
            }

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }
}

@Composable
private fun WeekEyebrow(state: WeekUiState) {
    val dotColor = when {
        state.isForced -> MaterialTheme.colorScheme.secondary
        !state.isCommitted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        state.activeCount == 0 -> MaterialTheme.colorScheme.secondary
        state.unmarkedCount > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        state.missedCount == state.activeCount -> MaterialTheme.colorScheme.error
        state.missedCount == 0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = if (state.isForced) {
                "WEEK ${state.displayedWeekNumber} OF ${state.totalWeeks} · FINISHING"
            } else {
                "WEEK ${state.displayedWeekNumber} OF ${state.totalWeeks}"
            },
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun NoGoalsHint(onNavigateToGoal: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RihlamSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "No goals yet.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xxs))
            Text(
                text = "Set them up in the Goal tab, then come back here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(RihlamSpacing.md))
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onNavigateToGoal)
                    .padding(horizontal = RihlamSpacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Go to Goal tab",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.surface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun ForcedMode(
    state: WeekUiState,
    onOutcomeCycle: (String) -> Unit,
    onEnterEditMode: () -> Unit,
) {
    Column {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = Shapes.large,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        ) {
            Column(Modifier.padding(RihlamSpacing.md)) {
                Text(
                    text = "UNFINISHED · WEEK ${state.displayedWeekNumber}",
                    style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(RihlamSpacing.xs))
                Text(
                    text = buildString {
                        append(state.forcedUnmarkedCount)
                        append(' ')
                        append(
                            if (state.forcedUnmarkedCount == 1) "commitment needs"
                            else "commitments need"
                        )
                        append(" a verdict before Week ")
                        append(state.currentWeekNumber)
                        append('.')
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        Spacer(Modifier.height(RihlamSpacing.lg))

        CheckMode(
            state = state,
            onOutcomeCycle = onOutcomeCycle,
            onEditClick = onEnterEditMode,
        )
    }
}

@Composable
private fun SetupMode(
    state: WeekUiState,
    onSkipToggle: (String) -> Unit,
    onNoteChange: (String, String) -> Unit,
    onCommit: () -> Unit,
    onCancel: () -> Unit,
) {
    Column {
        state.goals.forEach { goal ->
            GoalCommitCard(
                goal = goal,
                onSkipToggle = { onSkipToggle(goal.goalId) },
                onNoteChange = { onNoteChange(goal.goalId, it) },
            )
            Spacer(Modifier.height(RihlamSpacing.sm))
        }

        Spacer(Modifier.height(RihlamSpacing.md))

        CommitButton(
            text = if (state.isEditing) "Save changes" else "Commit this week",
            onClick = onCommit,
        )

        if (state.isEditing) {
            Spacer(Modifier.height(RihlamSpacing.xs))
            CancelButton(onClick = onCancel)
        }

        Spacer(Modifier.height(RihlamSpacing.md))

        Text(
            text = if (state.isEditing)
                "Adjust what doesn't fit."
            else
                "Skip what doesn't fit this week. Skips are honorable, not failures.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GoalCommitCard(
    goal: WeekGoalUi,
    onSkipToggle: () -> Unit,
    onNoteChange: (String) -> Unit,
) {
    val cardAlpha = if (goal.skipped) 0.45f else 1f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(RihlamSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = goal.name.uppercase(),
                        style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SkipButton(
                    isSkipped = goal.skipped,
                    onClick = onSkipToggle,
                )
            }

            if (!goal.skipped) {
                Spacer(Modifier.height(RihlamSpacing.sm))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )

                Spacer(Modifier.height(RihlamSpacing.xs))
                NoteField(
                    value = goal.note,
                    onValueChange = onNoteChange,
                )
            }
        }
    }
}

@Composable
private fun SkipButton(
    isSkipped: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isSkipped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (isSkipped) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
    ) {
        Text(
            text = if (isSkipped) "✓ Skipped" else "Skip",
            style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.06.em),
            color = fg,
        )
    }
}

@Composable
private fun NoteField(
    value: String,
    onValueChange: (String) -> Unit,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onBackground,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = RihlamSpacing.sm, vertical = RihlamSpacing.xs),
        decorationBox = { innerTextField ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = "What's your target this week?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun CommitButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.surface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CancelButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Cancel",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CheckMode(
    state: WeekUiState,
    onOutcomeCycle: (String) -> Unit,
    onEditClick: () -> Unit,
) {
    val skipped = state.goals.filter { it.hasCommitment && it.skipped }
    val primary = MaterialTheme.colorScheme.primary

    Column {
        CheckSummaryCard(state)

        if (state.activeCount > 0) {
            Spacer(Modifier.height(RihlamSpacing.md))
            CommitmentsCard(
                goals = state.activeGoals,
                onOutcomeCycle = onOutcomeCycle,
            )
        }

        Spacer(Modifier.height(RihlamSpacing.lg))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = primary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp),
                )
                .clickable(onClick = onEditClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Edit commitments",
                style = MaterialTheme.typography.labelLarge,
                color = primary,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(RihlamSpacing.md))

        Text(
            text = "Not perfect weeks — no zero weeks.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CheckSummaryCard(state: WeekUiState) {
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val stripeColor = primary.copy(alpha = 0.05f)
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
                .padding(RihlamSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.md),
        ) {
            WeekProgressRing(hits = state.hitCount, active = state.activeCount)
            Column(Modifier.weight(1f)) {
                Text(
                    text = summaryTitle(state),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summarySubtitle(state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CommitmentsCard(
    goals: List<WeekGoalUi>,
    onOutcomeCycle: (String) -> Unit,
) {
    val hits = goals.count { it.outcome == WeeklyOutcome.Hit }
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = RihlamSpacing.md, vertical = RihlamSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "WEEKLY TARGETS",
                    style = Mono.copy(fontSize = 10.sp, letterSpacing = 0.12.em),
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$hits of ${goals.size}",
                    style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.02.em),
                    color = if (hits == goals.size) primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline),
            )
            goals.forEachIndexed { index, goal ->
                GoalCheckRow(
                    goal = goal,
                    onOutcomeCycle = { onOutcomeCycle(goal.goalId) },
                )
                if (index < goals.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outline),
                    )
                }
            }
        }
    }
}

private fun summaryTitle(state: WeekUiState): String = when {
    state.activeCount == 0 -> "Rest week"
    state.hitCount == 0 && state.missedCount == 0 -> "Nothing marked yet"
    state.unmarkedCount > 0 -> "${state.hitCount} of ${state.activeCount} hit · ${state.unmarkedCount} unmarked"
    state.missedCount == 0 -> "All commitments hit"
    state.hitCount == 0 -> "All missed"
    else -> "${state.hitCount} of ${state.activeCount} hit · ${state.missedCount} missed"
}

private fun summarySubtitle(state: WeekUiState): String = when {
    state.activeCount == 0 -> "You committed nothing. That's allowed."
    state.hitCount == 0 && state.missedCount == 0 -> "Mark each as you prove it."
    state.unmarkedCount > 0 -> "Mark each as you prove it."
    state.missedCount == 0 -> "This week is proven. Rest is earned."
    state.hitCount == 0 -> "A zero week. Tomorrow, a new week."
    else -> "A partial week still counts."
}

@Composable
private fun GoalCheckRow(
    goal: WeekGoalUi,
    onOutcomeCycle: () -> Unit,
) {
    val rowBg = when (goal.outcome) {
        WeeklyOutcome.Hit -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        WeeklyOutcome.Missed -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
        null -> Color.Transparent
    }
    val checkBg = when (goal.outcome) {
        WeeklyOutcome.Hit -> MaterialTheme.colorScheme.primary
        WeeklyOutcome.Missed -> MaterialTheme.colorScheme.error
        null -> Color.Transparent
    }
    val checkBorder = when (goal.outcome) {
        WeeklyOutcome.Hit -> MaterialTheme.colorScheme.primary
        WeeklyOutcome.Missed -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }
    val checkGlyph = when (goal.outcome) {
        WeeklyOutcome.Hit -> "✓"
        WeeklyOutcome.Missed -> "✕"
        null -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onOutcomeCycle)
            .padding(horizontal = RihlamSpacing.md, vertical = RihlamSpacing.md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.sm),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(checkBg)
                .border(1.5.dp, checkBorder, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (checkGlyph.isNotEmpty()) {
                Text(
                    text = checkGlyph,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.surface,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RihlamSpacing.xs),
        ) {
            Text(
                text = goal.name.uppercase(),
                style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (goal.note.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = goal.note,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                        modifier = Modifier.padding(
                            horizontal = RihlamSpacing.sm,
                            vertical = RihlamSpacing.xs,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekProgressRing(
    hits: Int,
    active: Int,
    modifier: Modifier = Modifier,
) {
    val progress = if (active == 0) 0f else hits.toFloat() / active
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val fillColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onBackground

    Box(
        modifier = modifier.size(56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val radius = (size.minDimension - stroke) / 2
            val center = Offset(size.width / 2, size.height / 2)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = stroke),
            )

            if (progress > 0f) {
                drawArc(
                    color = fillColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "$hits/$active",
            style = Mono.copy(fontSize = 11.sp),
            color = labelColor,
        )
    }
}

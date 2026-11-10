package com.fuad.rihlam.ui.week

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes

@Composable
fun WeekScreen(
    viewModel: WeekViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RihlamSpacing.lg),
    ) {
        Spacer(Modifier.height(RihlamSpacing.lg))

        Text(
            text = "WEEK ${state.weekNumber} OF ${state.totalWeeks}",
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
            color = MaterialTheme.colorScheme.secondary,
        )

        Spacer(Modifier.height(RihlamSpacing.xs))

        Text(
            text = if (state.isCommitted) "This week's proof" else "Commit this week",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(RihlamSpacing.xl))

        when {
            state.isLoading -> Unit
            state.isCommitted -> CommittedSummary(state)
            else -> SetupMode(
                state = state,
                onSkipToggle = viewModel::onSkipToggle,
                onNoteChange = viewModel::onNoteChange,
                onCommit = viewModel::onCommitWeek,
            )
        }

        Spacer(Modifier.height(RihlamSpacing.xxl))
    }
}

@Composable
private fun SetupMode(
    state: WeekUiState,
    onSkipToggle: (String) -> Unit,
    onNoteChange: (String, String) -> Unit,
    onCommit: () -> Unit,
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

        Spacer(Modifier.height(RihlamSpacing.sm))

        CommitButton(onClick = onCommit)

        Spacer(Modifier.height(RihlamSpacing.md))

        Text(
            text = "Skip what doesn't fit this week. Skips are honorable, not failures.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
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
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (goal.description.isNotBlank()) {
                        Spacer(Modifier.height(RihlamSpacing.xxs))
                        Text(
                            text = goal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(0.dp))
                SkipButton(
                    isSkipped = goal.skipped,
                    onClick = onSkipToggle,
                )
            }

            Spacer(Modifier.height(RihlamSpacing.sm))

            NoteField(
                value = goal.note,
                onValueChange = onNoteChange,
            )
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
                        text = "Optional note for this week",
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
private fun CommitButton(onClick: () -> Unit) {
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
            text = "Commit this week",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.surface,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CommittedSummary(state: WeekUiState) {
    val active = state.goals.filter { it.hasCommitment && !it.skipped }
    val skipped = state.goals.filter { it.hasCommitment && it.skipped }

    Column {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = Shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(Modifier.padding(RihlamSpacing.md)) {
                Text(
                    text = "COMMITTED",
                    style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(RihlamSpacing.xs))

                active.forEach { goal ->
                    Text(
                        text = "· ${goal.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }

                if (skipped.isNotEmpty()) {
                    Spacer(Modifier.height(RihlamSpacing.sm))
                    Text(
                        text = "SKIPPED",
                        style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(RihlamSpacing.xxs))
                    skipped.forEach { goal ->
                        Text(
                            text = "· ${goal.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(RihlamSpacing.md))

        Text(
            text = "Hit toggles coming in the next step.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

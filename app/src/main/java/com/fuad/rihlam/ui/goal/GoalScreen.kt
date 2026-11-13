package com.fuad.rihlam.ui.goal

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.RihlamTheme
import com.fuad.rihlam.ui.theme.Shapes
import kotlinx.datetime.LocalDate

@Composable
fun GoalScreen(
    viewModel: GoalViewModel,
    onPlanChanged: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RihlamSpacing.lg),
    ) {
        Text(
            text = "What you're becoming",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(10.dp))
        Squiggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

        if (state.isLoading) {
            return@Column
        }

        PlanCard(state = state, onClick = viewModel::onOpenPlanEditor)

        Spacer(Modifier.height(RihlamSpacing.lg))

        Text(
            text = "YOUR GOALS",
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(RihlamSpacing.sm))

        if (state.goals.isEmpty()) {
            EmptyGoalsHint()
        } else {
            state.goals.forEach { goal ->
                GoalCard(goal = goal, onClick = { viewModel.onStartEdit(goal.id) })
                Spacer(Modifier.height(RihlamSpacing.sm))
            }
        }

        Spacer(Modifier.height(RihlamSpacing.xs))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = viewModel::onStartCreate)
                .height(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add goal",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.surface,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(RihlamSpacing.xxl))
    }

    if (state.draft != null) {
        GoalEditorSheet(
            draft = state.draft!!,
            onNameChange = viewModel::onDraftNameChange,
            onDescriptionChange = viewModel::onDraftDescriptionChange,
            onTierChange = viewModel::onDraftTierChange,
            onSave = viewModel::onSaveDraft,
            onDelete = viewModel::onDeleteDraftGoal,
            onDismiss = viewModel::onDismissDraft,
        )
    }

    if (state.isPlanEditorOpen) {
        PlanEditorSheet(
            startDate = state.planDraftStart,
            endDate = state.planDraftEnd,
            onStartChange = viewModel::onPlanStartChange,
            onEndChange = viewModel::onPlanEndChange,
            onSave = {
                viewModel.onSavePlan(onSuccess = onPlanChanged)
            },
            onDismiss = viewModel::onDismissPlanEditor,
        )
    }
}

@Composable
private fun PlanCard(state: GoalUiState, onClick: () -> Unit) {

    val green = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val stripeColor = green.copy(alpha = 0.06f)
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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DURATION",
                    style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Edit",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(RihlamSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "${state.totalDays}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(RihlamSpacing.xxs))
                Text(
                    text = "Days",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(RihlamSpacing.md))
                Text(
                    text = "or",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(RihlamSpacing.md))
                Text(
                    text = "${state.totalWeeks}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(RihlamSpacing.xxs))
                Text(
                    text = "Weeks",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }

            if (state.startDate != null && state.endDate != null) {
                Spacer(Modifier.height(RihlamSpacing.sm))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )
                Spacer(Modifier.height(RihlamSpacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DateBlock(
                        label = "FROM",
                        date = formatShortDate(state.startDate),
                        alignment = Alignment.Start,
                    )
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    DateBlock(
                        label = "TO",
                        date = formatShortDate(state.endDate),
                        alignment = Alignment.End,
                    )
                }
            }

        }
    }
}
@Composable
private fun DateBlock(
    label: String,
    date: String,
    alignment: Alignment.Horizontal,
) {
    Column(horizontalAlignment = alignment) {
        Text(
            text = label,
            style = Mono.copy(fontSize = 9.5.sp, letterSpacing = 0.1.em),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = date,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

private fun formatShortDate(date: LocalDate): String {
    val months = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    return "${months[date.month.ordinal]} ${date.dayOfMonth}, ${date.year}"
}

@Composable
private fun GoalCard(goal: GoalUi, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    )  {
        Column(Modifier.padding(RihlamSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.height(0.dp))
                TierBadge(goal.tier)
            }

            if (goal.description.isNotBlank()) {
                Spacer(Modifier.height(RihlamSpacing.xxs))
                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TierBadge(tier: String) {
    val bg = when (tier) {
        "primary" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        "secondary" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (tier) {
        "primary" -> MaterialTheme.colorScheme.primary
        "secondary" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = RihlamSpacing.xs, vertical = 2.dp),
    ) {
        Text(
            text = tier.uppercase(),
            style = Mono.copy(fontSize = 9.sp, letterSpacing = 0.08.em),
            color = fg,
        )
    }
}

@Composable
private fun EmptyGoalsHint() {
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
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(RihlamSpacing.xxs))
            Text(
                text = "Add one below to begin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}



@Preview(name = "Plan card · 90 days", showBackground = true, widthDp = 380)
@Composable
private fun PlanCardStandardPreview() {
    RihlamTheme {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.padding(horizontal = RihlamSpacing.lg, vertical = RihlamSpacing.md)) {
                PlanCard(
                    state = GoalUiState(
                        startDate = LocalDate(2026, 10, 25),
                        endDate = LocalDate(2027, 1, 22),
                        totalDays = 90,
                        totalWeeks = 13,
                        isLoading = false,
                    ),
                    onClick = {},
                )
            }
        }
    }
}

@Preview(name = "Plan card · 30 days", showBackground = true, widthDp = 380)
@Composable
private fun PlanCardShortPreview() {
    RihlamTheme {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.padding(horizontal = RihlamSpacing.lg, vertical = RihlamSpacing.md)) {
                PlanCard(
                    state = GoalUiState(
                        startDate = LocalDate(2026, 11, 1),
                        endDate = LocalDate(2026, 11, 30),
                        totalDays = 30,
                        totalWeeks = 5,
                        isLoading = false,
                    ),
                    onClick = {},
                )
            }
        }
    }
}

@Preview(name = "Plan card · dark", showBackground = true, widthDp = 380)
@Composable
private fun PlanCardDarkPreview() {
    RihlamTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.padding(horizontal = RihlamSpacing.lg, vertical = RihlamSpacing.md)) {
                PlanCard(
                    state = GoalUiState(
                        startDate = LocalDate(2026, 10, 25),
                        endDate = LocalDate(2027, 1, 22),
                        totalDays = 90,
                        totalWeeks = 13,
                        isLoading = false,
                    ),
                    onClick = {},
                )
            }
        }
    }
}

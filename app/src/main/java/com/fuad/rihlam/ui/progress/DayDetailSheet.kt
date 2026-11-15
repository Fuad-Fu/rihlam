package com.fuad.rihlam.ui.progress

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes
import com.fuad.rihlam.ui.today.ActionState
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    detail: DayDetailUi,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = RihlamSpacing.lg)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "DAY ${detail.dayNumber}",
                style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = formatLongDate(detail.date),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = summaryLine(detail),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(RihlamSpacing.xl))

            when {
                detail.isRestDay -> RestDayInline()
                detail.actions.isEmpty() -> EmptyDayInline()
                else -> ActionsList(detail.actions)
            }

            if (detail.reflection.isNotBlank()) {
                Spacer(Modifier.height(RihlamSpacing.lg))
                Text(
                    text = "REFLECTION",
                    style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.11.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(RihlamSpacing.xs))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(
                            horizontal = RihlamSpacing.sm,
                            vertical = RihlamSpacing.sm,
                        ),
                ) {
                    Text(
                        text = detail.reflection,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionsList(actions: List<DayActionDetailUi>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            actions.forEachIndexed { index, action ->
                ActionDetailRow(action)
                if (index < actions.lastIndex) {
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

@Composable
private fun ActionDetailRow(action: DayActionDetailUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = RihlamSpacing.md, vertical = RihlamSpacing.md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(RihlamSpacing.sm),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = action.text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (action.time.isNotBlank()) {
                Spacer(Modifier.height(RihlamSpacing.xxs))
                Text(
                    text = action.time,
                    style = Mono.copy(fontSize = 11.5.sp, letterSpacing = 0.02.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        StateBadge(action.state)
    }
}

@Composable
private fun StateBadge(state: ActionState?) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val error = MaterialTheme.colorScheme.error
    val bg = when (state) {
        ActionState.Done -> primary.copy(alpha = 0.15f)
        ActionState.Minimum -> secondary.copy(alpha = 0.15f)
        ActionState.Missed -> error.copy(alpha = 0.15f)
        null -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (state) {
        ActionState.Done -> primary
        ActionState.Minimum -> secondary
        ActionState.Missed -> error
        null -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val label = when (state) {
        ActionState.Done -> "✓ Done"
        ActionState.Minimum -> "Minimum"
        ActionState.Missed -> "✕ Missed"
        null -> "—"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = RihlamSpacing.xs, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = Mono.copy(fontSize = 9.5.sp, letterSpacing = 0.05.em),
            color = fg,
        )
    }
}

@Composable
private fun RestDayInline() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RihlamSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Rest day",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xxs))
            Text(
                text = "A day chosen for rest.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyDayInline() {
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
                text = "No actions recorded.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(RihlamSpacing.xxs))
            Text(
                text = "A day without a record.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

private fun summaryLine(detail: DayDetailUi): String {
    if (detail.isRestDay) return "Rest day"
    if (detail.actions.isEmpty()) return "No actions recorded"
    return "${detail.markedCount} of ${detail.totalActions} marked"
}

private fun formatLongDate(date: LocalDate): String {
    val days = arrayOf(
        "Monday", "Tuesday", "Wednesday", "Thursday",
        "Friday", "Saturday", "Sunday",
    )
    val months = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
    return "${days[date.dayOfWeek.ordinal]}, ${months[date.month.ordinal]} ${date.dayOfMonth}"
}

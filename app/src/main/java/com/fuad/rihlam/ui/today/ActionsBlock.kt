package com.fuad.rihlam.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.Shapes
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.composables.icons.lucide.R as LucideR

@Composable
fun ActionsBlock(
    actions: List<ActionUi>,
    onStateChange: (id: String, state: ActionState) -> Unit,
    onDelete: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            if (actions.isEmpty()) {
                EmptyActionsHint()
            } else {
                actions.forEachIndexed { index, action ->
                    ActionRow(
                        action = action,
                        onStateChange = { onStateChange(action.id, it) },
                        onDelete = { onDelete(action.id) },
                    )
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
}

@Composable
private fun ActionRow(
    action: ActionUi,
    onStateChange: (ActionState) -> Unit,
    onDelete: () -> Unit,
) {
    val rowBg = when (action.state) {
        ActionState.Done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ActionState.Minimum -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
        ActionState.Missed -> MaterialTheme.colorScheme.error.copy(alpha = 0.06f)
        null -> Color.Transparent
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .padding(
                horizontal = RihlamSpacing.md,
                vertical = RihlamSpacing.lg,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = action.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(RihlamSpacing.xxs))
                Text(
                    text = action.time,
                    style = Mono.copy(fontSize = 11.5.sp, letterSpacing = 0.02.em),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_x),
                    contentDescription = "Delete action",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(Modifier.height(RihlamSpacing.sm))
        StateSegment(selected = action.state, onSelect = onStateChange)
    }
}

@Composable
private fun EmptyActionsHint() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RihlamSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "No actions yet.",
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

// StateSegment + SegmentButton — unchanged from the previous version.
// Paste them here if you're replacing the whole file.

@Composable
private fun StateSegment(
    selected: ActionState?,
    onSelect: (ActionState) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SegmentButton(
            label = "Done",
            isSelected = selected == ActionState.Done,
            selectedColor = MaterialTheme.colorScheme.primary,
            onClick = { onSelect(ActionState.Done) },
            modifier = Modifier.weight(1f),
        )
        SegmentButton(
            label = "Minimum",
            isSelected = selected == ActionState.Minimum,
            selectedColor = MaterialTheme.colorScheme.secondary,
            onClick = { onSelect(ActionState.Minimum) },
            modifier = Modifier.weight(1f),
        )
        SegmentButton(
            label = "Missed",
            isSelected = selected == ActionState.Missed,
            selectedColor = MaterialTheme.colorScheme.error,
            onClick = { onSelect(ActionState.Missed) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SegmentButton(
    label: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (isSelected) selectedColor else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

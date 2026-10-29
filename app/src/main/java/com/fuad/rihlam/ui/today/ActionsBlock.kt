package com.fuad.rihlam.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes

data class ActionPreview(
    val text: String,
    val time: String,
)

@Composable
fun ActionsBlock(
    actions: List<ActionPreview>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column {
            actions.forEachIndexed { index, action ->
                ActionRow(action)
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
private fun ActionRow(action: ActionPreview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = RihlamSpacing.md,
                vertical = RihlamSpacing.lg,
            ),
    ) {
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
        Spacer(Modifier.height(RihlamSpacing.sm))
        StateSegment()
    }
}

@Composable
private fun StateSegment(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SegmentButton("Done", Modifier.weight(1f))
        SegmentButton("Minimum", Modifier.weight(1f))
        SegmentButton("Missed", Modifier.weight(1f))
    }
}

@Composable
private fun SegmentButton(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

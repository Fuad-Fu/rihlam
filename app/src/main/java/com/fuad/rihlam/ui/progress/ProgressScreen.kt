package com.fuad.rihlam.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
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
            text = "DAY ${state.currentDay} OF ${state.totalDays}",
            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.12.em),
            color = MaterialTheme.colorScheme.secondary,
        )

        Spacer(Modifier.height(RihlamSpacing.xs))

        Text(
            text = "How far you've come",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(RihlamSpacing.xl))

        if (state.isLoading) {
            return@Column
        }

        ProgressBar(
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
            text = "Heatmap coming next.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(RihlamSpacing.xxl))
    }
}

@Composable
private fun ProgressBar(current: Int, total: Int) {
    val progress = if (total == 0) 0f else current.toFloat() / total
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Spacer(Modifier.height(RihlamSpacing.xs))
        Text(
            text = "${(progress * 100).toInt()}% of the journey",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
    color: androidx.compose.ui.graphics.Color,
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

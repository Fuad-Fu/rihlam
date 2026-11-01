package com.fuad.rihlam.ui.today



import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.components.doodleBackground
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing

@Composable
fun TodayScreen(
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = viewModel()
) {
    val dark = isSystemInDarkTheme()
    val bg = MaterialTheme.colorScheme.background

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color.Transparent, // so the doodles show through
        modifier = modifier
            .background(bg)
            .doodleBackground(
                neutral = MaterialTheme.colorScheme.onBackground,
                accent = MaterialTheme.colorScheme.primary,
                fade = bg,
                neutralAlpha = if (dark) 0.13f else 0.11f,
                accentAlpha = if (dark) 0.24f else 0.30f,
            ),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = RihlamSpacing.lg)

        ) {
            Spacer(Modifier.height(RihlamSpacing.lg))

            Text(
                text = "What's your plan today",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(10.dp))
            Squiggle()

            Spacer(Modifier.height(RihlamSpacing.xl))

            if (uiState.isRestDay) {
                RestDayMessage()
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TODAY'S ACTIONS",
                        style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.11.em),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (uiState.actions.size > 1) {
                        Text(
                            text = if (uiState.actionsExpanded) "Collapse" else "Show all ${uiState.actions.size}",
                            style = Mono.copy(fontSize = 12.sp, letterSpacing = 0.06.em),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = viewModel::onActionsExpandedToggle)
                                .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
                        )
                    }
                }

                Spacer(Modifier.height(RihlamSpacing.sm))

                ActionsBlock(
                    actions = if (uiState.actionsExpanded) uiState.actions else uiState.actions.take(1),
                    onStateChange = viewModel::onActionStateChange,
                    onDelete = viewModel::onActionDelete,
                )

                Spacer(Modifier.height(RihlamSpacing.xs))

                AddActionSection(onAdd = viewModel::onActionAdd)
            }

            Spacer(Modifier.height(RihlamSpacing.md))

            RestToggle(isOn = uiState.isRestDay, onToggle = viewModel::onRestToggle)

            Spacer(Modifier.height(RihlamSpacing.md))
            ReflectionCard(
                value = uiState.reflection,
                onValueChange = viewModel::onReflectionChange
            )

        }
    }

}

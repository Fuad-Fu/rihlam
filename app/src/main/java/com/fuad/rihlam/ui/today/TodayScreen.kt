package com.fuad.rihlam.ui.today

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.RihlamTheme

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TodayScreen(
    viewModel: TodayViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TodayContent(
        state = uiState,
        onActionStateChange = viewModel::onActionStateChange,
        onActionDelete = viewModel::onActionDelete,
        onActionAdd = viewModel::onActionAdd,
        onRestToggle = viewModel::onRestToggle,
        onReflectionChange = viewModel::onReflectionChange,
        onActionsExpandedToggle = viewModel::onActionsExpandedToggle,
        modifier = modifier,
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun TodayContent(
    state: TodayUiState,
    onActionStateChange: (String, ActionState) -> Unit,
    onActionDelete: (String) -> Unit,
    onActionAdd: (String, String) -> Unit,
    onRestToggle: () -> Unit,
    onReflectionChange: (String) -> Unit,
    onActionsExpandedToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = RihlamSpacing.lg),
        ) {
            Spacer(Modifier.height(RihlamSpacing.lg))

            Text(
                text = "What's your plan today",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(Modifier.height(RihlamSpacing.xl))

            if (state.isRestDay) {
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
                    if (state.actions.size > 1) {
                        Text(
                            text = if (state.actionsExpanded) "Hide" else "Show all ${state.actions.size}",
                            style = Mono.copy(fontSize = 11.sp, letterSpacing = 0.06.em),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onActionsExpandedToggle)
                                .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
                        )
                    }
                }

                Spacer(Modifier.height(RihlamSpacing.sm))

                ActionsBlock(
                    actions = if (state.actionsExpanded) state.actions else state.actions.take(1),
                    onStateChange = onActionStateChange,
                    onDelete = onActionDelete,
                )

                Spacer(Modifier.height(RihlamSpacing.xs))

                AddActionSection(onAdd = onActionAdd)
            }

            Spacer(Modifier.height(RihlamSpacing.lg))

            RestToggle(
                isOn = state.isRestDay,
                onToggle = onRestToggle,
            )

            Spacer(Modifier.height(RihlamSpacing.md))

            ReflectionCard(
                value = state.reflection,
                onValueChange = onReflectionChange,
            )

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Today · filled")
@Composable
private fun TodayFilledPreview() {
    RihlamTheme {
        TodayContent(
            state = TodayUiState(
                actions = listOf(
                    ActionUi("a1", "Read 10 pages", "7:00 AM", ActionState.Done),
                    ActionUi("a2", "Pray on time", "9:00 AM"),
                    ActionUi("a3", "Walk 30 minutes", "5:00 PM"),
                ),
                actionsExpanded = true,
            ),
            onActionStateChange = { _, _ -> },
            onActionDelete = {},
            onActionAdd = { _, _ -> },
            onRestToggle = {},
            onReflectionChange = {},
            onActionsExpandedToggle = {},
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Today · rest day")
@Composable
private fun TodayRestPreview() {
    RihlamTheme {
        TodayContent(
            state = TodayUiState(isRestDay = true),
            onActionStateChange = { _, _ -> },
            onActionDelete = {},
            onActionAdd = { _, _ -> },
            onRestToggle = {},
            onReflectionChange = {},
            onActionsExpandedToggle = {},
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Today · empty")
@Composable
private fun TodayEmptyPreview() {
    RihlamTheme {
        TodayContent(
            state = TodayUiState(),
            onActionStateChange = { _, _ -> },
            onActionDelete = {},
            onActionAdd = { _, _ -> },
            onRestToggle = {},
            onReflectionChange = {},
            onActionsExpandedToggle = {},
        )
    }
}

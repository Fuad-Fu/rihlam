package com.fuad.rihlam.ui.today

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fuad.rihlam.ui.components.Squiggle
import com.fuad.rihlam.ui.setup.DurationSetupSheet
import com.fuad.rihlam.ui.setup.NeedsPlanCard
import com.fuad.rihlam.ui.theme.Mono
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.theme.Shapes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun TodayScreen(
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val now = kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
    val visibleActions = if (uiState.actionsExpanded) {
        uiState.actions
    } else {
        listOfNotNull(focusAction(uiState.actions, now))
    }

    val allActionsSettled = uiState.actions.isNotEmpty() && uiState.actions.all { it.state != null }
    val showReflection = uiState.isRestDay || allActionsSettled

    val showRestToggle = uiState.actions.isEmpty()
    var reflectionDialogVisible by rememberSaveable { mutableStateOf(false) }

    var durationSheetVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RihlamSpacing.lg)
    ) {

        Text(
            text = "What's your plan today?",
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(10.dp))
        Squiggle()

        Spacer(Modifier.height(RihlamSpacing.xl))

        if (!uiState.isLoading && !uiState.hasPlan) {
            NeedsPlanCard(onSetDuration = { durationSheetVisible = true })
            return@Column
        }

        if (!uiState.hasStarted) {
            NotStartedCard(
                daysUntilStart = uiState.daysUntilStart,
                startDate = uiState.planConfig!!.startDate,
            )
            return@Column
        }

        if(!uiState.isRestDay){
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
                        text = if (uiState.actionsExpanded) "Hide" else "Show all",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = viewModel::onActionsExpandedToggle)
                            .padding(horizontal = RihlamSpacing.xs, vertical = RihlamSpacing.xxs),
                    )
                }
            }
        }
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            when {
                uiState.isLoading -> Unit
                uiState.isRestDay -> RestDayMessage()
                else -> {

                    Spacer(Modifier.height(RihlamSpacing.sm))

                    val focus = visibleActions.firstOrNull()
                    val focusTime = focus?.let { parseActionTime(it.time) }
                    val focusIsUpcoming = focusTime != null && focusTime >= now

                    ActionsBlock(
                        actions = visibleActions,
                        onStateChange = viewModel::onActionStateChange,
                        onDelete = viewModel::onActionDelete,
                        showUpcoming = !uiState.actionsExpanded
                            && uiState.actions.size > 1
                            && focusIsUpcoming,
                    )

                    Spacer(Modifier.height(RihlamSpacing.xs))

                    AddActionSection(onAdd = viewModel::onActionAdd, onFocus = viewModel::onActionsAddFocus)
                }
            }

            if (showRestToggle) {
                Spacer(Modifier.height(RihlamSpacing.md))
                RestToggle(isOn = uiState.isRestDay, onToggle = viewModel::onRestToggle)
            }

            if (showReflection) {
                Spacer(Modifier.height(RihlamSpacing.md))
                ReflectionPrompt(
                    currentReflection = uiState.reflection,
                    onClick = { reflectionDialogVisible = true }
                )
            }

            Spacer(Modifier.height(RihlamSpacing.xxl))
        }
    }

    if (reflectionDialogVisible) {
        ReflectionDialog(
            initialValue = uiState.reflection,
            onSave = { newValue ->
                viewModel.onReflectionChange(newValue)
                reflectionDialogVisible = false
            },
            onDismiss = { reflectionDialogVisible = false }
        )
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
private fun NotStartedCard(daysUntilStart: Int, startDate: LocalDate) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = Shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(RihlamSpacing.lg)) {
            Text(
                text = "NOT YET",
                style = Mono.copy(fontSize = 10.5.sp, letterSpacing = 0.12.em),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(RihlamSpacing.xs))
            Text(
                text = "Your journey hasn't begun",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(RihlamSpacing.xxs))
            Text(
                text = if (daysUntilStart == 1)
                    "It starts tomorrow."
                else
                    "It starts in $daysUntilStart days.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(RihlamSpacing.md))
            Text(
                text = "Come back on ${formatShortDate(startDate)}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

private fun formatShortDate(date: LocalDate): String {
    val months = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
    return "${months[date.month.ordinal]} ${date.day}, ${date.year}"
}

private fun focusAction(actions: List<ActionUi>, now: LocalTime): ActionUi? {
    if (actions.isEmpty()) return null
    // 1. Next upcoming unmarked (time >= now)
    actions.firstOrNull {
        it.state == null && (parseActionTime(it.time)?.let { t -> t >= now } == true)
    }?.let { return it }
    // 2. Fallback: earliest unmarked (missed earlier today, or untimed)
    actions.firstOrNull { it.state == null }?.let { return it }
    // 3. Fallback: first action (all done)
    return actions.first()
}

package com.fuad.rihlam.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.DayDao
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import com.fuad.rihlam.data.preferences.PlanPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.todayIn

class TodayViewModel(
    private val dayDao: DayDao,
    private val planPreferences: PlanPreferences,
) : ViewModel() {

    private val today: LocalDate = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())
    private val expandedFlow = MutableStateFlow(false)

    val uiState: StateFlow<TodayUiState> = combine(
        dayDao.observeDay(today),
        dayDao.observeActions(today),
        expandedFlow,
        planPreferences.planFlow,
    ) { day, actions, expanded, plan ->
        if (plan == null) {
            TodayUiState(
                planConfig = null,
                isLoading = false,
            )
        } else {
            val hasStarted = plan.startDate <= today
            val daysUntilStart = if (!hasStarted) {
                today.daysUntil(plan.startDate)
            } else 0
            TodayUiState(
                planConfig = plan,
                hasStarted = hasStarted,
                daysUntilStart = daysUntilStart,
                actions = if (hasStarted) actions.map { it.toUi() } else emptyList(),
                isRestDay = if (hasStarted) (day?.isRestDay ?: false) else false,
                reflection = if (hasStarted) (day?.reflection ?: "") else "",
                actionsExpanded = expanded,
                isLoading = false,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(isLoading = true),
    )

    fun onActionStateChange(id: String, newState: ActionState) {
        viewModelScope.launch {
            val action = uiState.value.actions.find { it.id == id } ?: return@launch
            val next = if (action.state == newState) null else newState
            dayDao.upsertActionEnsuringDay(
                DayActionEntity(
                    id = action.id,
                    dayDate = today,
                    text = action.text,
                    time = action.time,
                    state = next?.name,
                    sortOrder = action.sortOrder,
                ),
            )
        }
    }

    fun onActionDelete(id: String) {
        viewModelScope.launch { dayDao.deleteAction(id) }
    }

    fun onActionAdd(text: String, time: String) {
        viewModelScope.launch {
            val current = uiState.value
            val nextOrder = (current.actions.maxOfOrNull { it.sortOrder } ?: -1) + 1
            dayDao.upsertActionEnsuringDay(
                DayActionEntity(
                    id = "a_${System.currentTimeMillis()}",
                    dayDate = today,
                    text = text,
                    time = time,
                    state = null,
                    sortOrder = nextOrder,
                ),
            )
            expandedFlow.value = true
        }
    }

    fun onRestToggle() {
        viewModelScope.launch {
            val current = uiState.value
            dayDao.upsertDay(
                DayEntity(
                    date = today,
                    isRestDay = !current.isRestDay,
                    reflection = current.reflection,
                ),
            )
        }
    }

    fun onReflectionChange(value: String) {
        viewModelScope.launch {
            val current = uiState.value
            dayDao.upsertDay(
                DayEntity(
                    date = today,
                    isRestDay = current.isRestDay,
                    reflection = value,
                ),
            )
        }
    }

    fun onActionsExpandedToggle() {
        expandedFlow.value = !expandedFlow.value
    }

    fun onActionsAddFocus() {
        expandedFlow.value = false
    }

    fun onSetupDuration(start: LocalDate, end: LocalDate) {
        viewModelScope.launch {
            planPreferences.savePlan(start, end)
        }
    }
}

private fun DayActionEntity.toUi() = ActionUi(
    id = id,
    text = text,
    time = time,
    state = state?.let { runCatching { ActionState.valueOf(it) }.getOrNull() },
    sortOrder = sortOrder,
)

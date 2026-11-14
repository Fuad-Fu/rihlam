package com.fuad.rihlam.ui.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.dao.WeekGoalDao
import com.fuad.rihlam.data.local.entity.WeekGoalEntity
import com.fuad.rihlam.data.preferences.PlanPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

data class WeekGoalDraft(
    val skipped: Boolean = false,
    val note: String = "",
)

class WeekViewModel(
    private val goalDao: GoalDao,
    private val weekGoalDao: WeekGoalDao,
    private val planPreferences: PlanPreferences,
) : ViewModel() {

    private val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())
    private val draftFlow = MutableStateFlow<Map<String, WeekGoalDraft>>(emptyMap())
    private val isEditingFlow = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WeekUiState> = planPreferences.planFlow
        .flatMapLatest { plan ->
            if (plan == null) {
                flowOf(WeekUiState(isLoading = false, needsSetup = true))
            } else {
                val currentWeek = plan.weekNumber(today)
                weekGoalDao.observeUnmarkedCount((currentWeek - 1).coerceAtLeast(0))
                    .flatMapLatest { unmarkedCount ->
                        val isForced = unmarkedCount > 0
                        val displayWeek = if (isForced) currentWeek - 1 else currentWeek

                        combine(
                            goalDao.observeAll(),
                            weekGoalDao.observeWeek(displayWeek),
                            draftFlow,
                            isEditingFlow,
                        ) { goals, weekGoals, drafts, editing ->
                            val weekByGoal = weekGoals.associateBy { it.goalId }
                            WeekUiState(
                                planConfig = plan,
                                displayedWeekNumber = displayWeek,
                                currentWeekNumber = currentWeek,
                                totalWeeks = plan.totalWeeks,
                                isForced = isForced,
                                forcedUnmarkedCount = unmarkedCount,
                                isEditing = editing,
                                goals = goals.map { g ->
                                    val entry = weekByGoal[g.id]
                                    val draft = drafts[g.id] ?: WeekGoalDraft()
                                    WeekGoalUi(
                                        goalId = g.id,
                                        name = g.name,
                                        description = g.description,
                                        tier = g.tier,
                                        outcome = entry?.outcome?.let { n ->
                                            runCatching { WeeklyOutcome.valueOf(n) }.getOrNull()
                                        },
                                        note = if (editing || entry == null) draft.note else entry.note,
                                        skipped = if (editing || entry == null) draft.skipped else entry.skipped,
                                        hasCommitment = entry != null,
                                    )
                                },
                                isCommitted = weekGoals.isNotEmpty(),
                                isLoading = false,
                            )
                        }
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeekUiState(isLoading = true),
        )

    fun onSkipToggle(goalId: String) {
        draftFlow.update { current ->
            val draft = current[goalId] ?: WeekGoalDraft()
            current + (goalId to draft.copy(skipped = !draft.skipped))
        }
    }

    fun onNoteChange(goalId: String, text: String) {
        draftFlow.update { current ->
            val draft = current[goalId] ?: WeekGoalDraft()
            current + (goalId to draft.copy(note = text))
        }
    }

    fun onOutcomeCycle(goalId: String) {
        viewModelScope.launch {
            val state = uiState.value
            val goal = state.goals.find { it.goalId == goalId } ?: return@launch
            if (!goal.hasCommitment || goal.skipped) return@launch

            val next = when (goal.outcome) {
                null -> WeeklyOutcome.Hit
                WeeklyOutcome.Hit -> WeeklyOutcome.Missed
                WeeklyOutcome.Missed -> null
            }

            weekGoalDao.upsert(
                WeekGoalEntity(
                    weekNumber = state.displayedWeekNumber,
                    goalId = goalId,
                    outcome = next?.name,
                    note = goal.note,
                    skipped = goal.skipped,
                ),
            )
        }
    }

    fun onEnterEditMode() {
        val state = uiState.value
        if (!state.isCommitted) return
        draftFlow.value = state.goals.associate { g ->
            g.goalId to WeekGoalDraft(skipped = g.skipped, note = g.note)
        }
        isEditingFlow.value = true
    }

    fun onCancelEdit() {
        draftFlow.value = emptyMap()
        isEditingFlow.value = false
    }

    fun onCommitWeek() {
        viewModelScope.launch {
            val state = uiState.value
            val drafts = draftFlow.value
            val entries = state.goals.map { g ->
                val draft = drafts[g.goalId] ?: WeekGoalDraft()
                WeekGoalEntity(
                    weekNumber = state.displayedWeekNumber,
                    goalId = g.goalId,
                    outcome = g.outcome?.name,
                    note = draft.note,
                    skipped = draft.skipped,
                )
            }
            weekGoalDao.upsertAll(entries)
            draftFlow.value = emptyMap()
            isEditingFlow.value = false
        }
    }
}

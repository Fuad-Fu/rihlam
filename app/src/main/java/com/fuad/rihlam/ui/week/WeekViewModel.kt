package com.fuad.rihlam.ui.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.dao.WeekGoalDao
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.data.local.entity.WeekGoalEntity
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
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
    private val planConfig: PlanConfig,
) : ViewModel() {

    private val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())
    val currentWeek: Int = planConfig.weekNumber(today)

    private val draftFlow = MutableStateFlow<Map<String, WeekGoalDraft>>(emptyMap())
    private val isEditingFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            if (goalDao.count() == 0) {
                goalDao.upsertAll(DEFAULT_GOALS)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WeekUiState> = weekGoalDao
        .observeUnmarkedCount((currentWeek - 1).coerceAtLeast(0))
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
                    displayedWeekNumber = displayWeek,
                    currentWeekNumber = currentWeek,
                    totalWeeks = planConfig.totalWeeks,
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
                            outcome = entry?.outcome?.let { name ->
                                runCatching { WeeklyOutcome.valueOf(name) }.getOrNull()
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

    companion object {
        private val DEFAULT_GOALS = listOf(
            GoalEntity("g1", "Read 10 pages", "Every day", "primary", 0),
            GoalEntity("g2", "Pray on time", "Five times", "primary", 1),
            GoalEntity("g3", "Walk 30 minutes", "Outside", "secondary", 2),
        )
    }
}

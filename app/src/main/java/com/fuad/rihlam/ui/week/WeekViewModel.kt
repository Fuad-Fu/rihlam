package com.fuad.rihlam.ui.week

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.dao.WeekGoalDao
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class WeekViewModel(
    private val goalDao: GoalDao,
    private val weekGoalDao: WeekGoalDao,
    private val planConfig: PlanConfig,
) : ViewModel() {

    private val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())
    val currentWeek: Int = planConfig.weekNumber(today)

    init {
        viewModelScope.launch {
            if (goalDao.count() == 0) {
                goalDao.upsertAll(DEFAULT_GOALS)
            }
        }
    }

    val uiState: StateFlow<WeekUiState> = combine(
        goalDao.observeAll(),
        weekGoalDao.observeWeek(currentWeek),
    ) { goals, weekGoals ->
        val weekByGoal = weekGoals.associateBy { it.goalId }
        WeekUiState(
            weekNumber = currentWeek,
            totalWeeks = planConfig.totalWeeks,
            goals = goals.map { g ->
                val entry = weekByGoal[g.id]
                WeekGoalUi(
                    goalId = g.id,
                    name = g.name,
                    description = g.description,
                    tier = g.tier,
                    hit = entry?.hit ?: false,
                    note = entry?.note ?: "",
                    skipped = entry?.skipped ?: false,
                    hasCommitment = entry != null,
                )
            },
            isCommitted = weekGoals.isNotEmpty(),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeekUiState(isLoading = true),
    )

    companion object {
        private val DEFAULT_GOALS = listOf(
            GoalEntity("g1", "Read 10 pages", "Every day", "primary", 0),
            GoalEntity("g2", "Pray on time", "Five times", "primary", 1),
            GoalEntity("g3", "Walk 30 minutes", "Outside", "secondary", 2),
        )
    }
}

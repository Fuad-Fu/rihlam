package com.fuad.rihlam.ui.week

import com.fuad.rihlam.domain.PlanConfig

enum class WeeklyOutcome { Hit, Missed }

data class WeekGoalUi(
    val goalId: String,
    val name: String,
    val description: String,
    val tier: String,
    val outcome: WeeklyOutcome? = null,
    val note: String = "",
    val skipped: Boolean = false,
    val hasCommitment: Boolean = false,
)

data class WeekUiState(
    val planConfig: PlanConfig? = null,
    val displayedWeekNumber: Int = 1,
    val currentWeekNumber: Int = 1,
    val totalWeeks: Int = 13,
    val isForced: Boolean = false,
    val forcedUnmarkedCount: Int = 0,
    val isEditing: Boolean = false,
    val goals: List<WeekGoalUi> = emptyList(),
    val isCommitted: Boolean = false,
    val needsSetup: Boolean = false,
    val isLoading: Boolean = true,
) {
    val activeGoals: List<WeekGoalUi>
        get() = goals.filter { it.hasCommitment && !it.skipped }

    val hitCount: Int get() = activeGoals.count { it.outcome == WeeklyOutcome.Hit }
    val missedCount: Int get() = activeGoals.count { it.outcome == WeeklyOutcome.Missed }
    val unmarkedCount: Int get() = activeGoals.count { it.outcome == null }
    val activeCount: Int get() = activeGoals.size
}

package com.fuad.rihlam.ui.week

data class WeekGoalUi(
    val goalId: String,
    val name: String,
    val description: String,
    val tier: String,
    val hit: Boolean = false,
    val note: String = "",
    val skipped: Boolean = false,
    val hasCommitment: Boolean = false,
)

data class WeekUiState(
    val weekNumber: Int = 1,
    val totalWeeks: Int = 13,
    val goals: List<WeekGoalUi> = emptyList(),
    val isCommitted: Boolean = false,
    val isLoading: Boolean = true,
) {
    val hitCount: Int get() = goals.count { it.hasCommitment && !it.skipped && it.hit }
    val activeCount: Int get() = goals.count { it.hasCommitment && !it.skipped }
}

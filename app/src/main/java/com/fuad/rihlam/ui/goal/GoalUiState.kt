package com.fuad.rihlam.ui.goal

import com.fuad.rihlam.domain.PlanConfig
import kotlinx.datetime.LocalDate

data class GoalUi(
    val id: String,
    val name: String,
    val description: String,
    val tier: String,
    val sortOrder: Int,
    val isAchieved: Boolean
)

data class GoalDraft(
    val id: String?,
    val name: String = "",
    val description: String = "",
    val tier: String = "secondary",
)

data class GoalUiState(
    val goals: List<GoalUi> = emptyList(),
    val planConfig: PlanConfig? = null,
    val draft: GoalDraft? = null,
    val isPlanEditorOpen: Boolean = false,
    val planDraftStart: LocalDate? = null,
    val planDraftEnd: LocalDate? = null,
    val isLoading: Boolean = true,
) {
    val startDate: LocalDate? get() = planConfig?.startDate
    val endDate: LocalDate? get() = planConfig?.endDate
    val totalDays: Int get() = planConfig?.totalDays ?: 0
    val totalWeeks: Int get() = planConfig?.totalWeeks ?: 0
}

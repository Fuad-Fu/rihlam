package com.fuad.rihlam.ui.goal

import kotlinx.datetime.LocalDate

data class GoalUi(
    val id: String,
    val name: String,
    val description: String,
    val tier: String,
    val sortOrder: Int,
)

data class GoalDraft(
    val id: String?,
    val name: String = "",
    val description: String = "",
    val tier: String = "secondary",
)

data class GoalUiState(
    val goals: List<GoalUi> = emptyList(),
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val totalDays: Int = 0,
    val totalWeeks: Int = 0,
    val draft: GoalDraft? = null,
    val isPlanEditorOpen: Boolean = false,
    val planDraftStart: LocalDate? = null,
    val planDraftEnd: LocalDate? = null,
    val isLoading: Boolean = true,
)

package com.fuad.rihlam.ui.progress

import com.fuad.rihlam.ui.today.ActionState
import kotlinx.datetime.LocalDate

data class DayCell(
    val date: LocalDate,
    val dayNumber: Int,
    val pct: Int?,
    val finalized: Boolean,
    val isRest: Boolean,
    val isFuture: Boolean,
    val isToday: Boolean,
)

data class ProgressUiState(
    val planConfig: com.fuad.rihlam.domain.PlanConfig? = null,
    val needsSetup: Boolean = false,
    val currentDay: Int = 1,
    val totalDays: Int = 90,
    val totalWeeks: Int = 13,
    val fullDays: Int = 0,
    val partialDays: Int = 0,
    val missedDays: Int = 0,
    val restDays: Int = 0,
    val emptyDays: Int = 0,
    val cells: List<DayCell> = emptyList(),
    val isLoading: Boolean = true,
    val weekMatrix: List<WeekMatrixRow> = emptyList(),
    val currentWeek: Int = 1,
    val weeklyHitWeeks: Int = 0,
    val weeklyActiveWeeks: Int = 0,
)


data class DayActionDetailUi(
    val id: String,
    val text: String,
    val time: String,
    val state: ActionState?,
)

data class DayDetailUi(
    val date: LocalDate,
    val dayNumber: Int,
    val isRestDay: Boolean,
    val reflection: String,
    val actions: List<DayActionDetailUi>,
    val markedCount: Int,
    val totalActions: Int,
)


enum class WeekCellState { Hit, Missed, Skipped, Unmarked, NotSetUp, Future }

data class WeekCell(
    val weekNumber: Int,
    val state: WeekCellState,
)

data class WeekMatrixRow(
    val goalId: String,
    val goalName: String,
    val cells: List<WeekCell>,
)

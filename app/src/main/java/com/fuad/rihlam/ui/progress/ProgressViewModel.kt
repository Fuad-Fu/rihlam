package com.fuad.rihlam.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.DayDao
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.dao.WeekGoalDao
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import com.fuad.rihlam.data.preferences.PlanPreferences
import com.fuad.rihlam.domain.PlanConfig
import com.fuad.rihlam.ui.today.ActionState
import com.fuad.rihlam.ui.today.parseActionTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.math.roundToInt

class ProgressViewModel(
    private val dayDao: DayDao,
    private val weekGoalDao: WeekGoalDao,
    private val goalDao: GoalDao,
    private val planPreferences: PlanPreferences,

    ) : ViewModel() {

    private val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProgressUiState> = planPreferences.planFlow
        .flatMapLatest { plan ->
            if (plan == null) {
                flowOf(ProgressUiState(isLoading = false, needsSetup = true))
            } else {
                combine(
                    dayDao.observeAllDays(),
                    dayDao.observeAllActions(),
                    goalDao.observeAll(),
                    weekGoalDao.observeAllWeekGoals(),
                ) { days, actions, goals, weekGoals ->
                    val daysByDate = days.associateBy { it.date }
                    val actionsByDate = actions.groupBy { it.dayDate }

                    var full = 0
                    var partial = 0
                    var missed = 0
                    var rest = 0
                    var empty = 0

                    val cells = (0 until plan.totalDays).map { i ->
                        val date = plan.startDate.plus(i, DateTimeUnit.DAY)
                        val isFuture = date > today
                        val isToday = date == today
                        val day = daysByDate[date]
                        val dayActions = actionsByDate[date].orEmpty()

                        val isRest = day?.isRestDay == true

                        val cell = if (isFuture) {
                            DayCell(date, i + 1, null, false, isRest, true, isToday)
                        } else if (isRest) {
                            DayCell(date, i + 1, null, true, true, false, isToday)
                        } else if (dayActions.isEmpty()) {
                            DayCell(date, i + 1, null, false, false, false, isToday)
                        } else {
                            val marked = dayActions.count { it.state != null }
                            val finalized = marked == dayActions.size
                            val sum = dayActions.sumOf { a -> weightOf(a) }
                            val pct = ((sum / dayActions.size) * 100).roundToInt()
                            DayCell(date, i + 1, pct, finalized, false, false, isToday)
                        }

                        if (!isFuture) {
                            when {
                                isRest -> rest++
                                cell.pct == null -> empty++
                                cell.pct == 0 && cell.finalized -> missed++
                                cell.pct >= 90 -> full++
                                else -> partial++
                            }
                        }

                        cell
                    }

                    val currentDay = plan.dayNumber(today).coerceIn(1, plan.totalDays)

                    val currentWeekNumber = (currentDay - 1) / 7 + 1

                    val committedWeeks = weekGoals.map { it.weekNumber }.toSet()

                    val matrix = goals.map { goal ->
                        WeekMatrixRow(
                            goalId = goal.id,
                            goalName = goal.name,
                            cells = (1..plan.totalWeeks).map { weekNum ->
                                val state = when {
                                    weekNum > currentWeekNumber -> WeekCellState.Future
                                    weekNum !in committedWeeks -> WeekCellState.NotSetUp
                                    else -> {
                                        val cell = weekGoals.find {
                                            it.weekNumber == weekNum && it.goalId == goal.id
                                        }
                                        when {
                                            cell == null -> WeekCellState.NotSetUp
                                            cell.skipped -> WeekCellState.Skipped
                                            cell.outcome == "Hit" -> WeekCellState.Hit
                                            cell.outcome == "Missed" -> WeekCellState.Missed
                                            else -> WeekCellState.Unmarked
                                        }
                                    }
                                }
                                WeekCell(weekNumber = weekNum, state = state)
                            },
                        )
                    }

                    val weeksSoFar = (1..currentWeekNumber).toList()
                    val activeWeeks = weeksSoFar.count { w ->
                        weekGoals.any { it.weekNumber == w && !it.skipped }
                    }
                    val hitWeeks = weeksSoFar.count { w ->
                        val weekRows = weekGoals.filter { it.weekNumber == w && !it.skipped }
                        weekRows.isNotEmpty() && weekRows.all { it.outcome == "Hit" }
                    }

                    ProgressUiState(
                        planConfig = plan,
                        currentDay = currentDay,
                        totalDays = plan.totalDays,
                        totalWeeks = plan.totalWeeks,
                        fullDays = full,
                        partialDays = partial,
                        missedDays = missed,
                        restDays = rest,
                        emptyDays = empty,
                        cells = cells,
                        weekMatrix = matrix,
                        currentWeek = currentWeekNumber,
                        weeklyHitWeeks = hitWeeks,
                        weeklyActiveWeeks = activeWeeks,
                        isLoading = false,
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProgressUiState(isLoading = true),
        )

    private data class SelectedDay(val date: LocalDate, val dayNumber: Int)

    private val selectedDayFlow = MutableStateFlow<SelectedDay?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedDay: StateFlow<DayDetailUi?> = selectedDayFlow
        .flatMapLatest { selected ->
            if (selected == null) {
                flowOf(null)
            } else {
                combine(
                    dayDao.observeDay(selected.date),
                    dayDao.observeActions(selected.date),
                ) { day, actions ->
                    val sortedActions = actions.sortedBy {
                        parseActionTime(it.time)?.toSecondOfDay() ?: Int.MAX_VALUE
                    }
                    DayDetailUi(
                        date = selected.date,
                        dayNumber = selected.dayNumber,
                        isRestDay = day?.isRestDay ?: false,
                        reflection = day?.reflection ?: "",
                        actions = sortedActions.map { a ->
                            DayActionDetailUi(
                                id = a.id,
                                text = a.text,
                                time = a.time,
                                state = a.state?.let { n ->
                                    runCatching { ActionState.valueOf(n) }.getOrNull()
                                },
                            )
                        },
                        markedCount = actions.count { it.state != null },
                        totalActions = actions.size,
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun onDayClick(date: LocalDate, dayNumber: Int) {
        selectedDayFlow.value = SelectedDay(date, dayNumber)
    }

    fun onDayDetailDismiss() {
        selectedDayFlow.value = null
    }

    fun onSetupDuration(start: LocalDate, end: LocalDate) {
        viewModelScope.launch {
            planPreferences.savePlan(start, end)
        }
    }

    private fun weightOf(a: DayActionEntity): Double = when (a.state) {
        "Done" -> 1.0
        "Minimum" -> 0.5
        else -> 0.0
    }
}

package com.fuad.rihlam.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.DayDao
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import com.fuad.rihlam.data.preferences.PlanPreferences
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
                ) { days, actions ->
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

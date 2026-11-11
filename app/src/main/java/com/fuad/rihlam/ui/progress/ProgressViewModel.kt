package com.fuad.rihlam.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.DayDao
import com.fuad.rihlam.data.local.entity.DayActionEntity
import com.fuad.rihlam.data.local.entity.DayEntity
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.math.roundToInt

class ProgressViewModel(
    private val dayDao: DayDao,
    private val planConfig: PlanConfig,
) : ViewModel() {

    private val today = kotlin.time.Clock.System.todayIn(TimeZone.currentSystemDefault())

    val uiState: StateFlow<ProgressUiState> = combine(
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

        val cells = (0 until planConfig.totalDays).map { i ->
            val date = planConfig.startDate.plus(i, DateTimeUnit.DAY)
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

        val currentDay = planConfig.dayNumber(today).coerceIn(1, planConfig.totalDays)

        ProgressUiState(
            currentDay = currentDay,
            totalDays = planConfig.totalDays,
            totalWeeks = planConfig.totalWeeks,
            fullDays = full,
            partialDays = partial,
            missedDays = missed,
            restDays = rest,
            emptyDays = empty,
            cells = cells,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProgressUiState(isLoading = true),
    )

    private fun weightOf(a: DayActionEntity): Double = when (a.state) {
        "Done" -> 1.0
        "Minimum" -> 0.5
        else -> 0.0
    }
}

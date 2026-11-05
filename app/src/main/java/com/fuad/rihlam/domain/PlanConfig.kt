package com.fuad.rihlam.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

data class PlanConfig(
    val startDate: LocalDate,
    val endDate: LocalDate,
) {
    val totalDays: Int = (startDate.daysUntil(endDate) + 1)
    val totalWeeks: Int = (totalDays + 6) / 7

    fun dayNumber(date: LocalDate): Int =
        (startDate.daysUntil(date) + 1)

    fun weekNumber(date: LocalDate): Int =
        ((dayNumber(date) - 1) / 7 + 1).coerceIn(1, totalWeeks)

    fun isInPlan(date: LocalDate): Boolean =
        date in startDate..endDate
}

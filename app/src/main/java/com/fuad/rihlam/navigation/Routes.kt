package com.fuad.rihlam.ui.navigation
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object TodayRoute : NavKey

@Serializable
data object WeekRoute : NavKey

@Serializable
data object PlanRoute : NavKey

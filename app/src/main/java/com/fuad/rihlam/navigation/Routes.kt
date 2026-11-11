package com.fuad.rihlam.navigation
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object TodayRoute : NavKey

@Serializable
data object WeekRoute : NavKey

@Serializable
data object GoalRoute : NavKey

@Serializable
data object ProgressRoute : NavKey

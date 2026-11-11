package com.fuad.rihlam.ui.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GoalViewModel(
    private val goalDao: GoalDao,
    private val planConfig: PlanConfig,
) : ViewModel() {

    val uiState: StateFlow<GoalUiState> = goalDao.observeAll()
        .map { goals ->
            GoalUiState(
                goals = goals.map { g ->
                    GoalUi(
                        id = g.id,
                        name = g.name,
                        description = g.description,
                        tier = g.tier,
                    )
                },
                startDate = planConfig.startDate,
                endDate = planConfig.endDate,
                totalDays = planConfig.totalDays,
                totalWeeks = planConfig.totalWeeks,
                isLoading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GoalUiState(isLoading = true),
        )
}

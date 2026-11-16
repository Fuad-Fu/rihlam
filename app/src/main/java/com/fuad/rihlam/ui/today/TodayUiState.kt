package com.fuad.rihlam.ui.today

import com.fuad.rihlam.domain.PlanConfig

enum class ActionState { Done, Minimum, Missed }

data class ActionUi(
    val id: String,
    val text: String,
    val time: String,
    val state: ActionState? = null,
    val sortOrder: Int = 0,
)

data class TodayUiState(
    val planConfig: PlanConfig? = null,
    val hasStarted: Boolean = true,
    val daysUntilStart: Int = 0,
    val actions: List<ActionUi> = emptyList(),
    val isRestDay: Boolean = false,
    val reflection: String = "",
    val actionsExpanded: Boolean = false,
    val isLoading: Boolean = true,
) {
    val hasPlan: Boolean get() = planConfig != null
    val markedCount: Int get() = actions.count { it.state != null }
    val totalActions: Int get() = actions.size

    val weightedProgress: Float
        get() {
            if (actions.isEmpty()) return 0f
            val sum = actions.sumOf {
                when (it.state) {
                    ActionState.Done -> 1.0
                    ActionState.Minimum -> 0.5
                    ActionState.Missed -> 0.0
                    null -> 0.0
                }
            }
            return (sum / actions.size).toFloat()
        }
}

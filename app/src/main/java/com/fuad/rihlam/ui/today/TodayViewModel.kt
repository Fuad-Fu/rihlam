package com.fuad.rihlam.ui.today

import androidx.lifecycle.ViewModel
import com.fuad.rihlam.ui.today.TodayUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TodayViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(sampleState())

    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    fun onActionStateChange(id: String, newState: ActionState) {
        _uiState.update { current ->
            current.copy(
                actions = current.actions.map {
                    if (it.id == id) {
                        it.copy(state = if (it.state == newState) null else newState)
                    } else {
                        it
                    }
                },
            )
        }
    }

    fun onActionAdd(text: String, time: String) {
        _uiState.update {
            it.copy(
                actions = it.actions + ActionUi(
                    id = "a_${System.currentTimeMillis()}",
                    text = text,
                    time = time,
                ),
                actionsExpanded = true,
            )
        }
    }

    fun onActionDelete(id: String) {
        _uiState.update { it.copy(actions = it.actions.filterNot { a -> a.id == id }) }
    }

    fun onRestToggle() {
        _uiState.update { it.copy(isRestDay = !it.isRestDay) }
    }

    fun onReflectionChange(value: String) {
        _uiState.update { it.copy(reflection = value) }
    }

    fun onActionsExpandedToggle() {
        _uiState.update { it.copy(actionsExpanded = !it.actionsExpanded) }
    }

    // Temporary sample data — replaced by Room in Sprint 3.
    private fun sampleState(): TodayUiState = TodayUiState(
        actions = listOf(
            ActionUi("a1", "Read 10 pages", "7:00 AM"),
            ActionUi("a2", "Pray on time", "9:00 AM"),
            ActionUi("a3", "Walk 30 minutes", "5:00 PM"),
        ),
    )
}

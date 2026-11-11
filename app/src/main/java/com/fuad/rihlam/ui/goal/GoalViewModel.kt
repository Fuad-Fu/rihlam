package com.fuad.rihlam.ui.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.domain.PlanConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GoalViewModel(
    private val goalDao: GoalDao,
    private val planConfig: PlanConfig,
) : ViewModel() {

    private val draftFlow = MutableStateFlow<GoalDraft?>(null)

    val uiState: StateFlow<GoalUiState> = combine(
        goalDao.observeAll(),
        draftFlow,
    ) { goals, draft ->
        GoalUiState(
            goals = goals.map { g ->
                GoalUi(
                    id = g.id,
                    name = g.name,
                    description = g.description,
                    tier = g.tier,
                    sortOrder = g.sortOrder,
                )
            },
            startDate = planConfig.startDate,
            endDate = planConfig.endDate,
            totalDays = planConfig.totalDays,
            totalWeeks = planConfig.totalWeeks,
            draft = draft,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalUiState(isLoading = true),
    )

    fun onStartCreate() {
        draftFlow.value = GoalDraft(id = null)
    }

    fun onStartEdit(goalId: String) {
        val goal = uiState.value.goals.find { it.id == goalId } ?: return
        draftFlow.value = GoalDraft(
            id = goal.id,
            name = goal.name,
            description = goal.description,
            tier = goal.tier,
        )
    }

    fun onDraftNameChange(value: String) {
        draftFlow.update { it?.copy(name = value) }
    }

    fun onDraftDescriptionChange(value: String) {
        draftFlow.update { it?.copy(description = value) }
    }

    fun onDraftTierChange(value: String) {
        draftFlow.update { it?.copy(tier = value) }
    }

    fun onDismissDraft() {
        draftFlow.value = null
    }

    fun onSaveDraft() {
        val draft = draftFlow.value ?: return
        if (draft.name.isBlank()) return

        viewModelScope.launch {
            val goals = uiState.value.goals
            val sortOrder = if (draft.id == null) {
                (goals.maxOfOrNull { it.sortOrder } ?: -1) + 1
            } else {
                goals.find { it.id == draft.id }?.sortOrder ?: 0
            }

            goalDao.upsert(
                GoalEntity(
                    id = draft.id ?: "g_${System.currentTimeMillis()}",
                    name = draft.name.trim(),
                    description = draft.description.trim(),
                    tier = draft.tier,
                    sortOrder = sortOrder,
                ),
            )
            draftFlow.value = null
        }
    }

    fun onDeleteDraftGoal() {
        val draft = draftFlow.value ?: return
        val id = draft.id ?: return
        viewModelScope.launch {
            goalDao.delete(id)
            draftFlow.value = null
        }
    }
}

package com.fuad.rihlam.ui.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fuad.rihlam.data.local.dao.GoalDao
import com.fuad.rihlam.data.local.entity.GoalEntity
import com.fuad.rihlam.data.preferences.PlanPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private data class PlanEditorState(
    val isOpen: Boolean = false,
    val start: LocalDate? = null,
    val end: LocalDate? = null,
)

class GoalViewModel(
    private val goalDao: GoalDao,
    private val planPreferences: PlanPreferences,
) : ViewModel() {

    private val draftFlow = MutableStateFlow<GoalDraft?>(null)
    private val planEditorFlow = MutableStateFlow(PlanEditorState())

    private val _shouldCelebrateFlow = MutableStateFlow(false)
    val shouldCelebrate: StateFlow<Boolean> = _shouldCelebrateFlow.asStateFlow()

    val uiState: StateFlow<GoalUiState> = combine(
        goalDao.observeAll(),
        planPreferences.planFlow,
        draftFlow,
        planEditorFlow,
    ) { goals, plan, draft, editor ->
        GoalUiState(
            goals = goals.map { g ->
                GoalUi(
                    id = g.id,
                    name = g.name,
                    description = g.description,
                    tier = g.tier,
                    sortOrder = g.sortOrder,
                    isAchieved = g.isAchieved,
                )
            },
            planConfig = plan,
            draft = draft,
            isPlanEditorOpen = editor.isOpen,
            planDraftStart = editor.start,
            planDraftEnd = editor.end,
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

    /** Called from DurationSetupInline when the user is setting the plan for the first time. */
    fun onSetupDuration(start: LocalDate, end: LocalDate, onSuccess: () -> Unit) {
        viewModelScope.launch {
            planPreferences.savePlan(start, end)
            onSuccess()
        }
    }

    fun onOpenPlanEditor() {
        val plan = uiState.value.planConfig ?: return
        planEditorFlow.value = PlanEditorState(
            isOpen = true,
            start = plan.startDate,
            end = plan.endDate,
        )
    }

    fun onPlanStartChange(date: LocalDate) {
        planEditorFlow.update { it.copy(start = date) }
    }

    fun onPlanEndChange(date: LocalDate) {
        planEditorFlow.update { it.copy(end = date) }
    }

    fun onDismissPlanEditor() {
        planEditorFlow.value = PlanEditorState()
    }

    fun onSavePlan(onSuccess: () -> Unit) {
        val state = planEditorFlow.value
        val start = state.start ?: return
        val end = state.end ?: return
        if (end < start) return

        viewModelScope.launch {
            planPreferences.savePlan(start, end)
            planEditorFlow.value = PlanEditorState()
            onSuccess()
        }
    }

    fun onToggleAchieved(goalId: String) {
        viewModelScope.launch {
            val goals = uiState.value.goals
            val current = goals.find { it.id == goalId } ?: return@launch

            val wasAllAchieved = goals.isNotEmpty() && goals.all { it.isAchieved }
            val newValue = !current.isAchieved

            goalDao.upsert(
                GoalEntity(
                    id = current.id,
                    name = current.name,
                    description = current.description,
                    tier = current.tier,
                    sortOrder = current.sortOrder,
                    isAchieved = newValue,
                ),
            )

            val willBeAllAchieved = goals.isNotEmpty() && goals.all {
                if (it.id == goalId) newValue else it.isAchieved
            }

            if (!wasAllAchieved && willBeAllAchieved) {
                _shouldCelebrateFlow.value = true
            }
        }
    }

    fun onCelebrationShown() {
        _shouldCelebrateFlow.value = false
    }
}

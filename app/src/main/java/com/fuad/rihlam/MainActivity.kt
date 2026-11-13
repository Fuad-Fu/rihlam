package com.fuad.rihlam

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fuad.rihlam.data.local.RihlamDatabase
import com.fuad.rihlam.data.preferences.PlanPreferences
import com.fuad.rihlam.domain.PlanConfig
import com.fuad.rihlam.navigation.RihlamNav
import com.fuad.rihlam.ui.goal.GoalViewModel
import com.fuad.rihlam.ui.progress.ProgressViewModel
import com.fuad.rihlam.ui.setup.DurationSetupSheet
import com.fuad.rihlam.ui.setup.GoalsSetupSheet
import com.fuad.rihlam.ui.setup.SetupBackdrop
import com.fuad.rihlam.ui.theme.RihlamTheme
import com.fuad.rihlam.ui.today.TodayViewModel
import com.fuad.rihlam.ui.week.WeekViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val db = RihlamDatabase.get(applicationContext)
        val planPrefs = PlanPreferences.get(applicationContext)

        val initialPlan = runBlocking { planPrefs.planFlow.first() }
        val initialGoals = runBlocking { db.goalDao().observeAll().first() }

        val initialGoalsOnboardingDone = runBlocking { planPrefs.goalsOnboardingDoneFlow.first() }

        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()
        setContent {
            RihlamTheme {
                val scope = rememberCoroutineScope()
                val plan by planPrefs.planFlow.collectAsStateWithLifecycle(initialValue = initialPlan)
                val goalsOnboardingDone by planPrefs.goalsOnboardingDoneFlow
                    .collectAsStateWithLifecycle(initialValue = initialGoalsOnboardingDone)

                when {
                    plan == null -> {
                        SetupBackdrop {
                            DurationSetupSheet(
                                onSave = { start, end ->
                                    scope.launch { planPrefs.savePlan(start, end) }
                                },
                            )
                        }
                    }
                    !goalsOnboardingDone -> {
                        SetupBackdrop {
                            GoalsSetupSheet(
                                onSave = { newGoals ->
                                    scope.launch {
                                        db.goalDao().upsertAll(newGoals)
                                        planPrefs.markGoalsOnboardingDone()
                                    }
                                },
                                onSkip = {
                                    scope.launch {
                                        planPrefs.markGoalsOnboardingDone()
                                    }
                                },
                            )
                        }
                    }
                    else -> {
                        RihlamAppFull(
                            db = db,
                            planPrefs = planPrefs,
                            planConfig = plan!!,
                            onPlanChanged = ::restartApp,
                        )
                    }
                }
            }
        }
    }

    private fun restartApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        startActivity(intent)
        finish()
    }
}

@Composable
private fun RihlamAppFull(
    db: RihlamDatabase,
    planPrefs: PlanPreferences,
    planConfig: PlanConfig,
    onPlanChanged: () -> Unit,
) {
    val todayVm: TodayViewModel = viewModel(
        factory = viewModelFactory {
            initializer { TodayViewModel(db.dayDao()) }
        },
    )
    val weekVm: WeekViewModel = viewModel(
        factory = viewModelFactory {
            initializer { WeekViewModel(db.goalDao(), db.weekGoalDao(), planConfig) }
        },
    )
    val goalVm: GoalViewModel = viewModel(
        factory = viewModelFactory {
            initializer { GoalViewModel(db.goalDao(), planPrefs, planConfig) }
        },
    )
    val progressVm: ProgressViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ProgressViewModel(db.dayDao(), planConfig) }
        },
    )

    RihlamNav(
        todayViewModel = todayVm,
        weekViewModel = weekVm,
        goalViewModel = goalVm,
        progressViewModel = progressVm,
        onPlanChanged = onPlanChanged,
    )
}

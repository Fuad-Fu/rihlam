package com.fuad.rihlam

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fuad.rihlam.data.local.RihlamDatabase
import com.fuad.rihlam.data.preferences.PlanPreferences
import com.fuad.rihlam.data.preferences.ThemePreferences
import com.fuad.rihlam.navigation.RihlamNav
import com.fuad.rihlam.ui.goal.GoalViewModel
import com.fuad.rihlam.ui.progress.ProgressViewModel
import com.fuad.rihlam.ui.setup.DurationSetupSheet
import com.fuad.rihlam.ui.setup.GoalsSetupSheet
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

        val themePrefs = ThemePreferences.get(applicationContext)
        val initialThemeMode = runBlocking { themePrefs.themeModeFlow.first() }

        val initialPlan = runBlocking { planPrefs.planFlow.first() }
        val initialGoals = runBlocking { db.goalDao().observeAll().first() }

        val initialFirstLaunchComplete = runBlocking { planPrefs.firstLaunchCompleteFlow.first() }

        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()
        setContent {
            val scope = rememberCoroutineScope()
            val themeMode by themePrefs.themeModeFlow
                .collectAsStateWithLifecycle(initialValue = initialThemeMode)
            val systemDark = isSystemInDarkTheme()
            val isDark = themeMode ?: systemDark

            LaunchedEffect(isDark) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }

            RihlamTheme(darkTheme = isDark) {
                val scope = rememberCoroutineScope()
                val plan by planPrefs.planFlow.collectAsStateWithLifecycle(initialValue = initialPlan)
                val goals by db.goalDao().observeAll()
                    .collectAsStateWithLifecycle(initialGoals)
                val firstLaunchComplete by planPrefs.firstLaunchCompleteFlow
                    .collectAsStateWithLifecycle(initialValue = initialFirstLaunchComplete)

                LaunchedEffect(plan, goals) {
                    if (!firstLaunchComplete && plan != null && goals.isNotEmpty()) {
                        planPrefs.markFirstLaunchComplete()
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    RihlamAppFull(
                        db = db,
                        planPrefs = planPrefs,
                        onPlanChanged = {},
                        onBeginNewJourney = ::beginNewJourney,
                        isDark = isDark,
                        onToggleTheme = {
                            scope.launch { themePrefs.setThemeMode(!isDark) }
                        },
                    )

                    if (!firstLaunchComplete) {
                        if (plan == null) {
                            DurationSetupSheet(
                                onSave = { start, end ->
                                    scope.launch { planPrefs.savePlan(start, end) }
                                },
                                onSkip = {
                                    scope.launch { planPrefs.markFirstLaunchComplete() }
                                },
                            )
                        } else if (goals.isEmpty()) {
                            GoalsSetupSheet(
                                onSave = { newGoals ->
                                    scope.launch {
                                        db.goalDao().upsertAll(newGoals)
                                        planPrefs.markFirstLaunchComplete()
                                    }
                                },
                                onSkip = {
                                    scope.launch { planPrefs.markFirstLaunchComplete() }
                                },
                            )
                        }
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

    private fun beginNewJourney() {
        val db = RihlamDatabase.get(applicationContext)
        val planPrefs = PlanPreferences.get(applicationContext)
        lifecycleScope.launch {
            db.goalDao().clearAll()
            db.dayDao().clearAllDays()
            planPrefs.clearAll()
            restartApp()
        }
    }
}

@Composable
private fun RihlamAppFull(
    db: RihlamDatabase,
    planPrefs: PlanPreferences,
    onPlanChanged: () -> Unit,
    onBeginNewJourney: () -> Unit,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
) {
    val todayVm: TodayViewModel = viewModel(
        factory = viewModelFactory {
            initializer { TodayViewModel(db.dayDao(), planPrefs) }
        },
    )
    val weekVm: WeekViewModel = viewModel(
        factory = viewModelFactory {
            initializer { WeekViewModel(db.goalDao(), db.weekGoalDao(), planPrefs) }
        },
    )
    val goalVm: GoalViewModel = viewModel(
        factory = viewModelFactory {
            initializer { GoalViewModel(db.goalDao(), planPrefs) }
        },
    )
    val progressVm: ProgressViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ProgressViewModel(db.dayDao(), db.weekGoalDao(), db.goalDao(), planPrefs)
            }
        },
    )

    RihlamNav(
        todayViewModel = todayVm,
        weekViewModel = weekVm,
        goalViewModel = goalVm,
        progressViewModel = progressVm,
        onPlanChanged = onPlanChanged,
        onBeginNewJourney = onBeginNewJourney,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
    )

}

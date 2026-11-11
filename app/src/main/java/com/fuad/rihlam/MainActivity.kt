package com.fuad.rihlam

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fuad.rihlam.data.local.RihlamDatabase
import com.fuad.rihlam.data.preferences.PlanPreferences
import com.fuad.rihlam.navigation.RihlamNav
import com.fuad.rihlam.ui.goal.GoalViewModel
import com.fuad.rihlam.ui.progress.ProgressViewModel
import com.fuad.rihlam.ui.theme.RihlamTheme
import com.fuad.rihlam.ui.today.TodayViewModel
import com.fuad.rihlam.ui.week.WeekViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val db = RihlamDatabase.get(applicationContext)
        val planPrefs = PlanPreferences.get(applicationContext)
        // Fast startup read — DataStore first() resolves in <50ms for two strings.
        val planConfig = runBlocking { planPrefs.planFlow.first() }

        val todayFactory = viewModelFactory {
            initializer { TodayViewModel(db.dayDao()) }
        }
        val weekFactory = viewModelFactory {
            initializer { WeekViewModel(db.goalDao(), db.weekGoalDao(), planConfig) }
        }
        val goalFactory = viewModelFactory {
            initializer { GoalViewModel(db.goalDao(), planPrefs, planConfig) }
        }
        val progressFactory = viewModelFactory {
            initializer { ProgressViewModel(db.dayDao(), planConfig) }
        }
        val todayVm: TodayViewModel by viewModels { todayFactory }
        val weekVm: WeekViewModel by viewModels { weekFactory }
        val goalVm: GoalViewModel by viewModels { goalFactory }
        val progressVm: ProgressViewModel by viewModels { progressFactory }

        splashScreen.setKeepOnScreenCondition {
            todayVm.uiState.value.isLoading
        }

        enableEdgeToEdge()
        setContent {
            RihlamTheme {
                RihlamNav(
                    todayViewModel = todayVm,
                    weekViewModel = weekVm,
                    goalViewModel = goalVm,
                    progressViewModel = progressVm,
                    onPlanChanged = ::restartApp,
                )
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

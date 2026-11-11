package com.fuad.rihlam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fuad.rihlam.data.local.RihlamDatabase
import com.fuad.rihlam.domain.PlanConfig
import com.fuad.rihlam.navigation.RihlamNav
import com.fuad.rihlam.ui.goal.GoalViewModel
import com.fuad.rihlam.ui.progress.ProgressViewModel
import com.fuad.rihlam.ui.theme.RihlamTheme
import com.fuad.rihlam.ui.today.TodayScreen
import com.fuad.rihlam.ui.today.TodayViewModel
import com.fuad.rihlam.ui.week.WeekViewModel
import kotlinx.datetime.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val db = RihlamDatabase.get(applicationContext)
        val planConfig = PlanConfig(
            startDate = LocalDate(2026, 10, 25),
            endDate = LocalDate(2027, 1, 22),
        )

        val todayFactory = viewModelFactory {
            initializer { TodayViewModel(db.dayDao()) }
        }
        val weekFactory = viewModelFactory {
            initializer { WeekViewModel(db.goalDao(), db.weekGoalDao(), planConfig) }
        }

        val goalFactory = viewModelFactory {
            initializer { GoalViewModel(db.goalDao(), planConfig) }
        }
        val goalVm: GoalViewModel by viewModels { goalFactory }

        val todayVm: TodayViewModel by viewModels { todayFactory }

        val weekVm: WeekViewModel by viewModels { weekFactory }

        val progressFactory = viewModelFactory {
            initializer { ProgressViewModel(db.dayDao(), planConfig) }
        }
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
                )
            }
        }
    }
}

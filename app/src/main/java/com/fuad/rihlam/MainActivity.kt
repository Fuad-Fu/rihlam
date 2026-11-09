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
import com.fuad.rihlam.navigation.RihlamNav
import com.fuad.rihlam.ui.theme.RihlamTheme
import com.fuad.rihlam.ui.today.TodayScreen
import com.fuad.rihlam.ui.today.TodayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val dao = RihlamDatabase.get(applicationContext).dayDao()
        val factory = viewModelFactory {
            initializer { TodayViewModel(dao) }
        }
        val todayVm: TodayViewModel by viewModels { factory }

        splashScreen.setKeepOnScreenCondition {
            todayVm.uiState.value.isLoading
        }

        enableEdgeToEdge()
        setContent {
            RihlamTheme {
                RihlamNav(todayViewModel = todayVm)
            }
        }
    }
}

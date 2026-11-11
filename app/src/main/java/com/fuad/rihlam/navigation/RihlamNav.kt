package com.fuad.rihlam.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.fuad.rihlam.ui.components.doodleBackground
import com.fuad.rihlam.ui.goal.GoalScreen
import com.fuad.rihlam.ui.goal.GoalViewModel
import com.fuad.rihlam.ui.progress.ProgressScreen
import com.fuad.rihlam.ui.progress.ProgressViewModel
import com.fuad.rihlam.ui.theme.RihlamSpacing
import com.fuad.rihlam.ui.today.TodayScreen
import com.fuad.rihlam.ui.today.TodayViewModel
import com.fuad.rihlam.ui.week.WeekScreen
import com.fuad.rihlam.ui.week.WeekViewModel
import com.composables.icons.lucide.R as LucidR

enum class Tab(
    val label: String,
    val startRoute: NavKey,
    val iconRes: Int,
) {
    Today("Today", TodayRoute, LucidR.drawable.lucide_ic_circle_check),
    Week("Week", WeekRoute, LucidR.drawable.lucide_ic_calendar),

    Goal("Goal", GoalRoute, LucidR.drawable.lucide_ic_target),

    Progress("Progress", ProgressRoute, LucidR.drawable.lucide_ic_trending_up),
}

@Composable
fun RihlamNav(
    todayViewModel: TodayViewModel,
    weekViewModel: WeekViewModel,
    goalViewModel: GoalViewModel,
    progressViewModel: ProgressViewModel,
    onPlanChanged: () -> Unit,
    modifier: Modifier = Modifier,
){
    var selectedTabName by rememberSaveable { mutableStateOf(Tab.Today.name) }
    val selectedTab = Tab.entries.first { it.name == selectedTabName }

    val todayBackStack = rememberNavBackStack(TodayRoute)
    val weekBackStack = rememberNavBackStack(WeekRoute)
    val goalBackStack = rememberNavBackStack(GoalRoute)
    val progressBackStack = rememberNavBackStack(ProgressRoute)

    val currentBackStack = when (selectedTab) {
        Tab.Today -> todayBackStack
        Tab.Week -> weekBackStack
        Tab.Goal -> goalBackStack
        Tab.Progress -> progressBackStack
    }

    val dark = isSystemInDarkTheme()
    val bg = MaterialTheme.colorScheme.background

    Scaffold(
        modifier = modifier
            .background(bg)
            .doodleBackground(
                neutral = MaterialTheme.colorScheme.onBackground,
                accent = MaterialTheme.colorScheme.primary,
                fade = bg,
                neutralAlpha = if (dark) 0.13f else 0.11f,
                accentAlpha = if (dark) 0.24f else 0.30f,
            ),
        containerColor = Color.Transparent, // so the doodles show through
        bottomBar = {
            RihlamBottomBar(
                tabs = Tab.entries,
                selected = selectedTab,
                onSelect = { tab ->
                    if (tab == selectedTab) {
                        while (currentBackStack.size > 1) currentBackStack.removeLastOrNull()
                    } else {
                        selectedTabName = tab.name
                    }
                },
            )
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = currentBackStack,
            onBack = {
                if (currentBackStack.size > 1) {
                    currentBackStack.removeLastOrNull()
                }
            },
            modifier = Modifier.padding(innerPadding).padding(top = RihlamSpacing.lg),
            entryProvider = entryProvider {
                entry<TodayRoute> { TodayScreen(viewModel = todayViewModel) }
                entry<WeekRoute> {  WeekScreen(
                    viewModel = weekViewModel,
                    onNavigateToGoal = { selectedTabName = Tab.Goal.name },
                ) }
                entry<GoalRoute> {
                    GoalScreen(
                        viewModel = goalViewModel,
                        onPlanChanged = onPlanChanged,
                    )
                }
                entry<ProgressRoute> { ProgressScreen(viewModel = progressViewModel) }
            }
        )
    }
}

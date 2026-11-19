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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.fill.CalendarBlank
import com.adamglin.phosphoricons.fill.CheckCircle
import com.adamglin.phosphoricons.fill.Target
import com.adamglin.phosphoricons.fill.TrendUp
import com.adamglin.phosphoricons.regular.CalendarBlank
import com.adamglin.phosphoricons.regular.CheckCircle
import com.adamglin.phosphoricons.regular.Target
import com.adamglin.phosphoricons.regular.TrendUp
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
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Today("Today", TodayRoute, PhosphorIcons.Regular.CheckCircle, PhosphorIcons.Fill.CheckCircle),
    Week("Week", WeekRoute, PhosphorIcons.Regular.CalendarBlank, PhosphorIcons.Fill.CalendarBlank),

    Goal("Goal", GoalRoute, PhosphorIcons.Regular.Target, PhosphorIcons.Fill.Target),
    Progress("Progress", ProgressRoute, PhosphorIcons.Regular.TrendUp, PhosphorIcons.Fill.TrendUp),
}

@Composable
fun RihlamNav(
    todayViewModel: TodayViewModel,
    weekViewModel: WeekViewModel,
    goalViewModel: GoalViewModel,
    progressViewModel: ProgressViewModel,
    onPlanChanged: () -> Unit,
    onBeginNewJourney: () -> Unit,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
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
            modifier = Modifier.padding(innerPadding).padding(top = 14.dp),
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
                entry<ProgressRoute> {
                    ProgressScreen(
                        viewModel = progressViewModel,
                        onBeginNewJourney = onBeginNewJourney,
                        isDark = isDark,
                        onToggleTheme = onToggleTheme,
                    )
                }
            }
        )
    }
}

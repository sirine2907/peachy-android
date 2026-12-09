package com.sirine.peachy.core.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.presentation.day.DayScreen
import com.sirine.peachy.presentation.history.HistoryScreen
import com.sirine.peachy.presentation.meal.MealEditorScreen
import com.sirine.peachy.presentation.settings.SettingsScreen
import java.time.LocalDate

@Composable
fun PeachyNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    // The bottom bar only shows on the tabs themselves, not on screens opened on top of them.
    val currentTab = TopLevelDestination.entries.firstOrNull { currentDestination.isOn(it) }
    val showBottomBar = currentTab != null

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                PeachyBottomBar(
                    currentTab = currentTab,
                    onTabClick = { tab -> navController.navigateToTab(tab) },
                )
            }
        },
        // Each screen draws its own status bar padding; this Scaffold only makes room for the bar.
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TodayRoute,
            modifier = Modifier
                .padding(innerPadding)
                .then(if (showBottomBar) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier),
        ) {
            composable<TodayRoute> {
                DayScreen(
                    onAddMeal = { date -> navController.navigate(date.toMealEditorRoute()) },
                    onEditMeal = { meal -> navController.navigate(meal.date.toMealEditorRoute(meal.id)) },
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                )
            }
            composable<HistoryRoute> {
                HistoryScreen(onOpenDay = { date -> navController.navigate(DayRoute(date.toEpochDay())) })
            }
            composable<DayRoute> {
                DayScreen(
                    onAddMeal = { date -> navController.navigate(date.toMealEditorRoute()) },
                    onEditMeal = { meal -> navController.navigate(meal.date.toMealEditorRoute(meal.id)) },
                    onBack = { navController.navigateUp() },
                )
            }
            composable<MealEditorRoute> {
                MealEditorScreen(onClose = { navController.navigateUp() })
            }
            composable<SettingsRoute> {
                SettingsScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}

@Composable
private fun PeachyBottomBar(currentTab: TopLevelDestination?, onTabClick: (TopLevelDestination) -> Unit) {
    val colors = PeachyTheme.colors
    NavigationBar(containerColor = colors.page, tonalElevation = 0.dp) {
        TopLevelDestination.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.ink,
                    selectedTextColor = colors.ink,
                    indicatorColor = colors.tilePeach,
                    unselectedIconColor = colors.inkMuted,
                    unselectedTextColor = colors.inkMuted,
                ),
            )
        }
    }
}

private fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.route::class) } == true

/**
 * Switching tabs the standard way: keep only one copy of each tab on the back stack
 * and remember each tab's scroll position (saveState / restoreState).
 */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun LocalDate.toMealEditorRoute(mealId: Long = 0L) = MealEditorRoute(epochDay = toEpochDay(), mealId = mealId)

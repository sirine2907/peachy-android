package com.sirine.peachy.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sirine.peachy.presentation.day.DayScreen
import com.sirine.peachy.presentation.meal.MealEditorScreen
import com.sirine.peachy.presentation.settings.SettingsScreen

@Composable
fun PeachyNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = TodayRoute) {
        composable<TodayRoute> {
            DayScreen(
                onAddMeal = { date -> navController.navigate(MealEditorRoute(epochDay = date.toEpochDay())) },
                onEditMeal = { meal ->
                    navController.navigate(MealEditorRoute(epochDay = meal.date.toEpochDay(), mealId = meal.id))
                },
                onOpenSettings = { navController.navigate(SettingsRoute) },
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

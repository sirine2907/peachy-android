package com.sirine.peachy.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sirine.peachy.presentation.today.TodayScreen

@Composable
fun PeachyNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = TodayRoute) {
        composable<TodayRoute> {
            TodayScreen()
        }
    }
}

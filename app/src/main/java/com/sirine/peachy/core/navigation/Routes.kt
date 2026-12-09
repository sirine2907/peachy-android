package com.sirine.peachy.core.navigation

import kotlinx.serialization.Serializable

// Type-safe routes: each destination is a @Serializable class, its properties are the arguments.
// Close to go_router's typed routes, but the compiler checks the arguments for you.
// A ViewModel reads them back from SavedStateHandle under the property name ("epochDay", "mealId").

@Serializable
data object TodayRoute

/** [mealId] 0 means "new meal"; [epochDay] is the day the meal is logged for. */
@Serializable
data class MealEditorRoute(val epochDay: Long, val mealId: Long = 0L)

@Serializable
data object SettingsRoute

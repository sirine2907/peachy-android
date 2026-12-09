package com.sirine.peachy.core.navigation

import kotlinx.serialization.Serializable

// Type-safe routes: each destination is a @Serializable class, its properties are the arguments.
// Close to go_router's typed routes, but the compiler checks the arguments for you.
// A ViewModel reads them back from SavedStateHandle under the property name ("epochDay", "mealId").

// Tabs of the bottom bar.

@Serializable
data object TodayRoute

@Serializable
data object HistoryRoute

@Serializable
data object WorkoutRoute

// Screens opened on top of a tab.

/** A past day, opened from History. */
@Serializable
data class DayRoute(val epochDay: Long)

/** [mealId] 0 means "new meal"; [epochDay] is the day the meal is logged for. */
@Serializable
data class MealEditorRoute(val epochDay: Long, val mealId: Long = 0L)

@Serializable
data object SettingsRoute

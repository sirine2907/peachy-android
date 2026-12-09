package com.sirine.peachy.core.navigation

import kotlinx.serialization.Serializable

// Type-safe routes: each destination is a @Serializable class, its properties are the arguments.
// Close to go_router's typed routes, but the compiler checks the arguments for you.

@Serializable
data object TodayRoute

package com.sirine.peachy.core.navigation

import androidx.annotation.DrawableRes
import com.sirine.peachy.R

/** The tabs of the bottom navigation bar. */
enum class TopLevelDestination(
    val route: Any,
    val label: String,
    @param:DrawableRes val icon: Int,
) {
    Today(TodayRoute, "Today", R.drawable.ic_nav_today),
    History(HistoryRoute, "History", R.drawable.ic_nav_history),
}

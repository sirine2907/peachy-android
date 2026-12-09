package com.sirine.peachy.domain.model

data class UserSettings(
    val targets: Macros = DefaultTargets,
    /** Show a gap alert after this many hours without a meal. */
    val gapAlertHours: Int = DEFAULT_GAP_ALERT_HOURS,
) {
    companion object {
        /** A gentle surplus for gaining weight. Editable in Settings. */
        val DefaultTargets = Macros(kcal = 2800, proteinG = 120.0, carbsG = 360.0, fatG = 95.0)
        const val DEFAULT_GAP_ALERT_HOURS = 4
    }
}

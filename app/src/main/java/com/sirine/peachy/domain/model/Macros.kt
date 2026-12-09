package com.sirine.peachy.domain.model

/** Energy plus the three macros. Used for what was eaten and for the daily targets. */
data class Macros(
    val kcal: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
) {
    operator fun plus(other: Macros) = Macros(
        kcal = kcal + other.kcal,
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        fatG = fatG + other.fatG,
    )

    /** What is still missing to reach [target]. Never negative: going over just counts as done. */
    fun remainingTo(target: Macros) = Macros(
        kcal = (target.kcal - kcal).coerceAtLeast(0),
        proteinG = (target.proteinG - proteinG).coerceAtLeast(0.0),
        carbsG = (target.carbsG - carbsG).coerceAtLeast(0.0),
        fatG = (target.fatG - fatG).coerceAtLeast(0.0),
    )

    companion object {
        val Zero = Macros()
    }
}

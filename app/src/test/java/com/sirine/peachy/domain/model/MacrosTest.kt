package com.sirine.peachy.domain.model

import com.sirine.peachy.testutil.meal
import org.junit.Assert.assertEquals
import org.junit.Test

class MacrosTest {

    @Test
    fun `plus adds every field`() {
        val sum = Macros(500, 20.0, 60.0, 10.0) + Macros(300, 10.5, 40.0, 5.0)

        assertEquals(Macros(800, 30.5, 100.0, 15.0), sum)
    }

    @Test
    fun `remainingTo is what is still missing`() {
        val eaten = Macros(2000, 100.0, 300.0, 50.0)
        val target = Macros(2800, 120.0, 360.0, 95.0)

        assertEquals(Macros(800, 20.0, 60.0, 45.0), eaten.remainingTo(target))
    }

    @Test
    fun `remainingTo never goes below zero when a target is passed`() {
        val eaten = Macros(3000, 150.0, 100.0, 120.0)
        val target = Macros(2800, 120.0, 360.0, 95.0)

        assertEquals(Macros(0, 0.0, 260.0, 0.0), eaten.remainingTo(target))
    }

    @Test
    fun `totalMacros sums a list of meals`() {
        val meals = listOf(meal(kcal = 650), meal(kcal = 820, protein = 48.0, carbs = 105.0, fat = 20.0))

        assertEquals(Macros(1470, 73.0, 195.0, 38.0), meals.totalMacros())
    }

    @Test
    fun `day overview knows when the kcal target is reached`() {
        val targets = Macros(1000, 50.0, 100.0, 30.0)

        assertEquals(false, DayOverview(meals = listOf(meal(kcal = 999)), date = meal().date, targets = targets).targetReached)
        assertEquals(true, DayOverview(meals = listOf(meal(kcal = 1000)), date = meal().date, targets = targets).targetReached)
    }
}

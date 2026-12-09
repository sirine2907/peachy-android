package com.sirine.peachy.domain.usecase.meal

import com.sirine.peachy.domain.repository.MealRepository
import com.sirine.peachy.testutil.meal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveMealUseCaseTest {

    private val repository = mockk<MealRepository>()
    private val saveMeal = SaveMealUseCase(repository)

    @Test
    fun `saves a valid meal with a trimmed name`() = runTest {
        coEvery { repository.saveMeal(any()) } returns 7L

        val result = saveMeal(meal(name = "  Oats bowl  "))

        assertEquals(SaveMealResult.Saved(7L), result)
        coVerify { repository.saveMeal(meal(name = "Oats bowl")) }
    }

    @Test
    fun `rejects a blank name without saving`() = runTest {
        val result = saveMeal(meal(name = "   "))

        assertEquals(SaveMealResult.Invalid(MealError.BlankName), result)
        coVerify(exactly = 0) { repository.saveMeal(any()) }
    }

    @Test
    fun `rejects zero or absurd kcal`() = runTest {
        assertEquals(SaveMealResult.Invalid(MealError.KcalOutOfRange), saveMeal(meal(kcal = 0)))
        assertEquals(SaveMealResult.Invalid(MealError.KcalOutOfRange), saveMeal(meal(kcal = 9000)))
    }

    @Test
    fun `rejects negative macros`() = runTest {
        val result = saveMeal(meal(fat = -1.0))

        assertEquals(SaveMealResult.Invalid(MealError.MacroOutOfRange), result)
    }
}

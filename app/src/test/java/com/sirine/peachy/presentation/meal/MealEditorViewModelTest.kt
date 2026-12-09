package com.sirine.peachy.presentation.meal

import androidx.lifecycle.SavedStateHandle
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.parser.MealTextParser
import com.sirine.peachy.domain.usecase.meal.DeleteMealUseCase
import com.sirine.peachy.domain.usecase.meal.GetMealUseCase
import com.sirine.peachy.domain.usecase.meal.SaveMealResult
import com.sirine.peachy.domain.usecase.meal.SaveMealUseCase
import com.sirine.peachy.testutil.FIXED_CLOCK
import com.sirine.peachy.testutil.MainDispatcherRule
import com.sirine.peachy.testutil.TODAY
import com.sirine.peachy.testutil.meal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalTime

class MealEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getMeal = mockk<GetMealUseCase>()
    private val saveMeal = mockk<SaveMealUseCase>()
    private val deleteMeal = mockk<DeleteMealUseCase>(relaxed = true)

    private fun viewModel(mealId: Long = 0L) = MealEditorViewModel(
        savedStateHandle = SavedStateHandle(mapOf("epochDay" to TODAY.toEpochDay(), "mealId" to mealId)),
        getMeal = getMeal,
        saveMeal = saveMeal,
        deleteMeal = deleteMeal,
        parser = MealTextParser(),
        clock = FIXED_CLOCK,
    )

    @Test
    fun `a new meal starts empty at the current time`() {
        val state = viewModel().uiState.value

        assertFalse(state.isEditing)
        assertEquals("", state.name)
        assertEquals(LocalTime.of(12, 30), state.time)
    }

    @Test
    fun `missing name and kcal are flagged and nothing is saved`() = runTest {
        val viewModel = viewModel()

        viewModel.save()

        assertEquals(setOf(MealField.Name, MealField.Kcal), viewModel.uiState.value.errors)
        coVerify(exactly = 0) { saveMeal(any()) }
    }

    @Test
    fun `typing in a field clears its error`() {
        val viewModel = viewModel()
        viewModel.save()

        viewModel.onFieldChange(MealField.Kcal, "650")

        assertEquals(setOf(MealField.Name), viewModel.uiState.value.errors)
    }

    @Test
    fun `a valid form is saved and the screen finishes`() = runTest {
        val saved = slot<com.sirine.peachy.domain.model.Meal>()
        coEvery { saveMeal(capture(saved)) } returns SaveMealResult.Saved(1L)
        val viewModel = viewModel()

        viewModel.onFieldChange(MealField.Name, "Oats bowl")
        viewModel.onFieldChange(MealField.Kcal, "650")
        viewModel.onFieldChange(MealField.Protein, "25")
        viewModel.onFieldChange(MealField.Carbs, "90")
        viewModel.onFieldChange(MealField.Fat, "12,5")
        viewModel.save()

        assertTrue(viewModel.uiState.value.isFinished)
        assertEquals(Macros(650, 25.0, 90.0, 12.5), saved.captured.macros)
        assertEquals(TODAY, saved.captured.date)
    }

    @Test
    fun `editing loads the existing meal into the form`() = runTest {
        coEvery { getMeal(5L) } returns meal(id = 5, name = "Shake", kcal = 370, fat = 23.0)

        val state = viewModel(mealId = 5L).uiState.value

        assertTrue(state.isEditing)
        assertEquals("Shake", state.name)
        assertEquals("370", state.kcal)
        assertEquals("23", state.fat)
    }

    @Test
    fun `reading a pasted estimate fills the form for review`() {
        val viewModel = viewModel()
        viewModel.onModeChange(EditorMode.Paste)

        viewModel.onPasteTextChange("Oats bowl: 650 kcal, 25g protein, 90g carbs, 18g fat")
        viewModel.readPastedText()

        val state = viewModel.uiState.value
        assertEquals(EditorMode.Type, state.mode)
        assertEquals(PasteResult.Filled, state.pasteResult)
        assertEquals("Oats bowl", state.name)
        assertEquals("650", state.kcal)
        assertEquals("18", state.fat)
        coVerify(exactly = 0) { saveMeal(any()) }
    }

    @Test
    fun `pasting text without numbers says so and keeps the paste view`() {
        val viewModel = viewModel()
        viewModel.onModeChange(EditorMode.Paste)

        viewModel.onPasteTextChange("a really nice lunch")
        viewModel.readPastedText()

        assertEquals(EditorMode.Paste, viewModel.uiState.value.mode)
        assertEquals(PasteResult.NothingFound, viewModel.uiState.value.pasteResult)
    }

    @Test
    fun `deleting removes the meal and finishes`() = runTest {
        coEvery { getMeal(5L) } returns meal(id = 5)
        val viewModel = viewModel(mealId = 5L)

        viewModel.delete()

        coVerify { deleteMeal(5L) }
        assertTrue(viewModel.uiState.value.isFinished)
    }
}

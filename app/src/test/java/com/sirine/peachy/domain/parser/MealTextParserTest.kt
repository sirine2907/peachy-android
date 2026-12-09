package com.sirine.peachy.domain.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MealTextParserTest {

    private val parser = MealTextParser()

    @Test
    fun `reads the one-line format`() {
        val parsed = parser.parse("Oats bowl: 650 kcal, 25g protein, 90g carbs, 18g fat")

        assertEquals(ParsedMeal("Oats bowl", 650, 25.0, 90.0, 18.0), parsed)
    }

    @Test
    fun `reads one value per line with a title line`() {
        val text = """
            Chicken wrap (estimate)
            Calories: 540
            Protein: 32 g
            Carbohydrates: 45 g
            Fats: 22 g
        """.trimIndent()

        assertEquals(ParsedMeal("Chicken wrap", 540, 32.0, 45.0, 22.0), parser.parse(text))
    }

    @Test
    fun `reads P C F shorthand separated by pipes`() {
        val parsed = parser.parse("Banana shake — 600 kcal | P 30g | C 60g | F 25g")

        assertEquals(ParsedMeal("Banana shake", 600, 30.0, 60.0, 25.0), parsed)
    }

    @Test
    fun `a range counts as its middle`() {
        val parsed = parser.parse("Pasta: 600–700 kcal, 20-30 g protein, 90 to 100g carbs, 15g fat")

        assertEquals(650, parsed.kcal)
        assertEquals(25.0, parsed.proteinG!!, 0.0)
        assertEquals(95.0, parsed.carbsG!!, 0.0)
    }

    @Test
    fun `understands decimal commas and thousands separators`() {
        val parsed = parser.parse("Big lunch: 1,250 kcal, 12,5 g fat, 40.5g protein")

        assertEquals(1250, parsed.kcal)
        assertEquals(12.5, parsed.fatG!!, 0.0)
        assertEquals(40.5, parsed.proteinG!!, 0.0)
    }

    @Test
    fun `prefers the total line over the ingredient breakdown`() {
        val text = """
            **Oats bowl estimate:**
            - Oats (80 g): 300 kcal, 10g protein, 54g carbs, 5g fat
            - Banana: 105 kcal, 1g protein, 27g carbs, 0g fat
            - Peanut butter (1 tbsp): 95 kcal, 4g protein, 3g carbs, 8g fat

            **Total: ~650 kcal, 25g protein, 90g carbs, 18g fat**
        """.trimIndent()

        assertEquals(ParsedMeal("Oats bowl", 650, 25.0, 90.0, 18.0), parser.parse(text))
    }

    @Test
    fun `reads a label written before the colon`() {
        val parsed = parser.parse("Calories (kcal): 480\nProtein (g): 20")

        assertEquals(480, parsed.kcal)
        assertEquals(20.0, parsed.proteinG!!, 0.0)
        assertNull(parsed.name)
    }

    @Test
    fun `keeps numbers that are part of the name`() {
        val parsed = parser.parse("2 eggs on toast: 350 kcal, 18g protein")

        assertEquals("2 eggs on toast", parsed.name)
        assertEquals(350, parsed.kcal)
    }

    @Test
    fun `missing values stay null`() {
        val parsed = parser.parse("Rice bowl: 700 kcal, 20g protein")

        assertEquals(700, parsed.kcal)
        assertNull(parsed.carbsG)
        assertNull(parsed.fatG)
    }

    @Test
    fun `text without numbers finds nothing`() {
        val parsed = parser.parse("I had a really nice lunch today")

        assertFalse(parsed.foundAnything)
    }

    @Test
    fun `blank text finds nothing`() {
        assertEquals(ParsedMeal(), parser.parse("   \n  "))
    }
}

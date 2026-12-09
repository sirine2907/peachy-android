package com.sirine.peachy.domain.parser

import javax.inject.Inject
import kotlin.math.roundToInt

/** What could be read from a pasted text. Anything not found stays null. */
data class ParsedMeal(
    val name: String? = null,
    val kcal: Int? = null,
    val proteinG: Double? = null,
    val carbsG: Double? = null,
    val fatG: Double? = null,
) {
    val foundAnything: Boolean
        get() = kcal != null || proteinG != null || carbsG != null || fatG != null
}

/**
 * Reads the numbers out of a meal estimate pasted from a chat, a note or a label, e.g.
 *
 *   Oats bowl: 650 kcal, 25g protein, 90g carbs, 18g fat
 *   Chicken wrap ⏎ Calories: 540 ⏎ Protein: 32 g ⏎ Carbs: 45 g ⏎ Fat: 22 g
 *   Shake — 600–700 kcal | P 30g | C 60g | F 25g
 *
 * How it works:
 * 1. Clean up markdown (**bold**), "~" and thousands separators ("1,250").
 * 2. If there is a "Total" line, ignore the per-ingredient lines above it.
 * 3. Cut the text into small segments (lines, commas, pipes, bullets), so each segment
 *    usually holds one number and one word like "protein".
 * 4. In each segment look for "25g protein" (number first) or "protein: 25" (word first).
 *    A range like "600–700" counts as its middle, 650.
 */
class MealTextParser @Inject constructor() {

    fun parse(text: String): ParsedMeal {
        val lines = clean(text).lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return ParsedMeal()

        val segments = linesFromTotal(lines)
            .flatMap { it.split(SEGMENT_SEPARATOR) }
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return ParsedMeal(
            name = findName(lines),
            kcal = findValue(segments, Nutrient.Kcal)?.roundToInt(),
            proteinG = findValue(segments, Nutrient.Protein)?.roundToOneDecimal(),
            carbsG = findValue(segments, Nutrient.Carbs)?.roundToOneDecimal(),
            fatG = findValue(segments, Nutrient.Fat)?.roundToOneDecimal(),
        )
    }

    private fun clean(text: String): String = text
        .replace(' ', ' ')
        .replace(MARKDOWN, "")
        .replace(APPROXIMATELY, "")
        .replace(THOUSANDS_SEPARATOR, "$1$2")

    /** "Total: 650 kcal..." wins over the ingredient breakdown written above it. */
    private fun linesFromTotal(lines: List<String>): List<String> {
        val totalIndex = lines.indexOfFirst { TOTAL.containsMatchIn(it) }
        return if (totalIndex >= 0) lines.drop(totalIndex) else lines
    }

    private fun findValue(segments: List<String>, nutrient: Nutrient): Double? {
        for (segment in segments) {
            val match = nutrient.numberFirst.find(segment) ?: nutrient.wordFirst.find(segment) ?: continue
            return readNumber(match)
        }
        return null
    }

    /** Group 1 is the number; group 2 is set when it was a range ("20-30"). */
    private fun readNumber(match: MatchResult): Double {
        val first = match.groupValues[1].toDecimal()
        val second = match.groupValues[2].takeIf { it.isNotEmpty() }?.toDecimal()
        return if (second != null) (first + second) / 2 else first
    }

    private fun findName(lines: List<String>): String? {
        val firstLine = lines.first().replace(BULLET, "")
        val beforeColon = firstLine.substringBefore(':', missingDelimiterValue = "")
        val candidate = when {
            beforeColon.isNotBlank() -> beforeColon
            firstLine.none { it.isDigit() } -> firstLine
            else -> firstLine.split(NAME_SEPARATOR).first()
        }
        val name = candidate
            .replace(NAME_NOISE, "")
            .replace(EMPTY_PARENTHESES, "")
            .trim(' ', '-', '–', '—', ':', '|')
            .take(MAX_NAME_LENGTH)
            .trim()

        val looksLikeNumbers = Nutrient.entries.any { it.numberFirst.containsMatchIn(name) || it.wordFirst.containsMatchIn(name) }
        val isJustALabel = LABEL_ONLY.matches(name)
        return name.takeIf { it.isNotEmpty() && !looksLikeNumbers && !isJustALabel }
    }

    private enum class Nutrient(numberFirst: String, wordFirst: String) {
        Kcal(
            numberFirst = """$NUMBER\s*(?:kcal|kilocalories|calories|calorie|cals?)\b""",
            wordFirst = """\b(?:calories|calorie|energy|kcal|cals?)\b$LABEL_GAP$NUMBER""",
        ),
        Protein(
            numberFirst = """$NUMBER\s*$GRAMS(?:of\s+)?(?:proteins?|prot)\b""",
            wordFirst = """\b(?:proteins?|prot|p)\b$LABEL_GAP$NUMBER""",
        ),
        Carbs(
            numberFirst = """$NUMBER\s*$GRAMS(?:of\s+)?(?:carbohydrates?|carbs?)\b""",
            wordFirst = """\b(?:carbohydrates?|carbs?|c)\b$LABEL_GAP$NUMBER""",
        ),
        Fat(
            numberFirst = """$NUMBER\s*$GRAMS(?:of\s+)?(?:fats?|lipids?)\b""",
            wordFirst = """\b(?:fats?|lipids?|f)\b$LABEL_GAP$NUMBER""",
        ),
        ;

        val numberFirst = Regex(numberFirst, RegexOption.IGNORE_CASE)
        val wordFirst = Regex(wordFirst, RegexOption.IGNORE_CASE)
    }

    private companion object {
        /** A number, optionally a range: "25", "12.5", "12,5", "600-700", "20 to 30". */
        const val NUMBER = """(\d+(?:[.,]\d+)?)(?:\s*(?:-|–|—|to)\s*(\d+(?:[.,]\d+)?))?"""
        const val GRAMS = """(?:g|grams?|gr)?\s*"""
        /** Between a label and its number: an optional "(kcal)" and an optional ":" or "=". */
        const val LABEL_GAP = """(?:\s*\([^)]*\))?\s*[:=]?\s*"""
        const val MAX_NAME_LENGTH = 60

        val MARKDOWN = Regex("""[*_`#]+""")
        val APPROXIMATELY = Regex("""~|≈|\b(?:about|approx\.?|approximately|around|roughly)\s+""", RegexOption.IGNORE_CASE)
        val THOUSANDS_SEPARATOR = Regex("""(\d),(\d{3})(?!\d)""")
        val TOTAL = Regex("""\btotals?\b""", RegexOption.IGNORE_CASE)

        /** Commas split segments, except a comma inside a number ("12,5"). */
        val SEGMENT_SEPARATOR = Regex(""",(?!\d)|;|\||•|·|\n""")
        val BULLET = Regex("""^\s*(?:[-–•·]|\d+[.)])\s+""")
        val NAME_SEPARATOR = Regex("""\s+[-–—|]\s+|\(|\d""")
        val NAME_NOISE = Regex("""\b(?:estimated?|estimates|approx(?:imately)?|nutrition(?:al)?|macros|breakdown|info)\b""", RegexOption.IGNORE_CASE)
        val EMPTY_PARENTHESES = Regex("""\(\s*\)""")
        val LABEL_ONLY = Regex("""(?i)(?:totals?|calories|energy|kcal|proteins?|carbs?|carbohydrates?|fats?|meal|food)(?:\s*\([^)]*\))?""")
    }
}

private fun String.toDecimal(): Double = replace(',', '.').toDouble()

private fun Double.roundToOneDecimal(): Double = (this * 10).roundToInt() / 10.0

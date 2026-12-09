package com.sirine.peachy.core.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToLong

private val shortTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
private val dayMonthFormatter = DateTimeFormatter.ofPattern("d MMMM")
private val dayMonthYearFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")
private val shortDateFormatter = DateTimeFormatter.ofPattern("EEE d MMM")
private val weekdayFormatter = DateTimeFormatter.ofPattern("EEEE")

/** 2800 -> "2,800" (or "2 800", depending on the phone's language). */
fun Int.formatKcal(): String = NumberFormat.getIntegerInstance().format(this)

/** 25.0 -> "25", 12.46 -> "12.5". Rounds first, so 0.1 + 0.2 doesn't show as 0.30000000000000004. */
fun Double.formatGrams(): String {
    val rounded = (this * 10).roundToLong() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else String.format(Locale.getDefault(), "%.1f", rounded)
}

fun LocalTime.formatShort(): String = format(shortTimeFormatter)

fun LocalDate.formatDayMonth(): String = format(dayMonthFormatter)

fun LocalDate.formatDayMonthYear(): String = format(dayMonthYearFormatter)

fun LocalDate.formatShort(): String = format(shortDateFormatter)

fun LocalDate.formatWeekday(): String = format(weekdayFormatter)

/** 4h 10m, 4h, 45m. */
fun java.time.Duration.formatHoursMinutes(): String {
    val hours = toHours()
    val minutes = toMinutes() % 60
    return when {
        hours == 0L -> "${minutes}m"
        minutes == 0L -> "${hours}h"
        else -> "${hours}h ${minutes}m"
    }
}

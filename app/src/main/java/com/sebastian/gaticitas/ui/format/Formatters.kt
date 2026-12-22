package com.sebastian.gaticitas.ui.format

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

private val NBSP = 0xA0.toChar()
private val SPANISH = Locale.forLanguageTag("es")

/** Clock digits and day period, e.g. "2:30" and "p. m.". Spaces never break. */
data class TimeParts(
    val digits: String,
    val period: String,
) {
    val full: String get() = "$digits$NBSP$period"
}

fun timeParts(time: LocalTime): TimeParts {
    val hour12 = if (time.hour % 12 == 0) 12 else time.hour % 12
    val period = if (time.hour < 12) "a.${NBSP}m." else "p.${NBSP}m."
    return TimeParts(digits = "%d:%02d".format(hour12, time.minute), period = period)
}

fun formatTime(time: LocalTime): String = timeParts(time).full

fun formatDuration(minutes: Int): String =
    when {
        minutes < 60 -> "$minutes min"
        minutes == 60 -> "1 hora"
        minutes % 60 == 0 -> "${minutes / 60} horas"
        else -> "${minutes / 60} h ${minutes % 60} min"
    }

fun formatServiceAndDuration(
    service: String,
    minutes: Int,
): String = "${service.replaceFirstChar { it.uppercase(SPANISH) }}, ${formatDuration(minutes)}"

private fun weekdayAndDay(date: LocalDate): String = "${date.dayOfWeek.getDisplayName(TextStyle.FULL, SPANISH)} ${date.dayOfMonth}"

private fun longDate(date: LocalDate): String = "${weekdayAndDay(date)} de ${date.month.getDisplayName(TextStyle.FULL, SPANISH)}"

fun formatDayTitle(
    date: LocalDate,
    today: LocalDate,
): String =
    when (date) {
        today -> "Hoy, ${weekdayAndDay(date)}"
        today.plusDays(1) -> "Mañana, ${weekdayAndDay(date)}"
        today.minusDays(1) -> "Ayer, ${weekdayAndDay(date)}"
        else -> longDate(date).replaceFirstChar { it.uppercase(SPANISH) }
    }

private fun dayLabel(
    date: LocalDate,
    today: LocalDate,
): String =
    when (date) {
        today -> "Hoy"
        today.plusDays(1) -> "Mañana"
        today.minusDays(1) -> "Ayer"
        else -> weekdayAndDay(date).replaceFirstChar { it.uppercase(SPANISH) }
    }

/** "sáb. 26" style label for a chip: weekday and day number. */
fun formatShortDate(date: LocalDate): String = weekdayAndDay(date).replaceFirstChar { it.uppercase(SPANISH) }

/** "de 2:30 a 3:30 p. m." — the period is written once when both ends share it. */
fun formatTimeRange(
    start: LocalTime,
    end: LocalTime,
): String {
    val from = timeParts(start)
    val to = timeParts(end)
    return if (from.period == to.period) "de ${from.digits} a ${to.full}" else "de ${from.full} a ${to.full}"
}

fun formatWhenRange(
    date: LocalDate,
    start: LocalTime,
    end: LocalTime,
    today: LocalDate,
): String = "${dayLabel(date, today)}, ${formatTimeRange(start, end)}"

/** Spanish says "a la 1:00" but "a las 2:00". */
fun formatDayAndTime(
    date: LocalDate,
    time: LocalTime,
    today: LocalDate,
): String {
    val day =
        when (date) {
            today -> "Hoy"
            today.minusDays(1) -> "Ayer"
            else -> weekdayAndDay(date).replaceFirstChar { it.uppercase(SPANISH) }
        }
    val article = if (time.hour % 12 == 1) "a la" else "a las"
    return "$day $article ${formatTime(time)}"
}

/** Two-line date label for search results: "Hoy" over "lun 21", or "30" over "nov". */
data class DateBadge(
    val top: String,
    val bottom: String,
)

fun formatDateBadge(
    date: LocalDate,
    today: LocalDate,
): DateBadge {
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, SPANISH).trimEnd('.')
    return when (date) {
        today -> DateBadge("Hoy", "$weekday ${date.dayOfMonth}")
        today.plusDays(1) -> DateBadge("Mañana", "$weekday ${date.dayOfMonth}")
        else -> DateBadge(date.dayOfMonth.toString(), date.month.getDisplayName(TextStyle.SHORT, SPANISH).trimEnd('.'))
    }
}

fun formatTimeAndService(
    time: LocalTime,
    service: String,
): String = "${formatTime(time)}, ${service.lowercase(SPANISH)}"

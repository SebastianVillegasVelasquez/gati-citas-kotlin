package com.sebastian.gaticitas.reminders

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.ui.format.formatTime
import java.time.Duration
import java.time.LocalDateTime
import java.util.Locale

private const val MAX_SUMMARY_LINES = 5
private val SPANISH = Locale.forLanguageTag("es")

data class SummaryLines(
    val lines: List<String>,
    val hiddenCount: Int,
)

fun summaryLines(appointments: List<Appointment>): SummaryLines =
    SummaryLines(
        lines =
            appointments.take(MAX_SUMMARY_LINES).map {
                "${formatTime(it.startDateTime.toLocalTime())}, ${it.client.name}, ${it.service.lowercase(SPANISH)}"
            },
        hiddenCount = (appointments.size - MAX_SUMMARY_LINES).coerceAtLeast(0),
    )

/** Computed when the notice is shown, not when it is scheduled, so a late alarm stays truthful. */
fun minutesLeft(
    now: LocalDateTime,
    start: LocalDateTime,
): Int {
    val seconds = Duration.between(now, start).seconds
    return ((seconds + 59) / 60).toInt()
}

fun serviceLabel(service: String): String = service.replaceFirstChar { it.uppercase(SPANISH) }

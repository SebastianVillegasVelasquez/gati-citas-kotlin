package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class ReminderLead(
    val minutes: Long,
) {
    ONE_HOUR(60),
    HALF_HOUR(30),
}

sealed interface Reminder {
    data class DailySummary(
        val date: LocalDate,
        val appointments: List<Appointment>,
    ) : Reminder

    data class Upcoming(
        val appointment: Appointment,
        val lead: ReminderLead,
    ) : Reminder
}

object ReminderPlanner {
    /** When the next alarm must ring. Never null: the daily summary goes out even on free days. */
    fun nextTriggerAfter(
        appointments: List<Appointment>,
        after: LocalDateTime,
        summaryTime: LocalTime,
    ): LocalDateTime {
        val todaySummary = after.toLocalDate().atTime(summaryTime)
        val nextSummary = if (todaySummary > after) todaySummary else todaySummary.plusDays(1)

        val nextUpcoming =
            appointments
                .asSequence()
                .filter { it.isActive }
                .flatMap { appointment -> ReminderLead.entries.map { appointment.triggerFor(it) } }
                .filter { it > after }
                .minOrNull()

        return if (nextUpcoming != null && nextUpcoming < nextSummary) nextUpcoming else nextSummary
    }

    /**
     * Reminders whose time fell in (after, now] and are still worth showing. The range covers late
     * alarms and a phone that was off: a started appointment or yesterday's summary is dropped.
     */
    fun due(
        appointments: List<Appointment>,
        after: LocalDateTime,
        now: LocalDateTime,
        summaryTime: LocalTime,
    ): List<Reminder> {
        val today = now.toLocalDate()
        val summary =
            Reminder
                .DailySummary(today, appointmentsOn(appointments, today))
                .takeIf { today.atTime(summaryTime).isWithin(after, now) }

        val upcoming =
            appointments
                .filter { it.isActive && it.startDateTime > now }
                .sortedBy { it.startDateTime }
                .mapNotNull { appointment ->
                    // Only the closest lead: the 30 minute notice replaces the 1 hour one.
                    ReminderLead.entries
                        .filter { appointment.triggerFor(it).isWithin(after, now) }
                        .minByOrNull { it.minutes }
                        ?.let { Reminder.Upcoming(appointment, it) }
                }

        return listOfNotNull(summary) + upcoming
    }

    private fun appointmentsOn(
        appointments: List<Appointment>,
        date: LocalDate,
    ): List<Appointment> =
        appointments
            .filter { it.isActive && it.startDateTime.toLocalDate() == date }
            .sortedBy { it.startDateTime }

    private fun Appointment.triggerFor(lead: ReminderLead): LocalDateTime = startDateTime.minusMinutes(lead.minutes)

    private fun LocalDateTime.isWithin(
        after: LocalDateTime,
        until: LocalDateTime,
    ): Boolean = this > after && this <= until
}

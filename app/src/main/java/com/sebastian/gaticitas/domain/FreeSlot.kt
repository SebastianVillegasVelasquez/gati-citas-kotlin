package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class FreeSlot(
    val start: LocalTime,
    val end: LocalTime,
)

private val DAY_START: LocalTime = LocalTime.of(8, 0)
private val DAY_END: LocalTime = LocalTime.of(20, 0)
private val MIN_SLOT: Duration = Duration.ofMinutes(30)

/**
 * Gaps in the working day, keeping the minimum gap around each appointment so that
 * booking inside one raises no conflict notice. Past days have none.
 */
fun freeSlots(
    date: LocalDate,
    now: LocalDateTime,
    appointments: List<Appointment>,
): List<FreeSlot> {
    if (date < now.toLocalDate()) return emptyList()
    val gap = AppointmentConflictDetector.DEFAULT_MIN_GAP
    val dayEnd = date.atTime(DAY_END)
    var cursor = date.atTime(DAY_START)
    if (date == now.toLocalDate()) cursor = maxOf(cursor, date.atTime(SlotSuggester.earliestStart(date, now)))

    val slots = mutableListOf<FreeSlot>()

    fun addSlotUntil(end: LocalDateTime) {
        if (Duration.between(cursor, end) >= MIN_SLOT) slots += FreeSlot(cursor.toLocalTime(), end.toLocalTime())
    }

    appointments
        .filter { it.status != AppointmentStatus.CANCELLED }
        .sortedBy { it.startDateTime }
        .forEach {
            addSlotUntil(minOf(it.startDateTime.minus(gap), dayEnd))
            cursor = maxOf(cursor, it.endDateTime.plus(gap))
        }
    addSlotUntil(dayEnd)
    return slots
}

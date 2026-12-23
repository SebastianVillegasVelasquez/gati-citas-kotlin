package com.sebastian.gaticitas.domain

import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** A null [start] means free since the day began; a null [end], free for the rest of it. */
data class FreeSlot(
    val start: LocalTime?,
    val end: LocalTime?,
)

private val MIN_SLOT: Duration = Duration.ofMinutes(30)

/**
 * Gaps between appointments (there are no working hours), keeping the minimum gap around each appointment so that
 * booking inside one raises no conflict notice. Past days have none.
 */
fun freeSlots(
    date: LocalDate,
    now: LocalDateTime,
    appointments: List<Appointment>,
): List<FreeSlot> {
    if (date < now.toLocalDate()) return emptyList()
    val gap = AppointmentConflictDetector.DEFAULT_MIN_GAP
    val dayStart = date.atStartOfDay()
    val dayEnd = date.plusDays(1).atStartOfDay()
    var cursor = if (date == now.toLocalDate()) date.atTime(SlotSuggester.earliestStart(date, now)) else dayStart

    val slots = mutableListOf<FreeSlot>()

    fun addSlotUntil(end: LocalDateTime) {
        if (Duration.between(cursor, end) < MIN_SLOT) return
        slots +=
            FreeSlot(
                start = cursor.takeIf { it > dayStart }?.toLocalTime(),
                end = end.takeIf { it < dayEnd }?.toLocalTime(),
            )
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

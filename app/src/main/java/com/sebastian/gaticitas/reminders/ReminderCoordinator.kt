package com.sebastian.gaticitas.reminders

import com.sebastian.gaticitas.domain.Reminder
import com.sebastian.gaticitas.domain.ReminderPlanner
import com.sebastian.gaticitas.domain.model.Appointment
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDateTime
import java.time.LocalTime

interface ReminderStore {
    val summaryTime: LocalTime

    /** When the pending alarm is set to ring, or null if none was ever set. */
    var pendingTrigger: LocalDateTime?
}

interface ReminderDisplay {
    fun show(
        reminder: Reminder,
        now: LocalDateTime,
    )

    fun dismissOutdated(appointments: List<Appointment>)
}

fun interface AlarmSetter {
    /** Replaces the previous alarm: there is only ever one. */
    fun setAlarm(at: LocalDateTime)
}

class ReminderCoordinator(
    private val loadAppointments: suspend () -> List<Appointment>,
    private val store: ReminderStore,
    private val display: ReminderDisplay,
    private val alarms: AlarmSetter,
    private val clock: () -> LocalDateTime = LocalDateTime::now,
) {
    // The alarm and a data change can arrive together; without this a notice could show twice.
    private val mutex = Mutex()

    suspend fun sync() =
        mutex.withLock {
            val appointments = loadAppointments()
            val now = clock()
            val pending = store.pendingTrigger

            display.dismissOutdated(appointments)

            // Nothing is shown before the pending alarm is due, so saving an appointment that starts
            // in 45 minutes does not fire its 1 hour notice on the spot.
            if (pending != null && pending <= now) {
                ReminderPlanner
                    .due(appointments, pending.minusSeconds(1), now, store.summaryTime)
                    .forEach { display.show(it, now) }
            }

            val next = ReminderPlanner.nextTriggerAfter(appointments, now, store.summaryTime)
            alarms.setAlarm(next)
            store.pendingTrigger = next
        }
}

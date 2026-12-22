package com.sebastian.gaticitas.reminders

import com.sebastian.gaticitas.domain.Reminder
import com.sebastian.gaticitas.domain.ReminderLead
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.Client
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderCoordinatorTest {
    private val today = LocalDate.of(2026, 12, 22)
    private var now = at(9)
    private val appointments = mutableListOf<Appointment>()
    private val shown = mutableListOf<Reminder>()
    private val alarms = mutableListOf<LocalDateTime>()

    private val store =
        object : ReminderStore {
            override val summaryTime: LocalTime = LocalTime.of(8, 0)
            override var pendingTrigger: LocalDateTime? = null
        }

    private val display =
        object : ReminderDisplay {
            override fun show(
                reminder: Reminder,
                now: LocalDateTime,
            ) {
                shown += reminder
            }

            override fun dismissOutdated(appointments: List<Appointment>) = Unit
        }

    private val coordinator =
        ReminderCoordinator({ appointments.toList() }, store, display, { alarms += it }, { now })

    private fun at(
        hour: Int,
        minute: Int = 0,
    ): LocalDateTime = today.atTime(hour, minute)

    private fun appointment(start: LocalDateTime) =
        Appointment(id = 1, client = Client(name = "Carolina"), service = "manos", startDateTime = start)

    private fun syncAt(time: LocalDateTime) {
        now = time
        runBlocking { coordinator.sync() }
    }

    @Test
    fun `first sync only schedules the next alarm`() {
        syncAt(at(9))

        assertTrue(shown.isEmpty())
        assertEquals(today.plusDays(1).atTime(8, 0), alarms.last())
    }

    @Test
    fun `each alarm shows its notice and schedules the following one`() {
        val appointment = appointment(at(14))
        appointments += appointment
        syncAt(at(9))

        syncAt(at(13))
        syncAt(at(13, 30))

        assertEquals(
            listOf(
                Reminder.Upcoming(appointment, ReminderLead.ONE_HOUR),
                Reminder.Upcoming(appointment, ReminderLead.HALF_HOUR),
            ),
            shown,
        )
        assertEquals(today.plusDays(1).atTime(8, 0), alarms.last())
    }

    @Test
    fun `a late alarm still shows the notice once`() {
        appointments += appointment(at(14))
        syncAt(at(9))

        syncAt(at(13, 5))
        syncAt(at(13, 6))

        assertEquals(1, shown.size)
    }

    @Test
    fun `saving an appointment that starts soon does not notify on the spot`() {
        syncAt(at(9))
        appointments += appointment(at(10))

        syncAt(at(9, 15))

        assertTrue(shown.isEmpty())
        assertEquals(at(9, 30), alarms.last())
    }
}

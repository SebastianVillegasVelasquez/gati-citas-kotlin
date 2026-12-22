package com.sebastian.gaticitas.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.sebastian.gaticitas.data.local.AppDatabase
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.model.AppointmentStatus
import com.sebastian.gaticitas.domain.model.Client
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class RoomAppointmentRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: RoomAppointmentRepository

    private val day = LocalDateTime.of(2026, 12, 15, 0, 0)

    @Before
    fun setUp() {
        database =
            Room
                .inMemoryDatabaseBuilder<AppDatabase>()
                .setDriver(BundledSQLiteDriver())
                .build()
        repository = RoomAppointmentRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun appointment(
        clientName: String = "Ana",
        hour: Int = 10,
        client: Client = Client(name = clientName, phone = "555"),
        id: Long = 0,
    ) = Appointment(
        id = id,
        client = client,
        service = "manos",
        startDateTime = day.withHour(hour),
        durationMinutes = 60,
    )

    @Test
    fun `saved appointment can be read back by id`() =
        runBlocking {
            repository.upsertAppointment(appointment())

            val saved = repository.getAppointments().first().single()
            val loaded = repository.getAppointmentById(saved.id)

            assertEquals(saved, loaded)
            assertEquals("Ana", loaded!!.client.name)
            assertEquals(day.withHour(10), loaded.startDateTime)
            assertEquals(AppointmentStatus.PENDING, loaded.status)
        }

    @Test
    fun `unknown id returns null`() =
        runBlocking {
            assertNull(repository.getAppointmentById(999))
        }

    @Test
    fun `upsert with existing id updates instead of duplicating`() =
        runBlocking {
            repository.upsertAppointment(appointment())
            val saved = repository.getAppointments().first().single()

            repository.upsertAppointment(saved.copy(service = "pies", status = AppointmentStatus.COMPLETED))

            val all = repository.getAppointments().first()
            assertEquals(1, all.size)
            assertEquals("pies", all.single().service)
            assertEquals(AppointmentStatus.COMPLETED, all.single().status)
        }

    @Test
    fun `two appointments of the same existing client share one client row`() =
        runBlocking {
            repository.upsertAppointment(appointment(hour = 10))
            val client =
                repository
                    .getAppointments()
                    .first()
                    .single()
                    .client

            repository.upsertAppointment(appointment(hour = 14, client = client))

            val all = repository.getAppointments().first()
            assertEquals(2, all.size)
            assertEquals(1, all.map { it.client.id }.toSet().size)
        }

    @Test
    fun `results are ordered by start time`() =
        runBlocking {
            repository.upsertAppointment(appointment(clientName = "Tarde", hour = 16))
            repository.upsertAppointment(appointment(clientName = "Manana", hour = 9))

            assertEquals(listOf("Manana", "Tarde"), repository.getAppointments().first().map { it.client.name })
        }

    @Test
    fun `range query includes from and excludes to`() =
        runBlocking {
            repository.upsertAppointment(appointment(clientName = "Inicio", hour = 0))
            repository.upsertAppointment(appointment(clientName = "Dentro", hour = 12))
            repository.upsertAppointment(
                appointment(clientName = "Siguiente dia").copy(startDateTime = day.plusDays(1)),
            )

            val result = repository.getAppointmentsBetween(day, day.plusDays(1)).first()

            assertEquals(listOf("Inicio", "Dentro"), result.map { it.client.name })
        }

    @Test
    fun `search by client name is partial and case insensitive`() =
        runBlocking {
            repository.upsertAppointment(appointment(clientName = "Maria Lopez"))
            repository.upsertAppointment(appointment(clientName = "Ana", hour = 12))

            val result = repository.getAppointmentsByClientName("lopez").first()

            assertEquals(listOf("Maria Lopez"), result.map { it.client.name })
        }

    @Test
    fun `restoring a deleted appointment brings it back with the same id`() =
        runBlocking {
            repository.upsertAppointment(appointment())
            val saved = repository.getAppointments().first().single()
            repository.deleteAppointment(saved)

            repository.upsertAppointment(saved)

            assertEquals(saved, repository.getAppointmentById(saved.id))
        }

    @Test
    fun `observing an appointment emits null after it is deleted`() =
        runBlocking {
            repository.upsertAppointment(appointment())
            val saved = repository.getAppointments().first().single()
            assertEquals(saved, repository.observeAppointment(saved.id).first())

            repository.deleteAppointment(saved)

            assertNull(repository.observeAppointment(saved.id).first())
        }

    @Test
    fun `search ignores accents so gomez finds Gómez`() =
        runBlocking {
            repository.upsertAppointment(appointment(clientName = "Yuliana Gómez"))
            repository.upsertAppointment(appointment(clientName = "Ana", hour = 12))

            assertEquals(listOf("Yuliana Gómez"), repository.getAppointmentsByClientName("gomez").first().map { it.client.name })
            assertEquals(listOf("Yuliana Gómez"), repository.getAppointmentsByClientName("GÓMEZ").first().map { it.client.name })
        }

    @Test
    fun `delete removes the appointment but keeps the client`() =
        runBlocking {
            repository.upsertAppointment(appointment())
            val saved = repository.getAppointments().first().single()

            repository.deleteAppointment(saved)

            assertTrue(repository.getAppointments().first().isEmpty())
            assertNull(repository.getAppointmentById(saved.id))
        }
}

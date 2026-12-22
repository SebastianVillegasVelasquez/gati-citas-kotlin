package com.sebastian.gaticitas.data

import androidx.room3.withWriteTransaction
import com.sebastian.gaticitas.data.local.AppDatabase
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.domain.normalizeName
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class RoomAppointmentRepository(
    private val database: AppDatabase,
) : AppointmentRepository {
    private val clientDao = database.clientDao()
    private val appointmentDao = database.appointmentDao()

    override fun getAppointments(): Flow<List<Appointment>> = appointmentDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun getAppointmentsBetween(
        from: LocalDateTime,
        to: LocalDateTime,
    ): Flow<List<Appointment>> =
        appointmentDao
            .observeBetween(from.toEpochSeconds(), to.toEpochSeconds())
            .map { rows -> rows.map { it.toDomain() } }

    // Matching is done in memory with normalizeName so accents and case are ignored. SQLite's LIKE
    // cannot do that, and a normalized column would need a schema migration for a few hundred rows.
    override fun getAppointmentsByClientName(name: String): Flow<List<Appointment>> {
        val wanted = normalizeName(name)
        return getAppointments().map { list -> list.filter { normalizeName(it.client.name).contains(wanted) } }
    }

    override suspend fun getAppointmentById(id: Long): Appointment? = appointmentDao.findById(id)?.toDomain()

    override fun observeAppointment(id: Long): Flow<Appointment?> = appointmentDao.observeById(id).map { it?.toDomain() }

    // Client and appointment are written in one transaction: a crash between the two
    // writes must never leave a client row without its appointment.
    override suspend fun upsertAppointment(appointment: Appointment) {
        database.withWriteTransaction {
            val client = appointment.client
            val clientId =
                if (client.id == NEW_ID) {
                    clientDao.insert(client.toEntity())
                } else {
                    clientDao.update(client.toEntity())
                    client.id
                }

            val entity = appointment.toEntity(clientId)
            // An id that no longer exists means it was deleted: re-insert it with the same id (undo).
            if (appointment.id == NEW_ID || appointmentDao.update(entity) == 0) appointmentDao.insert(entity)
        }
    }

    override suspend fun deleteAppointment(appointment: Appointment) {
        appointmentDao.deleteById(appointment.id)
    }

    private companion object {
        const val NEW_ID = 0L
    }
}

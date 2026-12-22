package com.sebastian.gaticitas.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

internal const val APPOINTMENT_ROW_SELECT = """
    SELECT a.id AS id, a.clientId AS clientId, c.name AS clientName, c.phone AS clientPhone,
           a.service AS service, a.startEpochSeconds AS startEpochSeconds,
           a.durationMinutes AS durationMinutes, a.status AS status
    FROM appointments a
    INNER JOIN clients c ON c.id = a.clientId
"""

@Dao
interface AppointmentDao {
    @Insert
    suspend fun insert(appointment: AppointmentEntity): Long

    @Update
    suspend fun update(appointment: AppointmentEntity): Int

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("$APPOINTMENT_ROW_SELECT ORDER BY a.startEpochSeconds")
    fun observeAll(): Flow<List<AppointmentRow>>

    @Query(
        "$APPOINTMENT_ROW_SELECT " +
            "WHERE a.startEpochSeconds >= :fromEpochSeconds AND a.startEpochSeconds < :toEpochSeconds " +
            "ORDER BY a.startEpochSeconds",
    )
    fun observeBetween(
        fromEpochSeconds: Long,
        toEpochSeconds: Long,
    ): Flow<List<AppointmentRow>>

    @Query("$APPOINTMENT_ROW_SELECT WHERE c.name LIKE '%' || :name || '%' ORDER BY a.startEpochSeconds")
    fun observeByClientName(name: String): Flow<List<AppointmentRow>>

    @Query("$APPOINTMENT_ROW_SELECT WHERE a.id = :id")
    suspend fun findById(id: Long): AppointmentRow?

    @Query("$APPOINTMENT_ROW_SELECT WHERE a.id = :id")
    fun observeById(id: Long): Flow<AppointmentRow?>
}

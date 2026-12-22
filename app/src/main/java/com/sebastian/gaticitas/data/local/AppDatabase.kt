package com.sebastian.gaticitas.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [ClientEntity::class, AppointmentEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao

    abstract fun appointmentDao(): AppointmentDao
}

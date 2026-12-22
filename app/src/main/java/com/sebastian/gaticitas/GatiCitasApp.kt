package com.sebastian.gaticitas

import android.app.Application
import com.sebastian.gaticitas.data.RoomAppointmentRepository
import com.sebastian.gaticitas.data.local.AppDatabase
import com.sebastian.gaticitas.data.local.DatabaseFactory
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GatiCitasApp : Application() {
    val database: AppDatabase by lazy { DatabaseFactory.create(this) }

    val appointmentRepository: AppointmentRepository by lazy { RoomAppointmentRepository(database) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch { seedDemoData(appointmentRepository) }
    }
}

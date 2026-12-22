package com.sebastian.gaticitas

import android.app.Application
import com.sebastian.gaticitas.data.RoomAppointmentRepository
import com.sebastian.gaticitas.data.local.AppDatabase
import com.sebastian.gaticitas.data.local.DatabaseFactory
import com.sebastian.gaticitas.reminders.ExactAlarmSetter
import com.sebastian.gaticitas.reminders.ReminderCoordinator
import com.sebastian.gaticitas.reminders.ReminderNotifier
import com.sebastian.gaticitas.reminders.ReminderPreferences
import com.sebastian.gaticitas.repository.AppointmentRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GatiCitasApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { DatabaseFactory.create(this) }

    val appointmentRepository: AppointmentRepository by lazy { RoomAppointmentRepository(database) }

    val reminderCoordinator: ReminderCoordinator by lazy {
        ReminderCoordinator(
            loadAppointments = { appointmentRepository.getAppointments().first() },
            store = ReminderPreferences(this),
            display = ReminderNotifier(this),
            alarms = ExactAlarmSetter(this),
        )
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { seedDemoData(appointmentRepository) }
        // Every create, edit or delete re-emits, so no screen has to remember to reschedule.
        applicationScope.launch { appointmentRepository.getAppointments().collect { reminderCoordinator.sync() } }
    }
}

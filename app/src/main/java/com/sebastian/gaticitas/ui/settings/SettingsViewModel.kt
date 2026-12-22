package com.sebastian.gaticitas.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sebastian.gaticitas.GatiCitasApp
import com.sebastian.gaticitas.reminders.ExactAlarmSetter
import com.sebastian.gaticitas.reminders.ReminderCoordinator
import com.sebastian.gaticitas.reminders.ReminderPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime

class SettingsViewModel(
    private val preferences: ReminderPreferences,
    private val coordinator: ReminderCoordinator,
    private val alarms: ExactAlarmSetter,
) : ViewModel() {
    private val _summaryTime = MutableStateFlow(preferences.summaryTime)
    val summaryTime: StateFlow<LocalTime> = _summaryTime

    fun setSummaryTime(time: LocalTime) {
        preferences.summaryTime = time
        _summaryTime.value = time
        viewModelScope.launch { coordinator.sync() }
    }

    fun sendTest() = alarms.setTestAlarm()

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as GatiCitasApp
                    SettingsViewModel(ReminderPreferences(app), app.reminderCoordinator, ExactAlarmSetter(app))
                }
            }
    }
}

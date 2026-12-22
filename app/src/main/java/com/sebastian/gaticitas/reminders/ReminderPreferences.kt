package com.sebastian.gaticitas.reminders

import android.content.Context
import androidx.core.content.edit
import java.time.LocalDateTime
import java.time.LocalTime

private const val FILE = "reminders"
private const val KEY_SUMMARY_MINUTE = "summary_minute_of_day"
private const val KEY_PENDING_TRIGGER = "pending_trigger"
private const val KEY_INTRO_SEEN = "permission_intro_seen"
private const val DEFAULT_SUMMARY_MINUTE = 8 * 60

class ReminderPreferences(
    context: Context,
) : ReminderStore {
    private val preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override var summaryTime: LocalTime
        get() = LocalTime.ofSecondOfDay(preferences.getInt(KEY_SUMMARY_MINUTE, DEFAULT_SUMMARY_MINUTE) * 60L)
        set(value) = preferences.edit { putInt(KEY_SUMMARY_MINUTE, value.hour * 60 + value.minute) }

    var permissionIntroSeen: Boolean
        get() = preferences.getBoolean(KEY_INTRO_SEEN, false)
        set(value) = preferences.edit { putBoolean(KEY_INTRO_SEEN, value) }

    override var pendingTrigger: LocalDateTime?
        get() = preferences.getString(KEY_PENDING_TRIGGER, null)?.let(LocalDateTime::parse)
        set(value) = preferences.edit { putString(KEY_PENDING_TRIGGER, value?.toString()) }
}

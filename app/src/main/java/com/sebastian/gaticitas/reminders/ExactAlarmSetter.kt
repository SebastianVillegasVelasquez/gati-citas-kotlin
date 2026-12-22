package com.sebastian.gaticitas.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDateTime
import java.time.ZoneId

const val ACTION_TEST_REMINDER = "com.sebastian.gaticitas.TEST_REMINDER"
private const val TEST_DELAY_SECONDS = 10L

class ExactAlarmSetter(
    private val context: Context,
) : AlarmSetter {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun setAlarm(at: LocalDateTime) = schedule(at, Intent(context, ReminderReceiver::class.java))

    /** Same path as the real notices. Its own action, so it never replaces the pending alarm. */
    fun setTestAlarm() =
        schedule(
            LocalDateTime.now().plusSeconds(TEST_DELAY_SECONDS),
            Intent(context, ReminderReceiver::class.java).setAction(ACTION_TEST_REMINDER),
        )

    private fun schedule(
        at: LocalDateTime,
        intent: Intent,
    ) {
        val triggerMillis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val operation =
            PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        // Android 12 lets the user revoke exact alarms; a late notice beats a crash.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, operation)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, operation)
        }
    }
}

package com.sebastian.gaticitas.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sebastian.gaticitas.MainActivity
import com.sebastian.gaticitas.R
import com.sebastian.gaticitas.domain.Reminder
import com.sebastian.gaticitas.domain.model.Appointment
import com.sebastian.gaticitas.ui.format.formatTime
import java.time.LocalDateTime

private const val CHANNEL_APPOINTMENTS = "appointment_reminders"
private const val CHANNEL_SUMMARY = "daily_summary"
private const val TAG_APPOINTMENT = "appointment"
private const val TAG_SUMMARY = "summary"
private const val TAG_TEST = "test"
private const val SUMMARY_ID = 0
private const val TEST_ID = 0
private const val EXTRA_START = "appointment_start"

class ReminderNotifier(
    private val context: Context,
) : ReminderDisplay {
    private val manager = context.getSystemService(NotificationManager::class.java)

    override fun show(
        reminder: Reminder,
        now: LocalDateTime,
    ) {
        if (!canPost()) return
        createChannels()
        when (reminder) {
            is Reminder.DailySummary -> {
                manager.notify(TAG_SUMMARY, SUMMARY_ID, summary(reminder.appointments).build())
            }

            is Reminder.Upcoming -> {
                val appointment = reminder.appointment
                // Same tag and id for both leads: the 30 minute notice replaces the 1 hour one.
                manager.notify(TAG_APPOINTMENT, appointment.id.toInt(), upcoming(appointment, now).build())
            }
        }
    }

    fun showTest() {
        if (!canPost()) return
        createChannels()
        val builder =
            base(CHANNEL_APPOINTMENTS)
                .setContentTitle(context.getString(R.string.notification_test_title))
                .setContentText(context.getString(R.string.notification_test_body))
        manager.notify(TAG_TEST, TEST_ID, builder.build())
    }

    // From Android 13 posting needs the permission; without it there is nothing to do.
    private fun canPost(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Removes visible notices of appointments that were moved, closed or deleted. */
    override fun dismissOutdated(appointments: List<Appointment>) {
        val valid = appointments.filter { it.isActive }.associate { it.id.toInt() to it.startDateTime.toString() }
        manager.activeNotifications
            .filter { it.tag == TAG_APPOINTMENT && valid[it.id] != it.notification.extras.getString(EXTRA_START) }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    // Creating an existing channel is a no-op, so the user's own sound and importance choices survive.
    private fun createChannels() {
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    CHANNEL_APPOINTMENTS,
                    context.getString(R.string.channel_appointments),
                    NotificationManager.IMPORTANCE_HIGH,
                ),
                NotificationChannel(
                    CHANNEL_SUMMARY,
                    context.getString(R.string.channel_summary),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            ),
        )
    }

    private fun summary(appointments: List<Appointment>): NotificationCompat.Builder {
        val builder = base(CHANNEL_SUMMARY)
        if (appointments.isEmpty()) {
            return builder
                .setContentTitle(context.getString(R.string.notification_summary_none_title))
                .setContentText(context.getString(R.string.notification_summary_none_body))
        }

        val content = summaryLines(appointments)
        val style = NotificationCompat.InboxStyle()
        content.lines.forEach { style.addLine(it) }
        if (content.hiddenCount > 0) {
            style.addLine(context.getString(R.string.notification_summary_more, content.hiddenCount))
        }
        return builder
            .setContentTitle(
                context.resources.getQuantityString(
                    R.plurals.notification_summary_title,
                    appointments.size,
                    appointments.size,
                ),
            ).setContentText(content.lines.first())
            .setStyle(style)
    }

    private fun upcoming(
        appointment: Appointment,
        now: LocalDateTime,
    ): NotificationCompat.Builder {
        val minutes = minutesLeft(now, appointment.startDateTime)
        val remaining =
            if (minutes == 60) {
                context.getString(R.string.notification_one_hour_left)
            } else {
                context.resources.getQuantityString(R.plurals.notification_minutes_left, minutes, minutes)
            }
        val time = formatTime(appointment.startDateTime.toLocalTime())
        val text = context.getString(R.string.notification_upcoming_body, remaining, serviceLabel(appointment.service))

        val builder =
            base(CHANNEL_APPOINTMENTS)
                .setContentTitle(
                    context.getString(R.string.notification_upcoming_title, time, appointment.client.name),
                ).setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .addExtras(android.os.Bundle().apply { putString(EXTRA_START, appointment.startDateTime.toString()) })

        appointment.client.phone?.takeIf { it.isNotBlank() }?.let { phone ->
            builder.addAction(R.drawable.ic_phone, context.getString(R.string.detail_call), dial(appointment, phone))
        }
        return builder
    }

    private fun base(channel: String): NotificationCompat.Builder =
        NotificationCompat
            .Builder(context, channel)
            .setSmallIcon(R.drawable.ic_kitten_notification)
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openApp())
            .setAutoCancel(true)

    private fun openApp(): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )

    // ACTION_DIAL only opens the dialer with the number, so it needs no call permission.
    private fun dial(
        appointment: Appointment,
        phone: String,
    ): PendingIntent =
        PendingIntent.getActivity(
            context,
            appointment.id.toInt(),
            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}

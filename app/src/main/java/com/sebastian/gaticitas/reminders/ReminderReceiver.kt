package com.sebastian.gaticitas.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sebastian.gaticitas.GatiCitasApp
import kotlinx.coroutines.launch

/** Entry point for the alarms and for the system events that wipe or shift them. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action == ACTION_TEST_REMINDER) {
            ReminderNotifier(context).showTest()
            return
        }
        val app = context.applicationContext as GatiCitasApp
        // onReceive runs on the main thread and the process may die when it returns.
        val pendingResult = goAsync()
        app.applicationScope.launch {
            try {
                app.reminderCoordinator.sync()
            } finally {
                pendingResult.finish()
            }
        }
    }
}

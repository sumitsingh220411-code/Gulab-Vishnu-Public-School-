package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DeadlineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(DeadlineNotificationHelper.EXTRA_TITLE)
            ?: "Upcoming Assignment Deadline"
        val body = intent.getStringExtra(DeadlineNotificationHelper.EXTRA_BODY)
            ?: "Check CampusLink for your upcoming assignment."
        val id = intent.getIntExtra(DeadlineNotificationHelper.EXTRA_NOTIFICATION_ID, 1001)
        DeadlineNotificationHelper.showNotification(context, id, title, body)
    }
}

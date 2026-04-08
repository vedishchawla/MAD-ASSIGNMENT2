package com.example.assignment2

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * Background Worker - Runs tasks in the background using WorkManager.
 *
 * This worker:
 * 1. Executes a background task (simulates data fetch)
 * 2. Creates a notification channel
 * 3. Sends a notification to the user
 *
 * Can be scheduled as:
 * - One-time task (runs once after delay)
 * - Periodic task (repeats every 15 minutes)
 */
class NotificationWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "background_task_channel"
        const val CHANNEL_NAME = "Background Tasks"
    }

    override fun doWork(): Result {
        // Step 1: Perform background task (simulate data fetch)
        val currentTime = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())

        // Step 2: Create notification channel
        createNotificationChannel()

        // Step 3: Send notification
        sendNotification(
            title = "Background Task Complete ✅",
            message = "Task executed at $currentTime. Data synced successfully!"
        )

        return Result.success()
    }

    // Create Notification Channel (required for Android 8+)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for background task notifications"
            }

            val notificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Build and send notification
    private fun sendNotification(title: String, message: String) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}

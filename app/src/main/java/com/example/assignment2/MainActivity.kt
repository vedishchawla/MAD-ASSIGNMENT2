package com.example.assignment2

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Assignment 2: Notifications & Background Tasks
 *
 * Features:
 * 1. Send instant notification using NotificationManager
 * 2. Schedule one-time background task using WorkManager
 * 3. Schedule periodic background task using WorkManager
 * 4. Cancel all scheduled tasks
 * 5. Handle POST_NOTIFICATIONS permission (Android 13+)
 * 6. Notification Channel setup
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    companion object {
        const val CHANNEL_ID = "instant_channel"
        const val NOTIFICATION_PERMISSION_CODE = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)

        val btnSendNotification: Button = findViewById(R.id.btnSendNotification)
        val btnOneTimeTask: Button = findViewById(R.id.btnOneTimeTask)
        val btnPeriodicTask: Button = findViewById(R.id.btnPeriodicTask)
        val btnCancelTask: Button = findViewById(R.id.btnCancelTask)

        // Create notification channel on app start
        createNotificationChannel()

        // Handle notification permission (Android 13+)
        requestNotificationPermission()

        // Button 1: Send instant notification
        btnSendNotification.setOnClickListener {
            sendInstantNotification()
            updateStatus("✅ Instant notification sent!")
        }

        // Button 2: Schedule one-time background task
        btnOneTimeTask.setOnClickListener {
            scheduleOneTimeTask()
            updateStatus("⏱️ One-time task scheduled (runs in ~15 sec)")
        }

        // Button 3: Schedule periodic background task
        btnPeriodicTask.setOnClickListener {
            schedulePeriodicTask()
            updateStatus("🔄 Periodic task started (every 15 min)")
        }

        // Button 4: Cancel all tasks
        btnCancelTask.setOnClickListener {
            WorkManager.getInstance(this).cancelAllWork()
            updateStatus("❌ All background tasks cancelled")
            Toast.makeText(this, "All tasks cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    // --- NOTIFICATION CHANNEL ---
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Instant Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for instant notifications"
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)

            // Also create the worker channel
            val workerChannel = NotificationChannel(
                NotificationWorker.CHANNEL_ID,
                NotificationWorker.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for background task notifications"
            }
            manager.createNotificationChannel(workerChannel)
        }
    }

    // --- INSTANT NOTIFICATION ---
    private fun sendInstantNotification() {
        val manager = getSystemService(NotificationManager::class.java)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Hello! 🔔")
            .setContentText("This is an instant notification from Assignment 2")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
    }

    // --- ONE-TIME BACKGROUND TASK ---
    private fun scheduleOneTimeTask() {
        val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(15, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(this).enqueue(workRequest)
        Toast.makeText(this, "Task will run in 15 seconds", Toast.LENGTH_SHORT).show()
    }

    // --- PERIODIC BACKGROUND TASK ---
    private fun schedulePeriodicTask() {
        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
            15, TimeUnit.MINUTES  // Minimum interval is 15 minutes
        ).build()

        WorkManager.getInstance(this).enqueue(workRequest)
        Toast.makeText(this, "Periodic task started (every 15 min)", Toast.LENGTH_SHORT).show()
    }

    // --- PERMISSION HANDLING (Android 13+) ---
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateStatus("✅ Notification permission granted")
            } else {
                updateStatus("❌ Notification permission denied")
                Toast.makeText(this, "Notifications won't work without permission", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStatus(message: String) {
        val current = tvStatus.text.toString()
        tvStatus.text = "$message\n$current"
    }
}

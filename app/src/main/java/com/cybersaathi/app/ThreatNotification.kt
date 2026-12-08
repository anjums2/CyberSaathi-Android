package com.cybersaathi.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

object ThreatNotification {

    private const val CHANNEL_ID = "cybersaathi_alerts"

    fun show(context: Context, message: String, riskLevel: String) {
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Cyber Threat Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )

            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 CyberSaathi: Possible Scam Detected")
            .setContentText("$riskLevel — Do not click suspicious links!")            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$riskLevel\n\n" +
                            "DO NOT OPEN OR CLICK ANY LINKS!\n\n" +
                            "Received message:\n$message\n\n" +
                            "This message may be a scam. Stay Alert. Stay Safe."
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(1001, notification)
    }
}


package com.cybersaathi.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

        for (sms in messages) {

            val messageBody = sms.messageBody ?: continue

            // Check suspicious SMS keywords
            val messageResult =
                SmsThreatDetector.checkMessage(messageBody)

            Log.d("CyberSaathi", "Message result: $messageResult")

            // Only process suspicious messages
            if (messageResult == "Suspicious Message") {

                val riskLevel = SmsThreatDetector.getRiskLevel(messageBody)
                Log.d("CyberSaathi", "Suspicious SMS detected!")

                // Save suspicious message to Threat History
                ThreatHistory.saveThreat(
                    context,
                    riskLevel,
                    messageBody
                )

                // Show warning notification
                ThreatNotification.show(
                    context,
                    messageBody,
                    riskLevel
                )
            }
        }
    }
}

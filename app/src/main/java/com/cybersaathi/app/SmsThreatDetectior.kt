package com.cybersaathi.app
import android.net.Uri

object SmsThreatDetector {

    private val suspiciousKeywords = listOf(
        // Banking scams
        "urgent",
        "verify your account",
        "account blocked",
        "update kyc",
        "bank details",
        "share otp",
        "otp verification",

        // Prize and reward scams
        "claim your prize",
        "won a lottery",
        "free reward",
        "claim it now",
        "you have won",
        "congratulations",
        "winner selected",

        // Suspicious links and offers
        "click here",
        "limited time offer",
        "before it expires",
        "expires soon",
        "claim your reward",

        // Payment scams
        "payment failed",
        "refund pending",
        "account suspended",
        "send money immediately",
        "account has been suspended",
        "contact support immediately",
        "package delivery failed",
        "pay the pending fee",
        "reschedule delivery",
        "delivery failed",
        "pending payment"
    )

    private val suspiciousUrlPatterns = listOf(
        "bit.ly",
        "tinyurl.com",
        "t.co",
        "is.gd",
        "cutt.ly",
        "rb.gy"
    )
    private fun containsSuspiciousUrl(message: String): Boolean {

        val urlRegex = Regex("""(?i)\b(?:https?://|www\.)[^\s]+""")

        return urlRegex.findAll(message).any { match ->

            val url = match.value.trimEnd('.', ',', '!', '?', ')', ']', '}')

            val normalizedUrl =
                if (url.startsWith("www.", ignoreCase = true)) {
                    "https://$url"
                } else {
                    url
                }

            val uri = Uri.parse(normalizedUrl)
            val host = uri.host?.lowercase().orEmpty()

            val isIpAddress =
                Regex("""^\d{1,3}(?:\.\d{1,3}){3}$""").matches(host)

            val hasAtSymbol =
                uri.encodedAuthority?.contains("@") == true

            val hasPunycode =
                host.split(".").any { it.startsWith("xn--") }

            isIpAddress || hasAtSymbol || hasPunycode
        }
    }

    fun checkMessage(message: String): String {

        val text = message.lowercase()

        val suspiciousKeyword = suspiciousKeywords.any {
            text.contains(it)
        }

        val suspiciousUrl = suspiciousUrlPatterns.any {
            text.contains(it)
        }
        val suspiciousUrlPattern = containsSuspiciousUrl(message)

        return if (suspiciousKeyword || suspiciousUrl || suspiciousUrlPattern) {
            "Suspicious Message"
        } else {
            "No suspicious keywords detected"
        }

    }
    fun getRiskLevel(message: String): String {

        val text = message.lowercase()

        val highRiskKeywords = listOf(
            "share otp",
            "otp verification",
            "bank details",
            "account blocked",
            "account suspended",
            "verify your account",
            "send money immediately"
        )

        val highRisk = highRiskKeywords.any {
            text.contains(it)
        }

        if (highRisk || containsSuspiciousUrl(message)) {
            return "High Risk"
        }

        val mediumRisk =
            suspiciousKeywords.any { text.contains(it) } ||
                    suspiciousUrlPatterns.any { text.contains(it) }

        return if (mediumRisk) "Medium Risk" else "Low Risk"
    }
}

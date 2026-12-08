
package com.cybersaathi.app

import android.net.Uri

object UrlThreatDetector {

    private val suspiciousPatterns = listOf(
        "bit.ly",
        "tinyurl.com",
        "t.co",
        "free-prize",
        "claim-reward",
        "verify-account",
        "login-secure",
        "bank-update",
        "account-verify",
        "win-money",
        "free-gift"
    )

    fun getThreatReasons(url: String): List<String> {

        val link = url.trim().lowercase()
        val uri = Uri.parse(link)
        val host = uri.host?.lowercase() ?: ""

        val reasons = mutableListOf<String>()

        if (suspiciousPatterns.any { link.contains(it) }) {
            reasons.add("Contains a suspicious keyword or URL-shortening pattern")
        }

        if (uri.scheme != "https") {
            reasons.add("Does not use HTTPS")
        }

        if (host.contains("@") || host.contains("..")) {
            reasons.add("Contains unusual URL characters")
        }

        if (link.length > 100) {
            reasons.add("Unusually long URL")
        }

        return reasons
    }

    fun checkUrl(url: String): String {

        return if (getThreatReasons(url).isNotEmpty()) {
            "Suspicious URL"
        } else {
            "No suspicious URL patterns detected"
        }
    }
}

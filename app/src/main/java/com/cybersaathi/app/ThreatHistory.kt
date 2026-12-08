
package com.cybersaathi.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ThreatHistory {

    private const val PREFS = "CyberSaathiHistory"
    private const val KEY_HISTORY = "threats"

    fun saveThreat(
        context: Context,
        type: String,
        details: String
    ) {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val history = JSONArray(
            prefs.getString(KEY_HISTORY, "[]")
        )

        val threat = JSONObject().apply {
            put("type", type)
            put("details", details)
            put("time", System.currentTimeMillis())
        }

        history.put(threat)

        prefs.edit()
            .putString(KEY_HISTORY, history.toString())
            .apply()
    }

    fun getHistory(context: Context): JSONArray {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        return JSONArray(
            prefs.getString(KEY_HISTORY, "[]")
        )
    }
    fun clearHistory(context: Context) {

        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove(KEY_HISTORY)
            .apply()
    }
}

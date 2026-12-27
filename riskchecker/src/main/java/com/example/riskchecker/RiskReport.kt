package com.example.riskchecker

import org.json.JSONArray
import org.json.JSONObject

/**
 * Represents the final risk report output after scanning device security checks.
 *
 * @param score Calculated device safety score (0 to 100).
 * @param scannedAt Timestamp in milliseconds when the scan was executed.
 * @param findings List of security findings identified during the scan.
 */
data class RiskReport(
    val score: Int,
    val scannedAt: Long,
    val findings: List<Finding>
) {
    /**
     * Serializes the risk report into a JSON formatted string using org.json.
     */
    fun toJson(): String {
        val root = JSONObject()
        root.put("score", score)
        root.put("scannedAt", scannedAt)

        val array = JSONArray()
        for (finding in findings) {
            val item = JSONObject()
            item.put("id", finding.id)
            item.put("severity", finding.severity)
            item.put("title", finding.title)
            item.put("details", finding.details)
            array.put(item)
        }
        root.put("findings", array)
        return root.toString()
    }
}

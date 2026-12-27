package com.example.riskchecker

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RiskReportJsonTest {

    @Test
    fun testToJsonFormat() {
        val time = System.currentTimeMillis()
        val findings = listOf(
            Finding("DEVELOPER_OPTIONS_ON", "MEDIUM", "Developer options are on", "Settings > System > Developer options"),
            Finding("CHECK_FAILED", "LOW", "Check failed", "SOME_CHECK")
        )
        val report = RiskReport(score = 80, scannedAt = time, findings = findings)

        val jsonStr = report.toJson()
        assertNotNull(jsonStr)

        val json = JSONObject(jsonStr)
        assertEquals(80, json.getInt("score"))
        assertEquals(time, json.getLong("scannedAt"))

        val array = json.getJSONArray("findings")
        assertEquals(2, array.length())

        val f1 = array.getJSONObject(0)
        assertEquals("DEVELOPER_OPTIONS_ON", f1.getString("id"))
        assertEquals("MEDIUM", f1.getString("severity"))
        assertEquals("Developer options are on", f1.getString("title"))
        assertEquals("Settings > System > Developer options", f1.getString("details"))

        val f2 = array.getJSONObject(1)
        assertEquals("CHECK_FAILED", f2.getString("id"))
        assertEquals("LOW", f2.getString("severity"))
        assertEquals("Check failed", f2.getString("title"))
        assertEquals("SOME_CHECK", f2.getString("details"))
    }
}

package com.example.riskchecker

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoreCalculatorTest {

    @Test
    fun testInitialScoreNoFindings() {
        val score = ScoreCalculator.calculateScore(emptyList())
        assertEquals(100, score)
    }

    @Test
    fun testDeductions() {
        val findings = listOf(
            Finding("1", "HIGH", "High Finding", "details"),
            Finding("2", "MEDIUM", "Medium Finding", "details"),
            Finding("3", "LOW", "Low Finding", "details")
        )
        // 100 - 30 - 15 - 5 = 50
        val score = ScoreCalculator.calculateScore(findings)
        assertEquals(50, score)
    }

    @Test
    fun testScoreFloorAtZero() {
        val findings = listOf(
            Finding("1", "HIGH", "High 1", "d"),
            Finding("2", "HIGH", "High 2", "d"),
            Finding("3", "HIGH", "High 3", "d"),
            Finding("4", "HIGH", "High 4", "d")
        )
        // 100 - 120 = -20, floored to 0
        val score = ScoreCalculator.calculateScore(findings)
        assertEquals(0, score)
    }
}

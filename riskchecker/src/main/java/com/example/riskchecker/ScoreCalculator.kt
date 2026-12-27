package com.example.riskchecker

/**
 * Pure Kotlin object for calculating device risk score.
 * Contains no Android framework dependencies.
 */
object ScoreCalculator {

    /**
     * Calculates score starting from 100, deducting:
     * - 30 points per HIGH severity finding
     * - 15 points per MEDIUM severity finding
     * - 5 points per LOW severity finding
     *
     * Result is floored at 0 (never below 0).
     */
    fun calculateScore(findings: List<Finding>): Int {
        var score = 100
        for (finding in findings) {
            when (finding.severity.uppercase()) {
                "HIGH" -> score -= 30
                "MEDIUM" -> score -= 15
                "LOW" -> score -= 5
            }
        }
        return maxOf(0, score)
    }
}

package com.example.riskchecker

/**
 * Data class representing a security check finding.
 *
 * @param id Unique identifier of the check (e.g. "DEVELOPER_OPTIONS_ON", "CHECK_FAILED")
 * @param severity Risk severity level ("HIGH", "MEDIUM", "LOW")
 * @param title Short descriptive title of the finding
 * @param details Detailed explanation or list of affected applications
 */
data class Finding(
    val id: String,
    val severity: String,
    val title: String,
    val details: String
)

package com.example.riskchecker

/**
 * Result data class returned when querying apps by permissions.
 *
 * @param apps List of matching applications found on the device.
 * @param unknownLabels List of input labels that were unrecognized.
 */
data class PermissionResult(
    val apps: List<AppInfo>,
    val unknownLabels: List<String>
)

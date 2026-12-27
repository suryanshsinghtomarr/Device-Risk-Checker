package com.example.riskchecker

import android.graphics.drawable.Drawable

/**
 * Represents information about an installed application matching permission queries.
 *
 * @param appName The human-readable application name.
 * @param packageName The unique application package identifier.
 * @param icon The application icon drawable, or null if unavailable.
 * @param matchedLabels Friendly labels or full permission names matched for this app.
 * @param isSystemApp True if the app is a system app or updated system app.
 */
data class AppInfo(
    val appName: String,
    val packageName: String,
    val icon: Drawable?,
    val matchedLabels: List<String>,
    val isSystemApp: Boolean
)

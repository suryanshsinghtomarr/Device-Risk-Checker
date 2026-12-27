package com.example.riskchecker

/**
 * Pure Kotlin object responsible for mapping friendly permission names and raw permission
 * strings to Android permission constants. Contains no Android framework imports.
 */
object PermissionMapper {

    // Friendly label table mapping to list of Android permission strings
    private val PERMISSION_TABLE: Map<String, List<String>> = mapOf(
        "Camera" to listOf("android.permission.CAMERA"),
        "Microphone" to listOf("android.permission.RECORD_AUDIO"),
        "Location" to listOf(
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION"
        ),
        "Contacts" to listOf("android.permission.READ_CONTACTS"),
        "SMS" to listOf(
            "android.permission.READ_SMS",
            "android.permission.RECEIVE_SMS",
            "android.permission.SEND_SMS"
        ),
        "Phone" to listOf(
            "android.permission.READ_PHONE_STATE",
            "android.permission.CALL_PHONE"
        ),
        "Draw over other apps" to listOf("android.permission.SYSTEM_ALERT_WINDOW")
    )

    /**
     * Target item representing a validated permission query.
     * @param displayLabel Label to display in AppInfo.matchedLabels (e.g. "Camera" or "android.permission.CAMERA")
     * @param permissions List of Android permission strings to match against installed apps
     */
    data class TargetQuery(
        val displayLabel: String,
        val permissions: List<String>
    )

    /**
     * Container for parsed input results.
     */
    data class ParsedInput(
        val targets: List<TargetQuery>,
        val unknownLabels: List<String>
    )

    /**
     * Trims leading/trailing spaces and collapses multiple spaces to a single space.
     */
    fun normalize(input: String): String {
        return input.trim().replace(Regex("\\s+"), " ")
    }

    /**
     * Parses user input labels into executable permission targets and unknown labels.
     */
    fun parseInputLabels(labels: List<String>): ParsedInput {
        val targets = mutableListOf<TargetQuery>()
        val unknownLabels = mutableListOf<String>()
        val seenKeys = mutableSetOf<String>()

        for (raw in labels) {
            val cleaned = normalize(raw)
            if (cleaned.isBlank()) continue

            // Deduplicate inputs ignoring case
            val lowerKey = cleaned.lowercase()
            if (!seenKeys.add(lowerKey)) continue

            if (cleaned.contains(".")) {
                // Input containing a dot is a full permission name
                val formattedPerm = if (cleaned.startsWith("android.permission.", ignoreCase = true)) {
                    "android.permission." + cleaned.substring("android.permission.".length).uppercase()
                } else {
                    cleaned
                }
                targets.add(TargetQuery(displayLabel = formattedPerm, permissions = listOf(formattedPerm)))
            } else {
                // Match against the table case-insensitively
                val tableEntry = PERMISSION_TABLE.entries.find { it.key.equals(cleaned, ignoreCase = true) }
                if (tableEntry != null) {
                    targets.add(TargetQuery(displayLabel = tableEntry.key, permissions = tableEntry.value))
                } else {
                    unknownLabels.add(cleaned)
                }
            }
        }

        return ParsedInput(targets = targets, unknownLabels = unknownLabels)
    }
}

package com.example.riskchecker

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import java.util.concurrent.Executors

/**
 * Main public API entry point for Device Risk Checker.
 */
class RiskChecker(context: Context) {

    // Store applicationContext internally to prevent Activity leak
    private val appContext: Context = context.applicationContext

    // Background thread executor for async scanning operations
    private val executor = Executors.newSingleThreadExecutor()

    // Main thread handler for posting callbacks back to host UI
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Scans installed applications for requested permissions matching the provided labels.
     *
     * @param labels List of friendly permission names (e.g. "Camera") or full permission strings.
     * @return PermissionResult containing matched apps and unrecognized input labels.
     */
    fun getAppsByPermissions(labels: List<String>): PermissionResult {
        return try {
            val parsedInput = PermissionMapper.parseInputLabels(labels)
            if (parsedInput.targets.isEmpty()) {
                return PermissionResult(apps = emptyList(), unknownLabels = parsedInput.unknownLabels)
            }

            val pm = appContext.packageManager
            val packages: List<PackageInfo> = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
                }
            } catch (e: Exception) {
                emptyList()
            }

            val matchedApps = mutableListOf<AppInfo>()

            for (pkg in packages) {
                try {
                    val requestedPermissions = pkg.requestedPermissions ?: continue
                    val requestedSet = requestedPermissions.map { it.uppercase() }.toSet()

                    val matchedLabelsForApp = mutableListOf<String>()

                    for (target in parsedInput.targets) {
                        val hasPermission = target.permissions.any { perm ->
                            requestedSet.contains(perm.uppercase())
                        }
                        if (hasPermission) {
                            matchedLabelsForApp.add(target.displayLabel)
                        }
                    }

                    if (matchedLabelsForApp.isNotEmpty()) {
                        val appInfo = pkg.applicationInfo
                        val appName = if (appInfo != null) {
                            pm.getApplicationLabel(appInfo).toString()
                        } else {
                            pkg.packageName
                        }
                        val icon = if (appInfo != null) {
                            try {
                                pm.getApplicationIcon(appInfo)
                            } catch (e: Exception) {
                                null
                            }
                        } else {
                            null
                        }

                        val isSystem = if (appInfo != null) {
                            (appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
                        } else {
                            false
                        }

                        matchedApps.add(
                            AppInfo(
                                appName = appName,
                                packageName = pkg.packageName,
                                icon = icon,
                                matchedLabels = matchedLabelsForApp,
                                isSystemApp = isSystem
                            )
                        )
                    }
                } catch (e: Exception) {
                    // Ignore exception for individual app so a failure on one app does not lose others
                    continue
                }
            }

            val sortedApps = matchedApps.sortedBy { it.appName.lowercase() }
            PermissionResult(apps = sortedApps, unknownLabels = parsedInput.unknownLabels)
        } catch (e: Exception) {
            // Entire library call catches exceptions to avoid throwing into the host application
            PermissionResult(apps = emptyList(), unknownLabels = emptyList())
        }
    }

    /**
     * Opens the system settings screen for the specified application package.
     *
     * @param packageName Package name of the application to open settings for.
     * @return true if app exists and settings screen was launched; false otherwise.
     */
    fun openAppSettings(packageName: String): Boolean {
        return try {
            if (packageName.isBlank()) return false
            val pm = appContext.packageManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }

            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            appContext.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Executes security risk checks on a background thread and posts the resulting RiskReport to the main thread.
     *
     * @param onResult Callback function invoked on the main thread with the computed RiskReport.
     */
    fun scan(onResult: (RiskReport) -> Unit) {
        executor.execute {
            val report = try {
                val findings = runAllChecks()
                val score = ScoreCalculator.calculateScore(findings)
                RiskReport(
                    score = score,
                    scannedAt = System.currentTimeMillis(),
                    findings = findings
                )
            } catch (e: Exception) {
                RiskReport(
                    score = 100,
                    scannedAt = System.currentTimeMillis(),
                    findings = listOf(
                        Finding(
                            id = "CHECK_FAILED",
                            severity = "LOW",
                            title = "Scan failed",
                            details = e.message ?: "Unknown error during scan execution"
                        )
                    )
                )
            }

            mainHandler.post {
                onResult(report)
            }
        }
    }

    /**
     * Runs each check in its own try/catch block.
     * If a check throws, adds a CHECK_FAILED finding with severity LOW and details naming that check.
     */
    private fun runAllChecks(): List<Finding> {
        val findings = mutableListOf<Finding>()

        val checkRunners: List<Pair<String, () -> Finding?>> = listOf(
            "DEVELOPER_OPTIONS_ON" to { checkDeveloperOptions() },
            "USB_DEBUGGING_ON" to { checkUsbDebugging() },
            "NO_SCREEN_LOCK" to { checkNoScreenLock() },
            "ACCESSIBILITY_APPS" to { checkAccessibilityApps() },
            "OVERLAY_APPS" to { checkOverlayApps() }
        )

        for ((checkId, checkFunc) in checkRunners) {
            try {
                val finding = checkFunc()
                if (finding != null) {
                    findings.add(finding)
                }
            } catch (e: Exception) {
                findings.add(
                    Finding(
                        id = "CHECK_FAILED",
                        severity = "LOW",
                        title = "Check failed",
                        details = checkId
                    )
                )
            }
        }

        return findings
    }

    private fun checkDeveloperOptions(): Finding? {
        val enabled = Settings.Global.getInt(
            appContext.contentResolver,
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
            0
        ) == 1
        return if (enabled) {
            Finding(
                id = "DEVELOPER_OPTIONS_ON",
                severity = "MEDIUM",
                title = "Developer options are on",
                details = "Settings > System > Developer options"
            )
        } else null
    }

    private fun checkUsbDebugging(): Finding? {
        val enabled = Settings.Global.getInt(
            appContext.contentResolver,
            Settings.Global.ADB_ENABLED,
            0
        ) == 1
        return if (enabled) {
            Finding(
                id = "USB_DEBUGGING_ON",
                severity = "MEDIUM",
                title = "USB debugging is on",
                details = "Settings > Developer options > USB debugging"
            )
        } else null
    }

    private fun checkNoScreenLock(): Finding? {
        val km = appContext.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            ?: throw IllegalStateException("KeyguardManager unavailable")
        return if (!km.isDeviceSecure) {
            Finding(
                id = "NO_SCREEN_LOCK",
                severity = "MEDIUM",
                title = "No screen lock set",
                details = "Settings > Security > Screen lock"
            )
        } else null
    }

    private fun checkAccessibilityApps(): Finding? {
        val enabledServices = Settings.Secure.getString(
            appContext.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return null

        if (enabledServices.isBlank()) return null

        val pm = appContext.packageManager
        val hostPackage = appContext.packageName
        val appNames = mutableSetOf<String>()

        val components = enabledServices.split(":")
        for (comp in components) {
            if (comp.isBlank()) continue
            val pkgName = comp.split("/").firstOrNull()?.trim() ?: continue
            if (pkgName == hostPackage) continue

            val appInfo = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkgName, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkgName, 0)
                }
            } catch (e: Exception) {
                null
            } ?: continue

            val isSystem = (appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
            if (!isSystem) {
                val label = pm.getApplicationLabel(appInfo).toString()
                appNames.add(label)
            }
        }

        if (appNames.isEmpty()) return null

        val detailsString = appNames.sorted().joinToString(", ")
        return Finding(
            id = "ACCESSIBILITY_APPS",
            severity = "HIGH",
            title = "Active accessibility services",
            details = detailsString
        )
    }

    private fun checkOverlayApps(): Finding? {
        val pm = appContext.packageManager
        val hostPackage = appContext.packageName

        val packages: List<PackageInfo> = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        } catch (e: Exception) {
            emptyList()
        }

        val appNames = mutableSetOf<String>()

        for (pkg in packages) {
            if (pkg.packageName == hostPackage) continue
            val appInfo = pkg.applicationInfo ?: continue

            val isSystem = (appInfo.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
            if (isSystem) continue

            val reqPerms = pkg.requestedPermissions ?: continue
            val requestsOverlay = reqPerms.any { it.equals("android.permission.SYSTEM_ALERT_WINDOW", ignoreCase = true) }

            if (requestsOverlay) {
                val label = pm.getApplicationLabel(appInfo).toString()
                appNames.add(label)
            }
        }

        if (appNames.isEmpty()) return null

        val detailsString = appNames.sorted().joinToString(", ")
        return Finding(
            id = "OVERLAY_APPS",
            severity = "MEDIUM",
            title = "Apps can draw over other apps",
            details = detailsString
        )
    }
}

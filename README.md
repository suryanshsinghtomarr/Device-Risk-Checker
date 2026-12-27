# Device Risk Checker
## How to run

To compile the application and build the library AAR package:
- Windows:
  `gradlew.bat assembleDebug`
- Linux / macOS:
  `./gradlew assembleDebug`

To execute all unit tests:
- Windows:
  `gradlew.bat test`
- Linux / macOS:
  `./gradlew test`

After building, the library AAR artifact is available at:
`riskchecker/build/outputs/aar/riskchecker-debug.aar`

## Project structure

- `settings.gradle.kts`: Root Gradle settings configuring `:samplehost` and `:riskchecker` modules.
- `build.gradle.kts`: Root Gradle build script declaring AGP and plugin aliases.
- `gradle.properties`: Project build configuration and JVM options.
- `gradle/libs.versions.toml`: Centralized version catalog for dependencies and plugins.
- `gradlew`: Unix Gradle wrapper shell script.
- `gradlew.bat`: Windows Gradle wrapper batch script.
- `.gitignore`: Git exclusion rules for build outputs, IDE settings, and local properties.
- `samplehost/`: Sample host application module consuming the riskchecker library.
  - `samplehost/build.gradle.kts`: Build configuration for the samplehost application module.
  - `samplehost/src/main/AndroidManifest.xml`: Android manifest for the host application.
  - `samplehost/src/main/java/com/example/bugsmirror/MainActivity.kt`: Main host Activity managing risk scanning and permission search UI.
  - `samplehost/src/main/java/com/example/bugsmirror/FindingAdapter.kt`: RecyclerView adapter rendering security risk findings.
  - `samplehost/src/main/java/com/example/bugsmirror/AppInfoAdapter.kt`: RecyclerView adapter rendering matched application results.
  - `samplehost/src/main/res/layout/activity_main.xml`: Scrollable XML layout for MainActivity with window insets support.
  - `samplehost/src/main/res/layout/item_finding.xml`: XML item layout for security finding cards.
  - `samplehost/src/main/res/layout/item_app_info.xml`: XML item layout for matched application result cards.
- `riskchecker/`: Android library module providing device security scanning and permission querying.
  - `riskchecker/build.gradle.kts`: Build configuration for the riskchecker library module.
  - `riskchecker/consumer-rules.pro`: ProGuard consumer rules keeping public library APIs.
  - `riskchecker/src/main/AndroidManifest.xml`: Library manifest containing package visibility queries.
  - `riskchecker/src/main/java/com/example/riskchecker/RiskChecker.kt`: Main entry API providing getAppsByPermissions, openAppSettings, and scan.
  - `riskchecker/src/main/java/com/example/riskchecker/PermissionMapper.kt`: Pure Kotlin object for permission table lookup and label parsing.
  - `riskchecker/src/main/java/com/example/riskchecker/PermissionResult.kt`: Data class containing matched apps and unknown input labels.
  - `riskchecker/src/main/java/com/example/riskchecker/AppInfo.kt`: Data class representing an installed app matching permission queries.
  - `riskchecker/src/main/java/com/example/riskchecker/Finding.kt`: Data class representing a security check finding.
  - `riskchecker/src/main/java/com/example/riskchecker/RiskReport.kt`: Data class holding score, timestamp, findings, and JSON output method.
  - `riskchecker/src/main/java/com/example/riskchecker/ScoreCalculator.kt`: Pure Kotlin score calculator floored at 0.
  - `riskchecker/src/test/java/com/example/riskchecker/PermissionMapperTest.kt`: Unit tests for permission mapper and input normalization.
  - `riskchecker/src/test/java/com/example/riskchecker/ScoreCalculatorTest.kt`: Unit tests for score calculator and floor at 0.
  - `riskchecker/src/test/java/com/example/riskchecker/RiskReportJsonTest.kt`: Unit tests for RiskReport JSON serialization.

## What works and what does not
## How AI helped
## Questions
## Video

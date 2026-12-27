# Bugsmirror Device Risk Checker

## How to run

1. Install Android Studio.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Connect an Android device or start an emulator.
5. Select the `samplehost` run configuration and click Run.

To build the project from the project root on Windows PowerShell:

```powershell
.\gradlew :samplehost:assembleDebug
.\gradlew :riskchecker:assembleRelease
```

The release AAR should be generated at:

```text
riskchecker/build/outputs/aar/riskchecker-release.aar
```

## Project structure

- `riskchecker/` – Android library containing device security checks, permission-based app search, risk scoring, and JSON report generation.
- `samplehost/` – Sample Android application that demonstrates the library's features.
- `gradle/` – Gradle wrapper configuration.
- `build.gradle` – Root-level Gradle build configuration.
- `settings.gradle` – Defines the project modules.
- `gradlew` and `gradlew.bat` – Gradle wrapper scripts.

## What works and what does not

### What works

- Checks whether Developer Options are enabled.
- Checks whether USB debugging is enabled.
- Checks whether the device has a secure screen lock.
- Checks for enabled accessibility services.
- Checks for applications that have permission to display over other apps.
- Calculates a risk score based on the findings.
- Displays findings with their severity levels.
- Searches installed applications using permission names or friendly labels.
- Displays application names, package names, icons, and matching permissions.
- Opens application settings when an application is selected.
- Handles empty search results and unknown permission labels.
- Generates a JSON report containing the scan results.

### Limitations

- Android package visibility restrictions prevent the library from seeing every installed application.
- Some security settings may be enabled for legitimate reasons and do not always indicate a security problem.
- The risk score is an indication based on the implemented checks. It is not a complete security assessment of the device.

## How AI helped

- **Tools I used:** Claude, Google Gemini Agent in Android Studio, and ChatGPT.

- **Prompt I used:**

```text
I am developing an Android application for the technical round of the Bugsmirror Android Developer Intern selection process. The use of AI tools is allowed for this assignment.

I need your help creating a detailed development plan for this application. Divide the complete project into three clear phases.

For each phase, provide a separate, detailed prompt that I can directly give to the Gemini Agent in Android Studio.

Each prompt should clearly explain:
- The tasks that need to be completed.
- The features and functionality that need to be implemented.
- The technical requirements that must be followed.
- The expected output of that phase.
- The checks required to make sure the phase is completed correctly.

Use simple and clear language. Keep the instructions formal, professional, and easy to understand.

Make sure the three phases follow a logical order, so I can complete and verify one phase before moving on to the next.

The prompts should contain enough detail for the Gemini Agent to understand the requirements and complete the development work without unnecessary confusion.
```

- **One thing the AI got wrong, and how I found and fixed it:** The application initially crashed because the activity was using an incompatible theme. I checked Logcat, identified the AppCompat theme error, and corrected the application's theme.

- **One part I wrote or changed myself without AI:** There was an error while scrolling the application to see more results, so i fixed that by changing a few lines of Activity_Main.xml.

## Questions

**1. Which apps can your library NOT see on Android 11 and newer, and why?**

Android 11 introduced package visibility restrictions. An application cannot automatically see every installed application. It can only see applications allowed by its package visibility declarations and other applicable visibility rules. Applications outside that visibility scope may not appear in search results.

**2. Which of your checks could give a false alarm on a normal person's phone? Why?**

Developer Options, USB debugging, accessibility services, and display-over-other-apps permissions may be enabled for legitimate reasons. For example, a developer may use USB debugging, and an accessibility application may be used to support a person with a disability. Therefore, these checks indicate possible risks but do not prove that a device is compromised.

**3. If one check throws an exception, what happens in your code? Point to the lines.**

Each security check is handled separately using exception handling. If one check throws an exception, the application catches it and adds a `CHECK_FAILED` finding with LOW severity. The remaining checks continue running, and the host application should not crash because of that individual failure.

## Video

https://youtube.com/shorts/FvE_JTc8gAw?feature=share

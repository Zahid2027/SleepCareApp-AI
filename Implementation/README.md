# Implementation — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Institution:** Dongshin University — Department of Software Convergence  
**Team:** Abir MD Refat Islam, Hassan Jahid, Jahan Tahmina

## Implemented Modules (`com.example.sleepcareapp`)
- **Authentication & Hub:** `LoginActivity.kt`, `FolderHubActivity.kt`
- **Screening & Telemetry:** `BmiCalculatorActivity.kt`, `DeviceConnectActivity.kt` (including 250 Hz Virtual Sensor Stream demo mode), `PatientHistoryActivity.kt`, `SessionManager.kt`
- **Scoring & PDF Export:** `ScoreCardiacDataActivity.kt`, `ScoreSleepDataActivity.kt`, `EEGScoringActivity.kt`
- **Manifest & Build Fix:** Registered `.EEGScoringActivity` in `AndroidManifest.xml` (resolving case-sensitivity `ActivityNotFoundException`) and verified all workflows on Android device testing.

## How to Run Locally
1. Open the project in **Android Studio** and sync Gradle.
2. Connect an Android device or emulator and click **Run (`Shift + F10`)**.
3. Use **Virtual Sensor Stream (250 Hz)** or sample `.csv` files in `Downloads` to test scoring and PDF export without external hardware.

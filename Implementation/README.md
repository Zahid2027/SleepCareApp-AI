# Implementation — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Institution:** Dongshin University — Department of Software Convergence  
**Team Members:** Abir MD Refat Islam, Hassan Jahid, Jahan Tahmina  
**Platform:** Android (Kotlin, XML Layouts, On-Device DSP & PDF Export)

---

## 1. Implemented Source & Layout Files
- **Kotlin Source (`java/com/example/sleepcareapp/`):**
  - `LoginActivity.kt`, `FolderHubActivity.kt`, `DashboardActivity.kt`
  - `BmiCalculatorActivity.kt`, `DeviceActivationManager.kt`, `DeviceConnectActivity.kt`, `PatientHistoryActivity.kt`, `SessionManager.kt`
  - `CardiacStudyActivity.kt`, `ScoreCardiacDataActivity.kt`, `ScoreSleepDataActivity.kt`, `EEGScoringActivity.kt`
  - `ui/` UI theme and view/state support files
- **XML Screen Layouts (`res/layout/`):**
  - `activity_login.xml`, `activity_folder_hub.xml`, `activity_dashboard.xml`
  - `activity_bmi_calculator.xml`, `activity_device_connect.xml`, `activity_device_connection.xml`, `activity_patient_history.xml`
  - `activity_cardiac_study.xml`, `activity_score_cardiac_data.xml`, `activity_score_sleep_data.xml`, `activity_eeg_scoring.xml`
- **App Manifest (`AndroidManifest.xml`):** Activity declarations (including `.EEGScoringActivity`) and permissions.

---

## 2. Key Integration & Verification Notes
- **Manifest Activity Registration (`AndroidManifest.xml`):** Fixed an activity class-name casing mismatch (`EEGScoringActivity`) identified during device testing and verified launch stability.
- **Session & Screening Flow:** `SessionManager` persists patient demographics, BMI/OSA risk screening, and protocol details across screens and auto-populates exported clinical PDF reports.
- **Hardware-Free Testing:** Verified end-to-end flows (`TC-01`–`TC-07`) on Android hardware using the 250 Hz virtual telemetry stream and sample signal datasets.

---

## 3. How to Build and Run Locally
1. Open the project in **Android Studio** and allow Gradle sync to complete.
2. Connect a physical Android device or start an emulator.
3. Click **Run** (`Shift + F10`) to build and launch **SleepCare AI**.

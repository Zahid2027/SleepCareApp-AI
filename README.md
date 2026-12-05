# SleepCare AI — Mobile Clinical Screening & Edge-DSP Application

**SleepCare AI** is an Android-based mobile clinical screening and on-device Digital Signal Processing (Edge-DSP) prototype developed for the **Department of Software Convergence** at **Dongshin University**. The application integrates anthropometric OSA risk screening, 250 Hz virtual sensor telemetry, persistent patient session management, and offline physiological signal scoring (ECG, Sleep Apnea AHI, and EEG sleep staging) with automated clinical PDF report generation.

- **Live Landing Page:** https://zahid2027.github.io/SleepCareApp-AI/
- **GitHub Repository:** https://github.com/Zahid2027/SleepCareApp-AI

---

## SDLC Repository Structure

| Folder | Description |
| :--- | :--- |
| **[`Planning/`](./Planning)** | Project governance across `System Request`, `Feasibility Analysis`, `Staffing Plan`, `Project Standards` (RTM), and `Risk Assessment`. |
| **[`Analysis/`](./Analysis)** | Problem domain analysis, `250 Hz` signal acquisition specifications, and clinical screening thresholds (`HR`, `HRV`, `AHI`, `SpO2`, EEG bands). |
| **[`Design/`](./Design)** | Penpot-aligned UI baseline wireframes (`v1_01`–`v1_06`), interactive `mockup.html` board, navigation architecture, and UI refinement plan. |
| **[`Implementation/`](./Implementation)** | Clean Android Kotlin source files (`java/com/example/sleepcareapp/`), XML screen layouts (`res/layout/`), and `AndroidManifest.xml`. |

---

## Core Modules & System Architecture

- **Clinical Hub & Authentication (`LoginActivity.kt`, `FolderHubActivity.kt`, `DashboardActivity.kt`):**
  - Provides structured 3×3 diagnostic module navigation and built-in clinical threshold reference dialogs.
- **Anthropometric & OSA Risk Screening (`BmiCalculatorActivity.kt`):**
  - Multi-unit BMI calculation (`cm`, `m`, `ft/in`) paired with optional STOP-BANG obstructive sleep apnea risk markers.
- **Telemetry Setup & Session Persistence (`DeviceConnectActivity.kt`, `DeviceActivationManager.kt`, `PatientHistoryActivity.kt`, `SessionManager.kt`):**
  - Supports Bluetooth, Wireless IP, and a hardware-free **250 Hz Virtual Sensor Stream** demo mode alongside centralized `SessionManager` (`SharedPreferences`) patient state across all screens and exported PDFs.
- **Cardiac ECG & HRV Scoring (`CardiacStudyActivity.kt`, `ScoreCardiacDataActivity.kt`):**
  - Parses `.csv`/`.edf`/`.txt` or virtual 250 Hz ECG streams to render waveforms, detect R-peaks, compute BPM and HRV (`SDNN`), and export patient-linked PDF reports.
- **Sleep Apnea & Respiration Scoring (`ScoreSleepDataActivity.kt`):**
  - Evaluates obstructive apnea/hypopnea events, Apnea-Hypopnea Index (`AHI/hr`), and minimum `SpO2` levels with clinical PDF export.
- **EEG Spectral & Sleep Stage Analysis (`EEGScoringActivity.kt`):**
  - Performs on-device Discrete Fourier Transform (DFT) band power decomposition (`Delta 0.5–4 Hz`, `Theta 4–8 Hz`, `Alpha 8–13 Hz`, `Beta 13–30 Hz`) to classify sleep stages and generate PDF reports.

---

## Project Team

| Student ID | Team Member | Role & Contributions |
| :--- | :--- | :--- |
| **2577521** | **Abir Md Refat Islam** | System Architecture, Android UI & Kotlin Modules (`BMI/OSA`, `Telemetry`, `Cardiac`, `Sleep`, `EEG`), Edge-DSP & PDF Reporting, SDLC Traceability & Risk Governance |
| **2577530** | **Hasan Zahid** | Core Module Integration, Universal File Ingestion & Signal Dataset Validation, Repository & Testing Support |
| **2577523** | **Jahan Tahmina** | UI/UX & Clinical Workflow Review, Multi-Modal Visualization & Presentation Preparation, SDLC Documentation |

---

## Tech Stack & Build Setup
- **Language & Platform:** Kotlin, Android SDK (XML Layouts, Native Canvas & `PdfDocument` API, `SharedPreferences`)
- **Signal Processing:** On-device time-domain ECG R-peak/HRV & DFT spectral EEG analysis (`250 Hz` sampling)
- **Quick Start:** Open the project in **Android Studio**, sync Gradle, and run on a physical Android device or emulator (`Shift + F10`). Use **Virtual Sensor Stream (250 Hz)** or local `.csv` files to test all modules offline.

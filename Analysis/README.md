# Analysis & Requirements Engineering — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Institution:** Dongshin University — Department of Software Convergence  
**Team Members:** Abir MD Refat Islam (2577521), Hassan Zahid (2577530), Jahan Tahmina (2577523)

---

## 1. Stakeholder & User Roles
- **Primary User (Clinical Screener / Evaluator):** Enters patient intake data, runs anthropometric and signal screening modules, reviews physiological biomarkers, and exports clinical PDF summaries.
- **Secondary Consumer (Reviewing Physician):** Reviews the exported patient-linked PDF report (`Cardiac`, `Sleep Apnea`, or `EEG`) to determine whether formal hospital polysomnography (PSG) is warranted.

---

## 2. Functional Requirements (`REQ-01` – `REQ-08`)
- **`REQ-01` (Workspace & Navigation):** The system shall provide authenticated login (`LoginActivity`) and a 3×3 diagnostic module hub (`FolderHubActivity`) with built-in clinical threshold reference dialogs.
- **`REQ-02` (Multi-Format Data Ingestion):** The system shall allow users to browse local device storage and import offline `.csv`, `.edf`, and `.txt` physiological signal recordings.
- **`REQ-03` (Anthropometric & OSA Pre-Screening):** The system shall calculate BMI across `cm`, `m`, and `ft/in` units and combine it with optional STOP-BANG markers to classify OSA risk (`BmiCalculatorActivity`).
- **`REQ-04` (Telemetry Configuration & Virtual Stream):** The system shall support Bluetooth, Wireless IP (`IP:Port`), and a deterministic **250 Hz Virtual Sensor Stream** (`DeviceConnectActivity`) for hardware-free testing.
- **`REQ-05` (Unified Session Persistence):** The system shall persist active patient ID, demographics, BMI/OSA risk tier, and telemetry protocol across all screens via `SessionManager` (`SharedPreferences`).
- **`REQ-06` (Cardiac ECG & HRV Analytics):** The system shall render a 250 Hz Lead II ECG waveform, detect R-peaks, compute heart rate (`BPM`) and time-domain HRV (`SDNN`), and flag rhythm anomalies (`ScoreCardiacDataActivity`).
- **`REQ-07` (Sleep Apnea & EEG Spectral Analysis):** The system shall quantify apnea/hypopnea events (`AHI/hr`) and minimum `SpO2` (`ScoreSleepDataActivity`), and execute on-device Discrete Fourier Transform (DFT) decomposition across `Delta`, `Theta`, `Alpha`, and `Beta` bands (`EEGScoringActivity`).
- **`REQ-08` (Clinical PDF Export):** The system shall generate structured, patient-linked diagnostic PDF reports and save them directly to the device `Downloads/` directory via Android's native `PdfDocument` API.

---

## 3. Non-Functional Requirements (`NFR-01` – `NFR-04`)
- **`NFR-01` (Offline Privacy & Zero Cloud Latency):** All signal processing, waveform rendering, and PDF generation must execute 100% locally on the Android device without transmitting patient biometrics to external servers.
- **`NFR-02` (Sampling Consistency):** Signal windowing and spectral frequency calculations must standardize around a **250 Hz** sampling rate across virtual and file-based inputs.
- **`NFR-03` (Fault Tolerance & Input Validation):** Malformed, empty, or non-numeric `.csv`/`.edf`/`.txt` files must be caught via defensive exception handling (`try-catch`) with clear user feedback rather than application crashes.
- **`NFR-04` (Clinical Explainability):** Automated screening outputs must use transparent, rule-based medical thresholds and include clear pre-screening disclaimers.

---

## 4. Core End-to-End Use Case (`UC-01`: Complete Screening & Report Export)
1. **Actor:** Clinical Screener / Evaluator
2. **Precondition:** SleepCare AI is installed on an Android device.
3. **Main Flow:**
   1. User signs in and opens the 3×3 Diagnostic Hub.
   2. User records patient details (`PatientHistoryActivity`) and computes BMI/OSA risk (`BmiCalculatorActivity`); `SessionManager` stores the context.
   3. User activates the **250 Hz Virtual Sensor Stream** (`DeviceConnectActivity`) or selects an offline `.csv`/`.edf`/`.txt` dataset.
   4. User executes Cardiac, Sleep Apnea, or EEG scoring to view calculated biomarkers against clinical thresholds.
   5. User exports the clinical PDF report to `Downloads/`.

---

## 5. Signal & Clinical Reference Thresholds
- **Cardiac (`250 Hz` ECG):** Normal HR `60–100 BPM` | Bradycardia `< 60 BPM` | Tachycardia `> 100 BPM` | Low HRV Flag `SDNN < 20 ms`
- **Sleep Respiration:** Normal `AHI < 5/hr` | Mild `5–15/hr` | Moderate `15–30/hr` | Severe `> 30/hr` | Hypoxemia Alert `SpO2 < 90%`
- **EEG Spectral Bands (DFT):** `Delta (0.5–4 Hz)` Deep N3 | `Theta (4–8 Hz)` Light N1/N2 | `Alpha (8–13 Hz)` Relaxed Wake | `Beta (13–30 Hz)` Active Wake

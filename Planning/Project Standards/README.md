# Project Standards & Traceability — SleepCare AI

This folder defines the engineering, clinical threshold, and requirements traceability standards governing **SleepCare AI** (Dongshin University, Dept. of Software Convergence).

## Included Files
- **`rtm_matrix.pdf`** — Formal PDF export of the Requirements Traceability Matrix (`REQ-01` through `REQ-08`)
- **`rtm_matrix.png`** — High-resolution table screenshot for quick review

## Engineering & Clinical Standards Applied
- **Requirements Traceability (`REQ-01`–`REQ-08`):** 100% (8/8) functional requirements mapped across Kotlin activities, test cases (`TC-01`–`TC-07`), and verified device captures (`01_`–`12_`).
- **Signal Acquisition & DSP Standard:** Standardized `250 Hz` virtual telemetry and `.csv`/`.edf`/`.txt` ingestion for ECG R-peak/HRV analysis, sleep AHI/SpO2 scoring, and DFT EEG frequency-band decomposition (`Delta 0.5–4 Hz`, `Theta 4–8 Hz`, `Alpha 8–13 Hz`, `Beta 13–30 Hz`).
- **Clinical Screening Cutoffs:** Resting HR (`60–100 BPM`), low HRV (`SDNN < 20 ms`), STOP-BANG OSA risk stratification, and AHI severity tiers (`< 5 Normal`, `5–15 Mild`, `> 30 Severe`).
- **Documentation & Repository Standard:** Clean modular Android architecture (`com.example.sleepcareapp`), patient-linked clinical PDF reporting, and structured SDLC version control.

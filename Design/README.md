# Design & UI Mockups — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Institution:** Dongshin University — Department of Software Convergence  
**Team Members:** Abir MD Refat Islam, Hassan Jahid, Jahan Tahmina  
**Date:** December 5, 2026

---

## 1. Design Goals & Visual Principles
- **Clarity & Clinical Readability:** High-contrast layouts with clear typography, structured cards, and immediate visibility of physiological metrics, risk tiers, and exported report actions.
- **Minimal Hardware Friction:** Supports both external connection options (Bluetooth / Wireless IP) and a one-tap **250 Hz Virtual Sensor Stream (Defense Demo Mode)** so workflows can be demonstrated without physical sensors.
- **Session Continuity:** Uses a centralized `SessionManager` (`SharedPreferences`) so patient identity, demographics, BMI/OSA risk screening, and acquisition settings stay linked across modules and auto-populate exported PDF reports.

---

## 2. Application Navigation & Screen Flow
1. **Authentication (`LoginActivity`):** Entry point (`01_login_screen.jpg`) leading into the main workspace.
2. **Diagnostic Folder Hub (`FolderHubActivity`):** 3×3 module grid (`02_dashboard_hub.jpg`) providing direct access to:
   - **Screening & Setup:** `BMI & OSA Risk Score`, `Sleep Study Telemetry`, `Cardiac Study Screening`, and `Patient Log / History`
   - **Signal Scoring & Export:** `Score Sleep` (AHI & SpO2), `Score Cardiac` (ECG Lead II, R-peaks, BPM, HRV), and `Score EEG` (DFT spectral bands & sleep stage)
   - **Reference & Reports:** `PDF Reports` and `Thresholds` (`12_clinical_thresholds_dialog.jpg`)
3. **Anthropometric & Telemetry Intake:** Multi-unit BMI + STOP-BANG OSA calculator (`03_bmi_osa_calculator.jpg`), 250 Hz virtual telemetry setup (`04_telemetry_demo_mode.jpg`), and patient intake (`05_patient_intake_history.jpg`).
4. **Edge-DSP Scoring & Clinical PDF Export:** On-device analysis and PDF generation for Cardiac (`06_cardiac_ecg_scoring.jpg` $\rightarrow$ `07_cardiac_pdf_report.jpg`), Sleep Apnea (`08_sleep_apnea_scoring.jpg` $\rightarrow$ `09_sleep_pdf_report.jpg`), and Neuro-EEG (`10_eeg_spectral_scoring.jpg` $\rightarrow$ `11_eeg_pdf_report.jpg`).

---

## 3. Design Folder Contents
- **`README.md`** — Design overview, workflow architecture, and file index
- **`mockup_preview.png`** — Visual board capturing the 3-stage clinical UI and workflow layout
- **`sleepcare_mockups.html`** — Interactive/browser mockup showcase organizing the verified UI screens by stage
- **Key Screen & Report Captures:**
  - `02_dashboard_hub.jpg` — 3×3 Clinical Diagnostic Hub
  - `03_bmi_osa_calculator.jpg` — BMI & STOP-BANG OSA Risk Calculator
  - `04_telemetry_demo_mode.jpg` — 250 Hz Virtual Telemetry Setup
  - `05_patient_intake_history.jpg` — Patient Intake & History Screen
  - `07_cardiac_pdf_report.jpg` (and/or `09_sleep_pdf_report.jpg`, `11_eeg_pdf_report.jpg`) — Patient-linked clinical PDF output examples

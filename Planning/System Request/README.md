# System Request — SleepCare AI

- **Project Name:** SleepCare AI — Mobile Clinical Screening & Edge-DSP Application
- **Project Sponsor / Course:** Department of Software Convergence, Dongshin University
- **Submitted By:** Abir MD Refat Islam, Hassan Jahid, and Jahan Tahmina (Team)

## Business & Clinical Need
Early screening for Obstructive Sleep Apnea (OSA), nocturnal cardiac arrhythmias, and sleep-stage disturbances typically requires expensive, stationary polysomnography (PSG) equipment. There is a clear need for a portable, offline-capable mobile screening prototype that integrates anthropometric risk assessment with on-device physiological signal scoring and structured clinical reporting.

## Core System Scope
1. **Clinical Navigation & Authentication:** Secure sign-in and 3×3 diagnostic module hub.
2. **Anthropometric & OSA Screening:** Multi-unit BMI calculator (`cm`, `m`, `ft/in`) with optional STOP-BANG apnea markers.
3. **Telemetry & Session Management:** Bluetooth/Wireless IP setup, 250 Hz virtual sensor demo mode, and persistent patient session binding (`SessionManager`).
4. **On-Device DSP Scoring & PDF Reporting:** Automated ECG waveform/HRV scoring, sleep apnea AHI/SpO2 evaluation, EEG spectral band decomposition, and patient-linked clinical PDF exports.

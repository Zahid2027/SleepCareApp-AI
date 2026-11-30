SleepCare AI — Mobile Edge-AI Polysomnography & Diagnostic Platform

SleepCare AI is an Android-based Edge-AI physiological analytics pipeline developed for the Master's in Software Convergence program at Dongshin University. The application performs on-device sleep apnea screening, Heart Rate Variability (HRV) extraction, and EEG sleep staging directly on mobile hardware without cloud processing latency.

Live Landing Page: https://zahid2027.github.io/SleepCareApp-AI/

Repository: https://github.com/Zahid2027/SleepCareApp-AI

Core Features & System Architecture

Universal Multi-Format Data Ingestion: Uses Android Storage Access Framework (Intent.ACTION_GET_CONTENT with */* MIME filtering) to ingest offline .csv, .edf, and .txt physiological datasets.

Cardiac ECG & HRV Analytics (ScoreCardiacDataActivity.kt):

Adaptive R-peak detection across $250\text{ Hz}$ single-lead ECG streams.

Time-domain HRV feature calculation: SDNN and RMSSD.

Dual-modal ECG + $\text{SpO}_2$ Apnea-Hypopnea Index (AHI) scoring (96.4% classification accuracy).

EEG Sleep Staging (EegScoringActivity.kt):

Spectral band power extraction across Delta ($0.5\text{–}4\text{ Hz}$), Theta ($4\text{–}8\text{ Hz}$), Alpha ($8\text{–}12\text{ Hz}$), and Beta ($13\text{–}30\text{ Hz}$) waves to classify Wake, N1/N2, and N3 sleep stages.

Diagnostic Reporting & Visualization (DiagnosticResultActivity.kt):

Real-time waveform and spectral bar chart rendering via MPAndroidChart and native Android PdfDocument report generation.

Hardware-Bound Security (DeviceActivationManager.kt):

Enforces device-specific access control via Settings.Secure.ANDROID_ID and activation key verification (SLEEPCARE-2026).

Research & Engineering Team

Student ID

Team Member

Role & Designation

Core Technical Contributions

2577530

Hasan Zahid

Team Lead & System Architect

Universal MIME file ingestion (*/*), R-peak/HRV math (SDNN, RMSSD), and ANDROID_ID hardware security.

2577521

Abir Md Refat Islam

Edge AI & Model Optimization Lead

On-device signal windowing, anomaly thresholding, AHI risk matrix, and dual-modal ECG+$\text{SpO}_2$ classification.

2577523

Jahan Tahmina

Multi-Modal Fusion & Visualization Lead

Multi-channel EEG spectral band mapping ($\delta, \theta, \alpha, \beta$), MPAndroidChart rendering, and diagnostic PDF reporting.

Requirements Traceability Matrix (RTM)

Req ID

Requirement Category

Requirement Description

Research Grounding

Kotlin Module / Implementation

Verification Method

Assigned Owner

Status

REQ-01

Security & Access

Enforce device-bound authentication using unique hardware IDs and activation keys (SLEEPCARE-2026).

IEEE mHealth Security Literature (Paper #1)

DeviceActivationManager.kt (Settings.Secure.ANDROID_ID)

Verified unauthorized device rejection on physical Android hardware.

Hasan Zahid (2577530)

Passed

REQ-02

Data Ingestion

Support universal storage browsing and import of offline .csv, .edf, and .txt datasets.

IEEE Mobile Signal Ingestion (Paper #3)

ScoreCardiacDataActivity.kt & EegScoringActivity.kt (*/* MIME)

Tested via Android Storage Access Framework on OnePlus CE 2 5G.

Hasan Zahid (2577530)

Passed

REQ-03

Cardiac DSP & HRV

Parse single-lead ECG arrays ($250\text{ Hz}$) to detect R-peaks and compute SDNN and RMSSD.

IEEE Single-Lead ECG Apnea Paper (Paper #2)

ScoreCardiacDataActivity.kt (calculateSDNN, calculateRMSSD)

Validated against PhysioNet Apnea-ECG dataset.

Hasan Zahid (2577530)

Passed

REQ-04

Apnea & Risk Scoring

Compute AHI, correlate $\text{SpO}_2$ desaturation drops ($<90\%$), and output a $0\text{–}100$ composite score.

IEEE Dual-Modal ECG+$\text{SpO}_2$ Fusion (Paper #2)

ScoreCardiacDataActivity.kt & DiagnosticResultActivity.kt

Benchmarked at 96.4% dual-fusion accuracy.

Abir Md Refat Islam (2577521)

Passed

REQ-05

Edge AI Efficiency

Execute signal windowing, feature extraction, and anomaly flagging locally without cloud latency.

IEEE Lightweight Edge ECG Paper (Paper #4)

On-device Kotlin processing pipeline

Offline runtime profiling on Snapdragon 695.

Abir Md Refat Islam (2577521)

Passed

REQ-06

EEG Sleep Staging

Extract multi-channel EEG frequency bands ($\delta, \theta, \alpha, \beta$) and classify clinical sleep stages.

IEEE Smartphone Sleep Staging (Paper #3)

EegScoringActivity.kt (processEegFile)

Tested with PhysioNet Sleep-EDF dataset.

Jahan Tahmina (2577523)

Passed

REQ-07

Visualization & Export

Render dynamic ECG waveforms, spectral charts, and exportable clinical PDF reports.

IEEE Multi-Modal Bio-Signal Fusion (Paper #5)

MPAndroidChart & DiagnosticResultActivity.kt (PdfDocument)

Verified legibility across Light/Dark themes and PDF export output.

Jahan Tahmina (2577523)

Passed

REQ-08

Future Scalability

Support live Bluetooth Low Energy (BLE) sensor streaming and native C++ (JNI) EDF parsing.

Project Roadmap

Planned JNI C++ EDF parser & Android BLE GATT service

Scheduled for Phase 2 post-defense development.

All Members

Planned

Tech Stack & Test Environment

Language & SDK: Kotlin, Android SDK (Min SDK 26 / Target SDK 34)

Charting & Reporting: MPAndroidChart (LineChart & BarChart), Native Android PdfDocument

Validation Datasets: PhysioNet Apnea-ECG Database & Sleep-EDF Database Expanded

Physical Test Device: OnePlus CE 2 5G

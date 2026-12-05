# Analysis — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Institution:** Dongshin University — Department of Software Convergence  
**Team:** Abir MD Refat Islam, Hassan Jahid, Jahan Tahmina

## System & Clinical Analysis Summary
- **Problem Domain:** Traditional sleep apnea, cardiac rhythm, and sleep-stage evaluations rely on stationary clinical hardware; SleepCare AI provides lightweight on-device screening and structured PDF reporting.
- **Signal & Sampling Analysis (`250 Hz`):** Supports standardized 250 Hz virtual telemetry and `.csv`/`.edf`/`.txt` signal inputs for ECG R-peak/BPM/HRV calculation, sleep apnea (`AHI` & minimum `SpO2`) evaluation, and DFT EEG frequency-band power (`Delta 0.5–4 Hz`, `Theta 4–8 Hz`, `Alpha 8–13 Hz`, `Beta 13–30 Hz`).
- **Clinical Threshold Rules:** Resting HR (`60–100 BPM`, Bradycardia `< 60`, Tachycardia `> 100`), Low HRV (`SDNN < 20 ms`), STOP-BANG OSA risk indicators, and AHI tiers (`< 5 Normal`, `5–15 Mild`, `> 30 Severe`).

# Risk Assessment — SleepCare AI

This folder contains the formal risk analysis and mitigation governance artifacts for **SleepCare AI** (Dongshin University, Dept. of Software Convergence).

## Included Files
- **`risk_matrix.pdf`** — Formal PDF export of the Project Risk Assessment Matrix (`RSK-01` through `RSK-05`)
- **`risk_matrix.png`** — High-resolution table screenshot for quick review

## Risk Summary (`Likelihood 1–5 × Impact 1–5`)
- **`RSK-01` (Score: 25 — Critical):** Physical PSG/ECG sensors unavailable during live defense $\rightarrow$ *Mitigated* via built-in 250 Hz Virtual Telemetry Demo Mode and standardized `.csv` clinical test datasets.
- **`RSK-02` (Score: 16 — High):** Patient profile or BMI/OSA tier lost across screens $\rightarrow$ *Mitigated* via centralized `SessionManager` (`SharedPreferences`) auto-populating all exported PDFs.
- **`RSK-03` (Score: 12 — Medium):** Missing optional clinical inputs or varied `.csv`/`.edf` columns $\rightarrow$ *Mitigated* via optional STOP-BANG fields and `try-catch` guarded parsers.
- **`RSK-04` (Score: 8 — Medium):** Activity naming case mismatch (`EEGScoringActivity`) blocking launch $\rightarrow$ *Resolved* during `TC-06` device verification in `AndroidManifest.xml`.
- **`RSK-05` (Score: 9 — Medium):** Tight semester delivery schedule $\rightarrow$ *Active* using standardized `01_`–`12_` verification artifacts across SDLC deliverables.

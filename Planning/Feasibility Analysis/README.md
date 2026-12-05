# Feasibility Analysis — SleepCare AI

**Project:** SleepCare AI (Mobile Clinical Screening & Edge-DSP Application)  
**Department:** Department of Software Convergence, Dongshin University

## Feasibility Evaluation
- **Technical Feasibility:** Fully achievable on standard Android devices using Kotlin, on-device DFT/DSP signal analysis, local PDF generation, and a 250 Hz virtual telemetry stream that eliminates external sensor hardware dependencies during testing and defense.
- **Operational Feasibility:** Designed around an intuitive 3×3 modular hub (`FolderHubActivity`) with persistent `SessionManager` patient records, multi-unit BMI/OSA inputs (`cm`, `m`, `ft/in`), and single-tap clinical PDF exports suitable for rapid screening workflows.
- **Economic Feasibility:** Zero hardware procurement cost for prototype validation by leveraging existing Android mobile hardware, open clinical reference thresholds, and simulated 250 Hz multi-channel datasets.
- **Schedule Feasibility:** All 8 core functional requirements (`REQ-01`–`REQ-08`) have been implemented, debugged, and verified end-to-end on target Android hardware ahead of final project submission.

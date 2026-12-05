package com.example.sleepcareapp

import android.app.DownloadManager
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class FolderHubActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_folder_hub)

        // 1. BMI Calculation
        findViewById<CardView>(R.id.cardBmi)?.setOnClickListener {
            startActivity(Intent(this, BmiCalculatorActivity::class.java))
        }

        // 2. Overnight Sleep Study / Telemetry
        findViewById<CardView>(R.id.cardOvernightStudy)?.setOnClickListener {
            startActivity(Intent(this, DeviceConnectActivity::class.java))
        }

        // 3. Cardiac Screening
        findViewById<CardView>(R.id.cardCardiacStudy)?.setOnClickListener {
            startActivity(Intent(this, CardiacStudyActivity::class.java))
        }

        // 4. Score Sleep Data
        findViewById<CardView>(R.id.cardScoreSleepData)?.setOnClickListener {
            startActivity(Intent(this, ScoreSleepDataActivity::class.java))
        }

        // 5. Score Cardiac Data
        findViewById<CardView>(R.id.cardScoreCardiacData)?.setOnClickListener {
            startActivity(Intent(this, ScoreCardiacDataActivity::class.java))
        }

        // 6. Score EEG Data
        findViewById<CardView>(R.id.cardEegScoring)?.setOnClickListener {
            startActivity(Intent(this, EEGScoringActivity::class.java))
        }

        // 7. Patient History Log
        findViewById<CardView>(R.id.cardPatientHistory)?.setOnClickListener {
            startActivity(Intent(this, PatientHistoryActivity::class.java))
        }

        // 8. Exported PDF Reports (Opens Android Downloads)
        findViewById<CardView>(R.id.cardReports)?.setOnClickListener {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
        }

        // 9. Clinical Diagnostic Reference Thresholds
        findViewById<CardView>(R.id.cardClinicalGuide)?.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clinical Diagnostic Thresholds")
                .setMessage(
                    "• Normal Resting HR: 60 – 100 BPM\n" +
                            "• Bradycardia: < 60 BPM | Tachycardia: > 100 BPM\n" +
                            "• Low HRV (Autonomic Stress): SDNN < 20 ms\n" +
                            "• Sleep Apnea (AHI): < 5 Normal | 5–15 Mild | > 30 Severe\n" +
                            "• EEG Sleep Bands: Delta (0.5–4 Hz), Theta (4–8 Hz), Alpha (8–13 Hz)"
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
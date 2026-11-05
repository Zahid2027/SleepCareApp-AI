package com.example.sleepcareapp

import android.content.Intent
import android.os.Bundle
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

        // 6. Score EEG Data (New Module)
        findViewById<CardView>(R.id.cardEegScoring)?.setOnClickListener {
            startActivity(Intent(this, EegScoringActivity::class.java))
        }
    }
}
package com.example.sleepcareapp

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CardiacStudyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cardiac_study)

        val etHr = findViewById<EditText>(R.id.etRestingHr)
        val cbArrhythmia = findViewById<CheckBox>(R.id.cbArrhythmia)
        val btnAssess = findViewById<Button>(R.id.btnAssess)
        val tvOutput = findViewById<TextView>(R.id.tvCardiacOutput)

        btnAssess.setOnClickListener {
            val hrText = etHr.text.toString()
            val hasIrregular = cbArrhythmia.isChecked

            if (hrText.isNotEmpty()) {
                val hr = hrText.toInt()
                val status = when {
                    hr < 60 -> "Bradycardia Detected"
                    hr > 100 -> "Tachycardia Detected"
                    else -> "Normal Resting Heart Rate"
                }
                val warning = if (hasIrregular) "\n⚠️ Flagged for Irregular Rhythm / R-R Spikes!" else ""
                tvOutput.text = "Result: $status$warning"
            } else {
                tvOutput.text = "Please enter resting heart rate."
            }
        }
    }
}
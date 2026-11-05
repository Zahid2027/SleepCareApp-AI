package com.example.sleepcareapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PatientHistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_history)

        val btnSave = findViewById<Button>(R.id.btnSavePatient)

        btnSave.setOnClickListener {
            Toast.makeText(this, "Patient details saved!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ScoreCardiacDataActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
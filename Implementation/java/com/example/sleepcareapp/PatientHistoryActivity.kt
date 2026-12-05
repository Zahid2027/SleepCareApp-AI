package com.example.sleepcareapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PatientHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_history)

        val etName = findViewById<EditText>(R.id.etPatientName)
        val etAge = findViewById<EditText>(R.id.etPatientAge)
        val spinnerGender = findViewById<Spinner>(R.id.spinnerPatientGender)
        val etNotes = findViewById<EditText>(R.id.etClinicalNotes)
        val btnSave = findViewById<Button>(R.id.btnSavePatient)

        val genders = arrayOf("Male", "Female", "Other / Unspecified")
        spinnerGender.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genders)

        // Pre-fill existing session data if the user already entered it earlier
        val prefs = getSharedPreferences("SleepCareSession", Context.MODE_PRIVATE)
        prefs.getString("patient_name", null)?.let { if (it != "Clinical Subject #01") etName.setText(it) }
        prefs.getString("patient_age", null)?.let { if (it != "N/A") etAge.setText(it) }
        prefs.getString("clinical_notes", null)?.let { if (it != "None recorded") etNotes.setText(it) }

        btnSave.setOnClickListener {
            SessionManager.savePatientInfo(
                context = this,
                name = etName.text.toString().trim(),
                age = etAge.text.toString().trim(),
                gender = spinnerGender.selectedItem.toString(),
                notes = etNotes.text.toString().trim()
            )

            Toast.makeText(this, "Patient profile saved to session!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ScoreCardiacDataActivity::class.java))
            finish()
        }
    }
}
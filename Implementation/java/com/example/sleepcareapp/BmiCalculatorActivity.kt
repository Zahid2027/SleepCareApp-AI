package com.example.sleepcareapp

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class BmiCalculatorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bmi_calculator) // Match your XML layout filename

        val etHeightPrimary = findViewById<EditText>(R.id.etHeightPrimary)
        val etHeightInches = findViewById<EditText>(R.id.etHeightInches)
        val spinnerHeightUnit = findViewById<Spinner>(R.id.spinnerHeightUnit)
        val etWeight = findViewById<EditText>(R.id.etWeight)
        val etNeck = findViewById<EditText>(R.id.etNeckCircumference)
        val cbSnoring = findViewById<CheckBox>(R.id.cbSnoring)
        val cbFatigue = findViewById<CheckBox>(R.id.cbFatigue)
        val btnCalculate = findViewById<Button>(R.id.btnCalculateBmi)
        val tvResult = findViewById<TextView>(R.id.tvBmiResult)

        // 1. Setup Height Unit Selector (cm, m, ft/in)
        val units = arrayOf("cm", "m", "ft / in")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)
        spinnerHeightUnit.adapter = adapter

        spinnerHeightUnit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> { // cm
                        etHeightPrimary.hint = "Height (cm)"
                        etHeightInches.visibility = View.GONE
                    }
                    1 -> { // m
                        etHeightPrimary.hint = "Height (m, e.g. 1.75)"
                        etHeightInches.visibility = View.GONE
                    }
                    2 -> { // ft / in
                        etHeightPrimary.hint = "Feet (e.g. 5)"
                        etHeightInches.visibility = View.VISIBLE
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 2. Calculate BMI + Optional OSA Escalation
        btnCalculate.setOnClickListener {
            val primaryVal = etHeightPrimary.text.toString().trim().toDoubleOrNull()
            val weightKg = etWeight.text.toString().trim().toDoubleOrNull()

            if (primaryVal == null || primaryVal <= 0.0 || weightKg == null || weightKg <= 0.0) {
                Toast.makeText(this, "Please enter valid Height and Weight values.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Convert Height to Meters based on chosen unit
            val heightMeters = when (spinnerHeightUnit.selectedItemPosition) {
                0 -> primaryVal / 100.0 // cm -> m
                1 -> primaryVal         // m -> m
                2 -> {                  // ft + in -> m
                    val inchesVal = etHeightInches.text.toString().trim().toDoubleOrNull() ?: 0.0
                    ((primaryVal * 12.0) + inchesVal) * 0.0254
                }
                else -> primaryVal / 100.0
            }

            if (heightMeters <= 0.3 || heightMeters > 3.0) {
                Toast.makeText(this, "Please check your height unit and value.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bmi = weightKg / (heightMeters * heightMeters)

            // Base BMI Category & Risk Tier (0 = Low, 1 = Normal, 2 = Moderate, 3 = High, 4 = Very High)
            var riskLevel = when {
                bmi < 18.5 -> 0
                bmi < 25.0 -> 1
                bmi < 30.0 -> 2
                bmi < 35.0 -> 3
                else -> 4
            }

            val bmiCategory = when (riskLevel) {
                0 -> "Underweight"
                1 -> "Normal Weight"
                2 -> "Overweight"
                3 -> "Obese (Class 1)"
                else -> "Severe Obesity"
            }

            // Optional Clinical Apnea Modifiers (Never Mandatory)
            val neckCm = etNeck.text.toString().trim().toDoubleOrNull()
            val hasLargeNeck = neckCm != null && neckCm > 40.0
            val hasSnoring = cbSnoring.isChecked
            val hasFatigue = cbFatigue.isChecked

            var extraRiskPoints = 0
            if (bmi > 35.0) extraRiskPoints++
            if (hasLargeNeck) extraRiskPoints++
            if (hasSnoring) extraRiskPoints++
            if (hasFatigue) extraRiskPoints++

            // Escalate OSA risk tier if optional clinical markers are positive
            if (extraRiskPoints >= 2 && riskLevel < 4) {
                riskLevel++
            }

            val osaRiskLabel = when (riskLevel) {
                0 -> "Low OSA Risk"
                1 -> "Normal / Low OSA Risk"
                2 -> "Moderate OSA Risk"
                3 -> "High OSA Risk"
                else -> "Very High OSA Risk"
            }

            val optionalNotes = buildList {
                if (neckCm != null) add("Neck: ${String.format(Locale.US, "%.1f", neckCm)} cm")
                if (hasSnoring) add("Snoring: Yes")
                if (hasFatigue) add("Fatigue: Yes")
            }.joinToString(" | ").ifEmpty { "Optional markers: Not entered" }

            // Save to SharedPreferences so PDF Reports & Sleep Scoring can read it
            val prefs = getSharedPreferences("SleepCareSession", Context.MODE_PRIVATE)
            prefs.edit()
                .putFloat("patient_bmi", bmi.toFloat())
                .putString("patient_bmi_category", bmiCategory)
                .putString("patient_osa_risk", osaRiskLabel)
                .putString("patient_optional_markers", optionalNotes)
                .apply()

            tvResult.text = String.format(
                Locale.US,
                "BMI: %.1f kg/m² (%s)\nAssessment: %s\n%s\n✓ Saved to Active Patient Session",
                bmi,
                bmiCategory,
                osaRiskLabel,
                optionalNotes
            )
        }
    }
}
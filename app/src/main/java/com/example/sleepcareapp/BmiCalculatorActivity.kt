package com.example.sleepcareapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BmiCalculatorActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bmi_calculator)

        val etHeight = findViewById<EditText>(R.id.etBmiHeight)
        val etWeight = findViewById<EditText>(R.id.etBmiWeight)
        val btnCalc = findViewById<Button>(R.id.btnCalcBmi)
        val tvOutput = findViewById<TextView>(R.id.tvBmiOutput)

        btnCalc.setOnClickListener {
            val hStr = etHeight.text.toString()
            val wStr = etWeight.text.toString()

            if (hStr.isNotEmpty() && wStr.isNotEmpty()) {
                val heightM = hStr.toFloat() / 100
                val weightKg = wStr.toFloat()
                val bmi = weightKg / (heightM * heightM)

                val category = when {
                    bmi < 18.5 -> "Underweight (Low OSA risk)"
                    bmi in 18.5..24.9 -> "Normal weight (Low OSA risk)"
                    bmi in 25.0..29.9 -> "Overweight (Moderate OSA risk)"
                    else -> "Obese (High OSA risk factor)"
                }
                tvOutput.text = "BMI: %.2f kg/m²\nStatus: %s".format(bmi, category)
            } else {
                tvOutput.text = "Please enter both height and weight."
            }
        }
    }
}
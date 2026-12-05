package com.example.sleepcareapp

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SessionManager {

    private const val PREFS_NAME = "SleepCareSession"

    data class PatientProfile(
        val patientId: String,
        val patientName: String,
        val ageSex: String,
        val bmiSummary: String,
        val osaRisk: String,
        val telemetrySource: String,
        val clinicalNotes: String
    )

    fun savePatientInfo(
        context: Context,
        name: String,
        age: String,
        gender: String,
        notes: String
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingId = prefs.getString("patient_id", null)
            ?: "SC-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())}"

        prefs.edit()
            .putString("patient_id", existingId)
            .putString("patient_name", name.ifBlank { "Clinical Subject #01" })
            .putString("patient_age", age.ifBlank { "N/A" })
            .putString("patient_gender", gender.ifBlank { "Unspecified" })
            .putString("clinical_notes", notes.ifBlank { "No acute comorbidities reported" })
            .apply()
    }

    fun getPatientProfile(context: Context): PatientProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val defaultId = "SC-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())}"
        val id = prefs.getString("patient_id", defaultId) ?: defaultId
        val name = prefs.getString("patient_name", "Clinical Subject #01") ?: "Clinical Subject #01"
        val age = prefs.getString("patient_age", "N/A") ?: "N/A"
        val gender = prefs.getString("patient_gender", "Unspecified") ?: "Unspecified"

        val bmi = prefs.getFloat("patient_bmi", -1f)
        val bmiCat = prefs.getString("patient_bmi_category", "Not Screened") ?: "Not Screened"
        val bmiText = if (bmi > 0f) String.format(Locale.US, "%.1f kg/m² (%s)", bmi, bmiCat) else "Not Screened"

        val osaRisk = prefs.getString("patient_osa_risk", "Pending Screening") ?: "Pending Screening"
        val telemetry = prefs.getString("telemetry_protocol", "Offline File Upload (.edf / .csv / .txt)")
            ?: "Offline File Upload (.edf / .csv / .txt)"
        val notes = prefs.getString("clinical_notes", "None recorded") ?: "None recorded"

        return PatientProfile(
            patientId = id,
            patientName = name,
            ageSex = "$age yrs / $gender",
            bmiSummary = bmiText,
            osaRisk = osaRisk,
            telemetrySource = telemetry,
            clinicalNotes = notes
        )
    }
}
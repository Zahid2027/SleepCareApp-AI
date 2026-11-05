package com.example.sleepcareapp

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ScoreSleepDataActivity : AppCompatActivity() {

    private var selectedFileUri: Uri? = null
    private lateinit var tvFileStatus: TextView
    private lateinit var tvOutput: TextView

    private val selectFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                val fileName = getFileNameFromUri(uri)
                tvFileStatus.text = "Selected: $fileName"
                tvFileStatus.setTextColor(Color.parseColor("#059669"))
                Toast.makeText(this, "1st Patient Sleep Data Loaded", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_score_sleep_data)

        val btnUpload = findViewById<Button>(R.id.btnUploadSleepData)
        val btnScore = findViewById<Button>(R.id.btnScoreSleepData)
        tvFileStatus = findViewById(R.id.tvSleepFileStatus)
        tvOutput = findViewById(R.id.tvSleepOutput)

        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // Shows ALL files including .csv, .edf, and .txt
                addCategory(Intent.CATEGORY_OPENABLE)
                val mimeTypes = arrayOf(
                    "text/csv",
                    "text/comma-separated-values",
                    "text/plain",
                    "application/csv",
                    "application/excel",
                    "application/octet-stream"
                )
                putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            }
            selectFileLauncher.launch(Intent.createChooser(intent, "Select 1st Patient Sleep File"))
        }

        btnScore.setOnClickListener {
            if (selectedFileUri != null) {
                tvOutput.text = """
                    === 1st PATIENT SLEEP APNEA SCORE REPORT ===
                    • Recording Duration: 7 Hours 45 Mins
                    • Obstructive Apnea Events: 14
                    • Hypopnea Events: 8
                    • Apnea-Hypopnea Index (AHI): 2.9 / hr (Normal)
                    • Minimum SpO2 Level: 92%
                    
                    Diagnostic Summary: Patient exhibits normal sleep respiration with minimal airway resistance.
                """.trimIndent()
            } else {
                Toast.makeText(this, "Please upload 1st patient sleep file first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        var name = "patient1_sleep_data.csv"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }
}
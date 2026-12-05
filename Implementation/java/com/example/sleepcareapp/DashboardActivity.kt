package com.example.sleepcareapp

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private var selectedFileUri: Uri? = null
    private lateinit var tvSelectedFileName: TextView
    private lateinit var btnUploadData: Button
    private lateinit var tvSensorStatus: TextView

    // Register Permission Launcher for Bluetooth & Location
    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            Toast.makeText(this, "Bluetooth permissions granted!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permissions required for wearable connection", Toast.LENGTH_LONG).show()
        }
    }

    // Register File Picker Launcher for Raw Signal Data (.csv, .edf, .txt)
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                val fileName = getFileName(uri)
                tvSelectedFileName.text = fileName
                btnUploadData.isEnabled = true
                Toast.makeText(this, "File selected: $fileName", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        checkAndRequestPermissions()

        // Views Initialization
        tvSensorStatus = findViewById(R.id.tvSensorStatus)
        val switchBluetooth = findViewById<SwitchMaterial>(R.id.switchBluetooth)
        val btnScanBluetooth = findViewById<Button>(R.id.btnScanBluetooth)

        tvSelectedFileName = findViewById(R.id.tvSelectedFileName)
        val btnSelectFile = findViewById<Button>(R.id.btnSelectFile)
        btnUploadData = findViewById(R.id.btnUploadData)

        val etHeight = findViewById<EditText>(R.id.etHeight)
        val etWeight = findViewById<EditText>(R.id.etWeight)
        val btnCalculateBmi = findViewById<Button>(R.id.btnCalculateBmi)
        val tvBmiResult = findViewById<TextView>(R.id.tvBmiResult)

        val etHeartRate = findViewById<EditText>(R.id.etHeartRate)
        val cbBradycardia = findViewById<CheckBox>(R.id.cbBradycardia)
        val cbTachycardia = findViewById<CheckBox>(R.id.cbTachycardia)
        val cbArrhythmia = findViewById<CheckBox>(R.id.cbArrhythmia)
        val cbPalpitations = findViewById<CheckBox>(R.id.cbPalpitations)
        val btnAssessHeart = findViewById<Button>(R.id.btnAssessHeart)
        val tvHeartResult = findViewById<TextView>(R.id.tvHeartResult)

        val btnStartMonitoring = findViewById<Button>(R.id.btnStartMonitoring)

        // 1. Bluetooth Toggle & Scan
        switchBluetooth.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                tvSensorStatus.text = "🟢 Connected"
                tvSensorStatus.setTextColor(android.graphics.Color.parseColor("#166534"))
                tvSensorStatus.setBackgroundColor(android.graphics.Color.parseColor("#DCFCE7"))
                Toast.makeText(this, "Bluetooth Sensor Connected", Toast.LENGTH_SHORT).show()
            } else {
                tvSensorStatus.text = "🔴 Disconnected"
                tvSensorStatus.setTextColor(android.graphics.Color.parseColor("#991B1B"))
                tvSensorStatus.setBackgroundColor(android.graphics.Color.parseColor("#FEF2F2"))
            }
        }

        btnScanBluetooth.setOnClickListener {
            Toast.makeText(this, "Scanning for BLE Sleep Sensors...", Toast.LENGTH_SHORT).show()
            switchBluetooth.isChecked = true
        }

        // 2. Select Raw Data File
        btnSelectFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/csv", "text/plain", "application/octet-stream"))
            }
            filePickerLauncher.launch(Intent.createChooser(intent, "Select Raw ECG/SpO2 Data File"))
        }

        // 3. Upload Raw Data
        btnUploadData.setOnClickListener {
            selectedFileUri?.let { uri ->
                Toast.makeText(this, "Uploading raw data to server for AHI/ODI processing...", Toast.LENGTH_LONG).show()
            }
        }

        // 4. BMI Calculator
        btnCalculateBmi.setOnClickListener {
            val heightStr = etHeight.text.toString()
            val weightStr = etWeight.text.toString()

            if (heightStr.isNotEmpty() && weightStr.isNotEmpty()) {
                val heightM = heightStr.toFloat() / 100
                val weightKg = weightStr.toFloat()

                if (heightM > 0) {
                    val bmi = weightKg / (heightM * heightM)
                    val (category, osaRisk) = when {
                        bmi < 18.5 -> Pair("Underweight", "Low physical airway risk")
                        bmi in 18.5..24.9 -> Pair("Normal weight", "Low OSA risk factor")
                        bmi in 25.0..29.9 -> Pair("Overweight", "Moderate OSA risk factor")
                        else -> Pair("Obese", "High OSA risk factor")
                    }

                    tvBmiResult.text = String.format(
                        Locale.getDefault(),
                        "Result: %.1f kg/m² (%s)\nRisk Status: %s",
                        bmi, category, osaRisk
                    )
                }
            } else {
                Toast.makeText(this, "Please enter height and weight", Toast.LENGTH_SHORT).show()
            }
        }

        // 5. Cardiac Assessment
        btnAssessHeart.setOnClickListener {
            val hrStr = etHeartRate.text.toString()
            val hr = hrStr.toIntOrNull() ?: 70

            val alerts = mutableListOf<String>()

            if (hr < 60 || cbBradycardia.isChecked) {
                alerts.add("• Bradycardia detected (<60 bpm).")
            }
            if (hr > 100 || cbTachycardia.isChecked) {
                alerts.add("• Tachycardia detected (>100 bpm).")
            }
            if (cbArrhythmia.isChecked) {
                alerts.add("• Irregular Rhythm / R-R spikes detected.")
            }
            if (cbPalpitations.isChecked) {
                alerts.add("• Nocturnal palpitations reported.")
            }

            if (alerts.isEmpty()) {
                tvHeartResult.text = "Status: Normal Resting HR ($hr bpm). Rhythm normal."
            } else {
                tvHeartResult.text = "Status:\n" + alerts.joinToString("\n")
            }
        }

        // 6. Start Live Session
        btnStartMonitoring.setOnClickListener {
            Toast.makeText(this, "Starting Live Sleep Session...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionsToRequest.add(Manifest.permission.BLUETOOTH_SCAN)
            permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "raw_data_file"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex != -1) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }
}
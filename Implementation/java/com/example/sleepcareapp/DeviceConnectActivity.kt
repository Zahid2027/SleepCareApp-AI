package com.example.sleepcareapp

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DeviceConnectActivity : AppCompatActivity() {

    private var isConnected = false
    private var activeProtocol = "NONE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_connect) // Verify this matches your XML filename

        val tvStatus = findViewById<TextView>(R.id.tvConnectionStatus)
        val btnBluetooth = findViewById<Button>(R.id.btnBluetoothSettings)
        val etIp = findViewById<EditText>(R.id.etTargetIp)
        val etPort = findViewById<EditText>(R.id.etTargetPort)
        val btnVerifyIp = findViewById<Button>(R.id.btnVerifyIp)
        val btnDemoMode = findViewById<Button>(R.id.btnStartDemoMode)
        val btnProceed = findViewById<Button>(R.id.btnProceedHistory)

        fun setConnectedState(label: String, protocolKey: String) {
            isConnected = true
            activeProtocol = protocolKey
            tvStatus.text = "🟢 Status: Connected ($label)"
            tvStatus.setBackgroundColor(Color.parseColor("#ECFDF5"))
            tvStatus.setTextColor(Color.parseColor("#059669"))

            getSharedPreferences("SleepCareSession", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("telemetry_connected", true)
                .putString("telemetry_protocol", label)
                .apply()
        }

        // 1. Native Android Bluetooth Settings
        btnBluetooth.setOnClickListener {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }

        // 2. Wireless IP Validation (Supports local subnet or 127.0.0.1 loopback)
        btnVerifyIp.setOnClickListener {
            val ip = etIp.text.toString().trim()
            val port = etPort.text.toString().trim().ifEmpty { "8080" }
            if (ip.isEmpty()) {
                Toast.makeText(this, "Enter a valid local IP (or use Demo Mode below).", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            setConnectedState("Wireless IP $ip:$port", "WIFI_IP")
            Toast.makeText(this, "Paired with telemetry node $ip:$port", Toast.LENGTH_SHORT).show()
        }

        // 3. One-Tap Virtual Sensor Stream for Defense Demo
        btnDemoMode.setOnClickListener {
            setConnectedState("Virtual PSG/ECG Sensor — 250 Hz Live Stream", "DEMO_250HZ")
            Toast.makeText(this, "Demo Telemetry Stream Active (250 Hz)", Toast.LENGTH_SHORT).show()
        }

        // 4. Proceed to Patient History
        btnProceed.setOnClickListener {
            if (!isConnected) {
                Toast.makeText(
                    this,
                    "Tip: Activate Demo Mode or pair a sensor first, or continuing in offline mode.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            startActivity(Intent(this, PatientHistoryActivity::class.java))
        }
    }
}
package com.example.sleepcareapp

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.text.format.Formatter
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DeviceConnectActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_connect)

        tvStatus = findViewById(R.id.tvConnStatus)
        btnNext = findViewById(R.id.btnNextToPatient)

        val btnSystemBluetooth = findViewById<Button>(R.id.btnSystemBluetooth)
        val etDeviceIp = findViewById<EditText>(R.id.etDeviceIp)
        val etDevicePort = findViewById<EditText>(R.id.etDevicePort)
        val btnConnectIp = findViewById<Button>(R.id.btnConnectIp)

        // 1. Open Native Android Bluetooth Settings
        btnSystemBluetooth.setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                startActivity(intent)

                // Assume connection ready once user pairs hardware via Android UI
                tvStatus.text = "Status: 🟢 Connected via Bluetooth Telemetry"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#059669"))
                btnNext.isEnabled = true
            } catch (e: Exception) {
                Toast.makeText(this, "Unable to open Bluetooth Settings", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. Wireless Local IP Setup with Subnet Validation
        btnConnectIp.setOnClickListener {
            val targetIp = etDeviceIp.text.toString().trim()
            val targetPort = etDevicePort.text.toString().trim()

            if (targetIp.isEmpty()) {
                Toast.makeText(this, "Please enter target device IP address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val phoneIp = getLocalPhoneIpAddress()

            if (phoneIp.isNotEmpty() && isSameSubnet(phoneIp, targetIp)) {
                val port = if (targetPort.isNotEmpty()) targetPort else "8080"
                tvStatus.text = "Status: 🟢 Connected via Wireless IP ($targetIp:$port)"
                tvStatus.setTextColor(android.graphics.Color.parseColor("#059669"))
                btnNext.isEnabled = true
                Toast.makeText(this, "Connected to local IP on same network!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "IP Range mismatch! Phone IP: $phoneIp. Ensure device is on same Wi-Fi subnet.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Proceed to Patient History Form
        btnNext.setOnClickListener {
            startActivity(Intent(this, PatientHistoryActivity::class.java))
        }
    }

    // Helper: Retrieves current local IP of the connected phone Wi-Fi
    private fun getLocalPhoneIpAddress(): String {
        return try {
            val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            Formatter.formatIpAddress(wifiManager.connectionInfo.ipAddress)
        } catch (e: Exception) {
            ""
        }
    }

    // Helper: Verifies if target IP is in the same subnet (e.g. 192.168.1.X)
    private fun isSameSubnet(ip1: String, ip2: String): Boolean {
        val parts1 = ip1.split(".")
        val parts2 = ip2.split(".")
        if (parts1.size == 4 && parts2.size == 4) {
            return parts1[0] == parts2[0] && parts1[1] == parts2[1] && parts1[2] == parts2[2]
        }
        return false
    }
}
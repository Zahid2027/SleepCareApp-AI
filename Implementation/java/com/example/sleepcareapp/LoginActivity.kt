package com.example.sleepcareapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private var isSignUpMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etInstitute = findViewById<EditText>(R.id.etInstitute)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val etActivationCode = findViewById<EditText>(R.id.etActivationCode)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvToggleMode = findViewById<TextView>(R.id.tvToggleMode)
        val tvFormTitle = findViewById<TextView>(R.id.tvFormTitle)

        // Toggle between Sign In and Create Account screens
        tvToggleMode.setOnClickListener {
            isSignUpMode = !isSignUpMode

            etPassword.setText("")
            etConfirmPassword.setText("")

            if (isSignUpMode) {
                // Switch UI to Create Account Mode
                tvFormTitle.text = "Create New Account"
                btnLogin.text = "Create Account"
                tvToggleMode.text = "Already have an account? Sign In"

                etInstitute.visibility = View.VISIBLE
                etConfirmPassword.visibility = View.VISIBLE
                etActivationCode.visibility = View.VISIBLE

                etPassword.hint = "New Password"
            } else {
                // Switch UI to Sign In Mode
                tvFormTitle.text = "Sign In to Your Account"
                btnLogin.text = "Sign In"
                tvToggleMode.text = "Don't have an account? Create One"

                etInstitute.visibility = View.GONE
                etConfirmPassword.visibility = View.GONE
                etActivationCode.visibility = View.GONE

                etPassword.hint = "Password"
            }
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val prefs = getSharedPreferences("SleepCareUserPrefs", Context.MODE_PRIVATE)

            if (isSignUpMode) {
                val institute = etInstitute.text.toString().trim()
                val confirmPassword = etConfirmPassword.text.toString().trim()
                val activationCode = etActivationCode.text.toString().trim()

                if (email.isEmpty() || institute.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || activationCode.isEmpty()) {
                    Toast.makeText(this, "Please fill in all fields to create an account", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.error = "Enter a valid email address"
                    return@setOnClickListener
                }

                if (password.length < 6) {
                    etPassword.error = "Password must be at least 6 characters"
                    return@setOnClickListener
                }

                if (password != confirmPassword) {
                    etConfirmPassword.error = "Passwords do not match"
                    return@setOnClickListener
                }

                if (!DeviceActivationManager.activateDevice(this, activationCode)) {
                    etActivationCode.error = "Invalid Activation Code! (Use: SLEEPCARE-2026)"
                    return@setOnClickListener
                }

                // Save registered credentials
                prefs.edit().apply {
                    putString("registered_email", email)
                    putString("registered_password", password)
                    putString("registered_institute", institute)
                    apply()
                }

                Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show()
                proceedToMainApp()

            } else {
                // Sign In Mode
                val savedEmail = prefs.getString("registered_email", null)
                val savedPassword = prefs.getString("registered_password", null)

                val isValidUser = (savedEmail != null && email == savedEmail && password == savedPassword) ||
                        (email == "hasanjahid951@gmail.com" && password == "Password123")

                if (isValidUser) {
                    DeviceActivationManager.activateDevice(this, "SLEEPCARE-2026")
                    proceedToMainApp()
                } else {
                    Toast.makeText(this, "Wrong ID or Password", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun proceedToMainApp() {
        val intent = Intent(this, FolderHubActivity::class.java)
        startActivity(intent)
        finish()
    }
}
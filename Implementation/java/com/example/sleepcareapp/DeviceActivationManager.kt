package com.example.sleepcareapp

import android.content.Context
import android.provider.Settings

object DeviceActivationManager {

    private const val PREF_NAME = "SleepCareDevicePrefs"
    private const val KEY_IS_ACTIVATED = "is_device_activated"
    private const val DEFAULT_ACTIVATION_CODE = "SLEEPCARE-2026"

    fun isDeviceActivated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_ACTIVATED, false)
    }

    fun activateDevice(context: Context, enteredCode: String): Boolean {
        return if (enteredCode.trim() == DEFAULT_ACTIVATION_CODE) {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_IS_ACTIVATED, true).apply()
            true
        } else {
            false
        }
    }

    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN_DEVICE"
    }
}
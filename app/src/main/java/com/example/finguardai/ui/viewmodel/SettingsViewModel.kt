package com.example.finguardai.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.finguardai.detection.ScamDetectionEngine
import com.example.finguardai.service.NotificationAccessHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Settings screen.
 * Manages dark mode preference, sensitivity level, and notification access state.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("finguard_prefs", Context.MODE_PRIVATE)

    // ── Dark Mode ────────────────────────────────────────────────────────

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        val newValue = !_isDarkMode.value
        _isDarkMode.value = newValue
        prefs.edit().putBoolean("dark_mode", newValue).apply()
    }

    // ── Sensitivity ──────────────────────────────────────────────────────

    private val _sensitivityLevel = MutableStateFlow(prefs.getFloat("sensitivity", 0.5f))
    val sensitivityLevel: StateFlow<Float> = _sensitivityLevel.asStateFlow()

    fun setSensitivity(level: Float) {
        _sensitivityLevel.value = level
        prefs.edit().putFloat("sensitivity", level).apply()
        ScamDetectionEngine.setSensitivity(level)
    }

    // ── Notification Access ──────────────────────────────────────────────

    private val _isNotificationAccessGranted = MutableStateFlow(false)
    val isNotificationAccessGranted: StateFlow<Boolean> = _isNotificationAccessGranted.asStateFlow()

    fun refreshPermissionState() {
        _isNotificationAccessGranted.value =
            NotificationAccessHelper.isNotificationAccessGranted(getApplication())
    }

    fun openNotificationSettings() {
        NotificationAccessHelper.openNotificationAccessSettings(getApplication())
    }

    init {
        // Apply saved sensitivity on startup
        ScamDetectionEngine.setSensitivity(_sensitivityLevel.value)
    }
}

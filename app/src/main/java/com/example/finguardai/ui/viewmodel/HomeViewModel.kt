package com.example.finguardai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finguardai.data.local.AppDatabase
import com.example.finguardai.data.model.ScamNotification
import com.example.finguardai.data.repository.NotificationRepository
import com.example.finguardai.service.NotificationAccessHelper
import com.example.finguardai.service.ScamNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home / Dashboard screen.
 * Provides the latest analyzed notification and notification access status.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotificationRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = NotificationRepository(db.scamNotificationDao())
    }

    /**
     * The latest analyzed notification from the database.
     */
    val latestNotification: StateFlow<ScamNotification?> = repository.latestNotification
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /**
     * Live updates from the notification listener service (real-time).
     */
    val serviceLatestNotification: StateFlow<ScamNotification?> =
        ScamNotificationListenerService.latestNotification

    /**
     * Whether notification access is granted.
     */
    private val _isNotificationAccessGranted = MutableStateFlow(false)
    val isNotificationAccessGranted: StateFlow<Boolean> = _isNotificationAccessGranted.asStateFlow()

    /**
     * Refreshes the notification access permission state.
     * Should be called when the screen becomes visible or resumes.
     */
    fun refreshPermissionState() {
        _isNotificationAccessGranted.value =
            NotificationAccessHelper.isNotificationAccessGranted(getApplication())
    }

    fun openNotificationSettings() {
        NotificationAccessHelper.openNotificationAccessSettings(getApplication())
    }
}

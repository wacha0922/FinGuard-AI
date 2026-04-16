package com.example.finguardai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finguardai.data.local.AppDatabase
import com.example.finguardai.data.model.ScamNotification
import com.example.finguardai.data.repository.NotificationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the History screen.
 * Provides the full list of analyzed notifications.
 */
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotificationRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = NotificationRepository(db.scamNotificationDao())
    }

    val notifications: StateFlow<List<ScamNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}

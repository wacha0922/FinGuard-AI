package com.example.finguardai.data.repository

import com.example.finguardai.data.local.ScamNotificationDao
import com.example.finguardai.data.model.ScamNotification
import kotlinx.coroutines.flow.Flow

/**
 * Repository providing a clean API for notification data access.
 * Abstracts the data source from ViewModels.
 */
class NotificationRepository(private val dao: ScamNotificationDao) {

    val allNotifications: Flow<List<ScamNotification>> = dao.getAllNotifications()

    val latestNotification: Flow<ScamNotification?> = dao.getLatestNotification()

    suspend fun insert(notification: ScamNotification): Long {
        return dao.insertNotification(notification)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }

    suspend fun deleteById(id: Long) {
        dao.deleteById(id)
    }
}

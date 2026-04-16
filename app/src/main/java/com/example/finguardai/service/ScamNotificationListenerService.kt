package com.example.finguardai.service

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.finguardai.data.local.AppDatabase
import com.example.finguardai.data.model.ScamNotification
import com.example.finguardai.data.repository.NotificationRepository
import com.example.finguardai.detection.ScamDetectionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * System notification listener service that captures notifications from
 * messaging and email apps, analyzes them for scam indicators, and stores results.
 *
 * Requires the user to manually grant Notification Access in device Settings.
 */
class ScamNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var repository: NotificationRepository

    /**
     * Target package names to monitor for scam content.
     */
    private val targetPackages = setOf(
        // SMS / Messaging apps
        "com.google.android.apps.messaging",
        "com.android.mms",
        "com.samsung.android.messaging",
        "com.oneplus.mms",

        // Email
        "com.google.android.gm",
        "com.microsoft.office.outlook",

        // Messaging apps
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",

        // Banking / Financial (for detecting forwarded scam alerts)
        "com.phonepe.app",
        "net.one97.paytm",
        "com.google.android.apps.nbu.paisa.user"
    )

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(applicationContext)
        repository = NotificationRepository(db.scamNotificationDao())
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val packageName = sbn.packageName ?: return

        // Only process notifications from target apps
        if (packageName !in targetPackages) return

        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        // Extract notification content
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

        // Use the most complete text available
        val messageBody = bigText ?: buildString {
            append(text)
            if (!subText.isNullOrBlank()) {
                append(" — ")
                append(subText)
            }
        }

        // Skip empty or very short notifications (likely system/status updates)
        if (messageBody.length < 5) return

        // Get human-readable app name
        val appLabel = getAppLabel(packageName)

        // Run scam detection
        val analysisResult = ScamDetectionEngine.analyze(messageBody)

        // Create notification record
        val scamNotification = ScamNotification(
            sender = title.ifBlank { "Unknown Sender" },
            messageBody = messageBody,
            timestamp = sbn.postTime,
            sourceApp = packageName,
            sourceAppLabel = appLabel,
            riskPercentage = analysisResult.riskPercentage,
            riskLabel = analysisResult.riskLevel.label,
            explanation = analysisResult.explanation,
            matchedPatterns = analysisResult.matchedPatterns.joinToString("|")
        )

        // Save to database and update live state
        serviceScope.launch {
            val id = repository.insert(scamNotification)
            _latestNotification.value = scamNotification.copy(id = id)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // No action needed on removal
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    /**
     * Returns the human-readable label for a package name.
     */
    private fun getAppLabel(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            when {
                packageName.contains("messaging") -> "Messages"
                packageName.contains("gm") -> "Gmail"
                packageName.contains("whatsapp") -> "WhatsApp"
                packageName.contains("telegram") -> "Telegram"
                else -> packageName.substringAfterLast(".")
                    .replaceFirstChar { it.uppercase() }
            }
        }
    }

    companion object {
        /**
         * Shared state flow for the latest analyzed notification.
         * Allows the UI to react to new analysis results in real-time.
         */
        private val _latestNotification = MutableStateFlow<ScamNotification?>(null)
        val latestNotification: StateFlow<ScamNotification?> = _latestNotification.asStateFlow()
    }
}

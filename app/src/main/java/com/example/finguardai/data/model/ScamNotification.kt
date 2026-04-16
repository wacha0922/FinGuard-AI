package com.example.finguardai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a captured notification that has been analyzed for scam content.
 * Serves as both the domain model and Room entity.
 */
@Entity(tableName = "scam_notifications")
data class ScamNotification(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sender: String,
    val messageBody: String,
    val timestamp: Long,
    val sourceApp: String,
    val sourceAppLabel: String,
    val riskPercentage: Int,
    val riskLabel: String,
    val explanation: String,
    val matchedPatterns: String = "" // Comma-separated list of matched patterns
)

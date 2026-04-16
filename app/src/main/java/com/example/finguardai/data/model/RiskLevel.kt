package com.example.finguardai.data.model

import androidx.compose.ui.graphics.Color

/**
 * Represents the risk classification levels for scam detection.
 */
enum class RiskLevel(
    val label: String,
    val minScore: Int,
    val maxScore: Int
) {
    SAFE("Safe", 0, 30),
    MEDIUM("Medium Risk", 31, 70),
    HIGH("High Risk", 71, 100);

    companion object {
        fun fromScore(score: Int): RiskLevel = when {
            score <= 30 -> SAFE
            score <= 70 -> MEDIUM
            else -> HIGH
        }
    }
}

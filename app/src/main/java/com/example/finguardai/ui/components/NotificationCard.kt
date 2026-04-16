package com.example.finguardai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.finguardai.data.model.RiskLevel
import com.example.finguardai.data.model.ScamNotification
import com.example.finguardai.detection.ScamDetectionEngine
import com.example.finguardai.ui.theme.DangerRed
import com.example.finguardai.ui.theme.DangerRedSurface
import com.example.finguardai.ui.theme.DangerRedSurfaceLight
import com.example.finguardai.ui.theme.LightBackground
import com.example.finguardai.ui.theme.SafeGreen
import com.example.finguardai.ui.theme.SafeGreenSurface
import com.example.finguardai.ui.theme.SafeGreenSurfaceLight
import com.example.finguardai.ui.theme.WarningAmber
import com.example.finguardai.ui.theme.WarningAmberSurface
import com.example.finguardai.ui.theme.WarningAmberSurfaceLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Card component displaying a scam notification analysis result.
 * Used in both Home screen (single latest) and History screen (list).
 * Supports suspicious word highlighting in the message body.
 */
@Composable
fun NotificationCard(
    notification: ScamNotification,
    modifier: Modifier = Modifier,
    showFullMessage: Boolean = false
) {
    val riskLevel = RiskLevel.fromScore(notification.riskPercentage)
    val isLight = MaterialTheme.colorScheme.background == LightBackground

    val riskColor = when (riskLevel) {
        RiskLevel.SAFE -> SafeGreen
        RiskLevel.MEDIUM -> WarningAmber
        RiskLevel.HIGH -> DangerRed
    }

    val riskBgColor = when (riskLevel) {
        RiskLevel.SAFE -> if (isLight) SafeGreenSurfaceLight else SafeGreenSurface
        RiskLevel.MEDIUM -> if (isLight) WarningAmberSurfaceLight else WarningAmberSurface
        RiskLevel.HIGH -> if (isLight) DangerRedSurfaceLight else DangerRedSurface
    }

    val appIcon = getAppIcon(notification.sourceApp)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: App icon + Sender + Risk badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // App icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = appIcon,
                            contentDescription = notification.sourceAppLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = notification.sender,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = notification.sourceAppLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Risk badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(riskBgColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${notification.riskPercentage}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = riskColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message body with highlighted suspicious words
            val suspiciousWords = ScamDetectionEngine.findSuspiciousWords(notification.messageBody)
            val annotatedMessage = buildHighlightedText(
                text = notification.messageBody,
                highlights = suspiciousWords,
                highlightColor = riskColor
            )

            Text(
                text = annotatedMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                maxLines = if (showFullMessage) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Risk label + Explanation + Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Risk label chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(riskBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = riskColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = notification.riskLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = riskColor
                        )
                    }
                }

                Text(
                    text = formatTimestamp(notification.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Explanation
            if (notification.explanation.isNotBlank() &&
                notification.explanation != "No suspicious patterns detected"
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = notification.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Builds an AnnotatedString with suspicious keywords highlighted.
 */
@Composable
private fun buildHighlightedText(
    text: String,
    highlights: List<String>,
    highlightColor: Color
) = buildAnnotatedString {
    if (highlights.isEmpty()) {
        append(text)
        return@buildAnnotatedString
    }

    val lowerText = text.lowercase()
    var currentIndex = 0

    // Find all highlight positions
    data class HighlightRange(val start: Int, val end: Int)

    val ranges = mutableListOf<HighlightRange>()
    for (keyword in highlights) {
        val lowerKeyword = keyword.lowercase()
        var searchFrom = 0
        while (true) {
            val index = lowerText.indexOf(lowerKeyword, searchFrom)
            if (index == -1) break
            ranges.add(HighlightRange(index, index + keyword.length))
            searchFrom = index + 1
        }
    }

    // Sort and merge overlapping ranges
    val sortedRanges = ranges.sortedBy { it.start }
    val mergedRanges = mutableListOf<HighlightRange>()
    for (range in sortedRanges) {
        if (mergedRanges.isEmpty() || mergedRanges.last().end < range.start) {
            mergedRanges.add(range)
        } else {
            val last = mergedRanges.removeAt(mergedRanges.lastIndex)
            mergedRanges.add(HighlightRange(last.start, maxOf(last.end, range.end)))
        }
    }

    // Build the annotated string
    for (range in mergedRanges) {
        if (currentIndex < range.start) {
            append(text.substring(currentIndex, range.start))
        }
        withStyle(
            SpanStyle(
                color = highlightColor,
                fontWeight = FontWeight.Bold,
                background = highlightColor.copy(alpha = 0.1f)
            )
        ) {
            append(text.substring(range.start, range.end.coerceAtMost(text.length)))
        }
        currentIndex = range.end
    }
    if (currentIndex < text.length) {
        append(text.substring(currentIndex))
    }
}

private fun getAppIcon(packageName: String): ImageVector {
    return when {
        packageName.contains("messaging") || packageName.contains("mms") -> Icons.Default.Message
        packageName.contains("gm") || packageName.contains("outlook") -> Icons.Default.Email
        else -> Icons.Default.Notifications
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000}m ago"
        diff < 86_400_000 -> "${diff / 3_600_000}h ago"
        else -> {
            val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}

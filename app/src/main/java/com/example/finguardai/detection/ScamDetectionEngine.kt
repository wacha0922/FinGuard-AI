package com.example.finguardai.detection

import com.example.finguardai.data.model.RiskLevel

/**
 * Core AI-based scam detection engine using a hybrid approach:
 * - Rule-based regex pattern matching for known scam indicators
 * - Keyword scoring with weighted categories
 * - Link analysis for suspicious URLs
 *
 * Produces a risk score (0-100), risk label, and human-readable explanation.
 */
object ScamDetectionEngine {

    data class ScamAnalysisResult(
        val riskPercentage: Int,
        val riskLevel: RiskLevel,
        val explanation: String,
        val matchedPatterns: List<String>
    )

    // ── Regex Patterns ──────────────────────────────────────────────────

    private data class PatternRule(
        val name: String,
        val regex: Regex,
        val score: Int
    )

    private val PATTERNS = listOf(
        PatternRule(
            "OTP/Verification Code",
            Regex("""(?i)\b(otp|verification\s*code|one[\s-]*time\s*password|auth(?:entication)?\s*code)\s*(?:is|:)?\s*\d{4,8}\b"""),
            20
        ),
        PatternRule(
            "OTP Sharing Request",
            Regex("""(?i)(share|send|tell|give)\s*(your|the|ur)\s*(otp|code|pin|password|cvv)"""),
            25
        ),
        PatternRule(
            "Fake Bank Alert",
            Regex("""(?i)(account|card|atm|debit|credit).{0,30}(block|suspend|deactivat|frozen|compromis|unauthori)"""),
            20
        ),
        PatternRule(
            "KYC Threat",
            Regex("""(?i)(kyc|pan|aadhaar|aadhar).{0,30}(update|verify|expire|mandatory|immediate|link)"""),
            20
        ),
        PatternRule(
            "Prize/Lottery Scam",
            Regex("""(?i)(won|winner|congratulat|selected|lucky).{0,40}(prize|reward|lottery|cash|lakh|crore|million|gift\s*card)"""),
            25
        ),
        PatternRule(
            "UPI/Payment Request",
            Regex("""(?i)(upi|gpay|paytm|phonepe|bhim).{0,30}(send|transfer|pay|collect|request|receive)"""),
            15
        ),
        PatternRule(
            "Threatening Deadline",
            Regex("""(?i)(within|before)\s*\d+\s*(hour|hr|minute|min|day).{0,20}(block|cancel|suspend|close|legal|arrest|action)"""),
            20
        ),
        PatternRule(
            "Call-to-Action Pressure",
            Regex("""(?i)(call|contact|dial|reach)\s*(immediately|now|urgently|asap|at\s*once)\s*(on|at)?\s*[\d\-+]+"""),
            15
        ),
        PatternRule(
            "Refund Bait",
            Regex("""(?i)(refund|cashback|reimburse|claim).{0,30}(click|link|call|process|pending|failed)"""),
            20
        ),
        PatternRule(
            "Job Offer Scam",
            Regex("""(?i)(work\s*from\s*home|earn|income|salary).{0,30}(daily|monthly|per\s*day|lakhs|₹|rs\.?\s*\d)"""),
            15
        )
    )

    // ── Keyword Categories ──────────────────────────────────────────────

    private data class KeywordCategory(
        val name: String,
        val keywords: List<String>,
        val scorePerMatch: Int,
        val maxScore: Int
    )

    private val KEYWORD_CATEGORIES = listOf(
        KeywordCategory(
            "Urgency",
            listOf(
                "urgent", "immediately", "act now", "right away", "expires today",
                "limited time", "hurry", "don't delay", "asap", "last chance",
                "final warning", "time sensitive", "expiring", "deadline"
            ),
            scorePerMatch = 6,
            maxScore = 18
        ),
        KeywordCategory(
            "Financial Threat",
            listOf(
                "blocked", "suspended", "unauthorized", "verify account",
                "security alert", "unusual activity", "fraud detected",
                "account locked", "transaction failed", "payment declined",
                "card blocked", "hold on account"
            ),
            scorePerMatch = 7,
            maxScore = 21
        ),
        KeywordCategory(
            "Reward/Lure",
            listOf(
                "won", "prize", "lottery", "cashback", "free", "bonus",
                "gift card", "reward", "selected", "exclusive offer",
                "special discount", "claim now", "guaranteed income"
            ),
            scorePerMatch = 5,
            maxScore = 15
        ),
        KeywordCategory(
            "Impersonation",
            listOf(
                "rbi", "income tax", "customs", "police", "government",
                "court", "legal notice", "cbdt", "sebi", "ministry",
                "irs", "fbi", "interpol"
            ),
            scorePerMatch = 8,
            maxScore = 16
        ),
        KeywordCategory(
            "Data Harvesting",
            listOf(
                "password", "pin", "cvv", "card number", "bank details",
                "social security", "ssn", "aadhaar", "pan number",
                "mother's maiden", "date of birth", "login credentials"
            ),
            scorePerMatch = 8,
            maxScore = 24
        )
    )

    // ── Sensitivity Multiplier ──────────────────────────────────────────

    private var sensitivityMultiplier: Float = 1.0f

    fun setSensitivity(level: Float) {
        // level: 0.0 (least sensitive) to 1.0 (most sensitive)
        sensitivityMultiplier = 0.5f + (level * 1.0f) // Range: 0.5x to 1.5x
    }

    // ── Analysis ────────────────────────────────────────────────────────

    fun analyze(text: String): ScamAnalysisResult {
        if (text.isBlank()) {
            return ScamAnalysisResult(0, RiskLevel.SAFE, "No content to analyze", emptyList())
        }

        val lowerText = text.lowercase()
        var totalScore = 0f
        val matchedPatterns = mutableListOf<String>()
        val explanationParts = mutableListOf<String>()

        // Phase 1: Regex pattern matching
        for (pattern in PATTERNS) {
            if (pattern.regex.containsMatchIn(text)) {
                totalScore += pattern.score
                matchedPatterns.add(pattern.name)
                explanationParts.add(pattern.name)
            }
        }

        // Phase 2: Keyword scoring
        for (category in KEYWORD_CATEGORIES) {
            var categoryScore = 0
            val matchedKeywords = mutableListOf<String>()
            for (keyword in category.keywords) {
                if (lowerText.contains(keyword)) {
                    categoryScore += category.scorePerMatch
                    matchedKeywords.add(keyword)
                }
            }
            if (categoryScore > 0) {
                val cappedScore = categoryScore.coerceAtMost(category.maxScore)
                totalScore += cappedScore
                if (matchedKeywords.isNotEmpty()) {
                    matchedPatterns.add("${category.name}: ${matchedKeywords.joinToString(", ")}")
                }
            }
        }

        // Phase 3: Link analysis
        val linkResult = LinkAnalyzer.analyze(text)
        if (linkResult.suspiciousUrls.isNotEmpty()) {
            totalScore += linkResult.riskScore
            matchedPatterns.addAll(linkResult.reasons)
            explanationParts.addAll(linkResult.reasons)
        }

        // Apply sensitivity multiplier
        val adjustedScore = (totalScore * sensitivityMultiplier).toInt().coerceIn(0, 100)
        val riskLevel = RiskLevel.fromScore(adjustedScore)

        // Build explanation
        val explanation = when {
            matchedPatterns.isEmpty() -> "No suspicious patterns detected"
            matchedPatterns.size == 1 -> "Detected: ${matchedPatterns.first()}"
            else -> {
                val top = matchedPatterns.take(3).joinToString(", ")
                val extra = if (matchedPatterns.size > 3) " (+${matchedPatterns.size - 3} more)" else ""
                "Detected: $top$extra"
            }
        }

        return ScamAnalysisResult(
            riskPercentage = adjustedScore,
            riskLevel = riskLevel,
            explanation = explanation,
            matchedPatterns = matchedPatterns
        )
    }

    /**
     * Returns all suspicious keywords found in the text for UI highlighting.
     */
    fun findSuspiciousWords(text: String): List<String> {
        val lowerText = text.lowercase()
        val found = mutableListOf<String>()
        for (category in KEYWORD_CATEGORIES) {
            for (keyword in category.keywords) {
                if (lowerText.contains(keyword)) {
                    found.add(keyword)
                }
            }
        }
        return found.distinct()
    }
}

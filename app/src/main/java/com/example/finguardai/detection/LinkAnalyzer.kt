package com.example.finguardai.detection

/**
 * Utility for analyzing URLs found in notification messages.
 * Detects suspicious links, URL shorteners, IP-based URLs, and misspelled domains.
 */
object LinkAnalyzer {

    private val URL_REGEX = Regex(
        """(https?://[^\s<>"{}|\\^`\[\]]+)|(www\.[^\s<>"{}|\\^`\[\]]+)""",
        RegexOption.IGNORE_CASE
    )

    private val KNOWN_SHORTENERS = setOf(
        "bit.ly", "tinyurl.com", "goo.gl", "t.co", "ow.ly",
        "is.gd", "buff.ly", "rebrand.ly", "cutt.ly", "short.io",
        "rb.gy", "clck.ru", "shorturl.at", "tiny.cc"
    )

    private val LEGITIMATE_DOMAINS = setOf(
        "google.com", "facebook.com", "amazon.com", "microsoft.com",
        "apple.com", "paypal.com", "netflix.com", "instagram.com",
        "twitter.com", "linkedin.com", "whatsapp.com", "youtube.com",
        "sbi.co.in", "hdfcbank.com", "icicibank.com", "axisbank.com",
        "paytm.com", "phonepe.com", "gpay.com"
    )

    private val IP_URL_REGEX = Regex(
        """https?://\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}""",
        RegexOption.IGNORE_CASE
    )

    data class LinkAnalysisResult(
        val urls: List<String>,
        val suspiciousUrls: List<String>,
        val reasons: List<String>,
        val riskScore: Int
    )

    fun analyze(text: String): LinkAnalysisResult {
        val urls = extractUrls(text)
        if (urls.isEmpty()) {
            return LinkAnalysisResult(emptyList(), emptyList(), emptyList(), 0)
        }

        val suspiciousUrls = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var riskScore = 0

        for (url in urls) {
            val domain = extractDomain(url)

            // Check for URL shorteners
            if (KNOWN_SHORTENERS.any { domain.contains(it, ignoreCase = true) }) {
                suspiciousUrls.add(url)
                reasons.add("Uses URL shortener ($domain) to hide real destination")
                riskScore += 15
                continue
            }

            // Check for IP-based URLs
            if (IP_URL_REGEX.containsMatchIn(url)) {
                suspiciousUrls.add(url)
                reasons.add("URL uses IP address instead of domain name")
                riskScore += 25
                continue
            }

            // Check for non-HTTPS
            if (url.startsWith("http://", ignoreCase = true)) {
                suspiciousUrls.add(url)
                reasons.add("Insecure HTTP link (no encryption)")
                riskScore += 10
            }

            // Check for misspelled domains (typosquatting)
            val misspelledDomain = checkTyposquatting(domain)
            if (misspelledDomain != null) {
                suspiciousUrls.add(url)
                reasons.add("Domain '$domain' looks like a misspelling of '$misspelledDomain'")
                riskScore += 20
            }

            // Check for suspicious TLDs
            val suspiciousTlds = listOf(".xyz", ".top", ".club", ".work", ".buzz", ".tk", ".ml", ".ga", ".cf")
            if (suspiciousTlds.any { domain.endsWith(it, ignoreCase = true) }) {
                suspiciousUrls.add(url)
                reasons.add("Uses suspicious domain extension")
                riskScore += 10
            }

            // Check for excessive subdomains (e.g., login.secure.bank.evil.com)
            val subdomainCount = domain.count { it == '.' }
            if (subdomainCount >= 3) {
                suspiciousUrls.add(url)
                reasons.add("Excessive subdomains — may be impersonating a legitimate site")
                riskScore += 15
            }
        }

        return LinkAnalysisResult(
            urls = urls,
            suspiciousUrls = suspiciousUrls.distinct(),
            reasons = reasons,
            riskScore = riskScore.coerceAtMost(40)
        )
    }

    private fun extractUrls(text: String): List<String> {
        return URL_REGEX.findAll(text).map { it.value.trimEnd('.', ',', ')', ']') }.toList()
    }

    private fun extractDomain(url: String): String {
        return url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
            .substringBefore(":")
            .lowercase()
    }

    /**
     * Simple typosquatting detection using character-level comparison.
     * Returns the legitimate domain if a close match is found, null otherwise.
     */
    private fun checkTyposquatting(domain: String): String? {
        val cleanDomain = domain.substringBeforeLast(".") // Remove TLD for comparison
        for (legit in LEGITIMATE_DOMAINS) {
            val cleanLegit = legit.substringBeforeLast(".")
            if (cleanDomain != cleanLegit && levenshteinDistance(cleanDomain, cleanLegit) <= 2) {
                return legit
            }
        }
        return null
    }

    /**
     * Calculates Levenshtein distance between two strings.
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val len1 = s1.length
        val len2 = s2.length
        val dp = Array(len1 + 1) { IntArray(len2 + 1) }

        for (i in 0..len1) dp[i][0] = i
        for (j in 0..len2) dp[0][j] = j

        for (i in 1..len1) {
            for (j in 1..len2) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[len1][len2]
    }
}

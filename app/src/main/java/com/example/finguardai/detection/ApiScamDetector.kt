package com.example.finguardai.detection

/**
 * Placeholder interface for future cloud-based AI scam detection.
 * Designed for drop-in integration with Gemini API, OpenAI API, or similar services.
 *
 * Currently falls back to the local [ScamDetectionEngine].
 */
interface ApiScamDetector {

    /**
     * Analyzes text for scam indicators using a remote AI model.
     * @param text The message text to analyze
     * @return Analysis result with risk score and explanation
     */
    suspend fun analyzeRemote(text: String): ScamDetectionEngine.ScamAnalysisResult
}

/**
 * Stub implementation that delegates to the local engine.
 * Replace this with actual API calls when integrating a cloud AI service.
 *
 * Example integration points:
 * - Google Gemini API: POST to https://generativelanguage.googleapis.com/v1/models/gemini-pro:generateContent
 * - OpenAI API: POST to https://api.openai.com/v1/chat/completions
 *
 * The prompt should instruct the model to:
 * 1. Analyze the message for scam/fraud indicators
 * 2. Return a structured response with: riskPercentage (0-100), riskLabel, explanation
 */
class LocalFallbackDetector : ApiScamDetector {

    override suspend fun analyzeRemote(text: String): ScamDetectionEngine.ScamAnalysisResult {
        // TODO: Replace with actual API call when cloud AI integration is ready
        // For now, delegate to the on-device engine
        return ScamDetectionEngine.analyze(text)
    }
}

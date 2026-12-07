package com.kadhafi.smartklip.core.domain

/**
 * Optional AI summarizer interface implemented by :core:network (BYOK Gemini API).
 */
interface ArticleSummarizer {
    suspend fun summarize(
        apiKey: String,
        title: String,
        content: String,
    ): String?
}

package com.kadhafi.smartklip.core.network

import com.kadhafi.smartklip.core.domain.ArticleSummarizer
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

private const val MAX_INPUT_CHARS = 8_000
private const val GEMINI_ENDPOINT =
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

@Serializable
private data class GeminiRequest(
    val contents: List<GeminiContent>,
)

@Serializable
private data class GeminiContent(
    val parts: List<GeminiPart>,
)

@Serializable
private data class GeminiPart(
    val text: String,
)

@Serializable
private data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
)

@Serializable
private data class GeminiCandidate(
    val content: GeminiContent? = null,
)

/**
 * BYOK Gemini API implementation of [ArticleSummarizer] using the shared pooled Ktor client.
 */
class GeminiArticleSummarizer
    @Inject
    constructor(
        private val httpClient: HttpClient,
    ) : ArticleSummarizer {
        private val json = Json { ignoreUnknownKeys = true }

        override suspend fun summarize(
            apiKey: String,
            title: String,
            content: String,
        ): String? {
            val trimmedKey = apiKey.trim()
            if (trimmedKey.isEmpty() || content.isBlank()) return null

            val prompt =
                buildString {
                    appendLine("Summarize the following article into exactly 3 concise bullet points.")
                    appendLine("Title: $title")
                    appendLine("Content:")
                    append(content.take(MAX_INPUT_CHARS))
                }

            val payload =
                json.encodeToString(
                    GeminiRequest(
                        contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                    ),
                )

            return runCatching {
                val response =
                    httpClient.post("$GEMINI_ENDPOINT?key=$trimmedKey") {
                        contentType(ContentType.Application.Json)
                        setBody(payload)
                    }
                if (response.status.isSuccess()) {
                    parseResponseText(response.bodyAsText())
                } else {
                    null
                }
            }.getOrNull()
        }

        internal fun parseResponseText(rawJson: String): String? =
            runCatching {
                json.decodeFromString<GeminiResponse>(rawJson)
                    .candidates
                    .firstOrNull()
                    ?.content
                    ?.parts
                    ?.firstOrNull()
                    ?.text
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            }.getOrNull()
    }

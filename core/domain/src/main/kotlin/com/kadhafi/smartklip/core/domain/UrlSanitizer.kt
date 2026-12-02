package com.kadhafi.smartklip.core.domain

import java.net.URI
import java.util.Locale

/**
 * Result of normalizing and validating a user-supplied or shared URL.
 */
data class NormalizedUrl(
    val originalUrl: String,
    val normalizedUrl: String,
    val domain: String,
)

/**
 * Validates HTTP(S) URLs, extracts URLs from shared text, and strips common tracking query parameters.
 */
object UrlSanitizer {
    private val urlExtractRegex = Regex("https?://[^\\s<>\"'()]+", RegexOption.IGNORE_CASE)
    private val trackingParams =
        setOf(
            "fbclid",
            "gclid",
            "dclid",
            "msclkid",
            "mc_cid",
            "mc_eid",
            "igshid",
            "si",
            "ref_src",
            "s",
        )

    fun extractFirstHttpUrl(rawText: String): String? {
        val match = urlExtractRegex.find(rawText.trim()) ?: return null
        return match.value.trimEnd('.', ',', ';', '!', '?')
    }

    fun normalize(
        rawInput: String,
        stripTrackingParams: Boolean = true,
    ): NormalizedUrl? {
        val extracted = extractFirstHttpUrl(rawInput) ?: return null
        val parsed = runCatching { URI(extracted) }.getOrNull()
        val scheme = parsed?.scheme?.lowercase(Locale.ROOT)?.takeIf { it == "http" || it == "https" }
        val host = parsed?.host?.lowercase(Locale.ROOT)?.takeIf { it.isNotBlank() }

        return if (parsed == null || scheme == null || host == null) {
            null
        } else {
            val cleanDomain = host.removePrefix("www.")
            val portPart = if (parsed.port != -1) ":${parsed.port}" else ""
            val cleanPath = parsed.rawPath?.trimEnd('/')?.ifEmpty { "" }.orEmpty()
            val cleanQuery = filterQuery(parsed.rawQuery, stripTrackingParams)

            val normalized =
                buildString {
                    append(scheme)
                    append("://")
                    append(host)
                    append(portPart)
                    append(cleanPath)
                    if (!cleanQuery.isNullOrEmpty()) {
                        append('?')
                        append(cleanQuery)
                    }
                }

            NormalizedUrl(
                originalUrl = extracted,
                normalizedUrl = normalized,
                domain = cleanDomain,
            )
        }
    }

    private fun filterQuery(
        rawQuery: String?,
        stripTrackingParams: Boolean,
    ): String? {
        val result =
            when {
                rawQuery.isNullOrBlank() -> null
                !stripTrackingParams -> rawQuery
                else -> {
                    rawQuery
                        .split('&')
                        .filter { pair ->
                            val key = pair.substringBefore('=').lowercase(Locale.ROOT)
                            key.isNotBlank() && !key.startsWith("utm_") && key !in trackingParams
                        }
                        .takeIf { it.isNotEmpty() }
                        ?.joinToString("&")
                }
            }
        return result
    }
}

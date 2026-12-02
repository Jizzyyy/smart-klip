package com.kadhafi.smartklip.core.network

import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.ByteArrayOutputStream
import java.net.URI
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

private const val MAX_HTML_BYTES = 512 * 1024
private const val STREAM_BUFFER_BYTES = 8 * 1024
private const val WORDS_PER_MINUTE = 200.0
private const val MAX_READER_CHARS = 24_000
private const val MIN_PARAGRAPH_CHARS = 20

/**
 * Extracted OpenGraph metadata and clean reader text for a fetched webpage.
 */
data class ExtractedPageMetadata(
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val faviconUrl: String?,
    val readerContent: String?,
    val estimatedReadMinutes: Int,
)

/**
 * Fetches HTML with a strict 512 KB streaming cap and parses OpenGraph + reader text via Jsoup.
 */
class HtmlMetadataExtractor
    @Inject
    constructor(
        private val httpClient: HttpClient,
    ) {
        suspend fun fetchAndExtract(url: String): ExtractedPageMetadata? =
            runCatching {
                httpClient.prepareGet(url) {
                    headers.append(
                        HttpHeaders.UserAgent,
                        "Mozilla/5.0 (Linux; Android 14) SmartKlip/1.0",
                    )
                }.execute { response ->
                    val contentType = response.contentType()
                    val isHtml =
                        contentType == null ||
                            contentType.match(ContentType.Text.Html) ||
                            contentType.match(ContentType.parse("application/xhtml+xml"))
                    if (!response.status.isSuccess() || !isHtml) {
                        return@execute null
                    }

                    val channel = response.bodyAsChannel()
                    val buffer = ByteArray(STREAM_BUFFER_BYTES)
                    val output = ByteArrayOutputStream()
                    while (!channel.isClosedForRead && output.size() < MAX_HTML_BYTES) {
                        val remaining = MAX_HTML_BYTES - output.size()
                        val read = channel.readAvailable(buffer, 0, minOf(buffer.size, remaining))
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                    }

                    val html = output.toString(Charsets.UTF_8.name())
                    parseHtml(html = html, baseUrl = url)
                }
            }.getOrNull()

        fun parseHtml(
            html: String,
            baseUrl: String,
        ): ExtractedPageMetadata? {
            if (html.isBlank()) return null
            val doc = Jsoup.parse(html, baseUrl)
            val rawTitle =
                metaContent(doc, "meta[property=og:title]")
                    ?: metaContent(doc, "meta[name=twitter:title]")
                    ?: doc.title().trim().takeIf { it.isNotEmpty() }

            return rawTitle?.let { title -> buildMetadata(doc = doc, baseUrl = baseUrl, title = title) }
        }

        private fun buildMetadata(
            doc: Document,
            baseUrl: String,
            title: String,
        ): ExtractedPageMetadata {
            val description =
                metaContent(doc, "meta[property=og:description]")
                    ?: metaContent(doc, "meta[name=description]")
                    ?: metaContent(doc, "meta[name=twitter:description]")

            val imageUrl =
                resolveAbsoluteUrl(
                    baseUrl = baseUrl,
                    candidate =
                        metaContent(doc, "meta[property=og:image]")
                            ?: metaContent(doc, "meta[name=twitter:image]"),
                )

            val faviconHref =
                doc.selectFirst("link[rel~=(?i)^(shortcut )?icon$]")?.attr("href")
                    ?: doc.selectFirst("link[rel~=(?i)apple-touch-icon]")?.attr("href")
                    ?: "/favicon.ico"
            val faviconUrl = resolveAbsoluteUrl(baseUrl = baseUrl, candidate = faviconHref)

            val readerContent = extractReaderText(doc)
            val wordCount = readerContent?.split(Regex("\\s+"))?.count { it.isNotBlank() } ?: 0
            val minutes = max(1, (wordCount / WORDS_PER_MINUTE).roundToInt())

            return ExtractedPageMetadata(
                title = title,
                description = description,
                imageUrl = imageUrl,
                faviconUrl = faviconUrl,
                readerContent = readerContent,
                estimatedReadMinutes = minutes,
            )
        }

        private fun metaContent(
            doc: Document,
            selector: String,
        ): String? =
            doc.selectFirst(selector)
                ?.attr("content")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

        private fun extractReaderText(doc: Document): String? {
            doc.select("script, style, nav, footer, header, aside, noscript").remove()
            val container = doc.selectFirst("article") ?: doc.selectFirst("main") ?: doc.body()
            val paragraphs =
                container
                    ?.select("p, h1, h2, h3, li")
                    ?.map { it.text().trim() }
                    ?.filter { it.length > MIN_PARAGRAPH_CHARS }
                    .orEmpty()

            val joined =
                if (paragraphs.isNotEmpty()) {
                    paragraphs.joinToString(separator = "\n\n")
                } else {
                    container?.text()?.trim().orEmpty()
                }
            return joined.take(MAX_READER_CHARS).takeIf { it.isNotBlank() }
        }

        private fun resolveAbsoluteUrl(
            baseUrl: String,
            candidate: String?,
        ): String? {
            val trimmed = candidate?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return runCatching { URI(baseUrl).resolve(trimmed).toString() }.getOrNull()
        }
    }

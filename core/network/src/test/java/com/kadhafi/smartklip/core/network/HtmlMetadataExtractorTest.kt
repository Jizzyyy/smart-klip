package com.kadhafi.smartklip.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlMetadataExtractorTest {
    private val extractor = HtmlMetadataExtractor(HttpClient(OkHttp))

    @Test
    fun `parseHtml extracts OpenGraph tags, resolves relative URLs, and cleans reader text`() {
        val html =
            """
            <!doctype html>
            <html>
              <head>
                <meta property="og:title" content="Quiet Luxury in Compose" />
                <meta property="og:description" content="Practical tips for warm minimalism." />
                <meta property="og:image" content="/assets/cover.webp" />
                <link rel="icon" href="/icons/favicon.png" />
                <title>Fallback Title</title>
              </head>
              <body>
                <nav>Home | About</nav>
                <article>
                  <p>First long paragraph explaining how tonal elevation reduces GPU overdraw on Android devices.</p>
                  <p>Second paragraph covering Haze blur budgets and power saver fallbacks.</p>
                </article>
                <script>console.log('ignore me')</script>
              </body>
            </html>
            """.trimIndent()

        val result = extractor.parseHtml(html = html, baseUrl = "https://example.com/posts/compose")

        assertNotNull(result)
        assertEquals("Quiet Luxury in Compose", result?.title)
        assertEquals("Practical tips for warm minimalism.", result?.description)
        assertEquals("https://example.com/assets/cover.webp", result?.imageUrl)
        assertEquals("https://example.com/icons/favicon.png", result?.faviconUrl)
        assertTrue(result?.readerContent?.contains("tonal elevation") == true)
        assertTrue(result?.readerContent?.contains("ignore me") == false)
        assertEquals(1, result?.estimatedReadMinutes)
    }

    @Test
    fun `parseHtml falls back to title and meta description when OpenGraph is absent`() {
        val html =
            """
            <html>
              <head>
                <title>Kotlin Coroutines Guide</title>
                <meta name="description" content="Structured concurrency basics." />
              </head>
              <body><main><p>Structured concurrency keeps coroutines scoped cleanly.</p></main></body>
            </html>
            """.trimIndent()

        val result = extractor.parseHtml(html = html, baseUrl = "https://kotlinlang.org/docs")

        assertNotNull(result)
        assertEquals("Kotlin Coroutines Guide", result?.title)
        assertEquals("Structured concurrency basics.", result?.description)
        assertNull(result?.imageUrl)
        assertEquals("https://kotlinlang.org/favicon.ico", result?.faviconUrl)
    }

    @Test
    fun `parseHtml returns null for blank or titleless HTML`() {
        assertNull(extractor.parseHtml(html = "   ", baseUrl = "https://example.com"))
        assertNull(
            extractor.parseHtml(
                html = "<html><body><p>No title</p></body></html>",
                baseUrl = "https://example.com",
            ),
        )
    }
}

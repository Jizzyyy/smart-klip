package com.kadhafi.smartklip.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeminiArticleSummarizerTest {
    private val summarizer = GeminiArticleSummarizer(HttpClient(OkHttp))

    @Test
    fun `parseResponseText extracts generated summary from Gemini JSON`() {
        val sampleJson =
            """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "- Point 1\n- Point 2\n- Point 3" }
                    ]
                  }
                }
              ]
            }
            """.trimIndent()

        assertEquals("- Point 1\n- Point 2\n- Point 3", summarizer.parseResponseText(sampleJson))
        assertNull(summarizer.parseResponseText("{}"))
    }
}

package com.kadhafi.smartklip.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UrlSanitizerTest {
    @Test
    fun `extractFirstHttpUrl extracts clean URL from shared text`() {
        val shared = "Check out this Compose guide! https://developer.android.com/compose?utm_source=x."
        assertEquals(
            "https://developer.android.com/compose?utm_source=x",
            UrlSanitizer.extractFirstHttpUrl(shared),
        )
    }

    @Test
    fun `normalize strips tracking params and normalizes host`() {
        val result =
            UrlSanitizer.normalize(
                "https://WWW.KotlinLang.org/docs/home.html/?utm_source=twitter&id=42&fbclid=abc",
            )

        assertNotNull(result)
        assertEquals("https://www.kotlinlang.org/docs/home.html?id=42", result?.normalizedUrl)
        assertEquals("kotlinlang.org", result?.domain)
    }

    @Test
    fun `normalize returns null for non-http schemes or plain text`() {
        assertNull(UrlSanitizer.normalize("javascript:alert(1)"))
        assertNull(UrlSanitizer.normalize("just some random notes without link"))
    }
}

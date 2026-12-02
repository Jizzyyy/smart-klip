package com.kadhafi.smartklip.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoTagRulesEngineTest {
    private val engine = AutoTagRulesEngine()

    @Test
    fun `suggestTags matches direct and subdomain hosts`() {
        assertEquals(listOf("dev"), engine.suggestTags("github.com"))
        assertEquals(listOf("design"), engine.suggestTags("www.dribbble.com"))
        assertEquals(listOf("article"), engine.suggestTags("engineering.medium.com"))
        assertTrue(engine.suggestTags("unknown-blog.example").isEmpty())
    }
}

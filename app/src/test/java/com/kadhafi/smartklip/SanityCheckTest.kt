package com.kadhafi.smartklip

import org.junit.Assert.assertEquals
import org.junit.Test

class SanityCheckTest {
    @Test
    fun `application package namespace matches expected id`() {
        assertEquals("com.kadhafi.smartklip", BuildConfig.APPLICATION_ID.removeSuffix(".debug"))
    }
}

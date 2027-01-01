package com.abhinav.kvickly.feature.worker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParseVerificationCallbackParamsTest {
    @Test
    fun parsesSuccessfulCallback() {
        val payload = parseVerificationCallbackParams(
            scheme = "kvickly",
            host = "verification",
            path = "/callback",
            queryParams = mapOf("success" to "true", "scope" to "ADHAR"),
        )
        assertTrue(payload?.success == true)
        assertEquals("ADHAR", payload?.scope)
        assertNull(payload?.errCode)
    }

    @Test
    fun parsesFailureCallbackWithErrorParams() {
        val payload = parseVerificationCallbackParams(
            scheme = "kvickly",
            host = "verification",
            path = "/callback",
            queryParams = mapOf(
                "success" to "false",
                "errCode" to "USER_CANCELLED",
                "errMessage" to "Consent denied",
            ),
        )
        assertFalse(payload?.success != false)
        assertEquals("USER_CANCELLED", payload?.errCode)
        assertEquals("Consent denied", payload?.errMessage)
    }

    @Test
    fun infersFailureWhenErrorExistsWithoutSuccessParam() {
        val payload = parseVerificationCallbackParams(
            scheme = "kvickly",
            host = "verification",
            path = "/callback",
            queryParams = mapOf("error" to "access_denied"),
        )
        assertFalse(payload?.success != false)
        assertEquals("access_denied", payload?.errCode)
    }

    @Test
    fun ignoresUnexpectedUri() {
        assertNull(
            parseVerificationCallbackParams(
                scheme = "https",
                host = "example.com",
                path = "/callback",
                queryParams = emptyMap(),
            ),
        )
    }
}

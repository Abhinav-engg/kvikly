package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.InitiateVerificationResponseDto
import com.abhinav.kvickly.core.network.dto.VerificationStatusResponseDto
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttemptStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VerificationMappersTest {
    @Test
    fun mapsAllVerificationStatuses() {
        assertEquals(VerificationAttemptStatus.INITIATED, parseVerificationAttemptStatus("INITIATED"))
        assertEquals(VerificationAttemptStatus.AUTHENTICATED, parseVerificationAttemptStatus("authenticated"))
        assertEquals(VerificationAttemptStatus.VERIFIED, parseVerificationAttemptStatus("VERIFIED"))
        assertEquals(VerificationAttemptStatus.REJECTED, parseVerificationAttemptStatus("REJECTED"))
        assertEquals(VerificationAttemptStatus.MANUAL_REVIEW, parseVerificationAttemptStatus("MANUAL_REVIEW"))
        assertEquals(VerificationAttemptStatus.EXPIRED, parseVerificationAttemptStatus("EXPIRED"))
        assertEquals(VerificationAttemptStatus.FAILED, parseVerificationAttemptStatus("FAILED"))
        assertNull(parseVerificationAttemptStatus("UNKNOWN"))
    }

    @Test
    fun mapsInitiateResponseAndRejectsBlankUrl() {
        val valid = toDomainInitiateVerification(
            InitiateVerificationResponseDto("id-1", "https://digilocker.test", "2026-12-30T00:00:00Z"),
        )
        assertEquals("id-1", valid?.verificationId)
        assertNull(
            toDomainInitiateVerification(
                InitiateVerificationResponseDto("id-1", " ", "2026-12-30T00:00:00Z"),
            ),
        )
    }

    @Test
    fun mapsStatusResponse() {
        val mapped = toDomainVerificationAttempt(
            VerificationStatusResponseDto(
                verificationId = "v-1",
                provider = "SETU_DIGILOCKER",
                status = "VERIFIED",
                maskedAadhaar = "xxxx-xxxx-1234",
            ),
        )
        assertEquals("v-1", mapped?.verificationId)
        assertEquals(VerificationAttemptStatus.VERIFIED, mapped?.status)
        assertEquals("xxxx-xxxx-1234", mapped?.maskedAadhaar)
    }
}

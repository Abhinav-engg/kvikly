package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.AppError
import com.abhinav.kvickly.core.network.dto.WorkerProfileResponseDto
import com.abhinav.kvickly.core.session.SessionUserStatus
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkerMappersTest {
    @Test
    fun parsesGenderValues() {
        assertEquals(WorkerGender.MALE, parseWorkerGender("male"))
        assertEquals(WorkerGender.FEMALE, parseWorkerGender(" FEMALE "))
        assertEquals(WorkerGender.OTHERS, parseWorkerGender("OTHERS"))
        assertNull(parseWorkerGender("UNKNOWN"))
    }

    @Test
    fun parsesVerificationStatusWithFallback() {
        assertEquals(WorkerVerificationStatus.VERIFIED, parseWorkerVerificationStatus("VERIFIED"))
        assertEquals(WorkerVerificationStatus.PENDING, parseWorkerVerificationStatus("PROFILE_COMPLETED"))
        assertEquals(WorkerVerificationStatus.PENDING, parseWorkerVerificationStatus("PENDING_VERIFICATION"))
        assertEquals(WorkerVerificationStatus.REJECTED, parseWorkerVerificationStatus("REJECTED"))
        assertEquals(WorkerVerificationStatus.NOT_STARTED, parseWorkerVerificationStatus("NOT_STARTED"))
        assertEquals(
            WorkerVerificationStatus.VERIFIED,
            parseWorkerVerificationStatus(null, SessionUserStatus.ACTIVE),
        )
        assertEquals(
            WorkerVerificationStatus.PENDING,
            parseWorkerVerificationStatus(null, SessionUserStatus.PENDING_VERIFICATION),
        )
    }

    @Test
    fun mapsDtosAndDomainModels() {
        val createDto = toCreateWorkerProfileDto(
            CreateWorkerProfileInput(
                name = "  Abhinav Pal  ",
                gender = WorkerGender.MALE,
                dateOfBirth = LocalDate.of(2000, 5, 10),
                alternateMobileNumber = "  ",
                emailId = " a@b.com ",
                bio = "",
                address = " 12 Main St ",
                pincode = "110001",
                state = "Delhi",
                city = "New Delhi",
            ),
        )
        assertEquals("Abhinav Pal", createDto.name)
        assertNull(createDto.alternateMobileNumber)
        assertEquals("a@b.com", createDto.emailId)
        assertNull(createDto.bio)

        val updateDto = toUpdateWorkerProfileDto(
            UpdateWorkerProfileInput(bio = "  Pro  ", serviceArea = "  "),
        )
        assertEquals("Pro", updateDto.bio)
        assertNull(updateDto.serviceArea)

        val profile = toDomainWorkerProfile(
            WorkerProfileResponseDto(
                name = "Abhinav",
                gender = "MALE",
                dateOfBirth = "2000-05-10",
                address = "12 Main St",
                pincode = "110001",
                state = "Delhi",
                city = "New Delhi",
            ),
            fallbackUserStatus = SessionUserStatus.PENDING_VERIFICATION,
        )
        assertNotNull(profile)
        assertEquals(WorkerVerificationStatus.PENDING, profile?.verificationStatus)
    }

    @Test
    fun mapsValidationFieldErrors() {
        val error = toWorkerError(
            AppError.BadRequest(
                code = "VALIDATION_ERROR",
                detail = "Invalid",
                fieldErrors = mapOf("pincode" to "bad", "unknownField" to "ignored"),
            ),
        )
        assertTrue(error is WorkerError.Validation)
        val validation = error as WorkerError.Validation
        assertEquals(mapOf(WorkerField.PINCODE to "bad"), validation.fieldErrors)
    }
}

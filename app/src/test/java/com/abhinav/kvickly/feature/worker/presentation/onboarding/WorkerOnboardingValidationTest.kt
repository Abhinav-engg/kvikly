package com.abhinav.kvickly.feature.worker.presentation.onboarding

import androidx.lifecycle.SavedStateHandle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.formatDisplayDate
import com.abhinav.kvickly.feature.worker.domain.joinWorkerAddress
import com.abhinav.kvickly.feature.worker.domain.maskAadhaarNumber
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole
import com.abhinav.kvickly.feature.worker.domain.validation.validateAadhaar
import com.abhinav.kvickly.feature.worker.domain.validation.validateExperience
import com.abhinav.kvickly.feature.worker.domain.validation.validateHouseNumber
import com.abhinav.kvickly.feature.worker.domain.validation.validateJobRole
import com.abhinav.kvickly.feature.worker.domain.validation.validateLocality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkerOnboardingValidationTest {
    @Test
    fun joinsAddressPartsWithCommaAndSpace() {
        assertEquals("Y-29 Yuganter, Awadhpuri", joinWorkerAddress("  Y-29 Yuganter ", " Awadhpuri  "))
        assertEquals("Y-29 Yuganter", joinWorkerAddress("Y-29 Yuganter", "   "))
        assertEquals("Awadhpuri", joinWorkerAddress("", "Awadhpuri"))
        assertEquals("", joinWorkerAddress(" ", " "))
    }

    @Test
    fun formatsDisplayDateAndMasksAadhaar() {
        assertEquals("10/11/2006", formatDisplayDate("2006-11-10"))
        assertEquals("", formatDisplayDate("   "))
        assertEquals("invalid", formatDisplayDate("invalid"))
        assertEquals("9012", maskAadhaarNumber("123456789012"))
        assertEquals("", maskAadhaarNumber("12345"))
    }

    @Test
    fun validatesNewWorkerFields() {
        assertNull(validateHouseNumber("Flat 101"))
        assertEquals(R.string.worker_validation_house_number_required, validateHouseNumber("  ")?.resId)
        assertNull(validateLocality("Indiranagar"))
        assertEquals(R.string.worker_validation_locality_required, validateLocality("")?.resId)
        assertNull(validateJobRole(WorkerJobRole.TECHNICIAN))
        assertEquals(R.string.worker_validation_job_role_required, validateJobRole(null)?.resId)
        assertNull(validateExperience(WorkerExperience.ONE_TO_THREE_YEARS))
        assertEquals(R.string.worker_validation_experience_required, validateExperience(null)?.resId)
        assertNull(validateAadhaar(""))
        assertNull(validateAadhaar("123456789012"))
        assertEquals(R.string.worker_validation_aadhaar_invalid, validateAadhaar("12345")?.resId)
        assertEquals(R.string.worker_validation_aadhaar_invalid, validateAadhaar("12345678901a")?.resId)
    }

    @Test
    fun requiresContactFieldsInOnboardingAndIgnoresBioAndServiceArea() {
        val emptyState = WorkerOnboardingUiState()
        assertEquals(
            R.string.worker_validation_alternate_mobile_required,
            validateWorkerOnboardingField(WorkerField.ALTERNATE_MOBILE, emptyState, "9876543210")?.resId,
        )
        assertEquals(
            R.string.worker_validation_email_required,
            validateWorkerOnboardingField(WorkerField.EMAIL, emptyState, "9876543210")?.resId,
        )
        assertNull(validateWorkerOnboardingField(WorkerField.BIO, emptyState, "9876543210"))
        assertNull(validateWorkerOnboardingField(WorkerField.SERVICE_AREA, emptyState, "9876543210"))
    }

    @Test
    fun validatesJoinedAddressLengthAndMapsToLocationStep() {
        val longHouse = "H".repeat(WorkerConstants.MAX_ADDRESS_LENGTH - 5)
        val state = WorkerOnboardingUiState(
            houseNumber = longHouse,
            locality = "Sector 10",
            city = "Bhopal",
            state = "Madhya Pradesh",
            pincode = "462022",
        )
        val errors = validateWorkerOnboardingStep(WorkerOnboardingStep.LOCATION, state, "9876543210")
        assertEquals(R.string.worker_validation_address_too_long, errors[WorkerField.ADDRESS]?.resId)
        assertEquals(WorkerOnboardingStep.LOCATION, stepForWorkerField(WorkerField.ADDRESS))
    }

    @Test
    fun mapsAllFieldsAcrossSixOnboardingSteps() {
        assertEquals(6, WorkerOnboardingStep.entries.size)
        assertEquals(WorkerOnboardingStep.BASIC, stepForWorkerField(WorkerField.NAME))
        assertEquals(WorkerOnboardingStep.CONTACT, stepForWorkerField(WorkerField.EMAIL))
        assertEquals(WorkerOnboardingStep.LOCATION, stepForWorkerField(WorkerField.HOUSE_NUMBER))
        assertEquals(WorkerOnboardingStep.LOCATION, stepForWorkerField(WorkerField.LOCALITY))
        assertEquals(WorkerOnboardingStep.WORK, stepForWorkerField(WorkerField.JOB_ROLE))
        assertEquals(WorkerOnboardingStep.WORK, stepForWorkerField(WorkerField.EXPERIENCE))
        assertEquals(WorkerOnboardingStep.WORK, stepForWorkerField(WorkerField.AADHAAR))
        assertEquals(WorkerOnboardingStep.PHOTO, stepForWorkerField(WorkerField.PROFILE_PICTURE))
    }

    @Test
    fun validatesAllStepsOnReviewAndComputesStepCompletion() {
        val completeState = WorkerOnboardingUiState(
            currentStep = WorkerOnboardingStep.BASIC,
            name = "Harshita Verma",
            gender = WorkerGender.FEMALE,
            dateOfBirth = "2000-11-10",
            alternateMobileNumber = "9123456789",
            emailId = "worker@kvickly.me",
            houseNumber = "Y-29 Yuganter",
            locality = "Awadhpuri",
            city = "Bhopal",
            state = "Madhya Pradesh",
            pincode = "462022",
            jobRole = WorkerJobRole.HOUSE_HELP,
            experience = WorkerExperience.ONE_TO_THREE_YEARS,
            aadhaarNumber = "123456789012",
            uploadedPhotoUrl = "https://example.com/photo.jpg",
        )
        assertTrue(completeState.canContinue)
        assertTrue(
            validateWorkerOnboardingStep(WorkerOnboardingStep.REVIEW_AND_SUBMIT, completeState, "9876543210")
                .isEmpty(),
        )
        assertFalse(completeState.copy(currentStep = WorkerOnboardingStep.PHOTO, uploadedPhotoUrl = null).canContinue)
        assertTrue(completeState.copy(currentStep = WorkerOnboardingStep.PHOTO).canContinue)
    }

    @Test
    fun draftStorePersistsWorkChoicesAndNeverPersistsAadhaar() {
        val handle = SavedStateHandle()
        val store = WorkerOnboardingDraftStore(handle)
        val state = WorkerOnboardingUiState(
            currentStep = WorkerOnboardingStep.WORK,
            houseNumber = "Y-29",
            locality = "Awadhpuri",
            jobRole = WorkerJobRole.PERSONAL_CARE,
            experience = WorkerExperience.MORE_THAN_FIVE_YEARS,
            aadhaarNumber = "123456789012",
        )
        store.save(state, null)
        val restored = store.restore()
        assertEquals(WorkerOnboardingStep.WORK, restored.currentStep)
        assertEquals("Y-29", restored.houseNumber)
        assertEquals("Awadhpuri", restored.locality)
        assertEquals(WorkerJobRole.PERSONAL_CARE, restored.jobRole)
        assertEquals(WorkerExperience.MORE_THAN_FIVE_YEARS, restored.experience)
        assertFalse(handle.keys().any { it.contains("aadhaar", ignoreCase = true) })
    }
}

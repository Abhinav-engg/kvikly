package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkerValidatorsTest {
    private val fixedToday = LocalDate.of(2026, 12, 20)

    @Test
    fun validatesWorkerName() {
        assertNull(validateWorkerName("Abhinav Pal"))
        assertNull(validateWorkerName("O'Connor-Singh"))
        assertEquals(R.string.worker_validation_name_required, validateWorkerName("  ")?.resId)
        assertEquals(R.string.worker_validation_name_invalid, validateWorkerName("User123")?.resId)
        assertEquals(
            R.string.worker_validation_name_too_long,
            validateWorkerName("A".repeat(WorkerConstants.MAX_NAME_LENGTH + 1))?.resId,
        )
    }

    @Test
    fun validatesProfileName() {
        assertNull(validateProfileName("Abhinav"))
        assertEquals(R.string.worker_validation_profile_name_invalid, validateProfileName("Abhinav Pal")?.resId)
        assertEquals(R.string.worker_validation_name_required, validateProfileName("")?.resId)
    }

    @Test
    fun validatesGender() {
        assertNull(validateGender(WorkerGender.MALE))
        assertEquals(R.string.worker_validation_gender_required, validateGender(null)?.resId)
    }

    @Test
    fun validatesDateOfBirthMinimumAge() {
        assertNull(validateDateOfBirth("2008-12-20", fixedToday))
        assertEquals(R.string.worker_validation_dob_underage, validateDateOfBirth("2008-12-21", fixedToday)?.resId)
        assertEquals(R.string.worker_validation_dob_future, validateDateOfBirth("2026-12-20", fixedToday)?.resId)
        assertEquals(R.string.worker_validation_dob_future, validateDateOfBirth("2027-01-01", fixedToday)?.resId)
        assertEquals(R.string.worker_validation_dob_invalid, validateDateOfBirth("20-12-2000", fixedToday)?.resId)
        assertEquals(R.string.worker_validation_dob_required, validateDateOfBirth("", fixedToday)?.resId)
    }

    @Test
    fun validatesAlternateMobile() {
        assertNull(validateAlternateMobile("", "9876543210"))
        assertNull(validateAlternateMobile("9123456789", "9876543210"))
        assertEquals(
            R.string.worker_validation_alternate_mobile_invalid,
            validateAlternateMobile("12345", "9876543210")?.resId,
        )
        assertEquals(
            R.string.worker_validation_alternate_mobile_same_as_login,
            validateAlternateMobile("9876543210", "+919876543210")?.resId,
        )
    }

    @Test
    fun validatesEmail() {
        assertNull(validateEmail(""))
        assertNull(validateEmail("worker@kvickly.me"))
        assertEquals(R.string.worker_validation_email_invalid, validateEmail("not-an-email")?.resId)
        val longEmail = "${"a".repeat(WorkerConstants.MAX_EMAIL_LENGTH)}@a.com"
        assertEquals(R.string.worker_validation_email_too_long, validateEmail(longEmail)?.resId)
    }

    @Test
    fun validatesBioAndServiceArea() {
        assertNull(validateBio("Experienced plumber"))
        assertEquals(
            R.string.worker_validation_bio_too_long,
            validateBio("a".repeat(WorkerConstants.MAX_BIO_LENGTH + 1))?.resId,
        )
        assertNull(validateServiceArea("South Delhi"))
        assertEquals(
            R.string.worker_validation_service_area_too_long,
            validateServiceArea("a".repeat(WorkerConstants.MAX_SERVICE_AREA_LENGTH + 1))?.resId,
        )
    }

    @Test
    fun validatesAddressPincodeAndRegion() {
        assertNull(validateAddress("12 MG Road"))
        assertEquals(R.string.worker_validation_address_required, validateAddress(" ")?.resId)
        assertEquals(
            R.string.worker_validation_address_too_long,
            validateAddress("a".repeat(WorkerConstants.MAX_ADDRESS_LENGTH + 1))?.resId,
        )
        assertNull(validatePincode("110001"))
        assertEquals(R.string.worker_validation_pincode_invalid, validatePincode("010001")?.resId)
        assertEquals(R.string.worker_validation_pincode_invalid, validatePincode("11001")?.resId)
        assertEquals(R.string.worker_validation_pincode_required, validatePincode("")?.resId)
        assertNull(validateRegionName("New Delhi", isCity = true))
        assertEquals(R.string.worker_validation_state_required, validateRegionName("", isCity = false)?.resId)
        assertEquals(R.string.worker_validation_city_invalid, validateRegionName("City9", isCity = true)?.resId)
    }

    @Test
    fun validatesProfilePicture() {
        assertNull(validateProfilePicture("https://example.com/photo.jpg"))
        assertEquals(R.string.worker_validation_photo_required, validateProfilePicture(null)?.resId)
        assertEquals(R.string.worker_validation_photo_required, validateProfilePicture("   ")?.resId)
    }
}

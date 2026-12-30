package com.abhinav.kvickly.feature.worker

internal object WorkerConstants {
    const val MIN_AGE_YEARS = 18
    const val MAX_NAME_LENGTH = 128
    const val MAX_EMAIL_LENGTH = 254
    const val MAX_BIO_LENGTH = 500
    const val MAX_ADDRESS_LENGTH = 200
    const val MAX_REGION_LENGTH = 100
    const val MAX_SERVICE_AREA_LENGTH = 200
    const val PINCODE_LENGTH = 6
    const val MOBILE_LENGTH = 10
    const val AADHAAR_LENGTH = 12
    const val AADHAAR_VISIBLE_SUFFIX_LENGTH = 4
    const val ADDRESS_JOIN_SEPARATOR = ", "
    const val DATE_DISPLAY_PATTERN = "dd/MM/yyyy"

    const val NAME_REGEX_PATTERN = "^[\\p{L}\\p{M}]+(?:[ '\\u2019-][\\p{L}\\p{M}]+)*$"
    const val SIMPLE_NAME_REGEX_PATTERN = "^[\\p{L}\\p{M}]+$"
    const val PINCODE_REGEX_PATTERN = "^[1-9]\\d{5}$"
    const val EMAIL_REGEX_PATTERN = "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$"

    const val MULTIPART_FILE_PART_NAME = "file"
    const val MAX_PROFILE_PICTURE_BYTES = 2L * 1024L * 1024L
    const val MAX_PROFILE_PICTURE_DIMENSION = 1024
    const val INITIAL_COMPRESSION_QUALITY = 90
    const val MIN_COMPRESSION_QUALITY = 30
    const val COMPRESSION_QUALITY_STEP = 10
    const val PNG_COMPRESSION_QUALITY = 100
    const val ZERO_BYTES = 0L
    const val MIN_DIMENSION = 0
    const val MIN_SAMPLE_SIZE = 1
    const val SAMPLE_SIZE_FACTOR = 2
    const val ROTATE_90 = 90f
    const val ROTATE_180 = 180f
    const val ROTATE_270 = 270f
    const val FLIP_SCALE = -1f
    const val NORMAL_SCALE = 1f
    const val PROFILE_PICTURE_FILE_NAME_JPEG = "profile.jpg"
    const val PROFILE_PICTURE_FILE_NAME_PNG = "profile.png"
    const val PROFILE_PICTURE_FILE_NAME_WEBP = "profile.webp"
    const val MIME_JPEG = "image/jpeg"
    const val MIME_PNG = "image/png"
    const val MIME_WEBP = "image/webp"

    val ALLOWED_IMAGE_MIME_TYPES = setOf(
        MIME_JPEG,
        MIME_PNG,
        MIME_WEBP,
    )

    const val FIELD_NAME = "name"
    const val FIELD_GENDER = "gender"
    const val FIELD_DATE_OF_BIRTH = "dateOfBirth"
    const val FIELD_ALTERNATE_MOBILE = "alternateMobileNumber"
    const val FIELD_EMAIL = "emailId"
    const val FIELD_BIO = "bio"
    const val FIELD_ADDRESS = "address"
    const val FIELD_PINCODE = "pincode"
    const val FIELD_STATE = "state"
    const val FIELD_CITY = "city"
    const val FIELD_SERVICE_AREA = "serviceArea"
    const val FIELD_PROFILE_PICTURE = "file"

    const val STATUS_NOT_STARTED = "NOT_STARTED"
    const val STATUS_PROFILE_COMPLETED = "PROFILE_COMPLETED"
    const val STATUS_PENDING = "PENDING"
    const val STATUS_PENDING_VERIFICATION = "PENDING_VERIFICATION"
    const val STATUS_TRAINING = "TRAINING"
    const val STATUS_ASSESSMENT = "ASSESSMENT"
    const val STATUS_VERIFIED = "VERIFIED"
    const val STATUS_REJECTED = "REJECTED"
    const val STATUS_INITIATED = "INITIATED"
    const val STATUS_AUTHENTICATED = "AUTHENTICATED"
    const val STATUS_MANUAL_REVIEW = "MANUAL_REVIEW"
    const val STATUS_EXPIRED = "EXPIRED"
    const val STATUS_FAILED = "FAILED"

    const val VERIFICATION_CALLBACK_SCHEME = "kvickly"
    const val VERIFICATION_CALLBACK_HOST = "verification"
    const val VERIFICATION_CALLBACK_PATH = "/callback"
    const val QUERY_PARAM_SUCCESS = "success"
    const val QUERY_PARAM_SCOPE = "scope"
    const val QUERY_PARAM_ERR_CODE = "errCode"
    const val QUERY_PARAM_ERR_MESSAGE = "errMessage"
    const val QUERY_PARAM_ERROR = "error"
    const val QUERY_PARAM_ERROR_DESCRIPTION = "error_description"
    const val PATH_PARAM_VERIFICATION_ID = "verificationId"
    const val VERIFICATION_TRUE_VALUE = "true"
    const val VERIFICATION_REDIRECT_DOT_COUNT = 4
    const val VERIFICATION_DOT_ANIMATION_MS = 380
    const val VERIFICATION_DOT_MIN_INDEX = 0
    const val VERIFICATION_SUCCESS_INITIAL_DOT = 1
    const val VERIFICATION_PROGRESS_FULL_SWEEP = 270f
    const val VERIFICATION_PROGRESS_START_ANGLE = -90f
    const val VERIFICATION_PROGRESS_ROTATION_DEG = 360f
    const val VERIFICATION_PROGRESS_ZERO_ANGLE = 0f
    const val VERIFICATION_PROGRESS_DURATION_MS = 1000
    const val VERIFICATION_LAUNCH_DELAY_MS = 600L
    const val VERIFICATION_SPINNER_LABEL = "verification_spinner"
    const val VERIFICATION_ROTATION_LABEL = "verification_rotation"

    const val KEY_STEP = "worker_onboarding_step"
    const val KEY_NAME = "worker_onboarding_name"
    const val KEY_GENDER = "worker_onboarding_gender"
    const val KEY_DOB = "worker_onboarding_dob"
    const val KEY_ALTERNATE_MOBILE = "worker_onboarding_alternate_mobile"
    const val KEY_EMAIL = "worker_onboarding_email"
    const val KEY_HOUSE_NUMBER = "worker_onboarding_house_number"
    const val KEY_LOCALITY = "worker_onboarding_locality"
    const val KEY_PINCODE = "worker_onboarding_pincode"
    const val KEY_STATE = "worker_onboarding_state"
    const val KEY_CITY = "worker_onboarding_city"
    const val KEY_JOB_ROLE = "worker_onboarding_job_role"
    const val KEY_EXPERIENCE = "worker_onboarding_experience"
    const val KEY_PHOTO_URI = "worker_onboarding_photo_uri"
    const val KEY_UPLOADED_PHOTO_URL = "worker_onboarding_uploaded_photo_url"
    const val KEY_UPLOADED_PHOTO_URI = "worker_onboarding_uploaded_photo_uri"
    const val STATE_STOP_TIMEOUT_MILLIS = 5_000L
}

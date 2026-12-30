package com.abhinav.kvickly.core.network

internal object NetworkConstants {
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 20L
    const val WRITE_TIMEOUT_SECONDS = 15L
    const val CALL_TIMEOUT_SECONDS = 30L

    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_COOKIE = "Cookie"
    const val HEADER_SET_COOKIE = "Set-Cookie"
    const val HEADER_DATE = "Date"
    const val HEADER_RETRY_AFTER = "Retry-After"
    const val HEADER_ACCEPT = "Accept"
    const val BEARER_PREFIX = "Bearer "
    const val MEDIA_TYPE_JSON = "application/json"
    const val REFRESH_COOKIE_NAME = "refreshToken"

    const val REQUEST_OTP_PATH = "auth/otp/request"
    const val VERIFY_OTP_PATH = "auth/otp/verify"
    const val REFRESH_TOKEN_PATH = "auth/refresh"
    const val LOGOUT_PATH = "auth/logout"
    const val LOGOUT_ALL_PATH = "auth/logout-all"
    const val ME_PATH = "api/v1/me"
    const val ME_NAME_PATH = "api/v1/me/name"
    const val WORKER_PROFILE_PATH = "api/v1/worker/profile"
    const val WORKER_PROFILE_PICTURE_PATH = "api/v1/worker/profile/profile-picture"
    const val WORKER_VERIFICATION_DIGILOCKER_PATH = "api/v1/workers/me/verifications/digilocker"
    const val WORKER_VERIFICATION_COMPLETE_PATH = "api/v1/workers/me/verifications/{verificationId}/complete"
    const val WORKER_VERIFICATION_LATEST_PATH = "api/v1/workers/me/verifications/latest"
    const val PATH_PARAM_VERIFICATION_ID = "verificationId"
    const val OTP_PATH_PREFIX = "/auth/otp/"
    const val ROOT_PATH = "/"

    val PUBLIC_AUTH_PATHS = setOf(
        "/$REQUEST_OTP_PATH",
        "/$VERIFY_OTP_PATH",
        "/$REFRESH_TOKEN_PATH",
    )

    val REFRESH_COOKIE_PATHS = setOf(
        "/$REFRESH_TOKEN_PATH",
        "/$LOGOUT_PATH",
    )

    const val INITIAL_RETRY_COUNT = 0
    const val MAX_AUTH_RETRIES = 1
    const val MIN_RETRY_AFTER_SECONDS = 0L
    const val ZERO_SECONDS = 0L
    const val ZERO_MILLIS = 0L
    const val MILLIS_PER_SECOND = 1000L
    const val NANOS_PER_MILLI = 1_000_000L
    const val PROACTIVE_REFRESH_LEEWAY_SECONDS = 30L
    const val FORCED_LOGOUT_BUFFER_CAPACITY = 1
    const val REFRESHED_SESSION_BUFFER_CAPACITY = 4

    const val HTTP_INVALID_RESPONSE = 0
    const val HTTP_BAD_REQUEST = 400
    const val HTTP_UNAUTHORIZED = 401
    const val HTTP_FORBIDDEN = 403
    const val HTTP_NOT_FOUND = 404
    const val HTTP_CONFLICT = 409
    const val HTTP_UNPROCESSABLE_ENTITY = 422
    const val HTTP_TOO_MANY_REQUESTS = 429
    const val HTTP_SERVER_ERROR_MIN = 500
    const val HTTP_SERVER_ERROR_MAX = 599

    const val ERROR_OTP_RESEND_COOLDOWN = "OTP_RESEND_COOLDOWN"
    const val ERROR_OTP_RATE_LIMITED = "OTP_RATE_LIMITED"
    const val ERROR_OTP_EXPIRED = "OTP_EXPIRED"
    const val ERROR_OTP_INVALID = "OTP_INVALID"
    const val ERROR_ACCOUNT_SUSPENDED = "ACCOUNT_SUSPENDED"
    const val ERROR_REFRESH_TOKEN_INVALID = "REFRESH_TOKEN_INVALID"
    const val ERROR_REFRESH_TOKEN_REUSED = "REFRESH_TOKEN_REUSED"
    const val ERROR_REFRESH_TOKEN_EXPIRED = "REFRESH_TOKEN_EXPIRED"
    const val ERROR_REFRESH_TOKEN_CONFLICT = "REFRESH_TOKEN_CONFLICT"
    const val ERROR_USER_NOT_FOUND = "USER_NOT_FOUND"
    const val ERROR_ROLE_MISMATCH = "ROLE_MISMATCH"
    const val ERROR_WORKER_PROFILE_NOT_FOUND = "WORKER_PROFILE_NOT_FOUND"
    const val ERROR_WORKER_NOT_FOUND = "WORKER_NOT_FOUND"
    const val ERROR_PROFILE_CREATION_NOT_ALLOWED = "PROFILE_CREATION_NOT_ALLOWED"
    const val ERROR_USER_ALREADY_EXISTS = "USER_ALREADY_EXISTS"
    const val ERROR_WORKER_ACCOUNT_REQUIRED = "WORKER_ACCOUNT_REQUIRED"
    const val ERROR_EMPTY_FILE = "EMPTY_FILE"
    const val ERROR_FILE_TOO_LARGE = "FILE_TOO_LARGE"
    const val ERROR_INVALID_FILE_TYPE = "INVALID_FILE_TYPE"
    const val ERROR_STORAGE_ERROR = "STORAGE_ERROR"
    const val ERROR_FILE_READ_ERROR = "FILE_READ_ERROR"
    const val ERROR_ALREADY_VERIFIED = "ALREADY_VERIFIED"
    const val ERROR_VERIFICATION_NOT_FOUND = "VERIFICATION_NOT_FOUND"
    const val ERROR_DIGILOCKER_NOT_AUTHENTICATED = "DIGILOCKER_NOT_AUTHENTICATED"
    const val ERROR_KYC_PROVIDER_ERROR = "KYC_PROVIDER_ERROR"
}

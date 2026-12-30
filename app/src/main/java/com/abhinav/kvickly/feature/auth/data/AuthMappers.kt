package com.abhinav.kvickly.feature.auth.data

import com.abhinav.kvickly.core.network.ApiResult
import com.abhinav.kvickly.core.network.AppError
import com.abhinav.kvickly.core.network.ServerClock
import com.abhinav.kvickly.core.network.dto.AuthResponseDto
import com.abhinav.kvickly.core.network.dto.MeResponseDto
import com.abhinav.kvickly.core.network.dto.UserDto
import com.abhinav.kvickly.core.network.parseIsoInstantEpochMillis
import com.abhinav.kvickly.core.session.BlockedReason
import com.abhinav.kvickly.core.session.SessionUser
import com.abhinav.kvickly.core.session.SessionUserRole
import com.abhinav.kvickly.core.session.SessionUserStatus
import com.abhinav.kvickly.core.session.StoredSession
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.Session
import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus

internal fun AuthResponseDto.toDomainSession(serverClock: ServerClock): Session? {
    serverClock.updateFromServerTime(serverTime)
    val domainUser = user.toDomainUser() ?: return null
    val refreshExpiresAtMillis = parseIsoInstantEpochMillis(refreshExpiresAt) ?: return null
    val sessionExpiresAtMillis = parseIsoInstantEpochMillis(sessionExpiresAt) ?: return null
    if (refreshExpiresAtMillis <= AuthConstants.ZERO_MILLIS ||
        sessionExpiresAtMillis <= AuthConstants.ZERO_MILLIS
    ) {
        return null
    }
    return Session(
        user = domainUser,
        refreshExpiresAtMillis = refreshExpiresAtMillis,
        sessionExpiresAtMillis = sessionExpiresAtMillis,
    )
}

internal fun UserDto.toDomainUser(): User? =
    mapDomainUser(
        id = id,
        phone = phone,
        name = name,
        role = role,
        status = status,
    )

internal fun MeResponseDto.toDomainUser(): User? =
    mapDomainUser(
        id = null,
        phone = phone,
        name = name,
        role = role,
        status = status,
    )

internal fun StoredSession.toDomainSession(): Session =
    Session(
        user = user.toDomainUser(),
        refreshExpiresAtMillis = refreshExpiresAtMillis,
        sessionExpiresAtMillis = sessionExpiresAtMillis,
    )

internal fun SessionUser.toDomainUser(): User =
    User(
        id = id,
        phone = phone,
        name = name,
        role = role.toDomainRole(),
        status = status.toDomainStatus(),
    )

internal fun BlockedReason.toDomainBlockReason(): AccountBlockReason =
    when (this) {
        BlockedReason.SUSPENDED -> AccountBlockReason.SUSPENDED
        BlockedReason.PENDING_VERIFICATION -> AccountBlockReason.PENDING_VERIFICATION
    }

internal fun UserRole?.toDtoValue(): String? = this?.name

internal fun ApiResult<Nothing>.toAuthError(): AuthError =
    when (this) {
        is ApiResult.ApiError -> error.toAuthError()
        is ApiResult.NetworkError -> AuthError.Network(isTimeout = isTimeout)
        is ApiResult.Success -> AuthError.Unknown()
    }

internal fun AppError.toAuthError(): AuthError =
    when (this) {
        is AppError.OtpInvalid -> AuthError.OtpInvalid(attemptsRemaining = attemptsRemaining, detail = detail)
        is AppError.OtpExpired -> AuthError.OtpExpired(detail = detail)
        is AppError.OtpResendCooldown -> AuthError.ResendCooldown(retryAfterSeconds = retryAfterSeconds, detail = detail)
        is AppError.RateLimited -> AuthError.RateLimited(retryAfterSeconds = retryAfterSeconds, detail = detail)
        is AppError.AccountSuspended -> AuthError.AccountSuspended(detail = detail)
        is AppError.RoleMismatch -> AuthError.RoleMismatch(detail = detail)
        is AppError.SessionExpired -> AuthError.SessionExpired(detail = detail)
        is AppError.TokenConflict -> AuthError.Server(detail = detail)
        is AppError.UserNotFound -> AuthError.UserNotFound(detail = detail)
        is AppError.WorkerProfileNotFound -> AuthError.Unknown(detail = detail)
        is AppError.ProfileCreationNotAllowed -> AuthError.Forbidden(detail = detail)
        is AppError.UserAlreadyExists -> AuthError.BadRequest(detail = detail)
        is AppError.WorkerAccountRequired -> AuthError.Forbidden(detail = detail)
        is AppError.EmptyFile -> AuthError.BadRequest(detail = detail)
        is AppError.FileTooLarge -> AuthError.BadRequest(detail = detail)
        is AppError.InvalidFileType -> AuthError.BadRequest(detail = detail)
        is AppError.StorageError -> AuthError.Server(detail = detail)
        is AppError.FileReadError -> AuthError.Server(detail = detail)
        is AppError.AlreadyVerified -> AuthError.BadRequest(detail = detail)
        is AppError.VerificationNotFound -> AuthError.Unknown(detail = detail)
        is AppError.DigiLockerNotAuthenticated -> AuthError.BadRequest(detail = detail)
        is AppError.KycProviderError -> AuthError.Server(detail = detail)
        is AppError.Conflict -> AuthError.BadRequest(detail = detail)
        is AppError.Unauthorized -> AuthError.Unauthorized(detail = detail)
        is AppError.Forbidden -> AuthError.Forbidden(detail = detail)
        is AppError.BadRequest -> AuthError.BadRequest(detail = detail)
        is AppError.ServerError -> AuthError.Server(detail = detail)
        is AppError.Unknown -> AuthError.Unknown(detail = detail)
    }

internal fun SessionUserRole.toDomainRole(): UserRole =
    when (this) {
        SessionUserRole.CUSTOMER -> UserRole.CUSTOMER
        SessionUserRole.WORKER -> UserRole.WORKER
        SessionUserRole.ADMIN -> UserRole.ADMIN
    }

internal fun SessionUserStatus.toDomainStatus(): UserStatus =
    when (this) {
        SessionUserStatus.PENDING_VERIFICATION -> UserStatus.PENDING_VERIFICATION
        SessionUserStatus.ACTIVE -> UserStatus.ACTIVE
        SessionUserStatus.SUSPENDED -> UserStatus.SUSPENDED
    }

private fun mapDomainUser(
    id: String?,
    phone: String,
    name: String?,
    role: String,
    status: String,
): User? {
    val normalizedPhone = phone.trim().takeIf { it.isNotEmpty() } ?: return null
    val domainRole = parseEnumValue(role, UserRole.entries) ?: return null
    val domainStatus = parseEnumValue(status, UserStatus.entries) ?: return null
    return User(
        id = id?.trim()?.takeIf { it.isNotEmpty() },
        phone = normalizedPhone,
        name = name?.trim()?.takeIf { it.isNotEmpty() },
        role = domainRole,
        status = domainStatus,
    )
}

private fun <T : Enum<T>> parseEnumValue(
    raw: String?,
    entries: List<T>,
): T? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return entries.firstOrNull { it.name == normalized }
}

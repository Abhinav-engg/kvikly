package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.AuthResponseDto

sealed interface RefreshOutcome {
    data class Refreshed(val auth: AuthResponseDto) : RefreshOutcome

    data object TokenStillValid : RefreshOutcome

    data object MissingRefreshToken : RefreshOutcome

    data class Rejected(
        val reason: ForcedLogoutReason,
        val statusCode: Int,
        val error: AppError,
    ) : RefreshOutcome

    data class TransientFailure(
        val result: ApiResult<Nothing>,
    ) : RefreshOutcome
}

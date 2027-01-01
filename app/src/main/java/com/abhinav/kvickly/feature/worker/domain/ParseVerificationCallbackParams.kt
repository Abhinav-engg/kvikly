package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.VerificationCallbackPayload

fun parseVerificationCallbackParams(
    scheme: String?,
    host: String?,
    path: String?,
    queryParams: Map<String, String?>,
): VerificationCallbackPayload? {
    val isExpectedTarget =
        scheme?.equals(WorkerConstants.VERIFICATION_CALLBACK_SCHEME, ignoreCase = true) == true &&
            host?.equals(WorkerConstants.VERIFICATION_CALLBACK_HOST, ignoreCase = true) == true &&
            path == WorkerConstants.VERIFICATION_CALLBACK_PATH
    if (!isExpectedTarget) return null

    val errCode = queryParams[WorkerConstants.QUERY_PARAM_ERR_CODE]?.trim()?.takeIf { it.isNotEmpty() }
        ?: queryParams[WorkerConstants.QUERY_PARAM_ERROR]?.trim()?.takeIf { it.isNotEmpty() }
    val errMessage = queryParams[WorkerConstants.QUERY_PARAM_ERR_MESSAGE]?.trim()?.takeIf { it.isNotEmpty() }
        ?: queryParams[WorkerConstants.QUERY_PARAM_ERROR_DESCRIPTION]?.trim()?.takeIf { it.isNotEmpty() }
    val scope = queryParams[WorkerConstants.QUERY_PARAM_SCOPE]?.trim()?.takeIf { it.isNotEmpty() }
    val successParam = queryParams[WorkerConstants.QUERY_PARAM_SUCCESS]?.trim()
    val success = if (successParam != null) {
        successParam.equals(WorkerConstants.VERIFICATION_TRUE_VALUE, ignoreCase = true)
    } else {
        errCode == null && errMessage == null
    }
    return VerificationCallbackPayload(
        success = success,
        scope = scope,
        errCode = errCode,
        errMessage = errMessage,
    )
}

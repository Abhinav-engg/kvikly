package com.abhinav.kvickly.feature.worker.verification

import android.net.Uri
import com.abhinav.kvickly.feature.worker.domain.models.VerificationCallbackPayload
import com.abhinav.kvickly.feature.worker.domain.parseVerificationCallbackParams

internal fun parseVerificationCallbackUri(uri: Uri?): VerificationCallbackPayload? {
    if (uri == null) return null
    val queryParams = uri.queryParameterNames.associateWith(uri::getQueryParameter)
    return parseVerificationCallbackParams(
        scheme = uri.scheme,
        host = uri.host,
        path = uri.path,
        queryParams = queryParams,
    )
}

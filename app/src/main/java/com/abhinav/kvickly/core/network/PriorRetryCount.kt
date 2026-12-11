package com.abhinav.kvickly.core.network

import okhttp3.Response

internal fun priorRetryCount(response: Response): Int {
    var count = NetworkConstants.INITIAL_RETRY_COUNT
    var prior = response.priorResponse
    while (prior != null) {
        if (prior.code == NetworkConstants.HTTP_UNAUTHORIZED) {
            count++
        }
        prior = prior.priorResponse
    }
    return count
}

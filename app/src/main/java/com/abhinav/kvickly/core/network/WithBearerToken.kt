package com.abhinav.kvickly.core.network

import okhttp3.Request

internal fun Request.withBearerToken(token: String): Request =
    newBuilder()
        .header(
            NetworkConstants.HEADER_AUTHORIZATION,
            "${NetworkConstants.BEARER_PREFIX}$token",
        )
        .build()

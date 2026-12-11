package com.abhinav.kvickly.core.network

internal fun String.isPublicAuthPath(): Boolean =
    this in NetworkConstants.PUBLIC_AUTH_PATHS ||
        startsWith(NetworkConstants.OTP_PATH_PREFIX)

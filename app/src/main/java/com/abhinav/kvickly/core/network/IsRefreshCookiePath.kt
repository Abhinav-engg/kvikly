package com.abhinav.kvickly.core.network

internal fun String.isRefreshCookiePath(): Boolean =
    this in NetworkConstants.REFRESH_COOKIE_PATHS

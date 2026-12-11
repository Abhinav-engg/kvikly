package com.abhinav.kvickly.core.network

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

internal fun createOkHttpClientBuilder(
    refreshTokenCookieJar: RefreshTokenCookieJar,
    authInterceptor: AuthInterceptor,
    loggingInterceptor: HttpLoggingInterceptor,
): OkHttpClient.Builder = OkHttpClient.Builder()
    .connectTimeout(NetworkConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    .readTimeout(NetworkConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    .writeTimeout(NetworkConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    .callTimeout(NetworkConstants.CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    .cookieJar(refreshTokenCookieJar)
    .addInterceptor(authInterceptor)
    .addInterceptor(loggingInterceptor)

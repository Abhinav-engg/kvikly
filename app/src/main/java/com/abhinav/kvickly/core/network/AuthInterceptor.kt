package com.abhinav.kvickly.core.network

import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.Response

@Singleton
class AuthInterceptor @Inject constructor(
    private val accessTokenHolder: AccessTokenHolder,
    private val serverClock: ServerClock,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = if (original.url.encodedPath.isPublicAuthPath()) {
            original
        } else {
            val token = accessTokenHolder.getToken()
            if (token != null && original.header(NetworkConstants.HEADER_AUTHORIZATION) == null) {
                original.withBearerToken(token)
            } else {
                original
            }
        }
        val response = chain.proceed(request)
        serverClock.updateFromHttpDate(response.header(NetworkConstants.HEADER_DATE))
        return response
    }
}

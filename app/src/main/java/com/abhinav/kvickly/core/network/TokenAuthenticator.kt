package com.abhinav.kvickly.core.network

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenRefresher: TokenRefresher,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.isPublicAuthPath()) return null
        if (priorRetryCount(response) >= NetworkConstants.MAX_AUTH_RETRIES) return null
        val failedAuthHeader = response.request.header(NetworkConstants.HEADER_AUTHORIZATION)
        return runBlocking {
            tokenRefresher.refreshOnUnauthorized(failedAuthHeader)
        }?.let { refreshedToken ->
            response.request.withBearerToken(refreshedToken)
        }
    }
}

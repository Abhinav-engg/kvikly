package com.abhinav.kvickly.core.network

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

@Singleton
class TokenAuthenticator @Inject constructor(
    private val accessTokenHolder: AccessTokenHolder,
    private val refreshTokenCookieJar: RefreshTokenCookieJar,
    private val forcedLogoutEventBus: ForcedLogoutEventBus,
    private val apiErrorParser: ApiErrorParser,
    @param:RefreshAuthApi private val refreshAuthApi: AuthApi,
) : Authenticator {
    private val refreshMutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.isPublicAuthPath()) return null
        if (priorRetryCount(response) >= NetworkConstants.MAX_AUTH_RETRIES) return null

        return runBlocking {
            refreshMutex.withLock {
                val failedAuthHeader = response.request.header(NetworkConstants.HEADER_AUTHORIZATION)
                val currentToken = accessTokenHolder.getToken()
                if (currentToken != null &&
                    failedAuthHeader != "${NetworkConstants.BEARER_PREFIX}$currentToken"
                ) {
                    return@withLock response.request.withBearerToken(currentToken)
                }

                if (!refreshTokenCookieJar.hasRefreshToken()) {
                    return@withLock null
                }

                when (val result = safeApiCall(apiErrorParser) { refreshAuthApi.refresh() }) {
                    is ApiResult.Success -> {
                        val auth = result.data
                        accessTokenHolder.setToken(
                            token = auth.accessToken,
                            expiresInSeconds = auth.expiresIn,
                            serverTime = auth.serverTime,
                        )
                        response.request.withBearerToken(auth.accessToken)
                    }
                    is ApiResult.ApiError -> {
                        if (result.statusCode == NetworkConstants.HTTP_UNAUTHORIZED ||
                            result.statusCode == NetworkConstants.HTTP_FORBIDDEN
                        ) {
                            accessTokenHolder.clear()
                            refreshTokenCookieJar.clear()
                            val reason = when {
                                result.error is AppError.AccountSuspended -> ForcedLogoutReason.ACCOUNT_SUSPENDED
                                result.statusCode == NetworkConstants.HTTP_FORBIDDEN -> ForcedLogoutReason.UNAUTHORIZED
                                else -> ForcedLogoutReason.SESSION_EXPIRED
                            }
                            forcedLogoutEventBus.emit(reason)
                        }
                        null
                    }
                    is ApiResult.NetworkError -> null
                }
            }
        }
    }
}

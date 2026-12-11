package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.storage.SecureStorage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

@Singleton
class RefreshTokenCookieJar @Inject constructor(
    private val secureStorage: SecureStorage,
) : CookieJar {
    private val mutex = Mutex()
    private var cachedToken: String? = null
    private var isCacheLoaded = false

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val refreshCookie = cookies.firstOrNull { it.name == NetworkConstants.REFRESH_COOKIE_NAME } ?: return
        val incomingToken = refreshCookie.value
            .trim()
            .takeIf { it.isNotEmpty() && refreshCookie.expiresAt > NetworkConstants.ZERO_MILLIS }
        runBlocking {
            mutex.withLock {
                cachedToken = incomingToken
                isCacheLoaded = true
                if (incomingToken != null) {
                    secureStorage.saveRefreshToken(incomingToken)
                } else {
                    secureStorage.clearRefreshToken()
                }
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        if (!url.encodedPath.isRefreshCookiePath()) return emptyList()
        val token = runBlocking { getOrLoadTokenLocked() } ?: return emptyList()
        val builder = Cookie.Builder()
            .name(NetworkConstants.REFRESH_COOKIE_NAME)
            .value(token)
            .hostOnlyDomain(url.host)
            .path(NetworkConstants.ROOT_PATH)
            .httpOnly()
        if (url.isHttps) {
            builder.secure()
        }
        return listOf(builder.build())
    }

    suspend fun hasRefreshToken(): Boolean = getOrLoadTokenLocked() != null

    suspend fun clear() {
        mutex.withLock {
            cachedToken = null
            isCacheLoaded = true
            secureStorage.clearRefreshToken()
        }
    }

    private suspend fun getOrLoadTokenLocked(): String? =
        mutex.withLock {
            if (!isCacheLoaded) {
                cachedToken = secureStorage.getRefreshToken()?.takeIf { it.isNotBlank() }
                isCacheLoaded = true
            }
            cachedToken
        }
}

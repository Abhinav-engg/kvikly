package com.abhinav.kvickly.core.network

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessTokenHolder @Inject constructor(
    private val serverClock: ServerClock,
) {
    private data class TokenEntry(
        val token: String,
        val expiresAtMillis: Long,
    )

    private val entry = AtomicReference<TokenEntry?>(null)

    fun setToken(
        token: String,
        expiresInSeconds: Long,
        serverTime: String? = null,
    ) {
        val normalized = token.trim().takeIf { it.isNotEmpty() }
        if (normalized == null) {
            clear()
            return
        }
        val parsedServerMillis = parseIsoInstantEpochMillis(serverTime)
        if (parsedServerMillis != null) {
            serverClock.updateFromEpochMillis(parsedServerMillis)
        }
        val anchorMillis = parsedServerMillis ?: serverClock.nowMillis()
        val ttlMillis = expiresInSeconds.coerceAtLeast(NetworkConstants.ZERO_SECONDS) *
            NetworkConstants.MILLIS_PER_SECOND
        entry.set(TokenEntry(normalized, anchorMillis + ttlMillis))
    }

    fun setToken(
        token: String,
        expiresAtMillis: Long,
    ) {
        val normalized = token.trim().takeIf { it.isNotEmpty() }
        if (normalized == null) {
            clear()
            return
        }
        entry.set(
            TokenEntry(
                token = normalized,
                expiresAtMillis = expiresAtMillis.coerceAtLeast(NetworkConstants.ZERO_MILLIS),
            ),
        )
    }

    fun getToken(): String? = entry.get()?.token

    fun getExpiresAtMillis(): Long? = entry.get()?.expiresAtMillis

    fun isExpiringSoon(
        leewaySeconds: Long = NetworkConstants.PROACTIVE_REFRESH_LEEWAY_SECONDS,
    ): Boolean {
        val current = entry.get() ?: return true
        val leewayMillis = leewaySeconds.coerceAtLeast(NetworkConstants.ZERO_SECONDS) *
            NetworkConstants.MILLIS_PER_SECOND
        return serverClock.nowMillis() + leewayMillis >= current.expiresAtMillis
    }

    fun clear() {
        entry.set(null)
    }
}

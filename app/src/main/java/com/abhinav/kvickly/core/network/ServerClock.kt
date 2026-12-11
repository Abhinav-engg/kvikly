package com.abhinav.kvickly.core.network

import java.time.Instant
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerClock internal constructor(
    private val wallClockMillis: () -> Long,
    private val monotonicMillis: () -> Long,
) {
    private data class ClockAnchor(
        val serverEpochMillis: Long,
        val monotonicMillis: Long,
    )

    private val anchor = AtomicReference<ClockAnchor?>(null)

    @Inject
    constructor() : this(
        wallClockMillis = System::currentTimeMillis,
        monotonicMillis = ::safeElapsedRealtimeMillis,
    )

    fun updateFromServerTime(serverTime: String?): Boolean {
        val epochMillis = parseIsoInstantEpochMillis(serverTime) ?: return false
        return updateFromEpochMillis(epochMillis)
    }

    fun updateFromHttpDate(dateHeader: String?): Boolean {
        val epochSeconds = parseHttpDateEpochSeconds(dateHeader) ?: return false
        return updateFromEpochMillis(epochSeconds * NetworkConstants.MILLIS_PER_SECOND)
    }

    fun updateFromEpochMillis(serverEpochMillis: Long): Boolean {
        if (serverEpochMillis <= NetworkConstants.ZERO_MILLIS) return false
        anchor.set(ClockAnchor(serverEpochMillis, monotonicMillis()))
        return true
    }

    fun nowMillis(): Long {
        val currentAnchor = anchor.get() ?: return wallClockMillis()
        val elapsed = (monotonicMillis() - currentAnchor.monotonicMillis)
            .coerceAtLeast(NetworkConstants.ZERO_MILLIS)
        return currentAnchor.serverEpochMillis + elapsed
    }

    fun now(): Instant = Instant.ofEpochMilli(nowMillis())

    fun nowSeconds(): Long = nowMillis() / NetworkConstants.MILLIS_PER_SECOND

    fun offsetMillis(): Long = nowMillis() - wallClockMillis()

    fun isSynced(): Boolean = anchor.get() != null
}

package com.abhinav.kvickly.core.network

import android.os.SystemClock

internal fun safeElapsedRealtimeMillis(): Long =
    try {
        SystemClock.elapsedRealtime()
    } catch (_: Throwable) {
        System.nanoTime() / NetworkConstants.NANOS_PER_MILLI
    }

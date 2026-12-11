package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.AuthConstants

internal class ActionDebouncer(
    private val intervalMillis: Long = AuthConstants.CLICK_DEBOUNCE_MS,
    private val nowMillis: () -> Long = { System.nanoTime() / AuthConstants.NANOS_PER_MILLI },
) {
    private var lastTriggerMillis = AuthConstants.ZERO_MILLIS
    private var hasTriggered = false

    fun canTrigger(): Boolean {
        val currentMillis = nowMillis()
        if (!hasTriggered || currentMillis - lastTriggerMillis >= intervalMillis) {
            lastTriggerMillis = currentMillis
            hasTriggered = true
            return true
        }
        return false
    }
}

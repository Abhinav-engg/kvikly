package com.abhinav.kvickly.feature.worker.verification

import com.abhinav.kvickly.feature.worker.domain.models.VerificationCallbackPayload
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class VerificationCallbackBus @Inject constructor() {
    private val _pendingCallback = MutableStateFlow<VerificationCallbackPayload?>(null)
    val pendingCallback: StateFlow<VerificationCallbackPayload?> = _pendingCallback.asStateFlow()

    fun emit(payload: VerificationCallbackPayload) {
        _pendingCallback.value = payload
    }

    fun consume(): VerificationCallbackPayload? {
        val current = _pendingCallback.value
        _pendingCallback.value = null
        return current
    }
}

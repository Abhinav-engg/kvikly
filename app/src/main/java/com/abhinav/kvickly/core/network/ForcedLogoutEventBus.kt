package com.abhinav.kvickly.core.network

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class ForcedLogoutEventBus @Inject constructor() {
    private val _events = MutableSharedFlow<ForcedLogoutReason>(
        extraBufferCapacity = NetworkConstants.FORCED_LOGOUT_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_LATEST,
    )

    val events: SharedFlow<ForcedLogoutReason> = _events.asSharedFlow()

    fun emit(reason: ForcedLogoutReason) {
        _events.tryEmit(reason)
    }
}

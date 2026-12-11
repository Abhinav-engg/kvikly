package com.abhinav.kvickly.core.session

data class StoredSession(
    val user: SessionUser,
    val refreshExpiresAtMillis: Long,
    val sessionExpiresAtMillis: Long,
)

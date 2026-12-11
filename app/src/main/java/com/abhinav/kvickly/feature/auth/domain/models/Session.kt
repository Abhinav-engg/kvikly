package com.abhinav.kvickly.feature.auth.domain.models

data class Session(
    val user: User,
    val refreshExpiresAtMillis: Long,
    val sessionExpiresAtMillis: Long,
)

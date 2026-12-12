package com.abhinav.kvickly.feature.auth.domain.models

data class User(
    val id: String? = null,
    val phone: String,
    val role: UserRole,
    val status: UserStatus,
)

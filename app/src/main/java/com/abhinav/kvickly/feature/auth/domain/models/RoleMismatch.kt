package com.abhinav.kvickly.feature.auth.domain.models

data class RoleMismatch(
    val expectedRole: UserRole,
    val actualRole: UserRole,
)

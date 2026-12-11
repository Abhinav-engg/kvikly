package com.abhinav.kvickly.feature.auth.domain.models

data class VerifiedSession(
    val session: Session,
    val roleMismatch: RoleMismatch? = null,
)

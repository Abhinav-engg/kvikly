package com.abhinav.kvickly.core.session

data class SessionUser(
    val id: String? = null,
    val phone: String,
    val role: SessionUserRole,
    val status: SessionUserStatus,
)

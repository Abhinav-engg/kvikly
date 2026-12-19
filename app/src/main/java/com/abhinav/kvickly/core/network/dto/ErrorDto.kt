package com.abhinav.kvickly.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null,
    val code: String? = null,
    val retryAfter: Long? = null,
    val retryAfterSeconds: Long? = null,
    val attemptsRemaining: Int? = null,
    val errors: Map<String, String>? = null,
    val fieldErrors: Map<String, String>? = null,
)

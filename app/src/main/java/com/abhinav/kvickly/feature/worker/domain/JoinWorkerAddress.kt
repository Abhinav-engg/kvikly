package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.WorkerConstants

fun joinWorkerAddress(
    houseNumber: String,
    locality: String,
): String =
    listOf(houseNumber.trim(), locality.trim())
        .filter { it.isNotEmpty() }
        .joinToString(WorkerConstants.ADDRESS_JOIN_SEPARATOR)

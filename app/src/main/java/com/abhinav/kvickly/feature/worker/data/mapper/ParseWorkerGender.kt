package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

internal fun parseWorkerGender(raw: String?): WorkerGender? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return WorkerGender.entries.firstOrNull { it.name == normalized }
}

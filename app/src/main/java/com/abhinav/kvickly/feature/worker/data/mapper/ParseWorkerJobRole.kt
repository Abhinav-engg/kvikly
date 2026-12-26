package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole

internal fun parseWorkerJobRole(raw: String?): WorkerJobRole? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return WorkerJobRole.entries.firstOrNull { it.name == normalized }
}

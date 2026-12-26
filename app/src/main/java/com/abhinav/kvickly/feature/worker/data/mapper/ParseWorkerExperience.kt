package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience

internal fun parseWorkerExperience(raw: String?): WorkerExperience? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return WorkerExperience.entries.firstOrNull { it.name == normalized }
}

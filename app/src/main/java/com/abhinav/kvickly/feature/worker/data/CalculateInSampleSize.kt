package com.abhinav.kvickly.feature.worker.data

import com.abhinav.kvickly.feature.worker.WorkerConstants

internal fun calculateInSampleSize(
    width: Int,
    height: Int,
    maxDimension: Int,
): Int {
    var sampleSize = WorkerConstants.MIN_SAMPLE_SIZE
    val largest = maxOf(width, height)
    while (largest / (sampleSize * WorkerConstants.SAMPLE_SIZE_FACTOR) >= maxDimension) {
        sampleSize *= WorkerConstants.SAMPLE_SIZE_FACTOR
    }
    return sampleSize
}

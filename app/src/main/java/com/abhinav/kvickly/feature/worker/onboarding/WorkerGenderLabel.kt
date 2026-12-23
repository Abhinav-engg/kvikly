package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

internal fun workerGenderLabel(gender: WorkerGender): Int =
    when (gender) {
        WorkerGender.MALE -> R.string.worker_gender_male
        WorkerGender.FEMALE -> R.string.worker_gender_female
        WorkerGender.OTHERS -> R.string.worker_gender_others
    }

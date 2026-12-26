package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience

internal fun workerExperienceLabel(experience: WorkerExperience): Int =
    when (experience) {
        WorkerExperience.LESS_THAN_ONE_YEAR -> R.string.worker_experience_less_than_one_year
        WorkerExperience.ONE_TO_THREE_YEARS -> R.string.worker_experience_one_to_three_years
        WorkerExperience.THREE_TO_FIVE_YEARS -> R.string.worker_experience_three_to_five_years
        WorkerExperience.MORE_THAN_FIVE_YEARS -> R.string.worker_experience_more_than_five_years
    }

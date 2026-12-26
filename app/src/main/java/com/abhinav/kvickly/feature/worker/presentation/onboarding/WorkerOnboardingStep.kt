package com.abhinav.kvickly.feature.worker.presentation.onboarding

enum class WorkerOnboardingStep {
    BASIC,
    CONTACT,
    LOCATION,
    WORK,
    PHOTO,
    REVIEW_AND_SUBMIT;

    val stepIndex: Int
        get() = ordinal

    fun previous(): WorkerOnboardingStep? = entries.getOrNull(ordinal - 1)

    fun next(): WorkerOnboardingStep? = entries.getOrNull(ordinal + 1)
}

package com.abhinav.kvickly.feature.worker.presentation.onboarding

import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerField

internal fun validateWorkerOnboardingStep(
    step: WorkerOnboardingStep,
    state: WorkerOnboardingUiState,
    loginPhone: String?,
): Map<WorkerField, UiText> =
    WorkerField.entries
        .filter { step == WorkerOnboardingStep.REVIEW_AND_SUBMIT || stepForWorkerField(it) == step }
        .mapNotNull { field ->
            validateWorkerOnboardingField(field, state, loginPhone)?.let { field to it }
        }
        .toMap()

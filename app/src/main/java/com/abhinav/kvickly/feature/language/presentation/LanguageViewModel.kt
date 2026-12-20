package com.abhinav.kvickly.feature.language.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.feature.auth.presentation.ActionDebouncer
import com.abhinav.kvickly.feature.language.LanguageConstants
import com.abhinav.kvickly.feature.language.domain.AppLanguage
import com.abhinav.kvickly.feature.language.domain.GetSelectedLanguageUseCase
import com.abhinav.kvickly.feature.language.domain.GetSupportedLanguagesUseCase
import com.abhinav.kvickly.feature.language.domain.SetSelectedLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LanguageViewModel @Inject constructor(
    getSupportedLanguagesUseCase: GetSupportedLanguagesUseCase,
    getSelectedLanguageUseCase: GetSelectedLanguageUseCase,
    private val setSelectedLanguageUseCase: SetSelectedLanguageUseCase,
) : ViewModel() {
    private val supportedLanguages = getSupportedLanguagesUseCase()
    private val pendingLanguageFlow = MutableStateFlow<AppLanguage?>(null)
    private val isSavingFlow = MutableStateFlow(false)
    private val debouncer = ActionDebouncer()

    private val _events = Channel<LanguageEvent>(Channel.BUFFERED)
    val events: Flow<LanguageEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<LanguageUiState> = combine(
        getSelectedLanguageUseCase.observe(),
        pendingLanguageFlow,
        isSavingFlow,
    ) { savedLanguage, pendingLanguage, isSaving ->
        LanguageUiState(
            supportedLanguages = supportedLanguages,
            selectedLanguage = pendingLanguage ?: savedLanguage,
            isSaving = isSaving,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(LanguageConstants.STATE_STOP_TIMEOUT_MILLIS),
        initialValue = LanguageUiState(supportedLanguages = supportedLanguages),
    )

    fun onLanguageSelected(language: AppLanguage) {
        if (isSavingFlow.value) return
        pendingLanguageFlow.value = language
    }

    fun onSaveClick() {
        if (isSavingFlow.value || !debouncer.canTrigger()) return
        val target = uiState.value.selectedLanguage
        isSavingFlow.value = true
        viewModelScope.launch {
            try {
                setSelectedLanguageUseCase(target)
                pendingLanguageFlow.value = null
                _events.send(LanguageEvent.LanguageSaved(target))
            } finally {
                isSavingFlow.value = false
            }
        }
    }
}

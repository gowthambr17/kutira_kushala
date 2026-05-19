package com.kutirakushala.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.LanguageOption
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    val session = sessionRepository.session.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = com.kutirakushala.app.core.model.LocalSession(),
    )

    fun updateLanguage(language: LanguageOption) {
        viewModelScope.launch {
            sessionRepository.updateLanguage(language)
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            sessionRepository.signOut()
            onSignedOut()
        }
    }
}

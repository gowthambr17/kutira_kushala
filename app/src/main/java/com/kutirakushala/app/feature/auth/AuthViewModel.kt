package com.kutirakushala.app.feature.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakushala.app.core.model.UserRole
import com.kutirakushala.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val selectedRole: UserRole = UserRole.ENTREPRENEUR,
    val phoneVerificationToken: String = "",
    val errorMessage: String = "",
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateRole(role: UserRole) {
        _uiState.value = _uiState.value.copy(selectedRole = role)
    }

    fun signInWithEmail(
        displayName: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = "")
            val result = sessionRepository.signInWithEmail(displayName, email, password, _uiState.value.selectedRole)
            _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message.orEmpty())
            if (result.isSuccess) onSuccess()
        }
    }

    fun requestPhoneOtp(phone: String, activity: Activity?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = "")
            val result = sessionRepository.requestPhoneOtp(phone, _uiState.value.selectedRole, activity)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                phoneVerificationToken = result.getOrNull().orEmpty(),
                errorMessage = result.exceptionOrNull()?.message.orEmpty(),
            )
        }
    }

    fun verifyPhoneOtp(
        displayName: String,
        phone: String,
        otp: String,
        activity: Activity?,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = "")
            val result = sessionRepository.verifyPhoneOtp(
                displayName = displayName,
                phone = phone,
                verificationToken = _uiState.value.phoneVerificationToken,
                otp = otp,
                role = _uiState.value.selectedRole,
                activity = activity,
            )
            _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message.orEmpty())
            if (result.isSuccess) onSuccess()
        }
    }
}

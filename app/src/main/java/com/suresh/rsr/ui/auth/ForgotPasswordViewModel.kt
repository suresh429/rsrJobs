package com.suresh.rsr.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ForgotPasswordUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class ForgotPasswordViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    // Emits on successful send
    private val _sent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sent: SharedFlow<Unit> = _sent.asSharedFlow()

    fun sendResetEmail(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter your registered email address")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = _uiState.value.copy(error = "Enter a valid email address")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email.trim()).await()
                _sent.emit(Unit)
            } catch (e: Exception) {
                // Generic message: do not reveal whether the account exists
                _uiState.value = _uiState.value.copy(
                    error = when {
                        "network" in (e.message?.lowercase() ?: "") ->
                            "Network error. Please check your connection."
                        "badly formatted" in (e.message?.lowercase() ?: "") ->
                            "Enter a valid email address."
                        else ->
                            "If an account exists for this email, a reset link has been sent."
                    }
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}

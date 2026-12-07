package com.suresh.rsr.ui.admin.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isSignedOut = MutableStateFlow(false)
    val isSignedOut: StateFlow<Boolean> = _isSignedOut.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        if (firebaseAuth.currentUser == null) {
            _isSignedOut.value = true
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }

    fun updateEmail(newEmail: String) {
        if (newEmail.isBlank()) {
            _message.value = "Enter email"
            return
        }
        val user = auth.currentUser ?: return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                @Suppress("DEPRECATION")
                user.updateEmail(newEmail.trim()).await()
                _message.value = "Email address is updated. Please sign in with new email id!"
                signOut()
            } catch (e: Exception) {
                _message.value = "Failed to update email: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePassword(currentPassword: String, newPassword: String) {
        if (currentPassword.isBlank()) {
            _message.value = "Enter your current password"
            return
        }
        if (newPassword.isBlank()) {
            _message.value = "Enter a new password"
            return
        }
        if (newPassword.length < 6) {
            _message.value = "New password must be at least 6 characters"
            return
        }
        val user  = auth.currentUser ?: return
        val email = user.email ?: return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Re-authenticate first — Firebase requires this for sensitive operations
                val credential = EmailAuthProvider.getCredential(email, currentPassword.trim())
                user.reauthenticate(credential).await()
                user.updatePassword(newPassword.trim()).await()
                _message.value = "Password updated successfully!"
                // Caller handles sign-out after sheet dismisses
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("INVALID_LOGIN_CREDENTIALS") == true ||
                    e.message?.contains("wrong-password") == true ||
                    e.message?.contains("INVALID_PASSWORD") == true ->
                        "Current password is incorrect"
                    else -> "Failed to update password: ${e.message}"
                }
                _message.value = msg
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _message.value = "Enter email"
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email.trim()).await()
                _message.value = "Reset password email is sent!"
            } catch (e: Exception) {
                _message.value = "Failed to send reset email: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun clearMessage() {
        _message.value = null
    }
}

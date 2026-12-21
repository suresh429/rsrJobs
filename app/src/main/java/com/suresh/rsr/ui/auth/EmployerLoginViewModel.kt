package com.suresh.rsr.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class EmployerLoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class EmployerLoginNav {
    object EmployerShell : EmployerLoginNav()
}

class EmployerLoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(EmployerLoginUiState())
    val uiState: StateFlow<EmployerLoginUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<EmployerLoginNav>(extraBufferCapacity = 1)
    val navEvent: SharedFlow<EmployerLoginNav> = _navEvent.asSharedFlow()

    /** Converts a 10-digit phone number to the internal Firebase Auth email. */
    private fun emailFromPhone(phone: String) = "91${phone.trim()}@rsrjobs.in"

    fun login(phone: String, password: String) {
        if (phone.isBlank())    { error("Enter your mobile number"); return }
        if (phone.length < 10)  { error("Enter a valid 10-digit mobile number"); return }
        if (password.isBlank()) { error("Enter your password"); return }

        loading(true)
        viewModelScope.launch {
            try {
                val email = emailFromPhone(phone)
                auth.signInWithEmailAndPassword(email, password.trim()).await()
                val uid = auth.currentUser?.uid ?: throw Exception("Authentication failed.")

                // Verify the account is an active employer
                val empSnap = db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                    .document(uid).get().await()

                if (!empSnap.exists()) {
                    auth.signOut()
                    error("No employer account found for this mobile number.")
                    return@launch
                }
                if (empSnap.getString("status") == "inactive") {
                    auth.signOut()
                    error("Your account has been deactivated. Contact your administrator.")
                    return@launch
                }

                _navEvent.emit(EmployerLoginNav.EmployerShell)
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                error("Incorrect mobile number or password.")
            } catch (e: FirebaseAuthInvalidUserException) {
                error("No employer account found for this mobile number.")
            } catch (e: Exception) {
                val msg = e.message ?: ""
                error(when {
                    "password" in msg.lowercase() ||
                    "INVALID_LOGIN_CREDENTIALS" in msg -> "Incorrect mobile number or password."
                    "network" in msg.lowercase() ||
                    "NETWORK_REQUEST_FAILED" in msg    -> "Network error. Please try again."
                    else                               -> msg.ifBlank { "Login failed. Please try again." }
                })
            } finally {
                loading(false)
            }
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }

    private fun loading(value: Boolean) { _uiState.value = _uiState.value.copy(isLoading = value) }
    private fun error(msg: String)      { _uiState.value = _uiState.value.copy(error = msg, isLoading = false) }
}

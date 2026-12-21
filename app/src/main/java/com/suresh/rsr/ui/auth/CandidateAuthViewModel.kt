package com.suresh.rsr.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CandidateAuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Emits the uid on successful auth (login or register)
    private val _authSuccess = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val authSuccess: SharedFlow<String> = _authSuccess.asSharedFlow()

    fun login(email: String, password: String) {
        if (!validate(email, password)) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), password.trim()).await()

                // Ensure the user has a candidate role doc (handle edge cases)
                val uid = auth.currentUser?.uid ?: return@launch
                ensureCandidateRole(uid, email.trim())

                _authSuccess.emit(uid)
            } catch (e: Exception) {
                _error.value = "Login failed. Check your email and password."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(name: String, email: String, password: String, phone: String) {
        if (name.isBlank()) { _error.value = "Enter your full name"; return }
        if (!validate(email, password)) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email.trim(), password.trim()).await()
                val uid = auth.currentUser?.uid ?: return@launch

                // Write role document
                db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid).set(
                    mapOf(
                        "role"      to UserRole.CANDIDATE,
                        "name"      to name.trim(),
                        "email"     to email.trim(),
                        "phone"     to phone.trim(),
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()

                _authSuccess.emit(uid)
            } catch (e: Exception) {
                _error.value = when {
                    e.message?.contains("email-already-in-use") == true ->
                        "This email is already registered. Please log in."
                    e.message?.contains("weak-password") == true ->
                        "Password must be at least 6 characters."
                    else -> "Registration failed. Please try again."
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    private fun validate(email: String, password: String): Boolean {
        if (email.isBlank()) { _error.value = "Enter your email"; return false }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _error.value = "Enter a valid email address"; return false
        }
        if (password.length < 6) { _error.value = "Password must be at least 6 characters"; return false }
        return true
    }

    private suspend fun ensureCandidateRole(uid: String, email: String) {
        try {
            val doc = db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid).get().await()
            if (!doc.exists()) {
                db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid).set(
                    mapOf(
                        "role"      to UserRole.CANDIDATE,
                        "email"     to email,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
            }
        } catch (_: Exception) { /* best-effort */ }
    }
}

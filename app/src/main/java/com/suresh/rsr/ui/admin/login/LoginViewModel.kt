package com.suresh.rsr.ui.admin.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** Login ViewModel used for both Admin and Employee sign-in. */
class LoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        if (auth.currentUser != null) {
            _isLoggedIn.value = true
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank()) { _loginError.value = "Enter email address!"; return }
        if (password.isBlank()) { _loginError.value = "Enter password!"; return }

        _isLoading.value = true
        _loginError.value = null

        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), password.trim()).await()
                val uid = auth.currentUser?.uid ?: return@launch

                // Ensure admin role document exists for first-time sign-in after the update.
                val userDoc = db.collection(Constants.FIRESTORE_USERS_COLLECTION)
                    .document(uid).get().await()

                if (!userDoc.exists()) {
                    // This must be the original admin (pre-role-system). Write full admin profile.
                    val displayName = auth.currentUser?.displayName ?: ""
                    db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid).set(
                        mapOf(
                            "role"      to UserRole.ADMIN,
                            "name"      to displayName,
                            "email"     to email.trim().lowercase(),
                            "phone"     to "",
                            "createdAt" to System.currentTimeMillis()
                        )
                    ).await()
                } else if (userDoc.getString("name") == null) {
                    // Doc exists but was created before name/phone fields — patch it
                    val displayName = auth.currentUser?.displayName ?: ""
                    db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid)
                        .update(mapOf(
                            "name"  to displayName,
                            "email" to email.trim().lowercase(),
                            "phone" to (userDoc.getString("phone") ?: "")
                        )).await()
                }

                _isLoggedIn.value = true
            } catch (e: Exception) {
                _isLoggedIn.value = false
                _loginError.value = if (password.length < 6) {
                    "Minimum password length is 6 characters"
                } else {
                    "Authentication failed. Please check your credentials."
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _loginError.value = null }
    fun resetLoggedIn() { _isLoggedIn.value = false }
}

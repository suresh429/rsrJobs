package com.suresh.rsr.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserRole
import com.suresh.rsr.receiver.ConnectivityReceiver
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

enum class AuthMode { LOGIN, REGISTER }

data class UnifiedAuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class AuthNavEvent {
    object AdminShell    : AuthNavEvent()
    object EmployerShell : AuthNavEvent()
    object JobSeekerMain : AuthNavEvent()
    data class ResumeForm(val jobId: String) : AuthNavEvent()
}

class UnifiedAuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(UnifiedAuthUiState())
    val uiState: StateFlow<UnifiedAuthUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<AuthNavEvent>(extraBufferCapacity = 1)
    val navEvent: SharedFlow<AuthNavEvent> = _navEvent.asSharedFlow()

    fun setMode(mode: AuthMode) {
        _uiState.value = _uiState.value.copy(mode = mode, error = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Fetches a Firestore document with up to [maxAttempts] retries using exponential
     * backoff. Needed because the Firestore SDK may not have reconnected immediately
     * after Firebase Auth completes (especially on emulators).
     */
    private suspend fun getDocumentWithRetry(
        collection: String,
        docId: String,
        maxAttempts: Int = 3
    ): DocumentSnapshot {
        var lastException: Exception? = null
        repeat(maxAttempts) { attempt ->
            try {
                return db.collection(collection).document(docId).get().await()
            } catch (e: Exception) {
                lastException = e
                val isOffline = e.message?.contains("offline", ignoreCase = true) == true ||
                        e.message?.contains("UNAVAILABLE", ignoreCase = true) == true
                if (!isOffline || attempt == maxAttempts - 1) throw e
                delay(600L * (attempt + 1)) // 600ms, 1200ms, then throw
            }
        }
        throw lastException!!
    }

    /**
     * Signs in with email/password, then reads the role from Firestore and routes
     * to the correct dashboard. Accepts both legacy and current role strings.
     */
    fun login(email: String, password: String, jobId: String = "none") {
        if (email.isBlank())    { error("Enter your email address"); return }
        if (password.isBlank()) { error("Enter your password"); return }

        loading(true)
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), password.trim()).await()
                val uid = auth.currentUser?.uid ?: throw Exception("Authentication failed.")

                val snap = getDocumentWithRetry(Constants.FIRESTORE_USERS_COLLECTION, uid)
                val rawRole: String?

                // ── Backward compat ──────────────────────────────────────────────
                // Accounts created before the role-document system have no users/{uid}
                // doc (or a doc with no role field). Infer the role from the employees
                // collection and create the missing doc so this only runs once.
                if (!snap.exists() || snap.getString("role") == null) {
                    val empSnap = getDocumentWithRetry(Constants.FIRESTORE_EMPLOYEES_COLLECTION, uid)
                    rawRole = when {
                        empSnap.exists() -> UserRole.EMPLOYER
                        else -> {
                            val candSnap = getDocumentWithRetry(Constants.FIRESTORE_CANDIDATES_COLLECTION, uid)
                            if (candSnap.exists()) UserRole.JOBSEEKER else UserRole.ADMIN
                        }
                    }
                    // Best-effort: create the role doc. For admin accounts this may fail
                    // (Firestore rules block self-create with role=admin); that's fine —
                    // we still have rawRole and can navigate correctly.
                    try {
                        db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid)
                            .set(mapOf(
                                "role"      to rawRole,
                                "name"      to (empSnap.getString("name")
                                                ?: auth.currentUser?.displayName ?: ""),
                                "email"     to (auth.currentUser?.email?.lowercase() ?: ""),
                                "phone"     to (empSnap.getString("phone") ?: ""),
                                "createdAt" to System.currentTimeMillis()
                            )).await()
                    } catch (_: Exception) { }
                } else {
                    rawRole = snap.getString("role")
                }
                // ── End backward compat ──────────────────────────────────────────

                when {
                    rawRole == null -> {
                        auth.signOut()
                        error("Account configuration error. Please contact your administrator.")
                    }

                    rawRole == UserRole.ADMIN -> {
                        _navEvent.emit(AuthNavEvent.AdminShell)
                    }

                    UserRole.isEmployer(rawRole) -> {
                        val empSnap = getDocumentWithRetry(Constants.FIRESTORE_EMPLOYEES_COLLECTION, uid)
                        if (empSnap.getString("status") == "inactive") {
                            auth.signOut()
                            error("Your account has been deactivated. Contact your administrator.")
                        } else {
                            _navEvent.emit(AuthNavEvent.EmployerShell)
                        }
                    }

                    UserRole.isJobSeeker(rawRole) -> {
                        if (jobId != "none") _navEvent.emit(AuthNavEvent.ResumeForm(jobId))
                        else                 _navEvent.emit(AuthNavEvent.JobSeekerMain)
                    }

                    else -> {
                        auth.signOut()
                        error("Unknown account type. Please contact support.")
                    }
                }
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                error("Incorrect email or password.")
            } catch (e: FirebaseAuthInvalidUserException) {
                error("No account found with this email address.")
            } catch (e: Exception) {
                error(friendlyError(e))
            } finally {
                loading(false)
            }
        }
    }

    /**
     * Registers a new Job Seeker account.
     * Only job seekers can self-register; employer accounts are created server-side.
     */
    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        jobId: String = "none"
    ) {
        if (name.isBlank())              { error("Enter your full name"); return }
        if (email.isBlank())             { error("Enter your email address"); return }
        if (phone.isBlank())             { error("Enter your mobile number"); return }
        if (password.length < 6)         { error("Password must be at least 6 characters"); return }
        if (password != confirmPassword)  { error("Passwords do not match"); return }

        loading(true)
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email.trim(), password.trim()).await()
                val uid    = result.user?.uid ?: throw Exception("Registration failed.")
                val now    = System.currentTimeMillis()

                // Write role document
                db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid)
                    .set(mapOf(
                        "role"      to UserRole.JOBSEEKER,
                        "name"      to name.trim(),
                        "email"     to email.trim().lowercase(),
                        "phone"     to phone.trim(),
                        "createdAt" to now
                    )).await()

                // Write jobseeker profile
                db.collection("candidates").document(uid).set(
                    hashMapOf(
                        "id"        to uid,
                        "name"      to name.trim(),
                        "email"     to email.trim().lowercase(),
                        "phone"     to phone.trim(),
                        "createdAt" to now
                    )
                ).await()

                if (jobId != "none") _navEvent.emit(AuthNavEvent.ResumeForm(jobId))
                else                 _navEvent.emit(AuthNavEvent.JobSeekerMain)

            } catch (e: Exception) {
                error(friendlyError(e))
            } finally {
                loading(false)
            }
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun loading(value: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = value)
    }

    private fun error(msg: String) {
        _uiState.value = _uiState.value.copy(error = msg, isLoading = false)
    }

    private fun friendlyError(e: Exception): String {
        // Check class name for Firebase network exception (avoids string matching)
        if (e.javaClass.name.contains("FirebaseNetwork") ||
            e.javaClass.simpleName.contains("Network")) {
            return "Firebase servers unreachable. This can happen on emulators or slow connections — please try again."
        }
        val msg = e.message ?: return "Something went wrong. Please try again."
        return when {
            "password" in msg.lowercase() ||
            "INVALID_LOGIN_CREDENTIALS" in msg   -> "Incorrect email or password."
            "no user record" in msg.lowercase()  -> "No account found with this email address."
            "already in use" in msg.lowercase()  -> "An account with this email already exists. Please log in."
            "badly formatted" in msg.lowercase() -> "Please enter a valid email address."
            "network" in msg.lowercase() ||
            "NETWORK_REQUEST_FAILED" in msg      -> "Firebase servers unreachable. This can happen on emulators or slow connections — please try again."
            "blocked" in msg.lowercase() ||
            "TOO_MANY_ATTEMPTS" in msg           -> "Too many attempts. Please try again later."
            "disabled" in msg.lowercase()        -> "Your account has been deactivated. Contact your administrator."
            else                                 -> msg
        }
    }
}

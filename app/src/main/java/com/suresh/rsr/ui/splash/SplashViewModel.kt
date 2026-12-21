package com.suresh.rsr.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.AppLogger
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class SplashDestination {
    object UserMain      : SplashDestination()
    object AdminShell    : SplashDestination()
    object EmployerShell : SplashDestination()
    object CandidateMain : SplashDestination()
}

class SplashViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    private val _isNetworkError = MutableStateFlow(false)
    val isNetworkError: StateFlow<Boolean> = _isNetworkError.asStateFlow()

    init {
        resolveDestination(withDelay = true)
    }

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
                delay(600L * (attempt + 1))
            }
        }
        throw lastException!!
    }

    /** Retry after a network error — skips the branding delay. */
    fun retry() {
        _isNetworkError.value = false
        resolveDestination(withDelay = false)
    }

    private fun resolveDestination(withDelay: Boolean) {
        viewModelScope.launch {
            if (withDelay) delay(2_500L) // show splash branding

            val user = auth.currentUser
            if (user == null) {
                _destination.value = SplashDestination.UserMain
                return@launch
            }

            try {
                val doc = getDocumentWithRetry(Constants.FIRESTORE_USERS_COLLECTION, user.uid)

                // Backward-compat: legacy accounts (created before the users/{uid} role-doc
                // system) have no role doc. Infer role by checking employees then candidates.
                // Only infer ADMIN if neither collection has a doc for this uid.
                val rawRole = if (!doc.exists() || doc.getString("role") == null) {
                    val empDoc = getDocumentWithRetry(Constants.FIRESTORE_EMPLOYEES_COLLECTION, user.uid)
                    val inferredRole = when {
                        empDoc.exists() -> UserRole.EMPLOYER
                        else -> {
                            val candDoc = getDocumentWithRetry(Constants.FIRESTORE_CANDIDATES_COLLECTION, user.uid)
                            if (candDoc.exists()) UserRole.JOBSEEKER else UserRole.ADMIN
                        }
                    }
                    // Recreate the missing users/{uid} doc IMMEDIATELY so all subsequent
                    // Firestore queries (which rely on isAdmin()/isEmployer() reading this doc)
                    // work without PERMISSION_DENIED errors.
                    val sourceDoc = if (empDoc.exists()) empDoc else null
                    try {
                        db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(user.uid)
                            .set(mapOf(
                                "role"      to inferredRole,
                                "name"      to (sourceDoc?.getString("name") ?: auth.currentUser?.displayName ?: ""),
                                "email"     to (sourceDoc?.getString("email") ?: auth.currentUser?.email?.lowercase() ?: ""),
                                "phone"     to (sourceDoc?.getString("phone") ?: ""),
                                "createdAt" to System.currentTimeMillis()
                            )).await()
                        AppLogger.firebase("SplashViewModel: recreated missing users/${user.uid} with role=$inferredRole")
                    } catch (e: Exception) {
                        AppLogger.error("SPLASH", "Failed to recreate users/${user.uid}: ${e.message}", e)
                    }
                    inferredRole
                } else {
                    doc.getString("role")
                }

                _destination.value = when {
                    rawRole == UserRole.ADMIN    -> {
                        // Only admin has permission to read + delete all jobs in Firestore rules
                        deleteExpiredJobs()
                        SplashDestination.AdminShell
                    }
                    UserRole.isEmployer(rawRole) -> SplashDestination.EmployerShell
                    UserRole.isJobSeeker(rawRole) -> SplashDestination.CandidateMain
                    else -> {
                        auth.signOut()
                        SplashDestination.UserMain
                    }
                }
            } catch (_: Exception) {
                // Network failure — surface a retry prompt instead of silently dropping
                // the authenticated user to the guest screen.
                _isNetworkError.value = true
            }
        }
    }

    /**
     * Deletes all jobs whose applicationDeadline has passed.
     * Only called when the signed-in user is admin — Firestore rules allow
     * admin to delete any job document.
     * Runs fire-and-forget so it never delays navigation.
     */
    private fun deleteExpiredJobs() {
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val snapshot = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .get().await()

                val expiredDocs = snapshot.documents.filter { doc ->
                    val deadline = doc.getLong("applicationDeadline") ?: return@filter false
                    deadline < now
                }

                if (expiredDocs.isEmpty()) return@launch

                expiredDocs.chunked(490).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }

                AppLogger.firebase("deleteExpiredJobs: deleted ${expiredDocs.size} expired job(s)")
            } catch (e: Exception) {
                AppLogger.error("SPLASH", "deleteExpiredJobs failed", e)
            }
        }
    }
}

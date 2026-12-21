package com.suresh.rsr.ui.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Application
import com.suresh.rsr.data.model.toStatusLabel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EmployerApplicantsViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _applications = MutableStateFlow<List<Application>>(emptyList())
    val applications: StateFlow<List<Application>> = _applications.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _statusUpdateSuccess = MutableStateFlow(false)
    val statusUpdateSuccess: StateFlow<Boolean> = _statusUpdateSuccess.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    fun load(jobId: String = "all") {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                var query = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                    .whereEqualTo("ownerEmployeeId", uid)
                if (jobId != "all") query = query.whereEqualTo("jobId", jobId)
                val orderedQuery = query.orderBy("appliedAt", Query.Direction.DESCENDING)
                // Source.SERVER bypasses local disk cache so manually-deleted Firestore
                // data is reflected immediately. Falls back to cache if offline.
                val snapshot = try {
                    orderedQuery.get(Source.SERVER).await()
                } catch (offline: Exception) {
                    if (offline.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true) throw offline
                    orderedQuery.get(Source.CACHE).await()
                }
                _applications.value = snapshot.documents.mapNotNull { it.toObject(Application::class.java) }
            } catch (e: Exception) {
                if (e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
                    // users/{uid} role doc is missing — sign out so re-login recreates it
                    auth.signOut()
                    _sessionExpired.value = true
                } else {
                    _error.value = e.message
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateStatus(applicationId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                    .document(applicationId)
                    .update(mapOf("status" to newStatus, "updatedAt" to now)).await()

                // Refresh in-memory list
                val app = _applications.value.find { it.id == applicationId }
                _applications.value = _applications.value.map { a ->
                    if (a.id == applicationId) a.copy(status = newStatus) else a
                }

                // Write in-app notification for the candidate (best-effort)
                if (app != null) {
                    db.collection(Constants.FIRESTORE_NOTIFICATIONS_COLLECTION).add(
                        mapOf(
                            "userId"    to app.candidateId,
                            "title"     to "Application Update",
                            "body"      to "Your application for ${app.jobTitle} at ${app.companyName} is now: ${newStatus.toStatusLabel()}",
                            "type"      to "status_update",
                            "isRead"    to false,
                            "createdAt" to now
                        )
                    )
                }

                _statusUpdateSuccess.value = true
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun clearStatusSuccess() { _statusUpdateSuccess.value = false }
    fun clearError() { _error.value = null }
}

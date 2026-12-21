package com.suresh.rsr.ui.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Application
import com.suresh.rsr.data.model.Interview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ScheduleInterviewViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _application = MutableStateFlow<Application?>(null)
    val application: StateFlow<Application?> = _application.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saveSuccess: SharedFlow<Unit> = _saveSuccess.asSharedFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadApplication(applicationId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val doc = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                    .document(applicationId).get().await()
                _application.value = doc.toObject(Application::class.java)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveInterview(
        applicationId: String,
        interviewDateMillis: Long,
        interviewTime: String,
        venue: String,
        address: String
    ) {
        if (interviewTime.isBlank()) { _error.value = "Enter interview time"; return }
        if (venue.isBlank()) { _error.value = "Enter venue name"; return }

        val uid = auth.currentUser?.uid ?: return
        val app = _application.value ?: return
        _isSaving.value = true

        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()

                // Write / update interview document
                val interviewCol = db.collection(Constants.FIRESTORE_INTERVIEWS_COLLECTION)
                // Try to find existing interview for this application
                val existing = interviewCol.whereEqualTo("applicationId", applicationId).limit(1).get().await()
                val interviewRef = if (!existing.isEmpty) existing.documents.first().reference
                                   else interviewCol.document()

                val interview = Interview(
                    id            = interviewRef.id,
                    applicationId = applicationId,
                    jobId         = app.jobId,
                    candidateId   = app.candidateId,
                    employeeId    = uid,
                    candidateName = app.name,
                    jobTitle      = app.jobTitle,
                    interviewDate = interviewDateMillis,
                    interviewTime = interviewTime.trim(),
                    venue         = venue.trim(),
                    address       = address.trim(),
                    status        = "scheduled",
                    createdAt     = if (existing.isEmpty) now else (existing.documents.first().getLong("createdAt") ?: now),
                    updatedAt     = now
                )
                interviewRef.set(interview).await()

                // Update application status and denormalized interview details
                db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION).document(applicationId)
                    .update(
                        mapOf(
                            "status"          to "interview_scheduled",
                            "interviewDate"   to interviewDateMillis,
                            "interviewTime"   to interviewTime.trim(),
                            "interviewVenue"  to venue.trim(),
                            "interviewAddress" to address.trim(),
                            "updatedAt"       to now
                        )
                    ).await()

                // Update job counter
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION).document(app.jobId)
                    .update("interviewScheduled", com.google.firebase.firestore.FieldValue.increment(1))

                // Write in-app notification for the candidate (best-effort)
                db.collection(Constants.FIRESTORE_NOTIFICATIONS_COLLECTION).add(
                    mapOf(
                        "userId"    to app.candidateId,
                        "title"     to "Interview Scheduled",
                        "body"      to "Interview for ${app.jobTitle} scheduled on $interviewTime, $venue",
                        "type"      to "interview_scheduled",
                        "isRead"    to false,
                        "createdAt" to now
                    )
                )

                _saveSuccess.emit(Unit)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to save interview"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
}

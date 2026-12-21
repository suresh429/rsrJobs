package com.suresh.rsr.ui.job

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.data.model.UserRole
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class JobDetailUiState(
    val isLoading: Boolean = true,
    val job: Job? = null,
    val error: String? = null,
    val alreadyApplied: Boolean = false
)

class JobDetailViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(JobDetailUiState())
    val uiState: StateFlow<JobDetailUiState> = _uiState.asStateFlow()

    // Normalised role of the signed-in user (null = guest).
    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole.asStateFlow()

    // UID of the signed-in user — used by the screen to compare with createdByEmployeeId.
    val currentUid: String? get() = auth.currentUser?.uid

    private val _deleteSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val deleteSuccess: SharedFlow<Unit> = _deleteSuccess.asSharedFlow()

    init { loadUserRole() }

    private fun loadUserRole() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val doc = db.collection(Constants.FIRESTORE_USERS_COLLECTION)
                    .document(uid).get().await()
                _userRole.value = UserRole.normalise(doc.getString("role"))
            } catch (_: Exception) {}
        }
    }

    fun loadJob(jobId: String) {
        viewModelScope.launch {
            _uiState.value = JobDetailUiState(isLoading = true)
            try {
                val doc = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(jobId).get().await()
                val job = doc.toObject(Job::class.java)
                    ?: throw Exception("Job not found")

                // Increment view count (best-effort, fire-and-forget)
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION).document(jobId)
                    .update("count", FieldValue.increment(1))

                // Check if current user has already applied
                val alreadyApplied = checkAlreadyApplied(jobId)

                _uiState.value = JobDetailUiState(
                    isLoading = false,
                    job = job,
                    alreadyApplied = alreadyApplied
                )
            } catch (e: Exception) {
                _uiState.value = JobDetailUiState(isLoading = false, error = e.message ?: "Failed to load job")
            }
        }
    }

    /** Hard-deletes the job document. Allowed for Admin (any job) and Employer (own job).
     *  Applications referencing this job are preserved for historical audit. */
    fun deleteJob(jobId: String) {
        viewModelScope.launch {
            try {
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(jobId).delete().await()
                _deleteSuccess.emit(Unit)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message ?: "Failed to delete job")
            }
        }
    }

    private suspend fun checkAlreadyApplied(jobId: String): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            val snapshot = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                .whereEqualTo("candidateId", uid)
                .whereEqualTo("jobId", jobId)
                .limit(1)
                .get().await()
            !snapshot.isEmpty
        } catch (_: Exception) { false }
    }
}

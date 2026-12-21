package com.suresh.rsr.ui.apply

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Application
import com.suresh.rsr.data.model.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ResumeFormUiState(
    val isLoading: Boolean = false,
    val jobTitle: String = "",
    val companyName: String = "",
    val alreadyApplied: Boolean = false,
    val error: String? = null,
    // Pre-populated from saved candidate profile
    val prefillName: String = "",
    val prefillPhone: String = "",
    val prefillEmail: String = "",
    val prefillAddress: String = "",
    val prefillQualification: String = "",
    val prefillExperience: String = ""
)

class ResumeFormViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(ResumeFormUiState(isLoading = true))
    val uiState: StateFlow<ResumeFormUiState> = _uiState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _submitSuccess = MutableSharedFlow<String>(extraBufferCapacity = 1) // emits applicationId
    val submitSuccess: SharedFlow<String> = _submitSuccess.asSharedFlow()

    private var cachedJob: Job? = null

    fun loadJob(jobId: String) {
        viewModelScope.launch {
            try {
                // Check for duplicate before loading
                val uid = auth.currentUser?.uid
                if (uid != null) {
                    val existing = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                        .whereEqualTo("candidateId", uid)
                        .whereEqualTo("jobId", jobId)
                        .limit(1).get().await()
                    if (!existing.isEmpty) {
                        _uiState.value = ResumeFormUiState(isLoading = false, alreadyApplied = true)
                        return@launch
                    }
                }

                val doc = db.collection(Constants.FIRESTORE_JOBS_COLLECTION).document(jobId).get().await()
                cachedJob = doc.toObject(Job::class.java)

                // Load saved candidate profile for pre-fill
                val candDoc = if (uid != null) {
                    try { db.collection(Constants.FIRESTORE_CANDIDATES_COLLECTION).document(uid).get().await() }
                    catch (_: Exception) { null }
                } else null

                _uiState.value = ResumeFormUiState(
                    isLoading        = false,
                    jobTitle         = cachedJob?.displayTitle() ?: "",
                    companyName      = cachedJob?.companyName ?: Constants.COMPANY_NAME,
                    prefillName          = candDoc?.getString("name") ?: auth.currentUser?.displayName ?: "",
                    prefillPhone         = candDoc?.getString("phone") ?: "",
                    prefillEmail         = candDoc?.getString("email") ?: auth.currentUser?.email ?: "",
                    prefillAddress       = candDoc?.getString("address") ?: "",
                    prefillQualification = candDoc?.getString("qualification") ?: "",
                    prefillExperience    = candDoc?.getString("experience") ?: ""
                )
            } catch (e: Exception) {
                _uiState.value = ResumeFormUiState(isLoading = false, error = e.message)
            }
        }
    }

    fun submit(
        jobId: String,
        name: String,
        age: String,
        gender: String,
        qualification: String,
        experience: String,
        address: String,
        phone: String,
        email: String,
        otherDetails: String
    ) {
        val uid = auth.currentUser?.uid ?: run {
            _uiState.value = _uiState.value.copy(error = "Please login to apply"); return
        }
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        _uiState.value = _uiState.value.copy(error = null)

        viewModelScope.launch {
            try {
                val job = cachedJob ?: db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(jobId).get().await().toObject(Job::class.java)

                // Double-check duplicate (race condition guard)
                val existing = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION)
                    .whereEqualTo("candidateId", uid)
                    .whereEqualTo("jobId", jobId)
                    .limit(1).get().await()

                if (!existing.isEmpty) {
                    _uiState.value = _uiState.value.copy(alreadyApplied = true)
                    return@launch
                }

                val appDoc = db.collection(Constants.FIRESTORE_APPLICATIONS_COLLECTION).document()
                val application = Application(
                    id              = appDoc.id,
                    candidateId     = uid,
                    jobId           = jobId,
                    jobTitle        = job?.displayTitle() ?: "",
                    companyName     = job?.companyName ?: Constants.COMPANY_NAME,
                    ownerEmployeeId = job?.createdByEmployeeId ?: "",
                    name            = name.trim(),
                    age             = age.trim(),
                    gender          = gender,
                    qualification   = qualification.trim(),
                    experience      = experience.trim(),
                    address         = address.trim(),
                    phone           = phone.trim(),
                    whatsapp        = "",
                    email           = email.trim(),
                    otherDetails    = otherDetails.trim(),
                    status          = "applied",
                    appliedAt       = System.currentTimeMillis(),
                    updatedAt       = System.currentTimeMillis(),
                    interviewDate   = job?.interviewDate,
                    interviewTime   = job?.interviewTime,
                    interviewAddress = job?.interviewAddress
                )

                appDoc.set(application).await()

                // Save profile for future pre-fill (best-effort — don't fail submission if this fails)
                try {
                    db.collection(Constants.FIRESTORE_CANDIDATES_COLLECTION).document(uid)
                        .update(mapOf(
                            "name"          to name.trim(),
                            "phone"         to phone.trim(),
                            "email"         to email.trim(),
                            "address"       to address.trim(),
                            "qualification" to qualification.trim(),
                            "experience"    to experience.trim()
                        )).await()
                } catch (_: Exception) { }

                // Increment job's totalApplications counter
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION).document(jobId)
                    .update(
                        "totalApplications", FieldValue.increment(1),
                        "pendingApplications", FieldValue.increment(1)
                    )

                _submitSuccess.emit(appDoc.id)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message ?: "Submission failed. Try again.")
            } finally {
                _isSubmitting.value = false
            }
        }
    }
}

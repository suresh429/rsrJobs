package com.suresh.rsr.ui.admin.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UploadViewModel : ViewModel() {

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading.asStateFlow()

    private val _uploadProgress = MutableStateFlow(0)
    val uploadProgress: StateFlow<Int> = _uploadProgress.asStateFlow()

    private val _uploadSuccess = MutableStateFlow(false)
    val uploadSuccess: StateFlow<Boolean> = _uploadSuccess.asStateFlow()

    private val _uploadError = MutableStateFlow<String?>(null)
    val uploadError: StateFlow<String?> = _uploadError.asStateFlow()

    private val firestore       = FirebaseFirestore.getInstance()
    private val auth            = FirebaseAuth.getInstance()
    private val jobsCollection  = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)

    private suspend fun fetchEmployeeName(uid: String): String {
        return try {
            val empName = firestore.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                .document(uid).get().await().getString("name")
            if (!empName.isNullOrBlank()) return empName
            // Admin is not in employees collection — fall back to users collection
            firestore.collection(Constants.FIRESTORE_USERS_COLLECTION)
                .document(uid).get().await().getString("name") ?: "Admin"
        } catch (_: Exception) { "Admin" }
    }

    fun uploadJob(
        jobTitle: String,
        location: String,
        description: String,
        salary: Long,
        vacancies: Int,
        interviewDate: Long
    ) {
        _isUploading.value  = true
        _uploadError.value  = null
        _uploadProgress.value = 0

        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid
                if (uid == null) {
                    _uploadError.value = "Session expired. Please sign in again."
                    _isUploading.value = false
                    return@launch
                }
                val employeeName = fetchEmployeeName(uid)
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Calendar.getInstance().time)

                val newDoc = jobsCollection.document()
                val job = Job(
                    id                    = newDoc.id,
                    currentDate           = formattedDate,
                    jobType               = jobTitle,
                    jobTitle              = jobTitle,
                    location              = location.ifBlank { null },
                    description           = description,
                    url                   = "",
                    count                 = 0L,
                    createdAt             = System.currentTimeMillis(),
                    updatedAt             = System.currentTimeMillis(),
                    salaryMin             = salary,
                    salaryMax             = null,
                    vacancies             = vacancies,
                    interviewDate         = interviewDate,
                    status                = "active",
                    createdByEmployeeId   = uid,
                    createdByEmployeeName = employeeName.ifBlank { null }
                )

                _uploadProgress.value = 50
                newDoc.set(job).await()
                _uploadProgress.value = 100

                _uploadSuccess.value = true
                JobsRefreshBus.trigger()

            } catch (e: Exception) {
                _uploadError.value = e.message ?: "Upload failed"
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun updateJob(
        upload: Job,
        jobTitle: String,
        location: String,
        description: String,
        salary: Long,
        vacancies: Int,
        interviewDate: Long
    ) {
        _isUploading.value = true
        _uploadError.value = null

        viewModelScope.launch {
            try {
                val id = upload.id ?: return@launch
                val existing = try {
                    jobsCollection.document(id).get().await().toObject(Job::class.java)
                } catch (_: Exception) { null }

                val job = Job(
                    id                    = id,
                    currentDate           = existing?.currentDate ?: upload.currentDate,
                    jobType               = jobTitle,
                    jobTitle              = jobTitle,
                    location              = location.ifBlank { null },
                    description           = description,
                    url                   = existing?.url ?: upload.url ?: "",
                    count                 = existing?.count ?: upload.count,
                    createdAt             = existing?.createdAt ?: upload.createdAt ?: 0L,
                    updatedAt             = System.currentTimeMillis(),
                    salaryMin             = salary,
                    salaryMax             = null,
                    vacancies             = vacancies,
                    interviewDate         = interviewDate,
                    status                = existing?.status ?: "active",
                    createdByEmployeeId   = existing?.createdByEmployeeId,
                    createdByEmployeeName = existing?.createdByEmployeeName,
                    totalApplications     = existing?.totalApplications ?: 0L,
                    pendingApplications   = existing?.pendingApplications ?: 0L,
                    interviewScheduled    = existing?.interviewScheduled ?: 0L,
                    interviewCompleted    = existing?.interviewCompleted ?: 0L,
                    rejectedApplications  = existing?.rejectedApplications ?: 0L
                )
                jobsCollection.document(id).set(job).await()
                _uploadSuccess.value = true
                JobsRefreshBus.trigger()

            } catch (e: Exception) {
                _uploadError.value = e.message ?: "Update failed"
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun clearError()   { _uploadError.value   = null  }
    fun resetSuccess() { _uploadSuccess.value = false }
}

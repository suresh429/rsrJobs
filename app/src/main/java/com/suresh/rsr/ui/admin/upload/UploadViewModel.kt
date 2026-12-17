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

    // Kept for UI compatibility (progress bar in UploadScreen); always reports 100 instantly.
    private val _uploadProgress = MutableStateFlow(0)
    val uploadProgress: StateFlow<Int> = _uploadProgress.asStateFlow()

    private val _uploadSuccess = MutableStateFlow(false)
    val uploadSuccess: StateFlow<Boolean> = _uploadSuccess.asStateFlow()

    private val _uploadError = MutableStateFlow<String?>(null)
    val uploadError: StateFlow<String?> = _uploadError.asStateFlow()

    private val firestore = FirebaseFirestore.getInstance()
    private val auth      = FirebaseAuth.getInstance()
    private val jobsCollection = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)

    private suspend fun fetchEmployeeName(uid: String): String {
        return try {
            firestore.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                .document(uid).get().await()
                .getString("name") ?: ""
        } catch (_: Exception) { "" }
    }

    fun uploadJob(
        jobType: String,
        location: String,
        description: String,
        jobCategory: String = "",
        companyName: String = "",
        employmentType: String = "",
        salaryMin: Long? = null,
        salaryMax: Long? = null,
        qualification: String = "",
        experience: String = "",
        skills: List<String> = emptyList(),
        vacancies: Int = 1,
        interviewDate: Long? = null,
        interviewTime: String = "",
        interviewAddress: String = "",
        applicationDeadline: Long? = null
    ) {
        _isUploading.value = true
        _uploadError.value = null
        _uploadProgress.value = 0

        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid
                val employeeName = if (uid != null) fetchEmployeeName(uid) else ""
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Calendar.getInstance().time)

                val newDoc = jobsCollection.document()
                val job = Job(
                    id              = newDoc.id,
                    currentDate     = formattedDate,
                    jobType         = jobType,
                    jobTitle        = jobType,
                    location        = location.ifBlank { null },
                    description     = description,
                    url             = "",
                    count           = 0L,
                    createdAt       = System.currentTimeMillis(),
                    updatedAt       = System.currentTimeMillis(),
                    jobCategory     = jobCategory.ifBlank { null },
                    companyName     = companyName.ifBlank { null },
                    employmentType  = employmentType.ifBlank { null },
                    salaryMin       = salaryMin,
                    salaryMax       = salaryMax,
                    qualification   = qualification.ifBlank { null },
                    experience      = experience.ifBlank { null },
                    skills          = skills,
                    vacancies       = vacancies,
                    interviewDate   = interviewDate,
                    interviewTime   = interviewTime.ifBlank { null },
                    interviewAddress = interviewAddress.ifBlank { null },
                    applicationDeadline = applicationDeadline,
                    status          = "active",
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
        jobType: String,
        location: String,
        description: String,
        jobCategory: String = "",
        companyName: String = "",
        employmentType: String = "",
        salaryMin: Long? = null,
        salaryMax: Long? = null,
        qualification: String = "",
        experience: String = "",
        skills: List<String> = emptyList(),
        vacancies: Int = 1,
        interviewDate: Long? = null,
        interviewTime: String = "",
        interviewAddress: String = "",
        applicationDeadline: Long? = null
    ) {
        _isUploading.value = true
        _uploadError.value = null
        viewModelScope.launch {
            try {
                val id = upload.id ?: return@launch
                // Merge: preserve immutable fields (createdAt, createdBy*, count) from existing doc
                val existing = try {
                    jobsCollection.document(id).get().await().toObject(Job::class.java)
                } catch (_: Exception) { null }

                val job = Job(
                    id              = id,
                    currentDate     = existing?.currentDate ?: upload.currentDate,
                    jobType         = jobType,
                    jobTitle        = jobType,
                    location        = location.ifBlank { null },
                    description     = description,
                    url             = existing?.url ?: upload.url ?: "",
                    count           = existing?.count ?: upload.count,
                    createdAt       = existing?.createdAt ?: upload.createdAt ?: 0L,
                    updatedAt       = System.currentTimeMillis(),
                    jobCategory     = jobCategory.ifBlank { null },
                    companyName     = companyName.ifBlank { null },
                    employmentType  = employmentType.ifBlank { null },
                    salaryMin       = salaryMin,
                    salaryMax       = salaryMax,
                    qualification   = qualification.ifBlank { null },
                    experience      = experience.ifBlank { null },
                    skills          = skills,
                    vacancies       = vacancies,
                    interviewDate   = interviewDate,
                    interviewTime   = interviewTime.ifBlank { null },
                    interviewAddress = interviewAddress.ifBlank { null },
                    applicationDeadline = applicationDeadline,
                    status          = existing?.status ?: "active",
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

    fun clearError() {
        _uploadError.value = null
    }

    fun resetSuccess() {
        _uploadSuccess.value = false
    }
}

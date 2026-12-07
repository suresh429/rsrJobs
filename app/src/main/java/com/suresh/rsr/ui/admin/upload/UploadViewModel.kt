package com.suresh.rsr.ui.admin.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Upload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import okhttp3.internal.notify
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
    private val jobsCollection = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)

    fun uploadJob(jobType: String, location: String, description: String) {
        _isUploading.value = true
        _uploadError.value = null
        _uploadProgress.value = 0

        viewModelScope.launch {
            try {
                val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    .format(Calendar.getInstance().time)

                val newDoc = jobsCollection.document()
                val upload = Upload(
                    id = newDoc.id,
                    currentDate = formattedDate,
                    jobType = jobType,
                    location = location.ifBlank { null },
                    description = description,
                    url = "",
                    count = 0L,
                    createdAt = System.currentTimeMillis()
                )

                _uploadProgress.value = 50
                newDoc.set(upload).await()
                _uploadProgress.value = 100

                _uploadSuccess.value = true
                JobsRefreshBus.notify()

            } catch (e: Exception) {
                _uploadError.value = e.message ?: "Upload failed"
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun updateJob(upload: Upload, jobType: String, location: String, description: String) {
        _isUploading.value = true
        _uploadError.value = null
        viewModelScope.launch {
            try {
                val id = upload.id ?: return@launch
                val updated = upload.copy(
                    jobType = jobType,
                    location = location.ifBlank { null },
                    description = description
                )
                jobsCollection.document(id).set(updated).await()
                _uploadSuccess.value = true
                JobsRefreshBus.notify()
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

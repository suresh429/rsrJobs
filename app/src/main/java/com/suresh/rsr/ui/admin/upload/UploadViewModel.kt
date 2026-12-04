package com.suresh.rsr.ui.admin.upload

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.suresh.rsr.Constants
import com.suresh.rsr.R
import com.suresh.rsr.data.model.Upload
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

    private val storageRef = FirebaseStorage.getInstance().reference
    private val dbRef = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_PATH_UPLOADS)

    fun uploadJob(imageUri: Uri?, jobType: String, description: String, context: Context) {
        _isUploading.value = true
        _uploadError.value = null
        _uploadProgress.value = 0

        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()
                val df = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                val formattedDate = df.format(calendar.time)

                val resolvedUri = imageUri ?: Uri.parse(
                    "android.resource://${context.packageName}/${R.drawable.rsr_logo}"
                )

                val fileName = if (imageUri != null) {
                    Constants.STORAGE_PATH_UPLOADS + System.currentTimeMillis() + "." +
                            getFileExtension(context, resolvedUri)
                } else {
                    Constants.STORAGE_PATH_UPLOADS + "rsr_logo." + getFileExtension(context, resolvedUri)
                }

                val sRef = storageRef.child(fileName)
                val uploadTask = sRef.putFile(resolvedUri)

                uploadTask.addOnProgressListener { taskSnapshot ->
                    val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount).toInt()
                    _uploadProgress.value = progress
                }

                uploadTask.await()

                val downloadUrl = sRef.downloadUrl.await()

                val uploadId = dbRef.push().key ?: return@launch
                val upload = Upload(
                    id = uploadId,
                    currentDate = formattedDate,
                    jobType = jobType,
                    description = description,
                    url = downloadUrl.toString(),
                    count = "0"
                )

                dbRef.child(uploadId).setValue(upload).await()
                _uploadSuccess.value = true

            } catch (e: Exception) {
                _uploadError.value = e.message ?: "Upload failed"
            } finally {
                _isUploading.value = false
            }
        }
    }

    private fun getFileExtension(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)
        return when {
            mimeType == null -> "jpg"
            mimeType.contains("png") -> "png"
            mimeType.contains("gif") -> "gif"
            mimeType.contains("webp") -> "webp"
            else -> "jpg"
        }
    }

    fun clearError() {
        _uploadError.value = null
    }

    fun resetSuccess() {
        _uploadSuccess.value = false
    }
}

package com.suresh.rsr.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Upload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _uploads = MutableStateFlow<List<Upload>>(emptyList())
    val uploads: StateFlow<List<Upload>> = _uploads.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val database = FirebaseDatabase.getInstance()
    private val dbRef = database.getReference(Constants.DATABASE_PATH_UPLOADS)

    private var uploadsListener: ValueEventListener? = null

    init {
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Persistence may already be enabled
        }
        loadUploads()
    }

    private fun loadUploads() {
        _isLoading.value = true

        // Remove any existing listener before adding a new one
        uploadsListener?.let { dbRef.removeEventListener(it) }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                if (snapshot.value != null) {
                    val list = mutableListOf<Upload>()
                    for (postSnapshot in snapshot.children) {
                        val upload = postSnapshot.getValue(Upload::class.java)
                        if (upload != null) {
                            upload.mKey = postSnapshot.key
                            list.add(upload)
                        }
                    }
                    _uploads.value = list
                    _errorMessage.value = null
                } else {
                    _uploads.value = emptyList()
                    _errorMessage.value = "No Posts Added Today"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
                _errorMessage.value = error.message
            }
        }

        dbRef.addValueEventListener(listener)
        uploadsListener = listener
    }

    fun incrementViewCount(upload: Upload) {
        viewModelScope.launch {
            val currentCount = upload.count?.toIntOrNull() ?: 0
            val newCount = currentCount + 1
            val updated = Upload(
                id = upload.id,
                currentDate = upload.currentDate,
                jobType = upload.jobType,
                description = upload.description,
                url = upload.url,
                count = newCount.toString()
            )
            upload.id?.let { id ->
                dbRef.child(id).setValue(updated)
            }
        }
    }

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    fun refresh() {
        _isLoading.value = true
        loadUploads()
    }

    override fun onCleared() {
        super.onCleared()
        uploadsListener?.let { dbRef.removeEventListener(it) }
        uploadsListener = null
    }
}

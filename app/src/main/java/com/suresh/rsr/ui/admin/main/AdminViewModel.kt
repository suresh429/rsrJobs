package com.suresh.rsr.ui.admin.main

import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Upload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminViewModel : ViewModel() {

    private val _uploads = MutableStateFlow<List<Upload>>(emptyList())
    val uploads: StateFlow<List<Upload>> = _uploads.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val dbRef = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_PATH_UPLOADS)

    private var uploadsListener: ValueEventListener? = null

    init {
        loadUploads()
    }

    private fun loadUploads() {
        _isLoading.value = true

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
                } else {
                    _uploads.value = emptyList()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        }

        dbRef.addValueEventListener(listener)
        uploadsListener = listener
    }

    fun deleteUpload(upload: Upload) {
        val key = upload.mKey ?: upload.id ?: return
        dbRef.child(key).removeValue()
    }

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    override fun onCleared() {
        super.onCleared()
        uploadsListener?.let { dbRef.removeEventListener(it) }
        uploadsListener = null
    }
}

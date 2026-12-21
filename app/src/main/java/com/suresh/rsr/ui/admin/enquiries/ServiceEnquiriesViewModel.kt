package com.suresh.rsr.ui.admin.enquiries

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.ServiceEnquiry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ServiceEnquiriesViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection(Constants.FIRESTORE_ENQUIRIES_COLLECTION)

    private val _enquiries = MutableStateFlow<List<ServiceEnquiry>>(emptyList())
    val enquiries: StateFlow<List<ServiceEnquiry>> = _enquiries.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init { load() }

    fun load() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val orderedQuery = collection.orderBy("createdAt", Query.Direction.DESCENDING)
                // Source.SERVER bypasses local disk cache so manually-deleted docs
                // are immediately reflected. Falls back to cache if offline.
                val snapshot = try {
                    orderedQuery.get(Source.SERVER).await()
                } catch (offline: Exception) {
                    orderedQuery.get(Source.CACHE).await()
                }
                _enquiries.value = snapshot.documents.mapNotNull { it.toObject(ServiceEnquiry::class.java) }
                Log.d("Enquiries", "Loaded ${_enquiries.value.size} enquiries")
            } catch (e: Exception) {
                Log.e("Enquiries", "Failed to load: ${e.message}", e)
                _error.value = e.message ?: "Failed to load enquiries"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            try {
                collection.document(id).delete().await()
                _enquiries.value = _enquiries.value.filter { it.id != id }
            } catch (e: Exception) {
                Log.e("Enquiries", "Delete failed: ${e.message}", e)
            }
        }
    }
}

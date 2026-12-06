package com.suresh.rsr.ui.admin.enquiries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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

    init { load() }

    fun load() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val snapshot = collection
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get().await()
                _enquiries.value = snapshot.documents.mapNotNull { it.toObject(ServiceEnquiry::class.java) }
            } catch (_: Exception) {
                _enquiries.value = emptyList()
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
            } catch (_: Exception) { }
        }
    }
}

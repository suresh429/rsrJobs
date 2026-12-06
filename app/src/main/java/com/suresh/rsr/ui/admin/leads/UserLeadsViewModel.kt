package com.suresh.rsr.ui.admin.leads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserLeads
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserLeadsViewModel : ViewModel() {

    private val _leads = MutableStateFlow<List<UserLeads>>(emptyList())
    val leads: StateFlow<List<UserLeads>> = _leads.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val firestore = FirebaseFirestore.getInstance()
    private val leadsCollection = firestore.collection(Constants.FIRESTORE_LEADS_COLLECTION)

    init {
        loadLeads()
    }

    private fun loadLeads() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val snapshot = leadsCollection
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()
                _leads.value = snapshot.documents.mapNotNull { it.toObject(UserLeads::class.java) }
            } catch (_: Exception) {
                _leads.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateLead(lead: UserLeads) {
        val id = lead.id ?: return
        viewModelScope.launch {
            try {
                leadsCollection.document(id).set(lead).await()
                // Reload so the updated review message shows in the list.
                loadLeads()
            } catch (_: Exception) { }
        }
    }

    fun deleteLead(id: String) {
        viewModelScope.launch {
            try {
                leadsCollection.document(id).delete().await()
                // Update in-memory list immediately for instant UI feedback.
                _leads.value = _leads.value.filter { it.id != id }
            } catch (_: Exception) { }
        }
    }
}

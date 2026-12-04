package com.suresh.rsr.ui.admin.leads

import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.UserLeads
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserLeadsViewModel : ViewModel() {

    private val _leads = MutableStateFlow<List<UserLeads>>(emptyList())
    val leads: StateFlow<List<UserLeads>> = _leads.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val dbRef = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_PATH_LEADS)

    private var leadsListener: ValueEventListener? = null

    init {
        loadLeads()
    }

    private fun loadLeads() {
        _isLoading.value = true

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _isLoading.value = false
                if (snapshot.value != null) {
                    val list = mutableListOf<UserLeads>()
                    for (postSnapshot in snapshot.children) {
                        val lead = postSnapshot.getValue(UserLeads::class.java)
                        if (lead != null) {
                            list.add(lead)
                        }
                    }
                    _leads.value = list
                } else {
                    _leads.value = emptyList()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _isLoading.value = false
            }
        }

        dbRef.addValueEventListener(listener)
        leadsListener = listener
    }

    fun updateLead(lead: UserLeads) {
        val id = lead.id ?: return
        dbRef.child(id).setValue(lead)
    }

    fun deleteLead(id: String) {
        dbRef.child(id).removeValue()
    }

    override fun onCleared() {
        super.onCleared()
        leadsListener?.let { dbRef.removeEventListener(it) }
        leadsListener = null
    }
}

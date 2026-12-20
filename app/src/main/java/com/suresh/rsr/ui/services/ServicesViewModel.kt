package com.suresh.rsr.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.ServiceEnquiry
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ServicesViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth      = FirebaseAuth.getInstance()
    private val collection = firestore.collection(Constants.FIRESTORE_ENQUIRIES_COLLECTION)

    private val _prefillName  = MutableStateFlow("")
    val prefillName: StateFlow<String> = _prefillName.asStateFlow()

    private val _prefillEmail = MutableStateFlow("")
    val prefillEmail: StateFlow<String> = _prefillEmail.asStateFlow()

    private val _prefillPhone = MutableStateFlow("")
    val prefillPhone: StateFlow<String> = _prefillPhone.asStateFlow()

    init {
        loadUserPrefill()
    }

    private fun loadUserPrefill() {
        val user = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                val doc = firestore.collection(Constants.FIRESTORE_USERS_COLLECTION)
                    .document(user.uid).get().await()
                _prefillName.value  = doc.getString("name")  ?: user.displayName ?: ""
                _prefillEmail.value = doc.getString("email") ?: user.email ?: ""
                _prefillPhone.value = doc.getString("phone") ?: ""
            } catch (_: Exception) {
                // best-effort — fields stay blank
            }
        }
    }

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _submitSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val submitSuccess: SharedFlow<Unit> = _submitSuccess.asSharedFlow()

    private val _submitError = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val submitError: SharedFlow<String> = _submitError.asSharedFlow()

    fun submitEnquiry(name: String, email: String, phone: String, subject: String, message: String) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            try {
                val doc = collection.document()
                val enquiry = ServiceEnquiry(
                    id = doc.id,
                    name = name.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    subject = subject.trim(),
                    message = message.trim(),
                    createdAt = System.currentTimeMillis()
                )
                doc.set(enquiry).await()
                _submitSuccess.emit(Unit)
            } catch (e: Exception) {
                _submitError.emit(e.message ?: "Failed to send enquiry")
            } finally {
                _isSubmitting.value = false
            }
        }
    }
}

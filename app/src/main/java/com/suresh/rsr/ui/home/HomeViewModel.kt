package com.suresh.rsr.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.data.paging.JobsPagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel : ViewModel() {

    private val auth      = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Null = logged out; normalised to "admin" / "employer" / "jobseeker" after login
    private val _currentUserRole = MutableStateFlow<String?>(null)
    val currentUserRole: StateFlow<String?> = _currentUserRole.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val uid = firebaseAuth.currentUser?.uid
        if (uid == null) {
            Log.d(TAG, "authListener: user signed out — role cleared")
            _currentUserRole.value = null
        } else {
            viewModelScope.launch {
                try {
                    Log.d(TAG, "authListener: fetching role for uid=$uid")
                    val snap = firestore.collection(Constants.FIRESTORE_USERS_COLLECTION)
                        .document(uid).get().await()
                    val role = snap.getString("role")
                    Log.d(TAG, "authListener: role=$role")
                    _currentUserRole.value = role
                } catch (e: Exception) {
                    Log.e(TAG, "authListener: failed to fetch role — ${e.message}", e)
                    _currentUserRole.value = null
                }
            }
        }
    }

    init {
        Log.d(TAG, "init: HomeViewModel created")
        auth.addAuthStateListener(authListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        Log.d(TAG, "onCleared: HomeViewModel destroyed")
    }

    // Active jobs only, ordered newest-first.
    // The status == "active" filter is REQUIRED by the Firestore security rule:
    //   allow read: if resource.data.status == 'active' || isAdminOrEmployee()
    // Without this filter, Firestore rejects the query for guest/candidate users.
    val jobs: Flow<PagingData<Job>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 3,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            Log.d(TAG, "pagingSourceFactory: building JobsPagingSource (status=active)")
            JobsPagingSource(
                query = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .whereEqualTo("status", "active")
                    .orderBy("createdAt", Query.Direction.DESCENDING),
                hideExpiredByInterviewDate = true
            )
        }
    ).flow.cachedIn(viewModelScope)

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun setConnected(connected: Boolean) {
        Log.d(TAG, "setConnected: $connected")
        _isConnected.value = connected
    }

    fun incrementViewCount(upload: Job) {
        val id = upload.id ?: return
        viewModelScope.launch {
            try {
                firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(id)
                    .update("count", FieldValue.increment(1))
                    .await()
                Log.d(TAG, "incrementViewCount: success for jobId=$id")
            } catch (e: Exception) {
                Log.w(TAG, "incrementViewCount: failed for jobId=$id — ${e.message}")
            }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel"
    }
}

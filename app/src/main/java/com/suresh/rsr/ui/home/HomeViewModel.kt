package com.suresh.rsr.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.suresh.rsr.Constants
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Upload
import com.suresh.rsr.data.paging.JobsPagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private var currentPagingSource: JobsPagingSource? = null

    // Jobs ordered newest-first; Paging 3 handles page loading automatically.
    val jobs: Flow<PagingData<Upload>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,   // default is pageSize×3 = 60 — locks it to one page
            prefetchDistance = 3,   // start fetching next page when 3 items from bottom
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            JobsPagingSource(
                firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            ).also { currentPagingSource = it }
        }
    ).flow.cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            JobsRefreshBus.events.collect { currentPagingSource?.invalidate() }
        }
    }

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    /**
     * Atomically increments the view counter using Firestore server-side increment.
     * Fire-and-forget; failures are silently ignored (view count is best-effort).
     */
    fun incrementViewCount(upload: Upload) {
        val id = upload.id ?: return
        viewModelScope.launch {
            try {
                firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(id)
                    .update("count", FieldValue.increment(1))
                    .await()
            } catch (_: Exception) {
                // best-effort — do not surface to the user
            }
        }
    }
}

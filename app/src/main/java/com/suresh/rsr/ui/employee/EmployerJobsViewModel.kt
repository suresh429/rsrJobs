package com.suresh.rsr.ui.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.suresh.rsr.Constants
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.data.paging.JobsPagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Provides a paginated stream of only the signed-in employer's own job posts.
 * Query: jobs where createdByEmployeeId == auth.uid, ordered by createdAt DESC.
 * This matches the Firestore security rule that restricts employer reads to their own jobs.
 */
class EmployerJobsViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val jobs: Flow<PagingData<Job>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 3,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            val uid = auth.currentUser?.uid ?: ""
            JobsPagingSource(
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .whereEqualTo("createdByEmployeeId", uid)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            )
        }
    ).flow.cachedIn(viewModelScope)

    private val _jobDeleted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val jobDeleted: SharedFlow<Unit> = _jobDeleted.asSharedFlow()

    fun deleteJob(id: String) {
        viewModelScope.launch {
            try {
                db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(id).delete().await()
                _jobDeleted.emit(Unit)
                JobsRefreshBus.trigger()
            } catch (_: Exception) {}
        }
    }
}

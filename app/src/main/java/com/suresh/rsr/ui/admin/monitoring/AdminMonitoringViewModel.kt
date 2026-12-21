package com.suresh.rsr.ui.admin.monitoring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.suresh.rsr.Constants
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class MonitoringMetrics(
    val totalEmployers: Int   = 0,
    val totalJobs: Long       = 0,
    val activeJobs: Long      = 0,
    val expiredJobs: Long     = 0,
    val totalApplications: Long = 0
)

data class EmployerJobSummary(
    val id: String    = "",
    val title: String = "",
    val location: String = "",
    val status: String   = "active",
    val totalApplications: Long = 0,
    val createdAt: Long = 0
)

data class EmployerSummary(
    val uid: String               = "",
    val name: String              = "",
    val email: String             = "",
    val phone: String             = "",
    val employeeId: String        = "",
    val status: String            = "active",
    val totalJobsCreated: Long    = 0,
    val activeJobs: Long          = 0,
    val totalApplications: Long   = 0,
    val createdAt: Long           = 0L,
    // Lazy-loaded job list
    val jobs: List<EmployerJobSummary>? = null,
    val isExpanded: Boolean       = false,
    val isLoadingJobs: Boolean    = false
)

class AdminMonitoringViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    private val _metrics = MutableStateFlow(MonitoringMetrics())
    val metrics: StateFlow<MonitoringMetrics> = _metrics.asStateFlow()

    private val _employers = MutableStateFlow<List<EmployerSummary>>(emptyList())
    val employers: StateFlow<List<EmployerSummary>> = _employers.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var listenerJob: Job? = null

    init { startListening() }

    /** Called by the refresh button — restarts listeners so loading shimmer shows briefly. */
    fun load() { startListening() }

    private fun startListening() {
        listenerJob?.cancel()
        _isLoading.value = true
        _error.value = null

        listenerJob = combine(employeesFlow(), jobsFlow()) { empSnap, jobsSnap ->
            processSnapshots(empSnap, jobsSnap)
        }
            .catch { e ->
                if (e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
                    auth.signOut()
                    _sessionExpired.value = true
                } else {
                    _error.value = e.message ?: "Failed to load monitoring data"
                }
                _isLoading.value = false
            }
            .launchIn(viewModelScope)
    }

    private fun employeesFlow(): Flow<QuerySnapshot> = callbackFlow {
        val listener = db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                snap?.let { trySend(it) }
            }
        awaitClose { listener.remove() }
    }

    private fun jobsFlow(): Flow<QuerySnapshot> = callbackFlow {
        val listener = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
            .addSnapshotListener { snap, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                snap?.let { trySend(it) }
            }
        awaitClose { listener.remove() }
    }

    private fun processSnapshots(empSnap: QuerySnapshot, jobsSnap: QuerySnapshot) {
        val jobsByEmployer = jobsSnap.documents.groupBy {
            it.getString("createdByEmployeeId") ?: ""
        }

        val summaries = empSnap.documents.map { doc ->
            val uid     = doc.id
            val empJobs = jobsByEmployer[uid] ?: emptyList()
            // Preserve any already-loaded job list from the previous state
            val existing = _employers.value.find { it.uid == uid }
            EmployerSummary(
                uid               = uid,
                name              = doc.getString("name") ?: "",
                email             = doc.getString("email") ?: "",
                phone             = doc.getString("phone") ?: "",
                employeeId        = doc.getString("employeeId") ?: "",
                status            = doc.getString("status") ?: "active",
                totalJobsCreated  = empJobs.size.toLong(),
                activeJobs        = empJobs.count { it.getString("status") == "active" }.toLong(),
                totalApplications = empJobs.sumOf { it.getLong("totalApplications") ?: 0L },
                createdAt         = doc.getLong("createdAt") ?: 0L,
                jobs              = existing?.jobs,
                isLoadingJobs     = existing?.isLoadingJobs ?: false
            )
        }
        _employers.value = summaries

        val allJobs = jobsSnap.documents
        _metrics.value = MonitoringMetrics(
            totalEmployers    = summaries.size,
            totalJobs         = allJobs.size.toLong(),
            activeJobs        = allJobs.count { it.getString("status") == "active" }.toLong(),
            expiredJobs       = allJobs.count { it.getString("status") == "expired" }.toLong(),
            totalApplications = allJobs.sumOf { it.getLong("totalApplications") ?: 0L }
        )
        _isLoading.value = false
    }

    /** Loads the job list for a specific employer and injects into their summary. */
    fun loadEmployerJobs(employerUid: String) {
        _employers.value = _employers.value.map { emp ->
            if (emp.uid == employerUid) emp.copy(isLoadingJobs = true, isExpanded = true) else emp
        }
        viewModelScope.launch {
            try {
                val snap = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .whereEqualTo("createdByEmployeeId", employerUid)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(20)
                    .get().await()

                val jobs = snap.documents.map { doc ->
                    EmployerJobSummary(
                        id                = doc.id,
                        title             = doc.getString("jobTitle") ?: doc.getString("jobType") ?: "Job Opening",
                        location          = doc.getString("location") ?: "",
                        status            = doc.getString("status") ?: "active",
                        totalApplications = doc.getLong("totalApplications") ?: 0L,
                        createdAt         = doc.getLong("createdAt") ?: 0L
                    )
                }

                _employers.value = _employers.value.map { emp ->
                    if (emp.uid == employerUid) emp.copy(jobs = jobs, isLoadingJobs = false) else emp
                }
            } catch (e: Exception) {
                _employers.value = _employers.value.map { emp ->
                    if (emp.uid == employerUid) emp.copy(isLoadingJobs = false) else emp
                }
            }
        }
    }

    /** Collapses an employer row (hides their job list). */
    fun collapseEmployer(employerUid: String) {
        _employers.value = _employers.value.map { emp ->
            if (emp.uid == employerUid) emp.copy(isExpanded = false) else emp
        }
    }

    // ── CRUD actions ─────────────────────────────────────────────────────────

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _editSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val editSuccess: SharedFlow<Unit> = _editSuccess.asSharedFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteSuccess = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val deleteSuccess: SharedFlow<String> = _deleteSuccess.asSharedFlow()

    fun toggleStatus(employer: EmployerSummary) {
        val newStatus = if (employer.status == "active") "inactive" else "active"
        viewModelScope.launch {
            try {
                db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                    .document(employer.uid).update("status", newStatus).await()
                // Listener will auto-update; also apply optimistically for instant UI response
                _employers.value = _employers.value.map { e ->
                    if (e.uid == employer.uid) e.copy(status = newStatus) else e
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun editEmployer(uid: String, name: String, phone: String) {
        if (name.isBlank()) { _error.value = "Enter employer name"; return }
        _isEditing.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                val update = mapOf("name" to name.trim(), "phone" to phone.trim(), "updatedAt" to now)
                db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION).document(uid).update(update).await()
                db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid).update(update).await()
                // Listener will auto-update; also apply optimistically
                _employers.value = _employers.value.map { e ->
                    if (e.uid == uid) e.copy(name = name.trim(), phone = phone.trim()) else e
                }
                _editSuccess.emit(Unit)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update employer"
            } finally {
                _isEditing.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    fun deleteEmployer(uid: String, name: String) {
        _isDeleting.value = true
        viewModelScope.launch {
            try {
                val batch = db.batch()
                batch.delete(db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION).document(uid))
                batch.update(db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid), "role", "disabled")
                batch.commit().await()
                // Listener will auto-remove; also apply optimistically for instant UI response
                _employers.value = _employers.value.filter { it.uid != uid }
                _error.value = null
                _deleteSuccess.emit(name)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete employer"
            } finally {
                _isDeleting.value = false
            }
        }
    }
}

package com.suresh.rsr.ui.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.suresh.rsr.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class EmployerDashboardStats(
    val totalJobs: Long = 0,
    val activeJobs: Long = 0,
    val totalApplications: Long = 0,
    val pendingApplications: Long = 0,
    val interviewScheduled: Long = 0,
    val interviewCompleted: Long = 0,
    val totalViews: Long = 0,
    val employerName: String = ""
)

class EmployerDashboardViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _stats = MutableStateFlow(EmployerDashboardStats())
    val stats: StateFlow<EmployerDashboardStats> = _stats.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { loadStats() }

    fun loadStats() {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Fetch employer profile for name
                val empDoc = db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                    .document(uid).get().await()
                val empName = empDoc.getString("name") ?: ""

                // Fetch all jobs created by this employer
                val jobsSnap = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .whereEqualTo("createdByEmployeeId", uid).get().await()
                val jobs = jobsSnap.documents

                val totalJobs = jobs.size.toLong()
                val activeJobs = jobs.count { it.getString("status") == "active" }.toLong()
                val totalViews = jobs.sumOf { it.getLong("count") ?: 0L }
                val totalApps  = jobs.sumOf { it.getLong("totalApplications") ?: 0L }
                val pending    = jobs.sumOf { it.getLong("pendingApplications") ?: 0L }
                val scheduled  = jobs.sumOf { it.getLong("interviewScheduled") ?: 0L }
                val completed  = jobs.sumOf { it.getLong("interviewCompleted") ?: 0L }

                _stats.value = EmployerDashboardStats(
                    totalJobs           = totalJobs,
                    activeJobs          = activeJobs,
                    totalApplications   = totalApps,
                    pendingApplications = pending,
                    interviewScheduled  = scheduled,
                    interviewCompleted  = completed,
                    totalViews          = totalViews,
                    employerName        = empName
                )
            } catch (_: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
}

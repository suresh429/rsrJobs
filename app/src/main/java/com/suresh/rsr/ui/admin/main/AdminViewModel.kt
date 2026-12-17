package com.suresh.rsr.ui.admin.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.suresh.rsr.Constants
import com.suresh.rsr.data.JobsRefreshBus
import com.suresh.rsr.data.model.Job
import com.suresh.rsr.data.paging.JobsPagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth      = FirebaseAuth.getInstance()

    init {
        migrateJobStatusIfNeeded()
    }

    val jobs: Flow<PagingData<Job>> = Pager(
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
            )
        }
    ).flow.cachedIn(viewModelScope)

    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _jobDeleted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val jobDeleted: SharedFlow<Unit> = _jobDeleted.asSharedFlow()

    // Emits true while seed is running, false when done.
    private val _isSeeding = MutableStateFlow(false)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    private val _seedDone = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val seedDone: SharedFlow<Unit> = _seedDone.asSharedFlow()

    fun deleteJob(id: String) {
        viewModelScope.launch {
            try {
                firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .document(id)
                    .delete()
                    .await()
                _jobDeleted.emit(Unit)
            } catch (_: Exception) { }
        }
    }

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    // ── Mock data seeding ────────────────────────────────────────────────────

    /**
     * Writes 50 mock job posts to Firestore using batched writes (max 500 ops per batch).
     * Each document gets a unique [createdAt] so ordering + pagination work correctly.
     * Call once from the Admin screen for testing; remove the button when done.
     */
    /**
     * Clears all existing jobs from Firestore, then seeds fresh security-related mock data.
     */
    fun seedMockData() {
        if (_isSeeding.value) return
        _isSeeding.value = true

        viewModelScope.launch {
            try {
                val collection = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)

                // ── Step 1: delete all existing documents ────────────────
                val existing = collection.get().await()
                if (existing.documents.isNotEmpty()) {
                    // Firestore batch limit = 500 ops
                    existing.documents.chunked(400).forEach { chunk ->
                        val deleteBatch: WriteBatch = firestore.batch()
                        chunk.forEach { deleteBatch.delete(it.reference) }
                        deleteBatch.commit().await()
                    }
                }

                // ── Step 2: seed new security-related mock data ──────────
                val now = System.currentTimeMillis()
                val oneHour = 60 * 60 * 1000L
                val mockJobs = buildMockJobs(now, oneHour)

                val batch: WriteBatch = firestore.batch()
                mockJobs.forEach { upload ->
                    batch.set(collection.document(), upload)
                }
                batch.commit().await()

                _seedDone.emit(Unit)
            } catch (_: Exception) {
            } finally {
                _isSeeding.value = false
            }
        }
    }

    // ── One-time migration ───────────────────────────────────────────────────
    /**
     * Sets status = "active" on every job document that has no status field.
     * This fixes legacy Upload documents (created before the Job model was introduced)
     * so they appear in HomeScreen's status-filtered query.
     * Runs silently in the background; triggers JobsRefreshBus if any docs were patched.
     */
    private fun migrateJobStatusIfNeeded() {
        viewModelScope.launch {
            try {
                val snapshot = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION).get().await()
                val now = System.currentTimeMillis()
                val adminUid = auth.currentUser?.uid ?: return@launch

                val docsToFix = snapshot.documents.filter { it.getString("status") == null }
                if (docsToFix.isEmpty()) return@launch

                docsToFix.chunked(400).forEach { chunk ->
                    val batch: WriteBatch = firestore.batch()
                    chunk.forEach { doc ->
                        val updates = mutableMapOf<String, Any>("status" to "active")
                        if (doc.getLong("createdAt") == null || doc.getLong("createdAt") == 0L) {
                            updates["createdAt"] = now
                        }
                        if (doc.getString("createdByEmployeeId") == null) {
                            updates["createdByEmployeeId"] = adminUid
                        }
                        batch.update(doc.reference, updates)
                    }
                    batch.commit().await()
                }

                JobsRefreshBus.trigger()
            } catch (_: Exception) { }
        }
    }

    private fun buildMockJobs(now: Long, oneHour: Long): List<Job> {
        val jobTitles = listOf(
            "Security Guard",
            "Corporate Security Officer",
            "Event Security Staff",
            "Night Shift Security Guard",
            "Armed Security Guard",
            "Retail Security Officer",
            "Bank Security Guard",
            "Hospital Security Officer",
            "Mall Security Guard",
            "Industrial Security Guard",
            "Residential Security Guard",
            "VIP Protection Officer",
            "CCTV Control Room Operator",
            "Access Control Officer",
            "Crowd Control / Bouncer",
            "School Security Guard",
            "Hotel Security Staff",
            "Warehouse Security Guard",
            "Site Security Supervisor",
            "Fire & Safety Officer",
            "Logistics Security Guard",
            "Airport Ground Security",
            "Apartment Security Guard",
            "Executive Security Escort",
            "Construction Site Guard"
        )

        val descriptions = listOf(
            "Immediate opening for security guard. Minimum 10th pass, ex-military or ex-police candidates preferred. Day and night shifts available. Uniform and accommodation provided.",
            "Corporate security officer required for a reputed company in Visakhapatnam. Must have valid security training certificate. Salary: 12,000–15,000/month. Immediate joiners preferred.",
            "Event security staff needed for large-scale events and exhibitions. Good physical fitness, crowd management skills required. Contract and permanent positions available.",
            "Night shift security guard required for a residential complex. Alert and physically fit candidates preferred. Prior experience of 1+ year in security field mandatory.",
            "Armed security guard required for bank/cash-in-transit duties. Must hold valid weapons license and security guard license. 2–3 years minimum experience required.",
            "Retail store security officer required at leading supermarket. Responsible for loss prevention, customer safety, and access monitoring. Rotational shifts apply.",
            "Security guard required for hospital premises. Polite, disciplined, and trained in emergency response. Ability to handle sensitive situations calmly is essential.",
            "Security supervisors required for industrial plant in Vizag. Minimum 3 years supervisory experience. Must be capable of managing a team of 10+ guards.",
            "CCTV control room operator required. Must have basic computer knowledge and experience monitoring surveillance systems. 24x7 shift operation. Training will be provided.",
            "Fire and safety officer required for a manufacturing unit. Diploma in fire safety or equivalent certification mandatory. Knowledge of first aid and evacuation protocols essential."
        )

        val locations = listOf(
            "Visakhapatnam, AP",
            "Hyderabad, TS",
            "Vijayawada, AP",
            "Tirupati, AP",
            "Guntur, AP",
            "Rajahmundry, AP",
            "Nellore, AP",
            "Kakinada, AP",
            "Kurnool, AP",
            "Warangal, TS"
        )

        val dates = listOf(
            "01 Dec 2026", "02 Dec 2026", "03 Dec 2026", "04 Dec 2026", "05 Dec 2026",
            "06 Dec 2026", "07 Dec 2026", "08 Dec 2026", "09 Dec 2026", "10 Dec 2026"
        )

        val adminUid = auth.currentUser?.uid ?: ""
        return List(50) { index ->
            Job(
                jobType     = jobTitles[index % jobTitles.size],
                location    = locations[index % locations.size],
                description = descriptions[index % descriptions.size],
                status      = "active",
                count       = (index * 2L),
                createdAt   = now - (index * oneHour),
                createdByEmployeeId = adminUid
            )
        }
    }
}

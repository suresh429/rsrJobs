package com.suresh.rsr.ui.admin.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Upload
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
    fun seedMockData() {
        if (_isSeeding.value) return
        _isSeeding.value = true

        viewModelScope.launch {
            try {
                val collection = firestore.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                val now = System.currentTimeMillis()
                // Space entries 1 hour apart so createdAt DESC ordering is obvious.
                val oneHour = 60 * 60 * 1000L

                val mockJobs = buildMockJobs(now, oneHour)

                // Firestore batch limit = 500 ops; 50 jobs fits in one batch.
                val batch: WriteBatch = firestore.batch()
                mockJobs.forEach { upload ->
                    val doc = collection.document()
                    batch.set(doc, upload)
                }
                batch.commit().await()

                _seedDone.emit(Unit)
            } catch (_: Exception) {
            } finally {
                _isSeeding.value = false
            }
        }
    }

    private fun buildMockJobs(now: Long, oneHour: Long): List<Upload> {
        val jobTitles = listOf(
            "Android Developer",
            "iOS Developer",
            "Full Stack Developer",
            "React Native Developer",
            "Flutter Developer",
            "Backend Engineer",
            "DevOps Engineer",
            "Data Scientist",
            "Machine Learning Engineer",
            "UI/UX Designer",
            "Product Manager",
            "QA Engineer",
            "Cloud Architect",
            "Cyber Security Analyst",
            "Database Administrator",
            "Business Analyst",
            "Project Manager",
            "Technical Lead",
            "System Administrator",
            "Network Engineer",
            "Frontend Developer",
            "Python Developer",
            "Java Developer",
            "Kotlin Developer",
            "Swift Developer"
        )

        val descriptions = listOf(
            "Looking for an experienced developer with strong problem-solving skills and 3+ years of industry experience. Must be proficient in modern frameworks and version control systems.",
            "Immediate opening for a passionate engineer to join our fast-growing startup. You will work closely with the product team to build scalable, high-performance solutions.",
            "We are hiring a skilled professional to design and develop robust applications. Strong communication skills and ability to work in an Agile environment required.",
            "Exciting opportunity to work on cutting-edge technology. The ideal candidate should have hands-on experience with cloud services and microservices architecture.",
            "Join our dynamic team and help us build the next generation of digital products. Experience with CI/CD pipelines and test-driven development is a plus.",
            "We are looking for a detail-oriented individual who thrives in a collaborative environment. Must have strong analytical skills and passion for continuous learning.",
            "Great opportunity for a mid to senior-level professional. You will lead technical discussions and mentor junior developers while delivering high-quality code.",
            "Remote-friendly position available for the right candidate. We offer competitive pay, flexible hours, and a great work culture with regular team events.",
            "Immediate joiners preferred. The role involves end-to-end ownership of features from design to deployment. 2-5 years of relevant experience required.",
            "We seek a motivated individual with a solid foundation in computer science and a track record of delivering projects on time within budget constraints."
        )

        val dates = listOf(
            "01 Dec 2026", "02 Dec 2026", "03 Dec 2026", "04 Dec 2026", "05 Dec 2026",
            "06 Dec 2026", "07 Dec 2026", "08 Dec 2026", "09 Dec 2026", "10 Dec 2026"
        )

        return List(50) { index ->
            Upload(
                currentDate = dates[index % dates.size],
                jobType = jobTitles[index % jobTitles.size] +
                        if (index >= jobTitles.size) " (${index / jobTitles.size + 1})" else "",
                description = descriptions[index % descriptions.size],
                url = "",
                count = (index * 3L),
                createdAt = now - (index * oneHour)
            )
        }
    }
}

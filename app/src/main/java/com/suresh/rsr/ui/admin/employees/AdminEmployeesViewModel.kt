package com.suresh.rsr.ui.admin.employees

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.suresh.rsr.AppLogger
import com.suresh.rsr.Constants
import com.suresh.rsr.data.model.Employee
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class EmployerJobItem(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val status: String = "active",
    val totalApplications: Long = 0,
    val createdAt: Long = 0
)

class AdminEmployersViewModel : ViewModel() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    private val _employers = MutableStateFlow<List<Employee>>(emptyList())
    val employers: StateFlow<List<Employee>> = _employers.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _createSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val createSuccess: SharedFlow<Unit> = _createSuccess.asSharedFlow()

    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    private val _editSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val editSuccess: SharedFlow<Unit> = _editSuccess.asSharedFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteSuccess = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val deleteSuccess: SharedFlow<String> = _deleteSuccess.asSharedFlow()

    // Auto-generated ID shown in the form, e.g. "RSR-003"
    private val _nextEmployerId = MutableStateFlow("RSR-001")
    val nextEmployerId: StateFlow<String> = _nextEmployerId.asStateFlow()

    private var listenerJob: Job? = null

    init { startListening() }

    /** Called by refresh — restarts listeners so the loading shimmer shows briefly. */
    fun load() { startListening() }

    private fun startListening() {
        listenerJob?.cancel()
        _isLoading.value = true
        _error.value = null

        listenerJob = combine(employeesFlow(), jobsFlow()) { empSnap, jobsSnap ->
            processSnapshots(empSnap, jobsSnap)
        }
            .catch { e ->
                AppLogger.error("AdminEmployers", "listener error: ${e.message}", e)
                if (e.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
                    auth.signOut()
                    _sessionExpired.value = true
                } else {
                    _error.value = e.message ?: "Failed to load employers"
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

        val list = empSnap.documents.mapNotNull { doc ->
            val emp = doc.toObject(Employee::class.java) ?: return@mapNotNull null
            val uid = doc.id
            val empJobs = jobsByEmployer[uid] ?: emptyList()
            emp.copy(
                totalJobsCreated          = empJobs.size.toLong(),
                activeJobs                = empJobs.count { it.getString("status") == "active" }.toLong(),
                totalApplicationsReceived = empJobs.sumOf { it.getLong("totalApplications") ?: 0L }
            )
        }
        _employers.value = list
        // Derive next ID from the highest existing RSR-XXX number so deletions don't reuse IDs
        val maxNum = list.mapNotNull { emp ->
            emp.employeeId.removePrefix("RSR-").toIntOrNull()
        }.maxOrNull() ?: 0
        _nextEmployerId.value = "RSR-${(maxNum + 1).toString().padStart(3, '0')}"
        AppLogger.firebase("AdminEmployers: snapshot → ${list.size} employers  nextId=${_nextEmployerId.value}")
        _isLoading.value = false
    }

    /**
     * Creates a new employee account using the Firebase Auth REST API so the
     * current admin session is NOT interrupted (unlike createUserWithEmailAndPassword
     * on the client SDK which signs in as the new user).
     * Then writes the employees/{uid} and users/{uid} docs directly via Firestore.
     */
    /** Builds the internal Firebase Auth email from a phone number. Never shown in UI. */
    private fun emailFromPhone(phone: String): String = "91${phone.trim()}@rsrjobs.in"

    fun createEmployer(
        name: String,
        phone: String,
        tempPassword: String
    ) {
        if (name.isBlank())                         { _error.value = "Enter employer name"; return }
        if (phone.isBlank())                        { _error.value = "Enter mobile number"; return }
        if (phone.length < 10)                      { _error.value = "Enter a valid 10-digit mobile number"; return }
        if (tempPassword.length < 8)                { _error.value = "Password must be at least 8 characters"; return }
        if (!tempPassword.any { it.isDigit() })     { _error.value = "Password must contain at least one number"; return }

        _isCreating.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val adminUid   = auth.currentUser?.uid ?: throw Exception("Not authenticated")
                val now        = System.currentTimeMillis()
                val employeeId = _nextEmployerId.value
                // Email is auto-generated from phone — never shown in the UI
                val email      = emailFromPhone(phone)

                AppLogger.firebase("AdminEmployers: createEmployer → REST signUp  phone=$phone  employerId=$employeeId")
                // 1. Create Firebase Auth user via REST API (does NOT sign out admin)
                val uid = createAuthUserViaRestApi(email, tempPassword.trim(), name.trim())

                // 2. Write full role/profile doc to users collection
                db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(uid)
                    .set(mapOf(
                        "role"       to "employer",
                        "name"       to name.trim(),
                        "email"      to email.trim().lowercase(),
                        "phone"      to phone.trim(),
                        "employeeId" to employeeId,
                        "createdAt"  to now,
                        "createdBy"  to adminUid
                    )).await()

                // 3. Write employee profile doc
                db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION).document(uid)
                    .set(mapOf(
                        "id"                        to uid,
                        "name"                      to name.trim(),
                        "email"                     to email.trim().lowercase(),
                        "phone"                     to phone.trim(),
                        "employeeId"                to employeeId,
                        "status"                    to "active",
                        "createdAt"                 to now,
                        "createdBy"                 to adminUid,
                        "totalJobsCreated"          to 0L,
                        "activeJobs"                to 0L,
                        "totalApplicationsReceived" to 0L,
                    )).await()

                AppLogger.firebase("AdminEmployers: createEmployer → Firestore docs written  uid=$uid")
                // Real-time listener will auto-update the list; no manual load() needed
                _createSuccess.emit(Unit)
            } catch (e: Exception) {
                AppLogger.error("AdminEmployers", "createEmployer failed: ${e.message}", e)
                _error.value = e.message ?: "Failed to create employer account"
            } finally {
                _isCreating.value = false
            }
        }
    }

    /**
     * Calls the Firebase Auth REST API signUp endpoint to create a new user
     * without signing in as that user (unlike the client SDK).
     * Returns the new user's UID.
     */
    private suspend fun createAuthUserViaRestApi(
        email: String,
        password: String,
        displayName: String
    ): String = withContext(Dispatchers.IO) {
        val url = URL("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=${Constants.FIREBASE_WEB_API_KEY}")
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
            put("displayName", displayName)
            put("returnSecureToken", true)
        }.toString()

        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.outputStream.use { it.write(body.toByteArray()) }

            val responseCode = conn.responseCode
            val responseBody = if (responseCode == 200) {
                conn.inputStream.bufferedReader().readText()
            } else {
                conn.errorStream.bufferedReader().readText()
            }

            val json = JSONObject(responseBody)
            if (responseCode != 200) {
                val errorMsg = json.optJSONObject("error")?.optString("message") ?: "Auth creation failed"
                val friendly = when {
                    "EMAIL_EXISTS" in errorMsg        -> "An employer with this mobile number already exists."
                    "INVALID_EMAIL" in errorMsg       -> "Invalid mobile number. Please check and try again."
                    "WEAK_PASSWORD" in errorMsg       -> "Password is too weak (min 6 characters)."
                    "TOO_MANY_ATTEMPTS" in errorMsg   -> "Too many attempts. Try again later."
                    else                              -> errorMsg
                }
                throw Exception(friendly)
            }

            json.getString("localId")
        } finally {
            conn.disconnect()
        }
    }

    fun toggleStatus(employer: Employee) {
        val id = employer.id ?: return
        val newStatus = if (employer.status == "active") "inactive" else "active"
        AppLogger.firebase("AdminEmployers: toggleStatus uid=$id  ${employer.status} → $newStatus")
        viewModelScope.launch {
            try {
                db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION)
                    .document(id).update("status", newStatus).await()
                // Optimistic update; listener will confirm
                _employers.value = _employers.value.map { e ->
                    if (e.id == id) e.copy(status = newStatus) else e
                }
                AppLogger.firebase("AdminEmployers: toggleStatus success uid=$id  newStatus=$newStatus")
            } catch (e: Exception) {
                AppLogger.error("AdminEmployers", "toggleStatus failed uid=$id: ${e.message}", e)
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
                // Optimistic update; listener will confirm
                _employers.value = _employers.value.map { e ->
                    if (e.id == uid) e.copy(name = name.trim(), phone = phone.trim()) else e
                }
                _editSuccess.emit(Unit)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update employer"
            } finally {
                _isEditing.value = false
            }
        }
    }

    /**
     * Deletes the employer's Firestore docs and disables their role so they
     * cannot access the app. Firebase Auth account is left in place (Spark plan
     * does not allow server-side Auth deletion; the disabled role prevents access).
     */
    fun deleteEmployer(employer: Employee) {
        val id = employer.id ?: return
        AppLogger.firebase("AdminEmployers: deleteEmployer uid=$id  name=${employer.name}")
        _isDeleting.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val batch = db.batch()
                // Remove employee profile
                batch.delete(db.collection(Constants.FIRESTORE_EMPLOYEES_COLLECTION).document(id))
                // Disable role — SplashViewModel's else-branch signs them out on next login
                batch.update(db.collection(Constants.FIRESTORE_USERS_COLLECTION).document(id), "role", "disabled")
                batch.commit().await()

                // Optimistic update; listener will confirm removal
                _employers.value = _employers.value.filter { it.id != id }
                AppLogger.firebase("AdminEmployers: deleteEmployer success  uid=$id")
                _deleteSuccess.emit(employer.name)
            } catch (e: Exception) {
                AppLogger.error("AdminEmployers", "deleteEmployer failed uid=$id: ${e.message}", e)
                _error.value = e.message ?: "Failed to delete employer"
            } finally {
                _isDeleting.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    // ── View Jobs (per-employer job list for bottom sheet) ───────────────────

    private val _employerJobs = MutableStateFlow<List<EmployerJobItem>>(emptyList())
    val employerJobs: StateFlow<List<EmployerJobItem>> = _employerJobs.asStateFlow()

    private val _isLoadingJobs = MutableStateFlow(false)
    val isLoadingJobs: StateFlow<Boolean> = _isLoadingJobs.asStateFlow()

    fun loadJobsForEmployer(uid: String) {
        _isLoadingJobs.value = true
        _employerJobs.value = emptyList()
        viewModelScope.launch {
            try {
                val snap = db.collection(Constants.FIRESTORE_JOBS_COLLECTION)
                    .whereEqualTo("createdByEmployeeId", uid)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(20)
                    .get().await()
                _employerJobs.value = snap.documents.map { doc ->
                    EmployerJobItem(
                        id                = doc.id,
                        title             = doc.getString("jobTitle") ?: doc.getString("jobType") ?: "Job Opening",
                        location          = doc.getString("location") ?: "",
                        status            = doc.getString("status") ?: "active",
                        totalApplications = doc.getLong("totalApplications") ?: 0L,
                        createdAt         = doc.getLong("createdAt") ?: 0L
                    )
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoadingJobs.value = false
            }
        }
    }
}

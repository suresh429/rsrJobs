package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Stored in Firestore at users/{uid}.
 * Establishes the role of every Firebase Auth user.
 * Role is set server-side: admin creates employers via Cloud Function,
 * jobseekers self-register and the client sets role="jobseeker".
 */
data class UserProfile(
    @DocumentId var id: String? = null,   // Firebase Auth UID
    var role: String = "jobseeker",       // admin | employer | jobseeker
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var createdAt: Long = 0L
)

object UserRole {
    const val ADMIN     = "admin"
    const val EMPLOYER  = "employer"
    const val JOBSEEKER = "jobseeker"

    // Legacy role strings — present in older Firestore documents.
    // Read-side code must accept these; new writes always use the constants above.
    const val EMPLOYEE  = "employee"   // legacy — maps to EMPLOYER
    const val CANDIDATE = "candidate"  // legacy — maps to JOBSEEKER

    /** Normalise any stored role string to the current canonical value. */
    fun normalise(raw: String?): String? = when (raw) {
        ADMIN, EMPLOYER, JOBSEEKER -> raw
        EMPLOYEE                   -> EMPLOYER
        CANDIDATE                  -> JOBSEEKER
        else                       -> null
    }

    fun isEmployer(raw: String?)  = raw == EMPLOYER || raw == EMPLOYEE
    fun isJobSeeker(raw: String?) = raw == JOBSEEKER || raw == CANDIDATE
}

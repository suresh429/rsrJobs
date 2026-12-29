package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Enhanced job model — superset of [Upload].
 * Legacy [Upload]-only Firestore documents deserialize correctly because all
 * new fields are nullable/defaulted. The [Upload] model is kept for the existing
 * paginated card lists; this model is used for full detail views and new postings.
 */
data class Job(
    @DocumentId var id: String? = null,

    // ── Legacy / shared fields (kept identical to Upload) ─────────────────
    var jobType: String? = null,         // display title / category
    var location: String? = null,
    var description: String? = null,
    var url: String? = null,             // Firebase Storage image URL
    var count: Long = 0L,                // view count
    var createdAt: Long = 0L,
    var currentDate: String? = null,     // display-formatted date string

    // ── Enhanced fields ───────────────────────────────────────────────────
    var jobTitle: String? = null,
    var jobCategory: String? = null,
    var companyName: String? = null,
    var employmentType: String? = null,  // Full Time | Part Time | Contract | Internship
    var salary: String? = null,         // free-form LPA string e.g. "3 LPA", "10–15 LPA"
    var salaryMin: Long? = null,
    var salaryMax: Long? = null,
    var qualification: String? = null,
    var experience: String? = null,
    var skills: List<String> = emptyList(),
    var vacancies: Int = 1,
    var interviewDate: Long? = null,     // epoch millis (Asia/Kolkata)
    var interviewTime: String? = null,   // "10:30 AM"
    var interviewAddress: String? = null,
    var applicationDeadline: Long? = null,
    var status: String = "active",       // active | inactive | expired
    var updatedAt: Long = 0L,

    // ── Ownership ─────────────────────────────────────────────────────────
    var createdByEmployeeId: String? = null,
    var createdByEmployeeName: String? = null,

    // ── Denormalized counters (updated by Cloud Functions / batch writes) ─
    var totalApplications: Long = 0L,
    var pendingApplications: Long = 0L,
    var interviewScheduled: Long = 0L,
    var interviewCompleted: Long = 0L,
    var rejectedApplications: Long = 0L
) {
    /** Resolved display title: prefers jobTitle over the legacy jobType field. */
    fun displayTitle(): String = jobTitle?.takeIf { it.isNotBlank() }
        ?: jobType?.takeIf { it.isNotBlank() }
        ?: "Job Opening"

    fun isActive(): Boolean = status == "active"

    fun isExpired(): Boolean {
        val deadline = applicationDeadline ?: return false
        return System.currentTimeMillis() > deadline
    }

    fun salaryDisplay(): String? {
        // Prefer the new free-form salary string
        salary?.takeIf { it.isNotBlank() }?.let { return it }
        // Legacy fallback for old Firestore docs that stored salaryMin/salaryMax
        val min = salaryMin ?: return null
        val max = salaryMax
        return if (max != null && max > 0) "₹${min.toFormattedAmount()}–₹${max.toFormattedAmount()}/month"
        else "₹${min.toFormattedAmount()}/month"
    }
}

private fun Long.toFormattedAmount(): String =
    if (this >= 100_000) "${"%.1f".format(this / 100_000.0)}L"
    else if (this >= 1_000) "${this / 1_000}K"
    else this.toString()

val JOB_CATEGORIES = listOf(
    "Security Guard",
    "Corporate Security Guard",
    "Security Supervisor",
    "Security Officer",
    "Control Room Operator",
    "CCTV Monitoring Operator",
    "Operations Manager",
    "Industrial Security",
    "Facility Security",
    "Fire & Safety Officer"
)

val EMPLOYMENT_TYPES = listOf("Full Time", "Part Time", "Contract", "Internship")

val APPLICATION_STATUSES = listOf(
    "applied",
    "under_review",
    "interview_scheduled",
    "interview_completed",
    "selected",
    "rejected"
)

fun String.toStatusLabel(): String = when (this) {
    "applied"              -> "Applied"
    "under_review"         -> "Under Review"
    "interview_scheduled"  -> "Interview Scheduled"
    "interview_completed"  -> "Interview Completed"
    "selected"             -> "Selected"
    "rejected"             -> "Rejected"
    else                   -> this.replaceFirstChar(Char::uppercaseChar)
}

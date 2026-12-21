package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

/**
 * A candidate's application to a job posting.
 * Composite uniqueness: candidateId + jobId (enforced at write time).
 */
data class Application(
    @DocumentId var id: String? = null,

    // ── References ────────────────────────────────────────────────────────
    var candidateId: String = "",
    var jobId: String = "",
    var jobTitle: String = "",
    var companyName: String = "",
    var ownerEmployeeId: String = "",     // employee who owns the job

    // ── Candidate resume information ──────────────────────────────────────
    var name: String = "",
    var age: String = "",
    var gender: String = "",             // Male | Female
    var qualification: String = "",
    var experience: String = "",
    var address: String = "",
    var phone: String = "",
    var whatsapp: String = "",
    var email: String = "",
    var otherDetails: String = "",

    // ── Status & timestamps ───────────────────────────────────────────────
    var status: String = "applied",
    // applied | under_review | interview_scheduled | interview_completed | selected | rejected
    var appliedAt: Long = 0L,
    var updatedAt: Long = 0L,

    // ── Denormalized interview details (kept in sync with interviews/{id}) ─
    var interviewDate: Long? = null,
    var interviewTime: String? = null,
    var interviewVenue: String? = null,
    var interviewAddress: String? = null
)

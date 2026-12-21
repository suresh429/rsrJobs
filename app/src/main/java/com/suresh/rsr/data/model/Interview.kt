package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Interview record created when an employee schedules an interview
 * for a candidate application.
 */
data class Interview(
    @DocumentId var id: String? = null,
    var applicationId: String = "",
    var jobId: String = "",
    var candidateId: String = "",
    var employeeId: String = "",
    var candidateName: String = "",
    var jobTitle: String = "",
    var interviewDate: Long = 0L,         // epoch millis (Asia/Kolkata)
    var interviewTime: String = "",       // "10:30 AM"
    var venue: String = "",
    var address: String = "",
    var status: String = "scheduled",     // scheduled | completed | cancelled
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)

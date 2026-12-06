package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

data class UserLeads(
    @DocumentId
    var id: String? = null,
    var date: String? = null,
    var jobType: String? = null,
    var description: String? = null,
    var image: String? = null,
    var name: String? = null,
    var email: String? = null,
    var phone: String? = null,
    var reviewMsg: String? = null,
    var createdAt: Long = 0L
)

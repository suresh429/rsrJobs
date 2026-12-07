package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

data class Upload(
    @DocumentId
    var id: String? = null,
    var currentDate: String? = null,
    var jobType: String? = null,
    var location: String? = null,
    var description: String? = null,
    var url: String? = null,
    var count: Long = 0L,
    var createdAt: Long = 0L
)

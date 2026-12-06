package com.suresh.rsr.data.model

import com.google.firebase.firestore.DocumentId

data class ServiceEnquiry(
    @DocumentId var id: String? = null,
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var subject: String = "",
    var message: String = "",
    var createdAt: Long = 0L
)

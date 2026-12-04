package com.suresh.rsr.data.model

import com.google.firebase.database.Exclude
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Upload(
    var id: String? = null,
    var currentDate: String? = null,
    var jobType: String? = null,
    var description: String? = null,
    var url: String? = null,
    var count: String? = null
) {
    @get:Exclude
    @set:Exclude
    var mKey: String? = null
}

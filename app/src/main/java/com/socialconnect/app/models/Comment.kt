package com.socialconnect.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Comment(
    var commentId: String = "",
    var postId: String = "",
    var userId: String = "",
    var username: String = "",
    var userProfileImage: String = "",
    var text: String = "",
    var timestamp: Long = System.currentTimeMillis()
) : Parcelable {
    constructor() : this("", "", "", "", "", "", System.currentTimeMillis())
}
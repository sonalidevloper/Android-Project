package com.socialconnect.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    var postId: String = "",
    var userId: String = "",
    var username: String = "",
    var userProfileImage: String = "",
    var content: String = "",
    var imageUrl: String = "",
    var likes: Int = 0,
    var comments: Int = 0,
    var timestamp: Long = System.currentTimeMillis(),
    var likedBy: List<String> = emptyList()
) : Parcelable {
    constructor() : this("", "", "", "", "", "", 0, 0, System.currentTimeMillis(), emptyList())
}
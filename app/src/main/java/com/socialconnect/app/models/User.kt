package com.socialconnect.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    var userId: String = "",
    var username: String = "",
    var email: String = "",
    var fullName: String = "",
    var bio: String = "",
    var profileImageUrl: String = "",
    var coverImageUrl: String = "",
    var followers: Int = 0,
    var following: Int = 0,
    var posts: Int = 0,
    var createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    // No-argument constructor for Firebase
    constructor() : this("", "", "", "", "", "", "", 0, 0, 0, System.currentTimeMillis())
}
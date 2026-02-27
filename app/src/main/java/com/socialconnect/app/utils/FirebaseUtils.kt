package com.socialconnect.app.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUtils {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    object Collections {
        const val USERS = "users"
        const val POSTS = "posts"
        const val COMMENTS = "comments"
        const val FOLLOWERS = "followers"
        const val FOLLOWING = "following"
    }

    // Default avatar URLs (using free avatar APIs)
    object DefaultImages {
        fun getRandomAvatar(seed: String): String {
            return "https://api.dicebear.com/7.x/avataaars/svg?seed=$seed"
        }

        fun getRandomCover(): String {
            return "https://picsum.photos/800/300"
        }

        const val PLACEHOLDER_PROFILE = "https://api.dicebear.com/7.x/avataaars/svg?seed=default"
        const val PLACEHOLDER_COVER = "https://picsum.photos/800/300"
    }
}
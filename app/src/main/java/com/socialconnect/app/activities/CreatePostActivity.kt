package com.socialconnect.app.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FieldValue
import com.socialconnect.app.databinding.ActivityCreatePostBinding
import com.socialconnect.app.models.Post
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class CreatePostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreatePostBinding
    private var currentUser: User? = null
    private var imageUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadCurrentUser()
        setupClickListeners()
    }

    private fun loadCurrentUser() {
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                currentUser = document.toObject(User::class.java)
            }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAddImageUrl.setOnClickListener {
            val url = binding.etImageUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                imageUrl = url
                binding.tvImagePreview.show()
                binding.tvImagePreview.text = "Image URL added ✓"
                showToast("Image URL added!")
            }
        }

        binding.btnPost.setOnClickListener {
            createPost()
        }
    }

    private fun createPost() {
        val content = binding.etPostContent.text.toString().trim()
        val imageUrlInput = binding.etImageUrl.text.toString().trim()

        if (content.isEmpty()) {
            showToast("Please add some content")
            return
        }

        val user = currentUser ?: run {
            showToast("User data not loaded")
            return
        }

        binding.progressBar.show()
        binding.btnPost.isEnabled = false

        val finalImageUrl = if (imageUrlInput.isNotEmpty()) imageUrlInput else ""

        createPostInFirestore(content, finalImageUrl, user)
    }

    private fun createPostInFirestore(content: String, imageUrl: String, user: User) {
        val postId = FirebaseUtils.firestore.collection(FirebaseUtils.Collections.POSTS).document().id

        val post = Post(
            postId = postId,
            userId = user.userId,
            username = user.username,
            userProfileImage = user.profileImageUrl,
            content = content,
            imageUrl = imageUrl,
            timestamp = System.currentTimeMillis()
        )

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.POSTS)
            .document(postId)
            .set(post)
            .addOnSuccessListener {
                updateUserPostCount()
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.btnPost.isEnabled = true
                showToast("Failed to create post: ${e.message}")
            }
    }

    private fun updateUserPostCount() {
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .update("posts", FieldValue.increment(1))
            .addOnSuccessListener {
                binding.progressBar.hide()
                showToast("Post created successfully!")
                finish()
            }
            .addOnFailureListener {
                binding.progressBar.hide()
                showToast("Post created!")
                finish()
            }
    }
}
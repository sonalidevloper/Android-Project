package com.socialconnect.app.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.socialconnect.app.adapters.CommentsAdapter
import com.socialconnect.app.databinding.ActivityCommentsBinding
import com.socialconnect.app.models.Comment
import com.socialconnect.app.models.Post
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.hideKeyboard
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class CommentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCommentsBinding
    private lateinit var commentsAdapter: CommentsAdapter
    private val comments = mutableListOf<Comment>()
    private var post: Post? = null
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        post = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("post", Post::class.java)
        } else {
            intent.getParcelableExtra("post")
        }

        loadCurrentUser()
        setupRecyclerView()
        setupClickListeners()
        loadComments()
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

    private fun setupRecyclerView() {
        commentsAdapter = CommentsAdapter(comments)
        binding.recyclerViewComments.apply {
            layoutManager = LinearLayoutManager(this@CommentsActivity)
            adapter = commentsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSend.setOnClickListener {
            postComment()
        }
    }

    private fun loadComments() {
        val postId = post?.postId ?: return

        binding.progressBar.show()

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.COMMENTS)
            .whereEqualTo("postId", postId)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { documents ->
                comments.clear()
                for (document in documents) {
                    val comment = document.toObject(Comment::class.java)
                    comments.add(comment)
                }
                commentsAdapter.notifyDataSetChanged()
                binding.progressBar.hide()

                if (comments.isEmpty()) {
                    binding.tvEmptyComments.show()
                } else {
                    binding.tvEmptyComments.hide()
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                showToast("Failed to load comments: ${e.message}")
            }
    }

    private fun postComment() {
        val text = binding.etComment.text.toString().trim()

        if (text.isEmpty()) {
            showToast("Please enter a comment")
            return
        }

        val user = currentUser ?: run {
            showToast("User data not loaded")
            return
        }

        val postId = post?.postId ?: return
        val commentId = FirebaseUtils.firestore.collection(FirebaseUtils.Collections.COMMENTS).document().id

        val comment = Comment(
            commentId = commentId,
            postId = postId,
            userId = user.userId,
            username = user.username,
            userProfileImage = user.profileImageUrl,
            text = text,
            timestamp = System.currentTimeMillis()
        )

        binding.btnSend.isEnabled = false

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.COMMENTS)
            .document(commentId)
            .set(comment)
            .addOnSuccessListener {
                updatePostCommentCount()
            }
            .addOnFailureListener { e ->
                binding.btnSend.isEnabled = true
                showToast("Failed to post comment: ${e.message}")
            }
    }

    private fun updatePostCommentCount() {
        val postId = post?.postId ?: return

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.POSTS)
            .document(postId)
            .update("comments", FieldValue.increment(1))
            .addOnSuccessListener {
                binding.etComment.text?.clear()
                binding.btnSend.isEnabled = true
                hideKeyboard()
                loadComments()
            }
            .addOnFailureListener {
                binding.btnSend.isEnabled = true
            }
    }
}
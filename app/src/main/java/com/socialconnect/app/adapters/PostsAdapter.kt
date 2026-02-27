package com.socialconnect.app.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FieldValue
import com.socialconnect.app.R
import com.socialconnect.app.activities.CommentsActivity
import com.socialconnect.app.databinding.ItemPostBinding
import com.socialconnect.app.models.Post
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.loadImage
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.toTimeAgo

class PostsAdapter(private val posts: List<Post>) :
    RecyclerView.Adapter<PostsAdapter.PostViewHolder>() {

    inner class PostViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.apply {
                tvUsername.text = post.username
                tvContent.text = post.content
                tvTimestamp.text = post.timestamp.toTimeAgo()
                tvLikes.text = "${post.likes} likes"
                tvComments.text = "${post.comments} comments"

                ivProfileImage.loadImage(post.userProfileImage)

                if (post.imageUrl.isNotEmpty()) {
                    ivPostImage.show()
                    ivPostImage.loadImage(post.imageUrl, R.drawable.ic_image_placeholder)
                } else {
                    ivPostImage.hide()
                }

                val currentUserId = FirebaseUtils.getCurrentUserId()
                val isLiked = currentUserId?.let { post.likedBy.contains(it) } ?: false

                btnLike.setImageResource(
                    if (isLiked) R.drawable.ic_heart_filled
                    else R.drawable.ic_heart_outline
                )

                btnLike.setOnClickListener {
                    toggleLike(post, isLiked)
                }

                btnComment.setOnClickListener {
                    val intent = Intent(itemView.context, CommentsActivity::class.java)
                    intent.putExtra("post", post)
                    itemView.context.startActivity(intent)
                }
            }
        }

        private fun toggleLike(post: Post, isCurrentlyLiked: Boolean) {
            val currentUserId = FirebaseUtils.getCurrentUserId() ?: return

            val postRef = FirebaseUtils.firestore
                .collection(FirebaseUtils.Collections.POSTS)
                .document(post.postId)

            if (isCurrentlyLiked) {
                postRef.update(
                    mapOf(
                        "likes" to FieldValue.increment(-1),
                        "likedBy" to FieldValue.arrayRemove(currentUserId)
                    )
                )
                post.likes--
                post.likedBy = post.likedBy.filter { it != currentUserId }
            } else {
                postRef.update(
                    mapOf(
                        "likes" to FieldValue.increment(1),
                        "likedBy" to FieldValue.arrayUnion(currentUserId)
                    )
                )
                post.likes++
                post.likedBy = post.likedBy + currentUserId
            }

            notifyItemChanged(bindingAdapterPosition)

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount() = posts.size
}
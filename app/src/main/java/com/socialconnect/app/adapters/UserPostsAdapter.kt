package com.socialconnect.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.socialconnect.app.R
import com.socialconnect.app.databinding.ItemUserPostBinding
import com.socialconnect.app.models.Post
import com.socialconnect.app.utils.loadImage

class UserPostsAdapter(private val posts: List<Post>) :
    RecyclerView.Adapter<UserPostsAdapter.PostViewHolder>() {

    inner class PostViewHolder(private val binding: ItemUserPostBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            if (post.imageUrl.isNotEmpty()) {
                binding.ivPostImage.loadImage(post.imageUrl, R.drawable.ic_image_placeholder)
            } else {
                binding.ivPostImage.setImageResource(R.drawable.ic_image_placeholder)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemUserPostBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount() = posts.size
}
package com.socialconnect.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.google.firebase.firestore.Query
import com.socialconnect.app.activities.EditProfileActivity
import com.socialconnect.app.activities.LoginActivity
import com.socialconnect.app.adapters.UserPostsAdapter
import com.socialconnect.app.databinding.FragmentProfileBinding
import com.socialconnect.app.models.Post
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.loadImage
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var postsAdapter: UserPostsAdapter
    private val posts = mutableListOf<Post>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        loadUserProfile()
        loadUserPosts()
    }

    private fun setupRecyclerView() {
        postsAdapter = UserPostsAdapter(posts)
        binding.recyclerViewUserPosts.apply {
            layoutManager = GridLayoutManager(requireContext(), 3)
            adapter = postsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            FirebaseUtils.auth.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finishAffinity()
        }
    }

    private fun loadUserProfile() {
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                user?.let { updateUI(it) }
            }
            .addOnFailureListener { e ->
                requireContext().showToast("Failed to load profile: ${e.message}")
            }
    }

    private fun updateUI(user: User) {
        binding.apply {
            tvUsername.text = "@${user.username}"
            tvFullName.text = user.fullName
            tvBio.text = if (user.bio.isNotEmpty()) user.bio else "No bio yet"
            tvPostsCount.text = user.posts.toString()
            tvFollowersCount.text = user.followers.toString()
            tvFollowingCount.text = user.following.toString()

            ivProfileImage.loadImage(user.profileImageUrl)
            ivCoverImage.loadImage(user.coverImageUrl)
        }
    }

    private fun loadUserPosts() {
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        binding.progressBar.show()

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.POSTS)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                posts.clear()
                for (document in documents) {
                    val post = document.toObject(Post::class.java)
                    posts.add(post)
                }
                postsAdapter.notifyDataSetChanged()
                binding.progressBar.hide()

                if (posts.isEmpty()) {
                    binding.tvEmptyPosts.show()
                } else {
                    binding.tvEmptyPosts.hide()
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                requireContext().showToast("Failed to load posts: ${e.message}")
            }
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
        loadUserPosts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
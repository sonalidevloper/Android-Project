package com.socialconnect.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.Query
import com.socialconnect.app.adapters.PostsAdapter
import com.socialconnect.app.databinding.FragmentHomeBinding
import com.socialconnect.app.models.Post
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var postsAdapter: PostsAdapter
    private val posts = mutableListOf<Post>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSwipeRefresh()
        loadPosts()
    }

    private fun setupRecyclerView() {
        postsAdapter = PostsAdapter(posts)
        binding.recyclerViewPosts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = postsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadPosts()
        }
    }

    private fun loadPosts() {
        binding.progressBar.show()

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.POSTS)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { documents ->
                posts.clear()
                for (document in documents) {
                    val post = document.toObject(Post::class.java)
                    posts.add(post)
                }
                postsAdapter.notifyDataSetChanged()
                binding.progressBar.hide()
                binding.swipeRefresh.isRefreshing = false

                if (posts.isEmpty()) {
                    binding.tvEmptyState.show()
                } else {
                    binding.tvEmptyState.hide()
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.swipeRefresh.isRefreshing = false
                requireContext().showToast("Failed to load posts: ${e.message}")
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.socialconnect.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialconnect.app.adapters.UsersAdapter
import com.socialconnect.app.databinding.FragmentSearchBinding
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.show

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var usersAdapter: UsersAdapter
    private val users = mutableListOf<User>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchView()
        loadAllUsers()
    }

    private fun setupRecyclerView() {
        usersAdapter = UsersAdapter(users)
        binding.recyclerViewUsers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = usersAdapter
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterUsers(newText ?: "")
                return true
            }
        })
    }

    private fun filterUsers(query: String) {
        val filteredList = if (query.isEmpty()) {
            users
        } else {
            users.filter { user ->
                user.username.contains(query, ignoreCase = true) ||
                        user.fullName.contains(query, ignoreCase = true)
            }
        }
        usersAdapter.updateList(filteredList)
    }

    private fun loadAllUsers() {
        binding.progressBar.show()
        val currentUserId = FirebaseUtils.getCurrentUserId()

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .get()
            .addOnSuccessListener { documents ->
                users.clear()
                for (document in documents) {
                    val user = document.toObject(User::class.java)
                    if (user.userId != currentUserId) {
                        users.add(user)
                    }
                }
                usersAdapter.notifyDataSetChanged()
                binding.progressBar.hide()

                if (users.isEmpty()) {
                    binding.tvEmptyState.show()
                } else {
                    binding.tvEmptyState.hide()
                }
            }
            .addOnFailureListener {
                binding.progressBar.hide()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.socialconnect.app.activities

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.SetOptions
import com.socialconnect.app.databinding.ActivityEditProfileBinding
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.loadImage
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        binding.progressBar.show()

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                currentUser = document.toObject(User::class.java)
                currentUser?.let { user ->
                    binding.etFullName.setText(user.fullName)
                    binding.etUsername.setText(user.username)
                    binding.etBio.setText(user.bio)

                    val profileUrl = if (user.profileImageUrl.isEmpty()) {
                        FirebaseUtils.DefaultImages.getRandomAvatar(user.username)
                    } else {
                        user.profileImageUrl
                    }

                    val coverUrl = if (user.coverImageUrl.isEmpty()) {
                        FirebaseUtils.DefaultImages.getRandomCover()
                    } else {
                        user.coverImageUrl
                    }

                    binding.ivProfileImage.loadImage(profileUrl)
                    binding.ivCoverImage.loadImage(coverUrl)
                }
                binding.progressBar.hide()
            }
            .addOnFailureListener {
                binding.progressBar.hide()
                showToast("Failed to load profile")
            }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.ivProfileImage.setOnClickListener {
            showImageUrlDialog(true)
        }

        binding.ivCoverImage.setOnClickListener {
            showImageUrlDialog(false)
        }

        binding.btnSave.setOnClickListener {
            saveProfile()
        }

        binding.btnRandomAvatar.setOnClickListener {
            val randomAvatar = FirebaseUtils.DefaultImages.getRandomAvatar(System.currentTimeMillis().toString())
            binding.ivProfileImage.loadImage(randomAvatar)
            currentUser?.profileImageUrl = randomAvatar
            showToast("Random avatar selected!")
        }
    }

    private fun showImageUrlDialog(isProfile: Boolean) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (isProfile) "Profile Image URL" else "Cover Image URL")

        val input = android.widget.EditText(this)
        input.hint = "Enter image URL or leave empty for default"
        builder.setView(input)

        builder.setPositiveButton("OK") { dialog, _ ->
            val url = input.text.toString().trim()
            if (url.isNotEmpty()) {
                if (isProfile) {
                    binding.ivProfileImage.loadImage(url)
                    currentUser?.profileImageUrl = url
                } else {
                    binding.ivCoverImage.loadImage(url)
                    currentUser?.coverImageUrl = url
                }
                showToast("Image URL added!")
            } else {
                if (isProfile) {
                    val defaultUrl = FirebaseUtils.DefaultImages.getRandomAvatar(currentUser?.username ?: "default")
                    binding.ivProfileImage.loadImage(defaultUrl)
                    currentUser?.profileImageUrl = defaultUrl
                } else {
                    val defaultUrl = FirebaseUtils.DefaultImages.getRandomCover()
                    binding.ivCoverImage.loadImage(defaultUrl)
                    currentUser?.coverImageUrl = defaultUrl
                }
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.setNeutralButton("Use Default") { dialog, _ ->
            if (isProfile) {
                val defaultUrl = FirebaseUtils.DefaultImages.getRandomAvatar(currentUser?.username ?: "default")
                binding.ivProfileImage.loadImage(defaultUrl)
                currentUser?.profileImageUrl = defaultUrl
            } else {
                val defaultUrl = FirebaseUtils.DefaultImages.getRandomCover()
                binding.ivCoverImage.loadImage(defaultUrl)
                currentUser?.coverImageUrl = defaultUrl
            }
            showToast("Default image set!")
            dialog.dismiss()
        }

        builder.show()
    }

    private fun saveProfile() {
        val fullName = binding.etFullName.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val bio = binding.etBio.text.toString().trim()

        when {
            fullName.isEmpty() -> {
                binding.tilFullName.error = "Full name is required"
                binding.etFullName.requestFocus()
                return
            }
            fullName.length < 3 -> {
                binding.tilFullName.error = "Name must be at least 3 characters"
                binding.etFullName.requestFocus()
                return
            }
            username.isEmpty() -> {
                binding.tilUsername.error = "Username is required"
                binding.etUsername.requestFocus()
                return
            }
            username.length < 3 -> {
                binding.tilUsername.error = "Username must be at least 3 characters"
                binding.etUsername.requestFocus()
                return
            }
            !username.matches(Regex("^[a-zA-Z0-9_]+$")) -> {
                binding.tilUsername.error = "Username can only contain letters, numbers and underscore"
                binding.etUsername.requestFocus()
                return
            }
        }

        binding.tilFullName.error = null
        binding.tilUsername.error = null

        binding.progressBar.show()
        binding.btnSave.isEnabled = false

        val user = currentUser ?: return
        val userId = FirebaseUtils.getCurrentUserId() ?: return

        val updates = hashMapOf<String, Any>(
            "fullName" to fullName,
            "username" to username,
            "bio" to bio,
            "profileImageUrl" to (user.profileImageUrl.ifEmpty {
                FirebaseUtils.DefaultImages.getRandomAvatar(username)
            }),
            "coverImageUrl" to (user.coverImageUrl.ifEmpty {
                FirebaseUtils.DefaultImages.getRandomCover()
            })
        )

        updateUserInFirestore(userId, updates)
    }

    private fun updateUserInFirestore(userId: String, updates: Map<String, Any>) {
        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .set(updates, SetOptions.merge())
            .addOnSuccessListener {
                binding.progressBar.hide()
                showToast("Profile updated successfully!")
                finish()
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.btnSave.isEnabled = true
                showToast("Failed to update profile: ${e.message}")
            }
    }
}
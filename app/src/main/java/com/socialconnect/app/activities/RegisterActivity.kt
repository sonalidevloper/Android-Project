package com.socialconnect.app.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.SetOptions
import com.socialconnect.app.databinding.ActivityRegisterBinding
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            validateAndRegister()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateAndRegister() {
        val fullName = binding.etFullName.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        when {
            fullName.isEmpty() -> {
                binding.etFullName.error = "Full name is required"
                binding.etFullName.requestFocus()
                return
            }
            username.isEmpty() -> {
                binding.etUsername.error = "Username is required"
                binding.etUsername.requestFocus()
                return
            }
            username.length < 3 -> {
                binding.etUsername.error = "Username must be at least 3 characters"
                binding.etUsername.requestFocus()
                return
            }
            email.isEmpty() -> {
                binding.etEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.etEmail.error = "Enter valid email"
                binding.etEmail.requestFocus()
                return
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                return
            }
            password.length < 6 -> {
                binding.etPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                return
            }
            password != confirmPassword -> {
                binding.etConfirmPassword.error = "Passwords do not match"
                binding.etConfirmPassword.requestFocus()
                return
            }
        }

        registerUser(fullName, username, email, password)
    }

    private fun registerUser(fullName: String, username: String, email: String, password: String) {
        binding.progressBar.show()
        binding.btnRegister.isEnabled = false

        FirebaseUtils.auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = task.result?.user?.uid ?: return@addOnCompleteListener
                    createUserInFirestore(userId, fullName, username, email)
                } else {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    showToast("Registration failed: ${task.exception?.message}")
                }
            }
    }

    private fun createUserInFirestore(userId: String, fullName: String, username: String, email: String) {
        val user = User(
            userId = userId,
            fullName = fullName,
            username = username,
            email = email,
            profileImageUrl = FirebaseUtils.DefaultImages.getRandomAvatar(username),
            coverImageUrl = FirebaseUtils.DefaultImages.getRandomCover()
        )

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .set(user, SetOptions.merge())
            .addOnSuccessListener {
                binding.progressBar.hide()
                showToast("Registration successful!")
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.btnRegister.isEnabled = true
                showToast("Failed to save user data: ${e.message}")
            }
    }
}
package com.socialconnect.app.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.SetOptions
import com.socialconnect.app.databinding.ActivityAuthenticationBinding
import com.socialconnect.app.models.User
import com.socialconnect.app.utils.FirebaseUtils
import com.socialconnect.app.utils.hide
import com.socialconnect.app.utils.show
import com.socialconnect.app.utils.showToast

class AuthenticationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthenticationBinding
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthenticationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        updateUIForMode()
    }

    private fun setupClickListeners() {
        binding.btnAuth.setOnClickListener {
            if (isLoginMode) {
                validateAndLogin()
            } else {
                validateAndRegister()
            }
        }

        binding.tvSwitchMode.setOnClickListener {
            isLoginMode = !isLoginMode
            updateUIForMode()
        }

        binding.btnGoogleAuth.setOnClickListener {
            showToast("Google Sign-In coming soon!")
        }
    }

    private fun updateUIForMode() {
        if (isLoginMode) {
            // Login Mode
            binding.tvTitle.text = "Welcome Back!"
            binding.tvSubtitle.text = "Login to continue your journey"
            binding.tilFullName.hide()
            binding.tilUsername.hide()
            binding.tilConfirmPassword.hide()
            binding.btnAuth.text = "Login"
            binding.tvSwitchMode.text = "Don't have an account? Sign Up"
        } else {
            // Register Mode
            binding.tvTitle.text = "Create Account"
            binding.tvSubtitle.text = "Join our community today"
            binding.tilFullName.show()
            binding.tilUsername.show()
            binding.tilConfirmPassword.show()
            binding.btnAuth.text = "Sign Up"
            binding.tvSwitchMode.text = "Already have an account? Login"
        }

        // Clear all fields when switching modes
        binding.etFullName.text?.clear()
        binding.etUsername.text?.clear()
        binding.etEmail.text?.clear()
        binding.etPassword.text?.clear()
        binding.etConfirmPassword.text?.clear()
    }

    private fun validateAndLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        when {
            email.isEmpty() -> {
                binding.tilEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = "Enter valid email"
                binding.etEmail.requestFocus()
                return
            }
            password.isEmpty() -> {
                binding.tilPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                return
            }
            password.length < 6 -> {
                binding.tilPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                return
            }
        }

        // Clear errors
        binding.tilEmail.error = null
        binding.tilPassword.error = null

        loginUser(email, password)
    }

    private fun validateAndRegister() {
        val fullName = binding.etFullName.text.toString().trim()
        val username = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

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
            email.isEmpty() -> {
                binding.tilEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = "Enter valid email"
                binding.etEmail.requestFocus()
                return
            }
            password.isEmpty() -> {
                binding.tilPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                return
            }
            password.length < 6 -> {
                binding.tilPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                return
            }
            confirmPassword.isEmpty() -> {
                binding.tilConfirmPassword.error = "Please confirm password"
                binding.etConfirmPassword.requestFocus()
                return
            }
            password != confirmPassword -> {
                binding.tilConfirmPassword.error = "Passwords do not match"
                binding.etConfirmPassword.requestFocus()
                return
            }
        }

        // Clear all errors
        binding.tilFullName.error = null
        binding.tilUsername.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        registerUser(fullName, username, email, password)
    }

    private fun loginUser(email: String, password: String) {
        binding.progressBar.show()
        binding.btnAuth.isEnabled = false
        binding.authContainer.alpha = 0.5f

        FirebaseUtils.auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                binding.progressBar.hide()
                binding.btnAuth.isEnabled = true
                binding.authContainer.alpha = 1f

                if (task.isSuccessful) {
                    showToast("Welcome back!")
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("password") == true ->
                            "Incorrect password. Please try again."
                        task.exception?.message?.contains("user") == true ->
                            "No account found with this email."
                        task.exception?.message?.contains("network") == true ->
                            "Network error. Check your connection."
                        else -> "Login failed: ${task.exception?.message}"
                    }
                    showToast(errorMessage)
                }
            }
    }

    private fun registerUser(fullName: String, username: String, email: String, password: String) {
        binding.progressBar.show()
        binding.btnAuth.isEnabled = false
        binding.authContainer.alpha = 0.5f

        // First check if username already exists
        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    binding.progressBar.hide()
                    binding.btnAuth.isEnabled = true
                    binding.authContainer.alpha = 1f
                    binding.tilUsername.error = "Username already taken"
                    showToast("This username is already taken")
                    return@addOnSuccessListener
                }

                // Username is available, proceed with registration
                createFirebaseUser(fullName, username, email, password)
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.btnAuth.isEnabled = true
                binding.authContainer.alpha = 1f
                showToast("Error checking username: ${e.message}")
            }
    }

    private fun createFirebaseUser(fullName: String, username: String, email: String, password: String) {
        FirebaseUtils.auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = task.result?.user?.uid ?: return@addOnCompleteListener
                    createUserInFirestore(userId, fullName, username, email)
                } else {
                    binding.progressBar.hide()
                    binding.btnAuth.isEnabled = true
                    binding.authContainer.alpha = 1f

                    val errorMessage = when {
                        task.exception?.message?.contains("email") == true ->
                            "This email is already registered."
                        task.exception?.message?.contains("network") == true ->
                            "Network error. Check your connection."
                        else -> "Registration failed: ${task.exception?.message}"
                    }
                    showToast(errorMessage)
                }
            }
    }

    private fun createUserInFirestore(userId: String, fullName: String, username: String, email: String) {
        val user = User(
            userId = userId,
            fullName = fullName,
            username = username,
            email = email,
            bio = "Hey there! I'm using SocialConnect 👋",
            profileImageUrl = FirebaseUtils.DefaultImages.getRandomAvatar(username),
            coverImageUrl = FirebaseUtils.DefaultImages.getRandomCover(),
            createdAt = System.currentTimeMillis()
        )

        FirebaseUtils.firestore.collection(FirebaseUtils.Collections.USERS)
            .document(userId)
            .set(user, SetOptions.merge())
            .addOnSuccessListener {
                binding.progressBar.hide()
                showToast("Account created successfully! 🎉")
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                binding.btnAuth.isEnabled = true
                binding.authContainer.alpha = 1f
                showToast("Failed to save user data: ${e.message}")
            }
    }
}
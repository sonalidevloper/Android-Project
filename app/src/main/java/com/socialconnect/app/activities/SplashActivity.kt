package com.socialconnect.app.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.socialconnect.app.R
import com.socialconnect.app.utils.FirebaseUtils

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            checkUserStatus()
        }, 2000)
    }

    private fun checkUserStatus() {
        val sharedPrefs = getSharedPreferences("SocialConnectPrefs", MODE_PRIVATE)
        val isFirstTime = sharedPrefs.getBoolean("isFirstTime", true)
        val currentUser = FirebaseUtils.auth.currentUser

        val intent = when {
            isFirstTime -> {
                // First time user - show welcome screen
                sharedPrefs.edit().putBoolean("isFirstTime", false).apply()
                Intent(this, WelcomeActivity::class.java)
            }
            currentUser != null -> {
                // User already logged in
                Intent(this, MainActivity::class.java)
            }
            else -> {
                // User not logged in
                Intent(this, AuthenticationActivity::class.java)
            }
        }

        startActivity(intent)
        finish()
    }
}
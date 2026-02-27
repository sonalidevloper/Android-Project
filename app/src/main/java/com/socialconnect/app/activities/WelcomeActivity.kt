package com.socialconnect.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.socialconnect.app.adapters.WelcomeViewPagerAdapter
import com.socialconnect.app.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        setupViewPager()
    }

    private fun setupClickListeners() {
        binding.btnGetStarted.setOnClickListener {
            startActivity(Intent(this, AuthenticationActivity::class.java))
            finish()
        }

        binding.btnSkip.setOnClickListener {
            startActivity(Intent(this, AuthenticationActivity::class.java))
            finish()
        }
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = WelcomeViewPagerAdapter(this)
        binding.dotsIndicator.attachTo(binding.viewPager)
    }
}
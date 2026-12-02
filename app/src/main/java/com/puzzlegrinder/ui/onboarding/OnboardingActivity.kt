package com.puzzlegrinder.ui.onboarding

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.puzzlegrinder.MainActivity
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.databinding.ActivityOnboardingBinding
import kotlinx.coroutines.launch

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repo = (application as PuzzleGrinderApp).repository

        // If already set up, skip onboarding
        lifecycleScope.launch {
            val profile = repo.getProfileOnce()
            if (profile != null && profile.displayName != "Player") {
                startMain()
                return@launch
            }
        }

        binding.btnConfirmName.setOnClickListener {
            val name = binding.etDisplayName.text.toString().trim()
            if (name.length < 2) {
                Toast.makeText(this, "Name must be at least 2 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                repo.setDisplayName(name)
                startMain()
            }
        }
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}

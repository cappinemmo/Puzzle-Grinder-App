package com.puzzlegrinder.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.puzzlegrinder.MainActivity
import com.puzzlegrinder.databinding.ActivitySplashBinding
import com.puzzlegrinder.engine.ThemeManager

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyThemeStyle(this)
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartGrinding.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish() // remove from back stack so back button doesn't return here
        }
    }
}
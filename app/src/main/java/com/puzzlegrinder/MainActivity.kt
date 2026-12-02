package com.puzzlegrinder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.puzzlegrinder.databinding.ActivityMainBinding
import com.puzzlegrinder.engine.ThemeManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyThemeStyle(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    fun applyTheme(themeKey: String) {
        ThemeManager.setTheme(this, themeKey)
    }

    // ← ADD THIS
    fun switchToTab(tabId: Int) {
        binding.bottomNav.selectedItemId = tabId
    }
}
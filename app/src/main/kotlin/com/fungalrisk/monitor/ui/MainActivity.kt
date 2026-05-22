package com.fungalrisk.monitor.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.ActivityMainBinding
import com.fungalrisk.monitor.util.ConfigManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun applySavedTheme() {
        val mode = ConfigManager.getThemeMode(this)
        if (mode == ConfigManager.THEME_GLASS) {
            setTheme(R.style.Theme_FungalRiskMonitor_Glass)
        } else {
            val appCompatMode = when (mode) {
                ConfigManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ConfigManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(appCompatMode)
        }
    }
}

package com.fungalrisk.monitor.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.ActivitySplashBinding
import com.fungalrisk.monitor.util.ConfigManager

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply saved theme before onCreate
        applySavedTheme()
        
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            // Start background service
            startService(Intent(this, com.fungalrisk.monitor.service.FirebaseRealtimeListenerService::class.java))

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2000) // 2 second splash delay
    }

    private fun applySavedTheme() {
        val mode = ConfigManager.getThemeMode(this)
        if (mode == ConfigManager.THEME_GLASS) {
            setTheme(R.style.Theme_FungalRiskMonitor_Glass)
        } else {
            val nightMode = when (mode) {
                ConfigManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ConfigManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }
}

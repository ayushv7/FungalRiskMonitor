package com.fungalrisk.monitor.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.fungalrisk.monitor.data.repository.SensorRepository
import com.fungalrisk.monitor.databinding.ActivitySettingsBinding
import com.fungalrisk.monitor.network.RetrofitClient
import com.fungalrisk.monitor.util.ConfigManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"

        loadCurrentSettings()
        setupListeners()
    }

    private fun loadCurrentSettings() {
        val currentKey = ConfigManager.getGroqApiKey(this)
        if (!currentKey.isNullOrEmpty()) {
            binding.etApiKey.setText(currentKey)
        }

        when (ConfigManager.getThemeMode(this)) {
            ConfigManager.THEME_LIGHT -> binding.rbThemeLight.isChecked = true
            ConfigManager.THEME_DARK -> binding.rbThemeDark.isChecked = true
            ConfigManager.THEME_GLASS -> binding.rbThemeGlass.isChecked = true
            else -> binding.rbThemeSystem.isChecked = true
        }
    }

    private fun setupListeners() {
        binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                binding.rbThemeLight.id -> ConfigManager.THEME_LIGHT
                binding.rbThemeDark.id -> ConfigManager.THEME_DARK
                binding.rbThemeGlass.id -> ConfigManager.THEME_GLASS
                else -> ConfigManager.THEME_SYSTEM
            }
            ConfigManager.saveThemeMode(this, mode)
            applyTheme(mode)
        }

        binding.btnSave.setOnClickListener {
            val apiKey = binding.etApiKey.text.toString().trim()
            if (apiKey.isNotEmpty()) {
                ConfigManager.saveGroqApiKey(this, apiKey)
                
                SensorRepository.getInstance(
                    this,
                    RetrofitClient.getGroqApiService(),
                    apiKey
                ).updateApiKey(apiKey)
                
                Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please enter an API key", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnClear.setOnClickListener {
            ConfigManager.clearGroqApiKey(this)
            binding.etApiKey.setText("")
            
            SensorRepository.getInstance(
                this,
                RetrofitClient.getGroqApiService(),
                null
            ).updateApiKey(null)
            
            Toast.makeText(this, "Settings cleared", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyTheme(mode: Int) {
        if (mode == ConfigManager.THEME_GLASS) {
            setTheme(com.fungalrisk.monitor.R.style.Theme_FungalRiskMonitor_Glass)
            recreate()
            return
        }
        val appCompatMode = when (mode) {
            ConfigManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ConfigManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(appCompatMode)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

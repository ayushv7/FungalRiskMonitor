package com.fungalrisk.monitor.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.FragmentSettingsBinding
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel
import com.fungalrisk.monitor.util.ConfigManager

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        binding.etApiKey.setText(ConfigManager.getGroqApiKey(requireContext()))
        
        when (ConfigManager.getThemeMode(requireContext())) {
            ConfigManager.THEME_LIGHT -> binding.rbLight.isChecked = true
            ConfigManager.THEME_DARK -> binding.rbDark.isChecked = true
            ConfigManager.THEME_GLASS -> binding.rbGlass.isChecked = true
            else -> binding.rbSystem.isChecked = true
        }
    }

    private fun setupListeners() {
        binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                binding.rbLight.id -> ConfigManager.THEME_LIGHT
                binding.rbDark.id -> ConfigManager.THEME_DARK
                binding.rbGlass.id -> ConfigManager.THEME_GLASS
                else -> ConfigManager.THEME_SYSTEM
            }
            ConfigManager.saveThemeMode(requireContext(), mode)
            applyTheme(mode)
        }

        binding.btnSaveApiKey.setOnClickListener {
            val key = binding.etApiKey.text.toString().trim()
            ConfigManager.saveGroqApiKey(requireContext(), key)
            // viewModel.updateApiKey(key) // If added to VM
            Toast.makeText(context, "Settings Saved", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyTheme(mode: Int) {
        if (mode == ConfigManager.THEME_GLASS) {
            requireActivity().setTheme(R.style.Theme_FungalRiskMonitor_Glass)
            requireActivity().recreate()
            return
        }
        val appCompatMode = when (mode) {
            ConfigManager.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ConfigManager.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(appCompatMode)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

package com.fungalrisk.monitor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fungalrisk.monitor.data.model.*
import com.fungalrisk.monitor.data.repository.SensorRepository
import com.fungalrisk.monitor.network.RetrofitClient
import com.fungalrisk.monitor.util.ConfigManager
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SensorRepository = SensorRepository.getInstance(
        application,
        RetrofitClient.getGroqApiService(),
        ConfigManager.getGroqApiKey(application)
    )

    private val _recentReadings = MutableLiveData<List<SensorReading>>(emptyList())
    val recentReadings: LiveData<List<SensorReading>> = _recentReadings

    private val _currentReading = MutableLiveData<SensorReading?>()
    val currentReading: LiveData<SensorReading?> = _currentReading

    private val _riskAnalysis = MutableLiveData<RiskAnalysis?>()
    val riskAnalysis: LiveData<RiskAnalysis?> = _riskAnalysis

    private val _riskScore = MutableLiveData<Int>(0)
    val riskScore: LiveData<Int> = _riskScore

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _chatMessages = MutableLiveData<List<ChatMessage>>(emptyList())
    val chatMessages: LiveData<List<ChatMessage>> = _chatMessages

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        repository.initializeFirebaseAuth()
        repository.startListeningToReadings()
        observeReadings()
        observeAnalysis()
        refreshRecentReadings()
    }

    private fun observeReadings() {
        viewModelScope.launch {
            repository.readings.collect { reading ->
                _currentReading.value = reading
                calculateRiskScore(reading)
                refreshRecentReadings()
            }
        }
    }

    private fun observeAnalysis() {
        viewModelScope.launch {
            repository.analysisResult.collect { analysis ->
                _riskAnalysis.value = analysis
            }
        }
    }

    private fun calculateRiskScore(reading: SensorReading) {
        val hScore = (reading.humidity.coerceIn(0, 100) / 100.0) * 50
        val vScore = (reading.voc.coerceIn(0, 500) / 500.0) * 30
        val tScore = (reading.temperature.coerceIn(0, 40) / 40.0) * 20
        _riskScore.value = (hScore + vScore + tScore).toInt().coerceIn(0, 100)
    }

    fun refreshRecentReadings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Fetch up to the full history size for the analytics and history views
                val readings = repository.getRecentReadings(700)
                _recentReadings.value = readings
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendMessage(text: String) {
        val current = _chatMessages.value.orEmpty().toMutableList()
        current.add(ChatMessage(text, true))
        _chatMessages.value = current
        
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.askAi(text, _recentReadings.value.orEmpty())
            val updated = _chatMessages.value.orEmpty().toMutableList()
            updated.add(ChatMessage(response, false))
            _chatMessages.value = updated
            _isLoading.value = false
        }
    }

    fun clearError() { _errorMessage.value = null }

    fun updateApiKey(key: String) {
        repository.updateApiKey(key)
    }
}

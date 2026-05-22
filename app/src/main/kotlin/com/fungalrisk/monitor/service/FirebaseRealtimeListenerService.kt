package com.fungalrisk.monitor.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.data.repository.SensorRepository
import com.fungalrisk.monitor.network.RetrofitClient
import com.fungalrisk.monitor.util.ConfigManager
import com.fungalrisk.monitor.util.NotificationHelper
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

class FirebaseRealtimeListenerService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var repository: SensorRepository

    companion object {
        private const val ONGOING_NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("Service", "Firebase listener service started")
        
        NotificationHelper.createNotificationChannel(applicationContext)
        startForegroundService()

        repository = SensorRepository.getInstance(
            applicationContext,
            RetrofitClient.getGroqApiService(),
            ConfigManager.getGroqApiKey(applicationContext)
        )
        
        repository.initializeFirebaseAuth()
        repository.startListeningToReadings()
        
        observeReadings()
    }

    private fun startForegroundService() {
        val notification = NotificationCompat.Builder(this, NotificationHelper.getChannelId())
            .setContentTitle("Fungal Risk Monitor")
            .setContentText("Monitoring silo conditions in real-time...")
            .setSmallIcon(R.drawable.ic_home)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()

        startForeground(ONGOING_NOTIFICATION_ID, notification)
    }

    private fun observeReadings() {
        serviceScope.launch {
            repository.readings.collectLatest { reading ->
                Log.d("Service", "New reading received: VOC=${reading.voc}")
                repository.analyzeReadingForRisk(reading)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}

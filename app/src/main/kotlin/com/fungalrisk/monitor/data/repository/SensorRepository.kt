package com.fungalrisk.monitor.data.repository

import android.content.Context
import android.util.Log
import com.fungalrisk.monitor.data.model.*
import com.fungalrisk.monitor.network.GroqApiService
import com.fungalrisk.monitor.util.NotificationHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SensorRepository private constructor(
    private val context: Context,
    private val groqApiService: GroqApiService,
    private var groqApiKey: String?
) {
    companion object {
        private const val MAX_HISTORY_SIZE = 700

        @Volatile
        private var INSTANCE: SensorRepository? = null

        fun getInstance(context: Context, groqApiService: GroqApiService, groqApiKey: String?): SensorRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = SensorRepository(context, groqApiService, groqApiKey)
                INSTANCE = instance
                instance
            }
        }
    }

    fun updateApiKey(newKey: String?) {
        this.groqApiKey = newKey
    }

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val firebaseDb = FirebaseDatabase.getInstance()
    private val sensorDataRef = firebaseDb.getReference("sensorData")
    
    private val _readingsFlow = MutableSharedFlow<SensorReading>(replay = 1)
    val readings: Flow<SensorReading> = _readingsFlow
    
    private val _analysisFlow = MutableSharedFlow<RiskAnalysis>(replay = 1)
    val analysisResult: Flow<RiskAnalysis> = _analysisFlow

    fun initializeFirebaseAuth() {
        if (firebaseAuth.currentUser == null) {
            firebaseAuth.signInAnonymously().addOnFailureListener { e ->
                Log.e("Firebase", "Auth failed: ${e.message}")
            }
        }
    }

    fun startListeningToReadings() {
        sensorDataRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // 1. Maintain history by actual timestamp
                maintainHistoryByTimestamp(snapshot)

                // 2. Find the TRULY latest reading based on timestamp
                val latestReading = snapshot.children
                    .mapNotNull { child ->
                        child.getValue(SensorReading::class.java)?.apply {
                            readingId = child.key ?: ""
                        }
                    }
                    .maxByOrNull { it.timestamp }

                latestReading?.let {
                    Log.d("SensorRepository", "Latest reading updated: ID=${it.readingId}, Time=${it.timestamp}")
                    _readingsFlow.tryEmit(it)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SensorRepository", "Firebase error: ${error.message}")
            }
        })
    }

    private fun maintainHistoryByTimestamp(snapshot: DataSnapshot) {
        if (snapshot.childrenCount > MAX_HISTORY_SIZE) {
            // Get all readings and sort by timestamp to find the actual oldest
            val allReadings = snapshot.children.mapNotNull { child ->
                val reading = child.getValue(SensorReading::class.java)
                if (child.key != null && reading != null) {
                    child.key!! to reading.timestamp
                } else null
            }.sortedBy { it.second } // Oldest timestamp first

            val toDeleteCount = (snapshot.childrenCount - MAX_HISTORY_SIZE).toInt()
            
            for (i in 0 until toDeleteCount) {
                val keyToDelete = allReadings[i].first
                sensorDataRef.child(keyToDelete).removeValue()
                    .addOnSuccessListener { Log.d("SensorRepository", "Deleted oldest reading: $keyToDelete") }
            }
        }
    }

    suspend fun analyzeReadingForRisk(reading: SensorReading): RiskAnalysis? {
        if (!shouldAnalyzeReading(reading)) return null
        
        return try {
            val prompt = buildPrompt(reading)
            val request = GroqRequest(
                messages = listOf(
                    GroqMessage(role = "system", content = "You are an expert agricultural AI assistant specializing in grain silo management and fungal risk. When the user asks about grain conditions, health, or risks, provide a detailed breakdown of the potential PROBLEMS and actionable, step-by-step SOLUTIONS. Support multiple languages; always respond in the language the user uses. Keep explanations simple but technically sound for farmers. Recent silo data:\n(Current analyzed data provided in prompt)"),
                    GroqMessage(role = "user", content = prompt)
                )
            )

            val apiKey = groqApiKey ?: return null
            val response = groqApiService.analyzeRisk("Bearer $apiKey", request)
            parseRiskAnalysis(reading, response)?.also { _analysisFlow.tryEmit(it) }
        } catch (e: Exception) {
            Log.e("SensorRepository", "API Error: ${e.message}")
            null
        }
    }

    suspend fun askAi(question: String, contextData: List<SensorReading>): String {
        return try {
            val dataSummary = contextData.take(10).joinToString("\n") { 
                "Time: ${it.timestamp}, VOC: ${it.voc}, Hum: ${it.humidity}, Temp: ${it.temperature}" 
            }
            
            val request = GroqRequest(
                messages = listOf(
                    GroqMessage(role = "system", content = "You are an expert agricultural AI assistant specializing in grain silo management and fungal risk. When the user asks about grain conditions, health, or risks, provide a detailed breakdown of the potential PROBLEMS and actionable, step-by-step SOLUTIONS. Support multiple languages; always respond in the language the user uses. Keep explanations simple but technically sound for farmers. Recent silo data:\n$dataSummary"),
                    GroqMessage(role = "user", content = question)
                )
            )

            val apiKey = groqApiKey ?: return "API Key not set"
            val response = groqApiService.analyzeRisk("Bearer $apiKey", request)
            response.choices?.firstOrNull()?.message?.content ?: "No response from AI"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    private fun shouldAnalyzeReading(reading: SensorReading): Boolean = reading.voc > 250 || reading.humidity > 75

    private fun buildPrompt(reading: SensorReading): String = """
        Analyze fungal risk: VOC ${reading.voc}ppb, Hum ${reading.humidity}%, Temp ${reading.temperature}C.
        Respond EXACTLY:
        RISK_LEVEL: [LOW/MEDIUM/HIGH/CRITICAL]
        EXPLANATION: [Short]
        RECOMMENDATION: [Short]
    """.trimIndent()

    private fun parseRiskAnalysis(reading: SensorReading, response: GroqResponse): RiskAnalysis? {
        val text = response.choices?.firstOrNull()?.message?.content ?: return null
        return try {
            val lines = text.split("\n")
            RiskAnalysis(
                readingId = reading.readingId,
                timestamp = reading.timestamp,
                riskLevel = lines.find { it.contains("RISK_LEVEL") }?.substringAfter(":")?.trim() ?: "LOW",
                explanation = lines.find { it.contains("EXPLANATION") }?.substringAfter(":")?.trim() ?: "",
                recommendation = lines.find { it.contains("RECOMMENDATION") }?.substringAfter(":")?.trim() ?: "",
                isProcessed = true
            ).also { showNotification(it) }
        } catch (e: Exception) { null }
    }

    private fun showNotification(analysis: RiskAnalysis) {
        NotificationHelper.showRiskNotification(context, "Risk Alert: ${analysis.riskLevel}", analysis.riskLevel, analysis.recommendation)
    }

    suspend fun getRecentReadings(limit: Int = MAX_HISTORY_SIZE): List<SensorReading> = suspendCancellableCoroutine { cont ->
        sensorDataRef.orderByChild("timestamp").limitToLast(limit).get()
            .addOnSuccessListener { snap ->
                val list = snap.children.mapNotNull { 
                    it.getValue(SensorReading::class.java)?.apply { readingId = it.key ?: "" } 
                }.sortedByDescending { it.timestamp } // Explicitly sort by timestamp descending
                cont.resume(list)
            }
            .addOnFailureListener { cont.resumeWithException(it) }
    }
}

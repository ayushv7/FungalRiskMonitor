package com.fungalrisk.monitor.data.model

import com.google.gson.annotations.SerializedName

data class SensorReading(
    @SerializedName("readingId")
    var readingId: String = "",
    @SerializedName("voc")
    val voc: Int = 0,
    @SerializedName("humidity")
    val humidity: Int = 0,
    @SerializedName("temp")
    val temperature: Int = 0,
    @SerializedName("timestamp")
    val timestamp: Long = 0L
)

data class RiskAnalysis(
    val readingId: String = "",
    val timestamp: Long = 0L,
    val riskLevel: String = "", // LOW, MEDIUM, HIGH, CRITICAL
    val explanation: String = "",
    val recommendation: String = "",
    val isProcessed: Boolean = false
)

data class GroqRequest(
    val model: String = "llama-3.3-70b-versatile",
    val messages: List<GroqMessage>
)

data class GroqMessage(
    val role: String,
    val content: String
)

data class GroqResponse(
    val id: String?,
    val choices: List<GroqChoice>?
)

data class GroqChoice(
    val message: GroqMessage?
)

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class SensorStats(
    val min: Float,
    val max: Float,
    val avg: Float,
    val trend: String // "Increasing", "Decreasing", "Stable"
)

package com.fungalrisk.monitor.network

import com.fungalrisk.monitor.data.model.GroqRequest
import com.fungalrisk.monitor.data.model.GroqResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface GroqApiService {
    @POST("openai/v1/chat/completions")
    suspend fun analyzeRisk(
        @Header("Authorization") authHeader: String,
        @Body request: GroqRequest
    ): GroqResponse
}

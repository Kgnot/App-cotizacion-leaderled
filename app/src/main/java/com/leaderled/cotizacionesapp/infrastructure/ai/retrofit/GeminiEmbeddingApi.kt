package com.leaderled.cotizacionesapp.infrastructure.ai.retrofit

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiEmbeddingApi {
    @POST("v1beta/models/gemini-embedding-001:embedContent")
    suspend fun embed(
        @Query("key") apiKey: String,
        @Body request: EmbeddingRequest
    ): EmbeddingResponse
}
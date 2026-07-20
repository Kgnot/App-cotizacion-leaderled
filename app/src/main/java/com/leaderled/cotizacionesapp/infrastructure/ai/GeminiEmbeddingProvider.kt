package com.leaderled.cotizacionesapp.infrastructure.ai

import android.util.Log
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.EmbeddingContent
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.EmbeddingPart
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.EmbeddingRequest
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.GeminiEmbeddingApi
import kotlinx.coroutines.CancellationException


class GeminiEmbeddingProvider(
    private val api: GeminiEmbeddingApi,
    private val apiKey: String
) : EmbeddingProvider {

    override suspend fun embed(text: String): List<Double> {
        return try {
            val request = EmbeddingRequest(
                content = EmbeddingContent(
                    parts = listOf(EmbeddingPart(text = text))
                )
            )
            val response = api.embed(apiKey, request)
            response.embedding.values
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("GeminiEmbedding", "Error al generar embedding: ${e.message}")
            emptyList()
        }
    }
}
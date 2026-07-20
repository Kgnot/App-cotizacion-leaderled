package com.leaderled.cotizacionesapp.application.port.out

interface EmbeddingProvider {
    suspend fun embed(text: String): List<Double>
}
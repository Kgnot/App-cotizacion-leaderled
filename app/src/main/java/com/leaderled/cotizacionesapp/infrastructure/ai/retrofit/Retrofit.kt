package com.leaderled.cotizacionesapp.infrastructure.ai.retrofit


data class EmbeddingRequest(
    val model: String = "models/gemini-embedding-001",
    val content: EmbeddingContent
)
data class EmbeddingContent(
    val parts: List<EmbeddingPart>
)

data class EmbeddingPart(
    val text: String
)

data class EmbeddingResponse(
    val embedding: EmbeddingValues
)

data class EmbeddingValues(
    val values: List<Double>
)
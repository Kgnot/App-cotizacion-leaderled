package com.leaderled.cotizacionesapp.application.services

import kotlin.math.sqrt

object CosineSimilarity {
    fun calculate(a: List<Double>, b: List<Double>): Double {
        var dot = 0.0;
        var normA = 0.0;
        var normB = 0.0
        for (i in a.indices) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        if (normA == 0.0 || normB == 0.0) return 0.0
        return dot / (sqrt(normA) * sqrt(normB))
    }
}


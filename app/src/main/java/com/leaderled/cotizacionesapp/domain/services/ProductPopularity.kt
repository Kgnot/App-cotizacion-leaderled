package com.leaderled.cotizacionesapp.domain.services

import com.leaderled.cotizacionesapp.domain.model.Product

enum class PopularityTier(val label: String) {
    NEW("Nuevo"),
    UNDERRATED("Poco cotizado"),
    POPULAR("Popular"),
    HIGHLY("Muy popular"),
    STAR("Estrella")
}

data class ProductPopularity(
    val tier: PopularityTier,
    val timesQuoted: Int
)

fun Product.popularity(): ProductPopularity {
    val tier = when {
        timesQuoted <= 0 -> PopularityTier.NEW
        timesQuoted in 1..2 -> PopularityTier.UNDERRATED
        timesQuoted in 3..7 -> PopularityTier.POPULAR
        timesQuoted in 8..15 -> PopularityTier.HIGHLY
        else -> PopularityTier.STAR
    }
    return ProductPopularity(tier, timesQuoted)
}
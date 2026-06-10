package com.foodieai.app.domain.model

data class Recommendation(
    val id: String,
    val type: RecommendationType,
    val dish: Dish? = null,
    val restaurant: Restaurant? = null,
    val score: Double, // 0.0 to 1.0
    val reasoning: String,
    val contextFactors: List<ContextFactor>
)

enum class RecommendationType {
    PERSONALIZED,
    TRENDING,
    WEATHER_BASED,
    TIME_BASED,
    HEALTH_FOCUSED,
    BUDGET_FRIENDLY
}

data class ContextFactor(
    val factor: String,
    val weight: Double
)

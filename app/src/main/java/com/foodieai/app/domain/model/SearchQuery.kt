package com.foodieai.app.domain.model

data class SearchQuery(
    val rawQuery: String,
    val parsedIntent: SearchIntent
)

data class SearchIntent(
    val budget: Double? = null,
    val cuisine: String? = null,
    val spiceLevel: SpiceLevel? = null,
    val dietaryRequirement: DietaryInfo? = null,
    val maxDeliveryTime: Int? = null,
    val mealType: DishCategory? = null,
    val sortBy: SortOption = SortOption.RELEVANCE
)

enum class SortOption {
    RELEVANCE,
    RATING,
    DELIVERY_TIME,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    POPULARITY
}

package com.foodieai.app.data.dto

import com.google.gson.annotations.SerializedName

data class SmartSearchRequest(
    @SerializedName("query") val query: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class SmartSearchResponse(
    @SerializedName("parsed_intent") val parsedIntent: ParsedIntent,
    @SerializedName("restaurants") val restaurants: List<RestaurantDto>,
    @SerializedName("dishes") val dishes: List<DishDto>
)

data class ParsedIntent(
    @SerializedName("budget") val budget: Double?,
    @SerializedName("cuisine") val cuisine: String?,
    @SerializedName("spice_level") val spiceLevel: String?,
    @SerializedName("max_delivery_time") val maxDeliveryTime: Int?,
    @SerializedName("dietary_requirement") val dietaryRequirement: String?
)

data class RecommendationDto(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("dish") val dish: DishDto?,
    @SerializedName("restaurant") val restaurant: RestaurantDto?,
    @SerializedName("score") val score: Double,
    @SerializedName("reasoning") val reasoning: String,
    @SerializedName("context_factors") val contextFactors: List<ContextFactorDto>
)

data class ContextFactorDto(
    @SerializedName("factor") val factor: String,
    @SerializedName("weight") val weight: Double
)

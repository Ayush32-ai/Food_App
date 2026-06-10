package com.foodieai.app.data.dto

import com.foodieai.app.domain.model.*
import com.google.gson.annotations.SerializedName

data class RestaurantDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("cuisines") val cuisines: List<String>,
    @SerializedName("rating") val rating: Double,
    @SerializedName("delivery_time") val deliveryTime: Int,
    @SerializedName("delivery_fee") val deliveryFee: Double,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("address") val address: String,
    @SerializedName("is_open") val isOpen: Boolean,
    @SerializedName("crowd_level") val crowdLevel: String,
    @SerializedName("price_range") val priceRange: String,
    @SerializedName("distance_km") val distanceKm: Double,
    @SerializedName("total_reviews") val totalReviews: Int = 0
)

fun RestaurantDto.toDomain(): Restaurant {
    return Restaurant(
        id = id,
        name = name,
        imageUrl = imageUrl,
        cuisines = cuisines,
        rating = rating,
        deliveryTime = deliveryTime,
        deliveryFee = deliveryFee,
        location = Location(
            latitude = latitude,
            longitude = longitude,
            address = address,
            distanceKm = distanceKm
        ),
        isOpen = isOpen,
        crowdLevel = when (crowdLevel.uppercase()) {
            "QUIET" -> CrowdLevel.QUIET
            "MODERATE" -> CrowdLevel.MODERATE
            "BUSY" -> CrowdLevel.BUSY
            "VERY_CROWDED" -> CrowdLevel.VERY_CROWDED
            else -> CrowdLevel.MODERATE
        },
        priceRange = when (priceRange.uppercase()) {
            "BUDGET" -> PriceRange.BUDGET
            "MODERATE" -> PriceRange.MODERATE
            "EXPENSIVE" -> PriceRange.EXPENSIVE
            "PREMIUM" -> PriceRange.PREMIUM
            else -> PriceRange.MODERATE
        },
        overallRating = rating,
        totalReviews = totalReviews
    )
}

data class CrowdLevelDto(
    @SerializedName("restaurant_id") val restaurantId: String,
    @SerializedName("crowd_level") val crowdLevel: String,
    @SerializedName("noise_level") val noiseLevel: String,
    @SerializedName("wait_time_minutes") val waitTime: Int,
    @SerializedName("prediction_confidence") val confidence: Double
)

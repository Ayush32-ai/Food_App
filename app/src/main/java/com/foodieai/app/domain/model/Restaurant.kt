package com.foodieai.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Restaurant(
    val id: String,
    val name: String,
    val imageUrl: String,
    val cuisines: List<String>,
    val rating: Double,
    val deliveryTime: Int, // in minutes
    val deliveryFee: Double,
    val location: Location,
    val isOpen: Boolean,
    val crowdLevel: CrowdLevel,
    val priceRange: PriceRange,
    val dishes: List<Dish> = emptyList(),
    val overallRating: Double = 0.0,
    val totalReviews: Int = 0
) : Parcelable

@Parcelize
data class Location(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val distanceKm: Double
) : Parcelable

@Parcelize
enum class CrowdLevel : Parcelable {
    QUIET,
    MODERATE,
    BUSY,
    VERY_CROWDED
}

@Parcelize
enum class PriceRange : Parcelable {
    BUDGET,      // ₹ (under 250)
    MODERATE,    // ₹₹ (250-500)
    EXPENSIVE,   // ₹₹₹ (500-1000)
    PREMIUM      // ₹₹₹₹ (1000+)
}

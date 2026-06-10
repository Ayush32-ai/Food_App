package com.foodieai.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Review(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String? = null,
    val restaurantId: String,
    val dishId: String? = null, // null if restaurant review
    val dishName: String? = null,
    val rating: Double,
    val comment: String,
    val timestamp: Long,
    val images: List<String> = emptyList(),
    val helpfulCount: Int = 0,
    val sentimentScore: Double, // -1.0 to 1.0
    val isTrusted: Boolean = true, // fraud detection result
    val tags: List<String> = emptyList() // extracted from NLP
) : Parcelable

@Parcelize
data class DishRating(
    val dishId: String,
    val dishName: String,
    val averageRating: Double,
    val reviewCount: Int,
    val topReviews: List<Review>
) : Parcelable

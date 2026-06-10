package com.foodieai.app.data.dto

import com.foodieai.app.domain.model.Review
import com.google.gson.annotations.SerializedName

data class ReviewDto(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("user_name") val userName: String,
    @SerializedName("user_avatar") val userAvatar: String?,
    @SerializedName("restaurant_id") val restaurantId: String,
    @SerializedName("dish_id") val dishId: String?,
    @SerializedName("dish_name") val dishName: String?,
    @SerializedName("rating") val rating: Double,
    @SerializedName("comment") val comment: String,
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("images") val images: List<String>,
    @SerializedName("helpful_count") val helpfulCount: Int,
    @SerializedName("sentiment_score") val sentimentScore: Double,
    @SerializedName("is_trusted") val isTrusted: Boolean,
    @SerializedName("tags") val tags: List<String>
)

fun ReviewDto.toDomain() = Review(
    id = id,
    userId = userId,
    userName = userName,
    userAvatar = userAvatar,
    restaurantId = restaurantId,
    dishId = dishId,
    dishName = dishName,
    rating = rating,
    comment = comment,
    timestamp = timestamp,
    images = images,
    helpfulCount = helpfulCount,
    sentimentScore = sentimentScore,
    isTrusted = isTrusted,
    tags = tags
)

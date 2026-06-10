package com.foodieai.app.data.dto

import com.foodieai.app.domain.model.*
import com.google.gson.annotations.SerializedName

data class GroupOrderDto(
    @SerializedName("id") val id: String,
    @SerializedName("restaurant_id") val restaurantId: String,
    @SerializedName("restaurant_name") val restaurantName: String,
    @SerializedName("creator_id") val creatorId: String,
    @SerializedName("creator_name") val creatorName: String,
    @SerializedName("participants") val participants: List<ParticipantDto>,
    @SerializedName("items") val items: List<GroupOrderItemDto>,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: Long,
    @SerializedName("scheduled_delivery_time") val scheduledDeliveryTime: Long?,
    @SerializedName("total_amount") val totalAmount: Double,
    @SerializedName("shareable_link") val shareableLink: String
)

data class ParticipantDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("has_ordered") val hasOrdered: Boolean,
    @SerializedName("amount_owed") val amountOwed: Double
)

data class GroupOrderItemDto(
    @SerializedName("dish_id") val dishId: String,
    @SerializedName("dish_name") val dishName: String,
    @SerializedName("price") val price: Double,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("user_id") val userId: String,
    @SerializedName("user_name") val userName: String,
    @SerializedName("customizations") val customizations: String?
)

data class CreateGroupOrderRequest(
    @SerializedName("restaurant_id") val restaurantId: String,
    @SerializedName("creator_id") val creatorId: String
)

fun GroupOrderDto.toDomain() = GroupOrder(
    id = id,
    restaurantId = restaurantId,
    restaurantName = restaurantName,
    creatorId = creatorId,
    creatorName = creatorName,
    participants = participants.map { it.toDomain() },
    items = items.map { it.toDomain() },
    status = mapGroupOrderStatus(status),
    createdAt = createdAt,
    scheduledDeliveryTime = scheduledDeliveryTime,
    totalAmount = totalAmount,
    shareableLink = shareableLink
)

fun ParticipantDto.toDomain() = Participant(
    id = id,
    name = name,
    avatarUrl = avatarUrl,
    hasOrdered = hasOrdered,
    amountOwed = amountOwed
)

fun GroupOrderItemDto.toDomain() = GroupOrderItem(
    dishId = dishId,
    dishName = dishName,
    price = price,
    quantity = quantity,
    userId = userId,
    userName = userName,
    customizations = customizations
)

private fun mapGroupOrderStatus(status: String): GroupOrderStatus {
    return when (status.uppercase()) {
        "ACTIVE" -> GroupOrderStatus.ACTIVE
        "READY_TO_PLACE" -> GroupOrderStatus.READY_TO_PLACE
        "PLACED" -> GroupOrderStatus.PLACED
        "PREPARING" -> GroupOrderStatus.PREPARING
        "OUT_FOR_DELIVERY" -> GroupOrderStatus.OUT_FOR_DELIVERY
        "DELIVERED" -> GroupOrderStatus.DELIVERED
        "CANCELLED" -> GroupOrderStatus.CANCELLED
        else -> GroupOrderStatus.ACTIVE
    }
}

package com.foodieai.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class GroupOrder(
    val id: String,
    val restaurantId: String,
    val restaurantName: String,
    val creatorId: String,
    val creatorName: String,
    val participants: List<Participant>,
    val items: List<GroupOrderItem>,
    val status: GroupOrderStatus,
    val createdAt: Long,
    val scheduledDeliveryTime: Long? = null,
    val totalAmount: Double,
    val shareableLink: String
) : Parcelable

@Parcelize
data class Participant(
    val id: String,
    val name: String,
    val avatarUrl: String? = null,
    val hasOrdered: Boolean,
    val amountOwed: Double
) : Parcelable

@Parcelize
data class GroupOrderItem(
    val dishId: String,
    val dishName: String,
    val price: Double,
    val quantity: Int,
    val userId: String,
    val userName: String,
    val sharedWithUserIds: List<String> = emptyList(),
    val quantityAllocation: Map<String, Double> = emptyMap(), // Map of userId to quantity (changed to Double for half-splits)
    val customizations: String? = null
) : Parcelable

@Parcelize
enum class GroupOrderStatus : Parcelable {
    ACTIVE,
    READY_TO_PLACE,
    PLACED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}

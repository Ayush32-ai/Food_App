package com.foodieai.app.data.repository

import com.foodieai.app.data.api.FoodieApiService
import com.foodieai.app.data.mock.MockDataProvider
import com.foodieai.app.domain.model.GroupOrder
import com.foodieai.app.domain.model.GroupOrderItem
import com.foodieai.app.domain.model.Participant
import com.foodieai.app.util.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupOrderRepository @Inject constructor(
    private val apiService: FoodieApiService
) {
    private var currentMockOrder: GroupOrder? = null

    fun createGroupOrder(
        restaurantId: String,
        creatorId: String
    ): Flow<Result<GroupOrder>> = flow {
        emit(Result.Loading)
        try {
            delay(500)
            val restaurant = MockDataProvider.getMockRestaurants().find { it.id == restaurantId } 
                ?: MockDataProvider.getMockRestaurants().first()
            
            val newOrder = GroupOrder(
                id = UUID.randomUUID().toString(),
                restaurantId = restaurant.id,
                restaurantName = restaurant.name,
                creatorId = creatorId,
                creatorName = "ayush kumar",
                participants = listOf(
                    Participant(creatorId, "ayush kumar", null, true, 0.0)
                ),
                items = emptyList(),
                status = com.foodieai.app.domain.model.GroupOrderStatus.ACTIVE,
                createdAt = System.currentTimeMillis(),
                scheduledDeliveryTime = null,
                totalAmount = 0.0,
                shareableLink = "https://foodieai.com/group/mock"
            )
            currentMockOrder = newOrder
            emit(Result.Success(newOrder))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
    
    fun getGroupOrder(orderId: String): Flow<Result<GroupOrder>> = flow {
        emit(Result.Loading)
        try {
            delay(200)
            val order = currentMockOrder ?: MockDataProvider.getMockGroupOrder()
            emit(Result.Success(order))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
    
    fun addItemToGroupOrder(
        orderId: String,
        dishId: String,
        dishName: String,
        price: Double,
        quantity: Int,
        userId: String,
        userName: String
    ): Flow<Result<GroupOrder>> = flow {
        emit(Result.Loading)
        try {
            delay(300)
            val currentOrder = currentMockOrder ?: MockDataProvider.getMockGroupOrder()
            
            val existingItems = currentOrder.items.toMutableList()
            val existingIndex = existingItems.indexOfFirst { it.dishName == dishName && it.price == price }
            
            if (existingIndex != -1) {
                val item = existingItems[existingIndex]
                val newQty = item.quantity + quantity
                val newAllocation = item.quantityAllocation.toMutableMap()
                newAllocation[userId] = (newAllocation[userId] ?: 0.0) + quantity.toDouble()
                
                existingItems[existingIndex] = item.copy(
                    quantity = newQty,
                    quantityAllocation = newAllocation
                )
            } else {
                val newItem = GroupOrderItem(
                    dishId = dishId + "_" + UUID.randomUUID().toString().take(4),
                    dishName = dishName,
                    price = price,
                    quantity = quantity,
                    userId = userId,
                    userName = userName,
                    sharedWithUserIds = emptyList(),
                    quantityAllocation = mapOf(userId to quantity.toDouble()),
                    customizations = null
                )
                existingItems.add(newItem)
            }
            
            updateAndEmitOrder(currentOrder, existingItems).collect { emit(it) }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun allocateQuantity(dishUniqueId: String, allocation: Map<String, Double>): Flow<Result<GroupOrder>> = flow {
        emit(Result.Loading)
        try {
            delay(200)
            val currentOrder = currentMockOrder ?: return@flow
            
            val updatedItems = currentOrder.items.map { item ->
                if (item.dishId == dishUniqueId) {
                    item.copy(
                        quantityAllocation = allocation,
                        sharedWithUserIds = allocation.filter { it.value > 0 }.keys.toList()
                    )
                } else {
                    item
                }
            }
            
            updateAndEmitOrder(currentOrder, updatedItems).collect { emit(it) }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }

    private fun updateAndEmitOrder(currentOrder: GroupOrder, updatedItems: List<GroupOrderItem>): Flow<Result<GroupOrder>> = flow {
        val updatedParticipants = currentOrder.participants.map { participant ->
            var amountOwed = 0.0
            updatedItems.forEach { item ->
                val allocation = item.quantityAllocation
                val userQty = allocation[participant.id] ?: 0.0
                if (userQty > 0) {
                    amountOwed += item.price * userQty
                }
            }
            participant.copy(
                amountOwed = amountOwed,
                hasOrdered = updatedItems.any { (it.quantityAllocation[participant.id] ?: 0.0) > 0 }
            )
        }
        
        val updatedTotal = updatedItems.sumOf { it.price * it.quantity }
        
        val updatedOrder = currentOrder.copy(
            items = updatedItems,
            participants = updatedParticipants,
            totalAmount = updatedTotal
        )
        
        currentMockOrder = updatedOrder
        emit(Result.Success(updatedOrder))
    }

    fun addParticipant(name: String, phoneNumber: String): Flow<Result<GroupOrder>> = flow {
        emit(Result.Loading)
        try {
            delay(200)
            val order = currentMockOrder ?: return@flow
            val newParticipant = Participant(
                id = "user_$phoneNumber",
                name = name,
                avatarUrl = null,
                hasOrdered = false,
                amountOwed = 0.0
            )
            val updatedOrder = order.copy(
                participants = order.participants + newParticipant
            )
            currentMockOrder = updatedOrder
            emit(Result.Success(updatedOrder))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
}

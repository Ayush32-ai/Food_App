package com.foodieai.app.presentation.grouporder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodieai.app.data.repository.CartRepository
import com.foodieai.app.data.repository.GroupOrderRepository
import com.foodieai.app.data.repository.UserStatsRepository
import com.foodieai.app.domain.model.GroupOrder
import com.foodieai.app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupOrderViewModel @Inject constructor(
    private val groupOrderRepository: GroupOrderRepository,
    private val cartRepository: CartRepository,
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<GroupOrderUiState>(GroupOrderUiState.Initial)
    val uiState: StateFlow<GroupOrderUiState> = _uiState.asStateFlow()
    
    fun createGroupOrder(restaurantId: String, creatorId: String) {
        viewModelScope.launch {
            groupOrderRepository.createGroupOrder(restaurantId, creatorId)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> _uiState.value = GroupOrderUiState.Loading
                        is Result.Success -> {
                            val cartItems = cartRepository.cart.value.items
                            var currentOrder = result.data
                            
                            if (cartItems.isEmpty()) {
                                _uiState.value = GroupOrderUiState.Success(currentOrder)
                            } else {
                                for (item in cartItems) {
                                    groupOrderRepository.addItemToGroupOrder(
                                        orderId = currentOrder.id,
                                        dishId = item.dishId,
                                        dishName = item.dishName,
                                        price = item.price,
                                        quantity = item.quantity,
                                        userId = creatorId,
                                        userName = "ayush kumar"
                                    ).collect { addResult ->
                                        if (addResult is Result.Success) {
                                            currentOrder = addResult.data
                                        }
                                    }
                                }
                                _uiState.value = GroupOrderUiState.Success(currentOrder)
                            }
                        }
                        is Result.Error -> _uiState.value = GroupOrderUiState.Error(result.message)
                    }
                }
        }
    }

    fun simulateAddParticipant(name: String, phoneNumber: String) {
        viewModelScope.launch {
            groupOrderRepository.addParticipant(name, phoneNumber).collect { result ->
                if (result is Result.Success) {
                    _uiState.value = GroupOrderUiState.Success(result.data)
                }
            }
        }
    }

    fun allocateQuantityToParticipants(dishUniqueId: String, allocation: Map<String, Double>) {
        viewModelScope.launch {
            groupOrderRepository.allocateQuantity(dishUniqueId, allocation).collect { result ->
                if (result is Result.Success) {
                    _uiState.value = GroupOrderUiState.Success(result.data)
                }
            }
        }
    }
    
    fun addItemToOrder(
        orderId: String,
        dishId: String,
        dishName: String,
        price: Double,
        quantity: Int,
        userId: String,
        userName: String
    ) {
        viewModelScope.launch {
            groupOrderRepository.addItemToGroupOrder(
                orderId, dishId, dishName, price, quantity, userId, userName
            ).collect { result ->
                if (result is Result.Success) {
                    _uiState.value = GroupOrderUiState.Success(result.data)
                }
            }
        }
    }

    fun clearCart() {
        cartRepository.clearCart()
    }

    fun placeOrder() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state is GroupOrderUiState.Success) {
                // In group order, we count calories for the current user's allocation
                val currentUserId = "user_123" // Mock current user
                var totalCals = 0
                state.groupOrder.items.forEach { item ->
                    val userQty = item.quantityAllocation[currentUserId] ?: 0.0
                    // We need a way to get base calories for dish. 
                    // For demo, let's assume a default or use a mock logic.
                    // Ideally Dish model should be inside GroupOrderItem.
                    totalCals += (500 * userQty).toInt() // Default 500 cal for simplicity in group split
                }
                userStatsRepository.addCalories(totalCals)
                cartRepository.clearCart()
            }
        }
    }
}

sealed class GroupOrderUiState {
    object Initial : GroupOrderUiState()
    object Loading : GroupOrderUiState()
    data class Success(val groupOrder: GroupOrder) : GroupOrderUiState()
    data class Error(val message: String) : GroupOrderUiState()
}

package com.foodieai.app.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodieai.app.data.repository.CartRepository
import com.foodieai.app.data.repository.UserStatsRepository
import com.foodieai.app.domain.model.Cart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {
    
    val cart: StateFlow<Cart> = cartRepository.cart
    
    fun removeFromCart(dishId: String) {
        cartRepository.removeItem(dishId)
    }

    fun updateQuantity(dishId: String, delta: Int) {
        cartRepository.updateQuantity(dishId, delta)
    }
    
    fun clearCart() {
        cartRepository.clearCart()
    }

    fun placeOrder() {
        viewModelScope.launch {
            val currentCart = cartRepository.cart.value
            val totalCaloriesInOrder = currentCart.items.sumOf { it.calories * it.quantity }
            userStatsRepository.addCalories(totalCaloriesInOrder)
            cartRepository.clearCart()
        }
    }
}

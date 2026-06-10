package com.foodieai.app.data.repository

import com.foodieai.app.domain.model.Cart
import com.foodieai.app.domain.model.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor() {
    
    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()
    
    fun addItem(item: CartItem) {
        val currentItems = _cart.value.items.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.dishId == item.dishId }
        
        if (existingIndex != -1) {
            val existingItem = currentItems[existingIndex]
            currentItems[existingIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentItems.add(item)
        }
        
        updateCart(currentItems)
    }
    
    fun removeItem(dishId: String) {
        val currentItems = _cart.value.items.filter { it.dishId != dishId }
        updateCart(currentItems)
    }

    fun updateQuantity(dishId: String, delta: Int) {
        val currentItems = _cart.value.items.toMutableList()
        val index = currentItems.indexOfFirst { it.dishId == dishId }
        if (index == -1) return
        val newQty = currentItems[index].quantity + delta
        if (newQty <= 0) {
            currentItems.removeAt(index)
        } else {
            currentItems[index] = currentItems[index].copy(quantity = newQty)
        }
        updateCart(currentItems)
    }
    
    fun clearCart() {
        _cart.value = Cart()
    }
    
    private fun updateCart(items: List<CartItem>) {
        val total = items.sumOf { it.price * it.quantity }
        _cart.value = Cart(items, total)
    }
}

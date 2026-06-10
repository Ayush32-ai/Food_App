package com.foodieai.app.domain.model

data class CartItem(
    val dishId: String,
    val dishName: String,
    val price: Double,
    val quantity: Int,
    val restaurantId: String,
    val restaurantName: String,
    val imageUrl: String,
    val calories: Int // Added calories
)

data class Cart(
    val items: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0
)

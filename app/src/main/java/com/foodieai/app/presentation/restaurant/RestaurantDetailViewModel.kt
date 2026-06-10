package com.foodieai.app.presentation.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodieai.app.data.repository.CartRepository
import com.foodieai.app.data.repository.RestaurantRepository
import com.foodieai.app.domain.model.CartItem
import com.foodieai.app.domain.model.Dish
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantDetailViewModel @Inject constructor(
    private val restaurantRepository: RestaurantRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RestaurantDetailUiState>(RestaurantDetailUiState.Loading)
    val uiState: StateFlow<RestaurantDetailUiState> = _uiState.asStateFlow()

    fun loadRestaurantMenu(restaurantId: String) {
        viewModelScope.launch {
            restaurantRepository.getRestaurantMenu(restaurantId).collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.value = RestaurantDetailUiState.Loading
                    is Result.Success -> _uiState.value = RestaurantDetailUiState.Success(result.data)
                    is Result.Error -> _uiState.value = RestaurantDetailUiState.Error(result.message)
                }
            }
        }
    }

    fun addToCart(dish: Dish) {
        val cartItem = CartItem(
            dishId = dish.id,
            dishName = dish.name,
            price = dish.price,
            quantity = 1,
            restaurantId = dish.restaurantId,
            restaurantName = dish.restaurantName,
            imageUrl = dish.imageUrl,
            calories = dish.nutritionInfo.calories
        )
        cartRepository.addItem(cartItem)
    }
}

sealed class RestaurantDetailUiState {
    object Loading : RestaurantDetailUiState()
    data class Success(val menu: List<Dish>) : RestaurantDetailUiState()
    data class Error(val message: String) : RestaurantDetailUiState()
}

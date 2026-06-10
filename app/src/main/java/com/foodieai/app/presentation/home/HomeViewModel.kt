package com.foodieai.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodieai.app.data.repository.CartRepository
import com.foodieai.app.data.repository.RecommendationRepository
import com.foodieai.app.data.repository.RestaurantRepository
import com.foodieai.app.domain.model.CartItem
import com.foodieai.app.domain.model.Recommendation
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val restaurantRepository: RestaurantRepository,
    private val recommendationRepository: RecommendationRepository,
    private val cartRepository: CartRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    private val _allRestaurants = MutableStateFlow<List<Restaurant>>(emptyList())
    private val _selectedFilter = MutableStateFlow("Filters")
    
    val uiState: StateFlow<HomeUiState> = combine(_uiState, _selectedFilter) { state, filter ->
        if (state is HomeUiState.Success && filter != "Filters") {
            val filtered = _allRestaurants.value.filter { rest ->
                when (filter) {
                    "Veg" -> rest.cuisines.any { it.contains("Veg", true) || it.contains("Indian", true) } || rest.name.contains("Veg", true)
                    "Non-veg" -> rest.cuisines.any { it.contains("Meat", true) || it.contains("Chicken", true) || it.contains("Thai", true) }
                    "Egg" -> rest.cuisines.any { it.contains("Egg", true) } || rest.name.contains("Egg", true)
                    "Cuisine" -> rest.cuisines.isNotEmpty()
                    else -> true
                }
            }
            HomeUiState.Success(filtered)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState.Loading)
    
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()
    
    private val _recommendations = MutableStateFlow<List<Recommendation>>(emptyList())
    
    val recommendations: StateFlow<List<Recommendation>> = combine(_recommendations, _selectedFilter) { recs, filter ->
        if (filter == "Filters") return@combine recs
        
        recs.filter { rec ->
            val dish = rec.dish ?: return@filter false
            when (filter) {
                "Veg" -> dish.isVeg
                "Non-veg" -> !dish.isVeg && !dish.tags.contains("Egg")
                "Egg" -> dish.tags.contains("Egg") || dish.name.contains("Egg", true)
                "Cuisine" -> true
                else -> true
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    fun loadHomeData(latitude: Double, longitude: Double, userId: String) {
        viewModelScope.launch {
            restaurantRepository.getRestaurants(latitude, longitude)
                .collect { result ->
                    when (result) {
                        is Result.Loading -> _uiState.value = HomeUiState.Loading
                        is Result.Success -> {
                            _allRestaurants.value = result.data
                            _uiState.value = HomeUiState.Success(result.data)
                            loadRecommendations(userId, latitude, longitude)
                        }
                        is Result.Error -> _uiState.value = HomeUiState.Error(result.message)
                    }
                }
        }
    }
    
    fun onFilterSelected(filter: String) {
        _selectedFilter.value = if (_selectedFilter.value == filter) "Filters" else filter
    }
    
    private fun loadRecommendations(userId: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            recommendationRepository.getRecommendations(userId, latitude, longitude)
                .collect { result ->
                    if (result is Result.Success) {
                        _recommendations.value = result.data
                    }
                }
        }
    }
    
    fun addToCart(recommendation: Recommendation) {
        val dish = recommendation.dish ?: return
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
    
    fun refreshData(latitude: Double, longitude: Double, userId: String) {
        loadHomeData(latitude, longitude, userId)
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val restaurants: List<Restaurant>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

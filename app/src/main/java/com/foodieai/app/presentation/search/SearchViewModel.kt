package com.foodieai.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodieai.app.data.repository.CartRepository
import com.foodieai.app.data.repository.SearchRepository
import com.foodieai.app.domain.model.CartItem
import com.foodieai.app.domain.model.Dish
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val cartRepository: CartRepository
) : ViewModel() {
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _selectedFilter = MutableStateFlow("Filters")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()
    
    private val _baseSearchState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    
    val searchState: StateFlow<SearchUiState> = combine(_baseSearchState, _selectedFilter) { state, filter ->
        if (state is SearchUiState.Success && filter != "Filters") {
            val filteredDishes = state.dishes.filter { dish ->
                when (filter) {
                    "Veg" -> dish.isVeg
                    "Non-veg" -> !dish.isVeg && !dish.tags.contains("Egg")
                    "Egg" -> dish.tags.contains("Egg") || dish.name.contains("Egg", true)
                    else -> true
                }
            }
            val filteredRestaurants = state.restaurants.filter { rest ->
                when (filter) {
                    "Veg" -> rest.cuisines.any { it.contains("Veg", true) } || rest.name.contains("Veg", true)
                    "Non-veg" -> rest.cuisines.any { it.contains("Meat", true) || it.contains("Chicken", true) }
                    "Egg" -> rest.cuisines.any { it.contains("Egg", true) }
                    else -> true
                }
            }
            SearchUiState.Success(filteredRestaurants, filteredDishes)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState.Initial)
    
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
    
    fun onFilterSelected(filter: String) {
        _selectedFilter.value = if (_selectedFilter.value == filter) "Filters" else filter
    }
    
    fun performSearch(userId: String, latitude: Double, longitude: Double) {
        val query = _searchQuery.value.trim()
        if (query.isEmpty()) {
            _baseSearchState.value = SearchUiState.Initial
            return
        }
        
        viewModelScope.launch {
            searchRepository.smartSearch(query, userId, latitude, longitude)
                .collect { result ->
                    _baseSearchState.value = when (result) {
                        is Result.Loading -> SearchUiState.Loading
                        is Result.Success -> SearchUiState.Success(
                            restaurants = result.data.first,
                            dishes = result.data.second
                        )
                        is Result.Error -> SearchUiState.Error(result.message)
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
    
    fun clearSearch() {
        _searchQuery.value = ""
        _baseSearchState.value = SearchUiState.Initial
        _selectedFilter.value = "Filters"
    }
}

sealed class SearchUiState {
    object Initial : SearchUiState()
    object Loading : SearchUiState()
    data class Success(
        val restaurants: List<Restaurant>,
        val dishes: List<Dish>
    ) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

package com.foodieai.app.data.repository

import com.foodieai.app.data.api.FoodieApiService
import com.foodieai.app.data.mock.MockDataProvider
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.util.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestaurantRepository @Inject constructor(
    private val apiService: FoodieApiService
) {
    
    fun getRestaurants(
        latitude: Double,
        longitude: Double,
        radiusKm: Double = 5.0
    ): Flow<Result<List<Restaurant>>> = flow {
        emit(Result.Loading)
        try {
            // Using mock data for development as the API host is currently unreachable
            delay(1000) // Simulate network delay
            val restaurants = MockDataProvider.getMockRestaurants()
            emit(Result.Success(restaurants))
            
            /* 
            // Original API implementation
            val response = apiService.getRestaurants(latitude, longitude, radiusKm)
            if (response.isSuccessful && response.body() != null) {
                val restaurants = response.body()!!.map { it.toDomain() }
                emit(Result.Success(restaurants))
            } else {
                emit(Result.Error("Failed to fetch restaurants"))
            }
            */
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
    
    fun getRestaurantDetails(restaurantId: String): Flow<Result<Restaurant>> = flow {
        emit(Result.Loading)
        try {
            // Using mock data for development
            delay(500)
            val restaurant = MockDataProvider.getMockRestaurants().find { it.id == restaurantId }
            if (restaurant != null) {
                emit(Result.Success(restaurant))
            } else {
                emit(Result.Error("Restaurant not found"))
            }
            
            /*
            val response = apiService.getRestaurantDetails(restaurantId)
            if (response.isSuccessful && response.body() != null) {
                emit(Result.Success(response.body()!!.toDomain()))
            } else {
                emit(Result.Error("Failed to fetch restaurant details"))
            }
            */
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }

    fun getRestaurantMenu(restaurantId: String): Flow<Result<List<com.foodieai.app.domain.model.Dish>>> = flow {
        emit(Result.Loading)
        try {
            delay(500)
            val dishes = MockDataProvider.getDishesForRestaurant(restaurantId)
            emit(Result.Success(dishes))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
}

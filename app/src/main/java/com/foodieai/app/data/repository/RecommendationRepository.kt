package com.foodieai.app.data.repository

import com.foodieai.app.data.api.FoodieApiService
import com.foodieai.app.data.mock.MockDataProvider
import com.foodieai.app.domain.model.Recommendation
import com.foodieai.app.util.Result
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecommendationRepository @Inject constructor(
    private val apiService: FoodieApiService
) {
    
    fun getRecommendations(
        userId: String,
        latitude: Double,
        longitude: Double
    ): Flow<Result<List<Recommendation>>> = flow {
        emit(Result.Loading)
        try {
            // Using mock data for development as the API host is currently unreachable
            delay(1200) // Simulate network delay
            val recommendations = MockDataProvider.getMockRecommendations()
            emit(Result.Success(recommendations))
            
            /*
            val response = apiService.getRecommendations(userId, latitude, longitude)
            if (response.isSuccessful && response.body() != null) {
                val recommendations = response.body()!!.map { dto ->
                    Recommendation(
                        id = dto.id,
                        type = mapRecommendationType(dto.type),
                        dish = dto.dish?.toDomain(),
                        restaurant = dto.restaurant?.toDomain(),
                        score = dto.score,
                        reasoning = dto.reasoning,
                        contextFactors = dto.contextFactors.map {
                            ContextFactor(it.factor, it.weight)
                        }
                    )
                }
                emit(Result.Success(recommendations))
            } else {
                emit(Result.Error("Failed to fetch recommendations"))
            }
            */
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }
}

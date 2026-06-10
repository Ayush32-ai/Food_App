package com.foodieai.app.data.api

import com.foodieai.app.data.dto.*
import retrofit2.Response
import retrofit2.http.*

interface FoodieApiService {
    
    @GET("restaurants")
    suspend fun getRestaurants(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("radius") radiusKm: Double = 5.0
    ): Response<List<RestaurantDto>>
    
    @GET("restaurants/{id}")
    suspend fun getRestaurantDetails(
        @Path("id") restaurantId: String
    ): Response<RestaurantDto>
    
    @GET("restaurants/{id}/menu")
    suspend fun getRestaurantMenu(
        @Path("id") restaurantId: String
    ): Response<List<DishDto>>
    
    @GET("restaurants/{id}/crowd-level")
    suspend fun getCrowdLevel(
        @Path("id") restaurantId: String
    ): Response<CrowdLevelDto>
    
    @GET("dishes/{id}")
    suspend fun getDishDetails(
        @Path("id") dishId: String
    ): Response<DishDto>
    
    @GET("dishes/{id}/reviews")
    suspend fun getDishReviews(
        @Path("id") dishId: String,
        @Query("page") page: Int = 1
    ): Response<List<ReviewDto>>
    
    @POST("search/smart")
    suspend fun smartSearch(
        @Body query: SmartSearchRequest
    ): Response<SmartSearchResponse>
    
    @GET("recommendations")
    suspend fun getRecommendations(
        @Query("userId") userId: String,
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double
    ): Response<List<RecommendationDto>>
    
    @POST("group-orders")
    suspend fun createGroupOrder(
        @Body request: CreateGroupOrderRequest
    ): Response<GroupOrderDto>
    
    @GET("group-orders/{id}")
    suspend fun getGroupOrder(
        @Path("id") orderId: String
    ): Response<GroupOrderDto>
    
    @PUT("group-orders/{id}/items")
    suspend fun addItemToGroupOrder(
        @Path("id") orderId: String,
        @Body item: GroupOrderItemDto
    ): Response<GroupOrderDto>
    
    @POST("nutrition/analyze")
    suspend fun analyzeNutrition(
        @Body request: NutritionAnalysisRequest
    ): Response<NutritionInfoDto>
    
    @POST("health-score")
    suspend fun calculateHealthScore(
        @Body request: HealthScoreRequest
    ): Response<HealthScoreDto>
}

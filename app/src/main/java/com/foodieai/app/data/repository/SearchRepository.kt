package com.foodieai.app.data.repository

import com.foodieai.app.data.api.FoodieApiService
import com.foodieai.app.data.api.GroqApiService
import com.foodieai.app.data.api.GroqChatRequest
import com.foodieai.app.data.api.GroqMessage
import com.foodieai.app.data.mock.MockDataProvider
import com.foodieai.app.domain.model.Dish
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.util.Result
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val apiService: FoodieApiService,
    private val groqApiService: GroqApiService
) {
    // Replace with your Groq API Key
    private val apiKey = "Bearer YOUR_GROQ_API_KEY"
    private val gson = Gson()

    fun smartSearch(
        query: String,
        userId: String,
        latitude: Double,
        longitude: Double
    ): Flow<Result<Pair<List<Restaurant>, List<Dish>>>> = flow {
        emit(Result.Loading)
        try {
            val allRestaurants = MockDataProvider.getMockRestaurants()
            val allDishes = MockDataProvider.getMockDishes()

            val queryLower = query.lowercase().trim()
            if (queryLower.isEmpty()) {
                emit(Result.Success(Pair(emptyList(), emptyList())))
                return@flow
            }

            // 1. EXTRACT NUMERICAL TARGETS
            val numbers = "\\d+".toRegex().findAll(queryLower).map { it.value.toDouble() }.toList()
            var targetPrice: Double? = null
            var targetCalorie: Double? = null
            
            if (numbers.isNotEmpty()) {
                if (queryLower.contains("cal") || queryLower.contains("kcal") || queryLower.contains("calorie")) {
                    targetCalorie = numbers.last()
                    if (numbers.size > 1) targetPrice = numbers.first()
                } else {
                    targetPrice = numbers.first()
                    if (numbers.size > 1) targetCalorie = numbers.last()
                }
            }

            // 2. EXTRACT INTENTS
            val isVegRequested = queryLower.contains("veg") && !queryLower.contains("non")
            val isNonVegRequested = queryLower.contains("non-veg") || queryLower.contains("non veg")
            val isEggRequested = queryLower.contains("egg")
            val isSweetRequested = queryLower.contains("sweet") || queryLower.contains("dessert")
            val isSpicyRequested = queryLower.contains("spicy")

            // 3. KEYWORD EXTRACTION
            val keywords = queryLower.split(" ").filter { word ->
                word.length >= 2 && 
                word !in listOf("veg", "non", "under", "price", "cal", "calorie", "around", "sweet", "sweets", "spicy", "food", "show", "with", "and", "approx") &&
                !word.all { it.isDigit() }
            }

            // 4. PERFORM STRICT FILTERING (Source of Truth)
            val filteredDishes = allDishes.filter { dish ->
                // Price Rule (±100)
                val priceMatch = if (targetPrice != null) {
                    dish.price >= (targetPrice - 100.0) && dish.price <= (targetPrice + 100.0)
                } else true

                // Calorie Rule (±150)
                val calMatch = if (targetCalorie != null) {
                    dish.nutritionInfo.calories >= (targetCalorie - 150.0) && dish.nutritionInfo.calories <= (targetCalorie + 150.0)
                } else true

                // Diet Rule
                val dietMatch = when {
                    isVegRequested -> dish.isVeg
                    isNonVegRequested -> !dish.isVeg
                    isEggRequested -> dish.tags.contains("Egg") || dish.name.contains("Egg", true)
                    else -> true
                }

                // Category Rules
                val sweetMatch = if (isSweetRequested) {
                    dish.tags.contains("Sweets") || dish.name.contains("Sweet", true) || dish.tags.contains("Sweet")
                } else true
                
                val spicyMatch = if (isSpicyRequested) {
                    dish.tags.contains("Spicy") || dish.name.contains("Spicy", true)
                } else true

                // Keyword Rule
                val textMatch = if (keywords.isNotEmpty()) {
                    keywords.any { kw -> 
                        dish.name.contains(kw, true) || dish.tags.any { it.contains(kw, true) }
                    }
                } else true

                priceMatch && calMatch && dietMatch && sweetMatch && spicyMatch && textMatch
            }

            var finalResults = filteredDishes.take(40)

            // 5. USE GROQ AI AS A SECONDARY LAYER
            if (finalResults.isEmpty() && queryLower.length > 5) {
                val sample = allDishes.shuffled().take(150)
                val systemPrompt = "Find dish IDs for: '$queryLower'. Respond ONLY JSON: {\"matching_dish_ids\": []}"
                val response = try {
                    groqApiService.getChatCompletion(apiKey, GroqChatRequest(messages = listOf(GroqMessage("system", systemPrompt), GroqMessage("user", query)), model = "llama3-8b-8192"))
                } catch (e: Exception) { null }

                if (response?.isSuccessful == true) {
                    val content = cleanJsonResponse(response.body()!!.choices.firstOrNull()?.message?.content ?: "{}")
                    val matchingIds = gson.fromJson(content, SmartSearchResultIds::class.java).matching_dish_ids ?: emptyList()
                    finalResults = allDishes.filter { matchingIds.contains(it.id) }
                }
            }

            // 6. RESTAURANT MATCHING
            val matchingDishRestaurantIds = finalResults.map { it.restaurantId }.toSet()
            val finalRestaurants = allRestaurants.filter { rest ->
                rest.name.contains(queryLower, true) || matchingDishRestaurantIds.contains(rest.id)
            }.take(10)

            emit(Result.Success(Pair(finalRestaurants, finalResults)))
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error occurred"))
        }
    }

    private fun cleanJsonResponse(raw: String): String {
        val start = raw.indexOf("{")
        val end = raw.lastIndexOf("}")
        return if (start != -1 && end != -1) raw.substring(start, end + 1) else "{}"
    }
}

data class SmartSearchResultIds(
    val matching_dish_ids: List<String>? = null
)

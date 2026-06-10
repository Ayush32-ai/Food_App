package com.foodieai.app.data.dto

import com.foodieai.app.domain.model.*
import com.google.gson.annotations.SerializedName

data class DishDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("restaurant_id") val restaurantId: String,
    @SerializedName("restaurant_name") val restaurantName: String,
    @SerializedName("category") val category: String,
    @SerializedName("is_veg") val isVeg: Boolean,
    @SerializedName("is_vegan") val isVegan: Boolean,
    @SerializedName("spice_level") val spiceLevel: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("review_count") val reviewCount: Int,
    @SerializedName("nutrition") val nutrition: NutritionInfoDto,
    @SerializedName("health_score") val healthScore: HealthScoreDto,
    @SerializedName("tags") val tags: List<String> = emptyList()
)

fun DishDto.toDomain(): Dish {
    return Dish(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        restaurantId = restaurantId,
        restaurantName = restaurantName,
        category = mapCategory(category),
        dietaryInfo = when {
            isVegan -> DietaryInfo.VEGAN
            isVeg -> DietaryInfo.VEGETARIAN
            else -> DietaryInfo.NON_VEGETARIAN
        },
        nutritionInfo = nutrition.toDomain(),
        healthScore = healthScore.toDomain(),
        rating = rating,
        reviewCount = reviewCount,
        isVeg = isVeg,
        isVegan = isVegan,
        spiceLevel = mapSpiceLevel(spiceLevel),
        tags = tags
    )
}

data class NutritionInfoDto(
    @SerializedName("calories") val calories: Int,
    @SerializedName("protein") val protein: Double,
    @SerializedName("carbs") val carbs: Double,
    @SerializedName("fat") val fat: Double,
    @SerializedName("fiber") val fiber: Double,
    @SerializedName("sodium") val sodium: Int
)

fun NutritionInfoDto.toDomain() = NutritionInfo(
    calories = calories,
    protein = protein,
    carbs = carbs,
    fat = fat,
    fiber = fiber,
    sodium = sodium
)

data class HealthScoreDto(
    @SerializedName("score") val score: Int,
    @SerializedName("category") val category: String,
    @SerializedName("description") val description: String,
    @SerializedName("is_good_for_goal") val isGoodForGoal: Boolean
)

fun HealthScoreDto.toDomain() = HealthScore(
    score = score,
    category = when (category.uppercase()) {
        "EXCELLENT" -> HealthCategory.EXCELLENT
        "GOOD" -> HealthCategory.GOOD
        "MODERATE" -> HealthCategory.MODERATE
        "POOR" -> HealthCategory.POOR
        else -> HealthCategory.MODERATE
    },
    description = description,
    isGoodForGoal = isGoodForGoal
)

private fun mapCategory(category: String): DishCategory {
    return when (category.uppercase()) {
        "APPETIZER" -> DishCategory.APPETIZER
        "MAIN_COURSE", "MAIN" -> DishCategory.MAIN_COURSE
        "DESSERT" -> DishCategory.DESSERT
        "BEVERAGE", "DRINK" -> DishCategory.BEVERAGE
        "SNACK" -> DishCategory.SNACK
        "SALAD" -> DishCategory.SALAD
        "SOUP" -> DishCategory.SOUP
        else -> DishCategory.MAIN_COURSE
    }
}

private fun mapSpiceLevel(spiceLevel: String): SpiceLevel {
    return when (spiceLevel.uppercase()) {
        "MILD" -> SpiceLevel.MILD
        "MEDIUM" -> SpiceLevel.MEDIUM
        "SPICY", "HOT" -> SpiceLevel.SPICY
        "VERY_SPICY", "EXTRA_HOT" -> SpiceLevel.VERY_SPICY
        else -> SpiceLevel.MEDIUM
    }
}

data class NutritionAnalysisRequest(
    @SerializedName("dish_name") val dishName: String,
    @SerializedName("ingredients") val ingredients: List<String>? = null
)

data class HealthScoreRequest(
    @SerializedName("dish_id") val dishId: String,
    @SerializedName("user_goals") val userGoals: String
)

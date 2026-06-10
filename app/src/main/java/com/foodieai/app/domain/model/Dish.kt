package com.foodieai.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Dish(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val restaurantId: String,
    val restaurantName: String,
    val category: DishCategory,
    val dietaryInfo: DietaryInfo,
    val nutritionInfo: NutritionInfo,
    val healthScore: HealthScore,
    val rating: Double,
    val reviewCount: Int,
    val isVeg: Boolean,
    val isVegan: Boolean,
    val spiceLevel: SpiceLevel,
    val tags: List<String> = emptyList()
) : Parcelable

@Parcelize
data class NutritionInfo(
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val sodium: Int
) : Parcelable

@Parcelize
data class HealthScore(
    val score: Int, // 0-100
    val category: HealthCategory,
    val description: String,
    val isGoodForGoal: Boolean = false
) : Parcelable

@Parcelize
enum class HealthCategory : Parcelable {
    EXCELLENT,
    GOOD,
    MODERATE,
    POOR
}

@Parcelize
enum class DishCategory : Parcelable {
    APPETIZER,
    MAIN_COURSE,
    DESSERT,
    BEVERAGE,
    SNACK,
    SALAD,
    SOUP
}

@Parcelize
enum class DietaryInfo : Parcelable {
    VEGETARIAN,
    NON_VEGETARIAN,
    VEGAN,
    GLUTEN_FREE,
    KETO,
    LOW_CARB
}

@Parcelize
enum class SpiceLevel : Parcelable {
    MILD,
    MEDIUM,
    SPICY,
    VERY_SPICY
}

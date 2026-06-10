package com.foodieai.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val avatarUrl: String? = null,
    val preferences: UserPreferences,
    val healthGoals: HealthGoals,
    val addresses: List<Address> = emptyList(),
    val favoriteRestaurants: List<String> = emptyList(),
    val favoriteDishes: List<String> = emptyList()
) : Parcelable

@Parcelize
data class UserPreferences(
    val dietaryRestrictions: List<DietaryInfo> = emptyList(),
    val cuisinePreferences: List<String> = emptyList(),
    val spicePreference: SpiceLevel = SpiceLevel.MEDIUM,
    val budgetRange: PriceRange = PriceRange.MODERATE,
    val maxDeliveryTime: Int = 30, // minutes
    val notificationsEnabled: Boolean = true
) : Parcelable

@Parcelize
data class HealthGoals(
    val goalType: GoalType,
    val targetCalories: Int,
    val targetProtein: Double,
    val targetCarbs: Double,
    val targetFat: Double
) : Parcelable

@Parcelize
enum class GoalType : Parcelable {
    WEIGHT_LOSS,
    MUSCLE_GAIN,
    MAINTAIN,
    BALANCED_DIET
}

@Parcelize
data class Address(
    val id: String,
    val label: String, // Home, Work, etc.
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean
) : Parcelable

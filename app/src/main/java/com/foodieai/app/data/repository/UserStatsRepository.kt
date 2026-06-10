package com.foodieai.app.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserStatsRepository @Inject constructor() {
    
    private val _totalCalories = MutableStateFlow(1240) // Starting with some base calories
    val totalCalories: StateFlow<Int> = _totalCalories.asStateFlow()
    
    fun addCalories(calories: Int) {
        _totalCalories.value += calories
    }
}

package com.foodieai.app.presentation.profile

import androidx.lifecycle.ViewModel
import com.foodieai.app.data.repository.UserStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userStatsRepository: UserStatsRepository
) : ViewModel() {
    
    val totalCalories: StateFlow<Int> = userStatsRepository.totalCalories
}

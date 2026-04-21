package com.fooddash.domain.usecase

import com.fooddash.common.UiState
import com.fooddash.domain.model.Restaurant
import com.fooddash.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case: Fetch list of all restaurants.
 *
 * Why use cases?
 * - Single Responsibility: one class = one action
 * - ViewModels stay clean — they just invoke use cases
 * - Easy to unit-test in isolation
 */
class GetRestaurantsUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    operator fun invoke(): Flow<UiState<List<Restaurant>>> =
        repository.getRestaurants()
}

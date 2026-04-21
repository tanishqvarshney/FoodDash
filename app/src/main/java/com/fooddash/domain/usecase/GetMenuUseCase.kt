package com.fooddash.domain.usecase

import com.fooddash.common.UiState
import com.fooddash.domain.model.MenuItem
import com.fooddash.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Use case: Fetch menu items for a specific restaurant */
class GetMenuUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    operator fun invoke(restaurantId: String): Flow<UiState<List<MenuItem>>> =
        repository.getMenu(restaurantId)
}

package com.fooddash.domain.repository

import com.fooddash.domain.model.MenuItem
import com.fooddash.domain.model.Restaurant
import com.fooddash.common.UiState
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for restaurant-related operations.
 * Lives in the domain layer — knows nothing about Retrofit or Room.
 * The actual implementation is in the data layer (RestaurantRepositoryImpl).
 *
 * This interface is what ViewModels / UseCases depend on (Dependency Inversion Principle).
 */
interface RestaurantRepository {

    /**
     * Fetches a paginated list of restaurants.
     * Returns a Flow so the UI can react reactively to state changes.
     */
    fun getRestaurants(): Flow<UiState<List<Restaurant>>>

    /**
     * Fetches the menu for a specific restaurant.
     */
    fun getMenu(restaurantId: String): Flow<UiState<List<MenuItem>>>

    /**
     * Search restaurants by name or cuisine keyword.
     */
    fun searchRestaurants(query: String): Flow<UiState<List<Restaurant>>>

    /**
     * Paging 3 stream for production-grade large lists.
     */
    fun getPagedRestaurants(): Flow<androidx.paging.PagingData<Restaurant>>
}

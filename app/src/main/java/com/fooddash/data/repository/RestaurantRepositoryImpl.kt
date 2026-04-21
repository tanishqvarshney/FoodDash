package com.fooddash.data.repository

import com.fooddash.common.UiState
import com.fooddash.data.remote.api.FoodDashApi
import com.fooddash.domain.model.MenuItem
import com.fooddash.domain.model.Restaurant
import com.fooddash.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Implementation of RestaurantRepository.
 * Fetches data from Retrofit (intercepted by AssetInterceptor in dev).
 *
 * Uses flow { } builder to wrap suspend API calls into a reactive stream,
 * emitting Loading → Success/Error in sequence.
 */
class RestaurantRepositoryImpl @Inject constructor(
    private val api: FoodDashApi
) : RestaurantRepository {

    override fun getRestaurants(): Flow<UiState<List<Restaurant>>> = flow {
        emit(UiState.Loading)
        try {
            val restaurants = api.getRestaurants()
                .map { it.toDomain() }  // DTO → Domain
            emit(UiState.Success(restaurants))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to load restaurants"))
        }
    }

    override fun getMenu(restaurantId: String): Flow<UiState<List<MenuItem>>> = flow {
        emit(UiState.Loading)
        try {
            val menu = api.getMenu(restaurantId)
                .filter { it.restaurantId == restaurantId } // Filter by restaurant in mock scenario
                .map { it.toDomain() }
            emit(UiState.Success(menu))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to load menu"))
        }
    }

    override fun searchRestaurants(query: String): Flow<UiState<List<Restaurant>>> = flow {
        emit(UiState.Loading)
        try {
            // For mock: fetch all and filter client-side
            // In production: call api.searchRestaurants(query) directly
            val all = api.getRestaurants()
            val filtered = all.filter { restaurant ->
                restaurant.name.contains(query, ignoreCase = true) ||
                restaurant.cuisine.contains(query, ignoreCase = true)
            }.map { it.toDomain() }
            emit(UiState.Success(filtered))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Search failed"))
        }
    }

    override fun getPagedRestaurants(): Flow<androidx.paging.PagingData<Restaurant>> {
        return androidx.paging.Pager(
            config = androidx.paging.PagingConfig(
                pageSize = 4,      // Size of mock page
                enablePlaceholders = false
            ),
            pagingSourceFactory = { com.fooddash.data.remote.paging.RestaurantPagingSource(api) }
        ).flow
    }
}

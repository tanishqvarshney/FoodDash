package com.fooddash.data.remote.api

import com.fooddash.data.remote.dto.MenuItemDto
import com.fooddash.data.remote.dto.RestaurantDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API interface defining all network endpoints.
 *
 * These are intercepted by AssetInterceptor during development
 * so they return local JSON files from the assets folder.
 *
 * In production, replace the base URL with your real backend.
 */
interface FoodDashApi {

    /**
     * GET /restaurants
     * Returns full list of restaurants. Query params are for future real-API filtering.
     */
    @GET("restaurants")
    suspend fun getRestaurants(
        @Query("page")     page: Int = 1,
        @Query("limit")    limit: Int = 20,
        @Query("cuisine")  cuisine: String? = null,
        @Query("min_rating") minRating: Double? = null
    ): List<RestaurantDto>

    /**
     * GET /menu/{restaurantId}
     * Returns all menu items for a given restaurant.
     */
    @GET("menu/{restaurantId}")
    suspend fun getMenu(
        @Path("restaurantId") restaurantId: String
    ): List<MenuItemDto>

    /**
     * GET /restaurants/search?q=query
     * Returns restaurants matching the search query.
     */
    @GET("restaurants/search")
    suspend fun searchRestaurants(
        @Query("q") query: String
    ): List<RestaurantDto>
}

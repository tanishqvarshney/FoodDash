package com.fooddash.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.fooddash.data.remote.api.FoodDashApi
import com.fooddash.domain.model.Restaurant
import java.io.IOException

/**
 * PagingSource for Restaurants.
 * Even though we're using mock JSON, we simulate network pagination here.
 * In a real app, this would call `api.getRestaurants(page, size)`.
 */
class RestaurantPagingSource(
    private val api: FoodDashApi
) : PagingSource<Int, Restaurant>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Restaurant> {
        val page = params.key ?: 1
        return try {
            // Mock API call — in our setup, AssetInterceptor returns the full list every time.
            // We'll manually slice the list here to simulate pagination.
            val response = api.getRestaurants()
            val allRestaurants = response.map { it.toDomain() }

            val pageSize = params.loadSize
            val fromIndex = (page - 1) * pageSize
            val toIndex = kotlin.math.min(fromIndex + pageSize, allRestaurants.size)

            if (fromIndex >= allRestaurants.size) {
                return LoadResult.Page(data = emptyList(), prevKey = null, nextKey = null)
            }

            val pagedData = allRestaurants.subList(fromIndex, toIndex)

            LoadResult.Page(
                data = pagedData,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (toIndex == allRestaurants.size) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Restaurant>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}

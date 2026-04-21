package com.fooddash.presentation.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.fooddash.common.UiState
import com.fooddash.domain.model.Restaurant
import com.fooddash.domain.repository.RestaurantRepository
import com.fooddash.domain.usecase.GetRestaurantsUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getRestaurantsUseCase: GetRestaurantsUseCase
    private lateinit var restaurantRepository: RestaurantRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        getRestaurantsUseCase = mockk()
        restaurantRepository = mockk()
        
        // Mock default behavior for init
        coEvery { getRestaurantsUseCase() } returns flowOf(UiState.Loading)
        coEvery { restaurantRepository.getPagedRestaurants() } returns flowOf()
        
        viewModel = HomeViewModel(getRestaurantsUseCase, restaurantRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadRestaurants - updates state on success`() = runTest {
        // Arrange
        val restaurants = listOf(
            Restaurant("1", "Pizzeria", "Italian", 4.5, 30, 0, 500, "", true)
        )
        coEvery { getRestaurantsUseCase() } returns flowOf(UiState.Success(restaurants))

        // Act
        viewModel.loadRestaurants()
        advanceUntilIdle()

        // Assert
        val state = viewModel.restaurantsState.value
        assert(state is UiState.Success)
        assertEquals(restaurants, (state as UiState.Success).data)
    }

    @Test
    fun `onSearchQueryChanged - triggers search on repository with debounce`() = runTest {
        // Arrange
        val query = "Pasta"
        coEvery { restaurantRepository.searchRestaurants(query) } returns flowOf(UiState.Success(emptyList()))

        // Act
        viewModel.onSearchQueryChanged(query)
        advanceTimeBy(400) // Advance past the 300ms debounce
        
        // Assert
        coVerify { restaurantRepository.searchRestaurants(query) }
    }
}

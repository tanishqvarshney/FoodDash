package com.fooddash.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.common.UiState
import com.fooddash.domain.model.Restaurant
import com.fooddash.domain.usecase.GetRestaurantsUseCase
import com.fooddash.domain.repository.RestaurantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for HomeFragment.
 *
 * Responsibilities:
 * - Fetch restaurants list from use case
 * - Hold search query state with debounce (300ms)
 * - Apply cuisine/rating filters locally
 * - Never hold direct reference to View (prevents leaks)
 *
 * @HiltViewModel tells Hilt to inject this ViewModel via ViewModelFactory.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRestaurantsUseCase: GetRestaurantsUseCase,
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {

    // ─── UI State ─────────────────────────────────────────────────────────────

    private val _restaurantsState = MutableStateFlow<UiState<List<Restaurant>>>(UiState.Loading)
    val restaurantsState: StateFlow<UiState<List<Restaurant>>> = _restaurantsState.asStateFlow()

    /** Paging 3 stream — automatically cached in ViewModel scope */
    val pagedRestaurants: Flow<androidx.paging.PagingData<Restaurant>> =
        restaurantRepository.getPagedRestaurants()
            .cachedIn(viewModelScope)

    // ─── Raw data cache ───────────────────────────────────────────────────────

    private var allRestaurants: List<Restaurant> = emptyList()

    // ─── Filter States ────────────────────────────────────────────────────────

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCuisine = MutableStateFlow<String?>(null)
    private val _minRating = MutableStateFlow<Double?>(null)

    init {
        loadRestaurants()
        observeSearchWithDebounce()
    }

    /** Initial load of all restaurants */
    fun loadRestaurants() {
        viewModelScope.launch {
            getRestaurantsUseCase().collect { state ->
                _restaurantsState.value = state
                // Cache the full list when loaded, for local filtering
                if (state is UiState.Success) {
                    allRestaurants = state.data
                }
            }
        }
    }

    /**
     * Observes search query with 300ms debounce.
     * Prevents flooding the repository with every keystroke.
     */
    @OptIn(FlowPreview::class)
    private fun observeSearchWithDebounce() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        applyFilters() // reset to showing filtered full list
                    } else {
                        restaurantRepository.searchRestaurants(query).collect { state ->
                            _restaurantsState.value = state
                        }
                    }
                }
        }
    }

    /** Called on every keystroke in the SearchView */
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    /** Filter by cuisine category (null = show all) */
    fun filterByCuisine(cuisine: String?) {
        _selectedCuisine.value = cuisine
        applyFilters()
    }

    /** Filter by minimum star rating */
    fun filterByRating(minRating: Double?) {
        _minRating.value = minRating
        applyFilters()
    }

    /** Applies cuisine + rating filters to the cached full restaurant list */
    private fun applyFilters() {
        val cuisine = _selectedCuisine.value
        val minRating = _minRating.value
        val filtered = allRestaurants.filter { restaurant ->
            val matchesCuisine = cuisine == null ||
                restaurant.cuisine.contains(cuisine, ignoreCase = true)
            val matchesRating = minRating == null || restaurant.rating >= minRating
            matchesCuisine && matchesRating
        }
        _restaurantsState.value = UiState.Success(filtered)
    }

    /** Retry loading after an error */
    fun retry() = loadRestaurants()
}

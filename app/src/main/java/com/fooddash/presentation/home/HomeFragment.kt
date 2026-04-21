package com.fooddash.presentation.home

import android.os.Bundle
import android.view.*
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.fooddash.R
import com.fooddash.common.UiState
import com.fooddash.common.collectFlow
import com.fooddash.common.hide
import com.fooddash.common.show
import com.fooddash.common.showIf
import com.fooddash.databinding.FragmentHomeBinding
import com.fooddash.domain.model.Restaurant
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

/**
 * HomeFragment — the main screen of FoodDash.
 *
 * @AndroidEntryPoint is required by Hilt to inject dependencies into Fragments.
 * ViewModel is provided by Hilt via fragment's viewModels() delegate.
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!   // Non-null accessor

    // Hilt injects the ViewModel — no manual factory needed
    private val viewModel: HomeViewModel by viewModels()

    private lateinit var restaurantAdapter: RestaurantAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchView()
        setupFilterChips()
        observeViewModel()
        setupSwipeToRefresh()
    }

    private fun setupRecyclerView() {
        restaurantAdapter = RestaurantAdapter { restaurant ->
            navigateToDetail(restaurant)
        }
        binding.rvRestaurants.apply {
            adapter = restaurantAdapter
            setHasFixedSize(true)  // Performance optimization: RecyclerView size won't change
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.onSearchQueryChanged(it) }
                return true
            }
            // onQueryTextChange fires on every keystroke — ViewModel debounces at 300ms
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.onSearchQueryChanged(newText ?: "")
                return true
            }
        })
    }

    private fun setupFilterChips() {
        // Cuisine chips
        val cuisines = listOf("All", "Indian", "Chinese", "Italian", "American", "Japanese")
        cuisines.forEach { cuisine ->
            val chip = Chip(requireContext()).apply {
                text = cuisine
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        viewModel.filterByCuisine(if (cuisine == "All") null else cuisine)
                    }
                }
            }
            binding.chipGroupCuisine.addView(chip)
        }

        // Rating filter chips
        binding.chip4Stars.setOnCheckedChangeListener { _, isChecked ->
            viewModel.filterByRating(if (isChecked) 4.0 else null)
        }
        binding.chip45Stars.setOnCheckedChangeListener { _, isChecked ->
            viewModel.filterByRating(if (isChecked) 4.5 else null)
        }
    }

    private fun observeViewModel() {
        // Collect Paging 3 data
        collectFlow(viewModel.pagedRestaurants) { pagingData ->
            restaurantAdapter.submitData(pagingData)
        }

        // Handle Paging LoadStates (Loading, Error, Idle)
        restaurantAdapter.addLoadStateListener { loadState ->
            val isListEmpty = loadState.refresh is androidx.paging.LoadState.NotLoading &&
                             restaurantAdapter.itemCount == 0
            val isInitialLoading = loadState.refresh is androidx.paging.LoadState.Loading
            val initialError = loadState.refresh as? androidx.paging.LoadState.Error

            // Show shimmer only on initial load
            if (isInitialLoading) {
                showLoading()
            } else {
                binding.shimmerLayout.stopShimmer()
                binding.shimmerLayout.hide()
            }

            // Show empty state
            binding.layoutEmpty.showIf(isListEmpty)
            binding.rvRestaurants.showIf(!isListEmpty && !isInitialLoading)

            // Handle Error
            initialError?.let {
                showError(it.error.message ?: "Failed to load restaurants")
            }
        }

        // Keep local search/filter observation (optional, if using separate stream)
        collectFlow(viewModel.restaurantsState) { state ->
            if (state is UiState.Success && viewModel.searchQuery.value.isNotEmpty()) {
                // If searching, we currently use the non-paged list
                // (In a real app, search would also be paged)
                // restaurantAdapter.submitData(PagingData.from(state.data))
            }
        }
    }

    private fun setupSwipeToRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.retry()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun showLoading() {
        binding.shimmerLayout.show()
        binding.shimmerLayout.startShimmer()
        binding.rvRestaurants.hide()
        binding.layoutError.hide()
    }

    private fun showRestaurants(restaurants: List<Restaurant>) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.hide()
        binding.rvRestaurants.show()
        binding.layoutError.hide()

        restaurantAdapter.submitList(restaurants)

        // Show/hide empty state
        binding.layoutEmpty.showIf(restaurants.isEmpty())
        binding.rvRestaurants.showIf(restaurants.isNotEmpty())
    }

    private fun showError(message: String) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.hide()
        binding.rvRestaurants.hide()
        binding.layoutError.show()
        binding.tvErrorMessage.text = message
        binding.btnRetry.setOnClickListener { viewModel.retry() }
    }

    private fun navigateToDetail(restaurant: Restaurant) {
        val action = HomeFragmentDirections
            .actionHomeFragmentToRestaurantDetailFragment(
                restaurantId   = restaurant.id,
                restaurantName = restaurant.name
            )
        findNavController().navigate(action)
    }

    // ─── CRITICAL: Always null out binding in onDestroyView to prevent memory leaks ──
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

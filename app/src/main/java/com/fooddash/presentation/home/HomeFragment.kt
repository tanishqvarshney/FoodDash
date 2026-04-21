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

    // Hilt injects dependencies
    private val viewModel: HomeViewModel by viewModels()
    @javax.inject.Inject lateinit var authRepository: com.fooddash.domain.repository.AuthRepository

    private lateinit var restaurantAdapter: RestaurantAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        checkAuthentication()
        
        setupRecyclerView()
        setupSearchView()
        setupFilterChips()
        observeViewModel()
        setupSwipeToRefresh()
    }

    /** Redirect to Login if no active session */
    private fun checkAuthentication() {
        collectFlow(authRepository.isLoggedIn()) { isLoggedIn ->
            if (!isLoggedIn) {
                findNavController().navigate(R.id.loginFragment)
            }
        }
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
                hideLoading()
            }

            // Show empty state
            binding.layoutEmpty.showIf(isListEmpty && !isInitialLoading)
            binding.rvRestaurants.showIf(!isListEmpty && !isInitialLoading)

            // Handle Error
            initialError?.let {
                showError(it.error.message ?: "Failed to load restaurants")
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
        binding.layoutShimmer.root.show()
        binding.layoutShimmer.shimmerViewContainer.startShimmer()
        binding.rvRestaurants.hide()
        binding.layoutError.hide()
    }

    private fun hideLoading() {
        binding.layoutShimmer.shimmerViewContainer.stopShimmer()
        binding.layoutShimmer.root.hide()
    }

    private fun showError(message: String) {
        hideLoading()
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

package com.fooddash.presentation.detail

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.fooddash.common.UiState
import com.fooddash.common.collectFlow
import com.fooddash.common.hide
import com.fooddash.common.show
import com.fooddash.databinding.FragmentRestaurantDetailBinding
import com.fooddash.domain.model.MenuItem
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * RestaurantDetailFragment — shows restaurant info and its menu.
 *
 * Receives `restaurantId` and `restaurantName` via SafeArgs (type-safe navigation).
 */
@AndroidEntryPoint
class RestaurantDetailFragment : Fragment() {

    private var _binding: FragmentRestaurantDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()

    // SafeArgs auto-generated from nav_graph.xml
    private val args: RestaurantDetailFragmentArgs by navArgs()

    private lateinit var menuAdapter: MenuAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRestaurantDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Populate header with restaurant name passed via navigation args
        binding.tvDetailRestaurantName.text = args.restaurantName

        setupRecyclerView()
        observeViewModel()
        observeCartEvents()

        // Load the menu for this restaurant
        viewModel.loadMenu(args.restaurantId)
    }

    private fun setupRecyclerView() {
        menuAdapter = MenuAdapter { menuItem ->
            // When + button tapped, add to cart via ViewModel
            viewModel.addToCart(
                item           = menuItem,
                restaurantId   = args.restaurantId,
                restaurantName = args.restaurantName
            )
        }
        binding.rvMenu.apply {
            adapter = menuAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        collectFlow(viewModel.menuState) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.menuProgressBar.show()
                    binding.rvMenu.hide()
                }
                is UiState.Success -> {
                    binding.menuProgressBar.hide()
                    binding.rvMenu.show()
                    menuAdapter.submitList(state.data)
                }
                is UiState.Error -> {
                    binding.menuProgressBar.hide()
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * Observe one-shot cart confirmation events via SharedFlow.
     * SharedFlow (unlike StateFlow) doesn't replay on re-subscribe — perfect for Snackbars.
     */
    private fun observeCartEvents() {
        collectFlow(viewModel.cartEvent) { message ->
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
                .setAction("View Cart") {
                    // Future: navigate to Cart
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

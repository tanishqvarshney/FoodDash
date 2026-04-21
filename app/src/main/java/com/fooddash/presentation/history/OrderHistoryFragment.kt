package com.fooddash.presentation.history

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.fooddash.R
import com.fooddash.common.UiState
import com.fooddash.common.collectFlow
import com.fooddash.common.showIf
import com.fooddash.databinding.FragmentOrderHistoryBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * Screen displaying the user's past ordered items.
 */
@AndroidEntryPoint
class OrderHistoryFragment : Fragment(R.layout.fragment_order_history) {

    private var _binding: FragmentOrderHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrderHistoryViewModel by viewModels()
    private val adapter = OrderHistoryAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentOrderHistoryBinding.bind(view)

        setupRecyclerView()
        observeState()
    }

    private fun setupRecyclerView() {
        binding.rvOrderHistory.adapter = adapter
    }

    private fun observeState() {
        collectFlow(viewModel.uiState) { state ->
            binding.progressBar.showIf(state is UiState.Loading)
            
            if (state is UiState.Success) {
                val orders = state.data
                binding.layoutEmptyHistory.showIf(orders.isEmpty())
                binding.rvOrderHistory.showIf(orders.isNotEmpty())
                adapter.submitList(orders)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

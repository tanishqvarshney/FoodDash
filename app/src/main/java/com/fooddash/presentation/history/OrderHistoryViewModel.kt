package com.fooddash.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.common.UiState
import com.fooddash.domain.model.Order
import com.fooddash.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel for Order History screen.
 * Observes the OrderRepository and converts the list of orders into a UiState.
 */
@HiltViewModel
class OrderHistoryViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    val uiState: StateFlow<UiState<List<Order>>> = orderRepository.getOrderHistory()
        .map { orders ->
            if (orders.isEmpty()) {
                UiState.Success(emptyList()) // Fragment handles empty list display
            } else {
                UiState.Success(orders)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState.Loading
        )
}

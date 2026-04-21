package com.fooddash.presentation.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Enum representing each step of the order tracking journey.
 * Ordered by ordinal (0 → 3) for easy comparison.
 */
enum class OrderStatus(val label: String, val description: String) {
    PLACED(
        label = "Order Placed",
        description = "We've received your order!"
    ),
    CONFIRMED(
        label = "Confirmed",
        description = "Restaurant is preparing your food"
    ),
    OUT_FOR_DELIVERY(
        label = "Out for Delivery",
        description = "Your rider is on the way!"
    ),
    DELIVERED(
        label = "Delivered",
        description = "Enjoy your meal! 🎉"
    )
}

/**
 * ViewModel for TrackingFragment.
 *
 * Simulates order status progression using coroutine delays.
 * Each step is 3 seconds apart — purely for demo purposes.
 *
 * In production: replace with WebSocket or polling API calls.
 */
@HiltViewModel
class TrackingViewModel @Inject constructor() : ViewModel() {

    private val _currentStatus = MutableStateFlow(OrderStatus.PLACED)
    val currentStatus: StateFlow<OrderStatus> = _currentStatus.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    // Estimated time remaining (counts down from 30 min)
    private val _estimatedMinutes = MutableStateFlow(30)
    val estimatedMinutes: StateFlow<Int> = _estimatedMinutes.asStateFlow()

    init {
        startOrderProgressionSimulation()
    }

    /**
     * Simulates real-time order status updates.
     * Delays between each step mimic real-world server push events.
     */
    private fun startOrderProgressionSimulation() {
        viewModelScope.launch {
            val steps = listOf(
                OrderStatus.PLACED       to 0L,     // Immediate
                OrderStatus.CONFIRMED    to 4000L,  // 4 seconds
                OrderStatus.OUT_FOR_DELIVERY to 8000L, // 8 seconds
                OrderStatus.DELIVERED   to 8000L   // 8 more seconds
            )
            // Countdown timer (updates every 30 seconds in real app, every 2s here for demo)
            launch {
                while (_estimatedMinutes.value > 0 && !_isCompleted.value) {
                    delay(2000)
                    _estimatedMinutes.value = (_estimatedMinutes.value - 1).coerceAtLeast(0)
                }
            }
            for ((status, delayMs) in steps) {
                delay(delayMs)
                _currentStatus.value = status
                if (status == OrderStatus.DELIVERED) {
                    _isCompleted.value = true
                    _estimatedMinutes.value = 0
                }
            }
        }
    }
}

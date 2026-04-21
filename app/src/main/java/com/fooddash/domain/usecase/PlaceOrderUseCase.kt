package com.fooddash.domain.usecase

import com.fooddash.domain.model.CartItem
import com.fooddash.domain.model.Order
import com.fooddash.domain.repository.CartRepository
import com.fooddash.domain.repository.OrderRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use case: Place an order.
 *
 * Orchestrates repo calls to:
 * 1. Build order snapshot with delivery details.
 * 2. Save to history.
 * 3. Clear cart.
 */
class PlaceOrderUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(
        restaurantName: String,
        address: String,
        paymentMethod: String
    ) {
        val cartItems = cartRepository.getCartItems().first()
        val total = cartItems.sumOf { it.price * it.quantity } + 40 // + delivery fee

        // Build order snapshot
        val order = Order(
            restaurantName  = restaurantName,
            items           = cartItems.joinToString(", ") { it.name },
            totalAmount     = total,
            itemCount       = cartItems.sumOf { it.quantity },
            orderedAt       = System.currentTimeMillis(),
            deliveryAddress = address,
            paymentMethod   = paymentMethod
        )

        // Save to history first, then clear cart
        orderRepository.saveOrder(order)
        cartRepository.clearCart()
    }
}

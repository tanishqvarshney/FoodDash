package com.fooddash.domain.usecase

import com.fooddash.domain.model.CartItem
import com.fooddash.domain.model.Order
import com.fooddash.domain.repository.CartRepository
import com.fooddash.domain.repository.OrderRepository
import javax.inject.Inject

/**
 * Use case: Place an order.
 *
 * Orchestrates two repository calls atomically:
 * 1. Save order snapshot to order history (OrderRepository)
 * 2. Clear cart (CartRepository)
 *
 * This is why use cases exist — they coordinate multiple repositories
 * without polluting the ViewModel or UI layer with business logic.
 */
class PlaceOrderUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) {
    /**
     * @param cartItems Current cart items (to snapshot item names)
     * @param total     Grand total including delivery fee
     * @param restaurantName Name of the restaurant (from first item)
     */
    suspend operator fun invoke(
        cartItems: List<CartItem>,
        total: Int,
        restaurantName: String
    ) {
        // Build order snapshot
        val order = Order(
            restaurantName = restaurantName,
            items          = cartItems.joinToString(", ") { it.name },
            totalAmount    = total,
            itemCount      = cartItems.sumOf { it.quantity },
            orderedAt      = System.currentTimeMillis()
        )
        // Save to history first, then clear cart
        orderRepository.saveOrder(order)
        cartRepository.clearCart()
    }
}

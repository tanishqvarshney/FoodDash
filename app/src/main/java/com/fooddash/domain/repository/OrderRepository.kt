package com.fooddash.domain.repository

import com.fooddash.domain.model.Order
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for order history operations.
 * Lives in the domain layer — decoupled from Room.
 */
interface OrderRepository {

    /** Observe all past orders as a live stream (newest first) */
    fun getOrderHistory(): Flow<List<Order>>

    /**
     * Save a new order to history.
     * This is called after clearing the cart when "Place Order" is tapped.
     */
    suspend fun saveOrder(order: Order)
}

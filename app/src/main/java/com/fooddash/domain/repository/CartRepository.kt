package com.fooddash.domain.repository

import com.fooddash.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for cart operations.
 * Backed by Room DB in the implementation.
 */
interface CartRepository {

    /** Observe all cart items as a live stream (Flow) */
    fun getCartItems(): Flow<List<CartItem>>

    /** Observe the live total price of cart */
    fun getCartTotal(): Flow<Int>

    /** Observe total item count for badge rendering */
    fun getCartItemCount(): Flow<Int>

    /** Add item to cart. If it already exists, increments quantity. */
    suspend fun addToCart(item: CartItem)

    /** Remove an item completely from cart */
    suspend fun removeFromCart(cartItemId: Int)

    /** Update the quantity of a specific cart item */
    suspend fun updateQuantity(cartItemId: Int, quantity: Int)

    /** Wipe entire cart (called after order is placed) */
    suspend fun clearCart()
}

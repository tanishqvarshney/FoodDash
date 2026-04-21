package com.fooddash.data.repository

import com.fooddash.data.local.dao.CartDao
import com.fooddash.data.local.entity.CartEntity
import com.fooddash.domain.model.CartItem
import com.fooddash.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementation of CartRepository backed by Room DAO.
 *
 * All Flow-based queries from Room are inherently reactive —
 * any DB change automatically triggers a new emission to the UI.
 */
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun getCartItems(): Flow<List<CartItem>> {
        return cartDao.getAllCartItems().map { entityList ->
            entityList.map { it.toDomain() }  // Entity → Domain
        }
    }

    override fun getCartTotal(): Flow<Int> = cartDao.getCartTotal()

    override fun getCartItemCount(): Flow<Int> = cartDao.getCartItemCount()

    override suspend fun addToCart(item: CartItem) {
        // Check if item already exists in cart
        val existing = cartDao.getCartItemByMenuId(item.menuItemId)
        if (existing != null) {
            // Increment quantity rather than inserting a duplicate row
            cartDao.updateQuantity(existing.id, existing.quantity + 1)
        } else {
            cartDao.insertCartItem(CartEntity.fromDomain(item))
        }
    }

    override suspend fun removeFromCart(cartItemId: Int) {
        cartDao.deleteCartItem(cartItemId)
    }

    override suspend fun updateQuantity(cartItemId: Int, quantity: Int) {
        if (quantity <= 0) {
            // Auto-remove if quantity drops to zero
            cartDao.deleteCartItem(cartItemId)
        } else {
            cartDao.updateQuantity(cartItemId, quantity)
        }
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }
}

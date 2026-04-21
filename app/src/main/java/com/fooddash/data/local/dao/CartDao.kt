package com.fooddash.data.local.dao

import androidx.room.*
import com.fooddash.data.local.entity.CartEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the cart_items table.
 *
 * All queries that return Flow are automatically reactive —
 * Room emits a new value whenever the underlying table changes.
 *
 * Suspend functions are for one-shot write operations.
 */
@Dao
interface CartDao {

    /** Observe all cart items (automatically updates UI when DB changes) */
    @Query("SELECT * FROM cart_items ORDER BY id ASC")
    fun getAllCartItems(): Flow<List<CartEntity>>

    /** Observe the live total price (SUM of price * quantity) */
    @Query("SELECT COALESCE(SUM(price * quantity), 0) FROM cart_items")
    fun getCartTotal(): Flow<Int>

    /** Observe total number of individual units in cart (for badge) */
    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun getCartItemCount(): Flow<Int>

    /** Find existing cart item by menu item ID (to check if it already exists) */
    @Query("SELECT * FROM cart_items WHERE menu_item_id = :menuItemId LIMIT 1")
    suspend fun getCartItemByMenuId(menuItemId: String): CartEntity?

    /**
     * Insert a CartEntity. If a row with the same ID already exists, replace it.
     * Used for both new inserts and quantity updates.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartEntity)

    /** Delete a specific cart item by its primary key */
    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun deleteCartItem(cartItemId: Int)

    /** Update the quantity of a cart item */
    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :cartItemId")
    suspend fun updateQuantity(cartItemId: Int, quantity: Int)

    /** Delete ALL items from the cart (called after placing an order) */
    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

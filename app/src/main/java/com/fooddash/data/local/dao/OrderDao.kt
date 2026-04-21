package com.fooddash.data.local.dao

import androidx.room.*
import com.fooddash.data.local.entity.OrderEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for order history.
 * All queries return Flow for automatic UI reactivity.
 */
@Dao
interface OrderDao {

    /** Observe order history, newest first */
    @Query("SELECT * FROM orders ORDER BY ordered_at DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    /** Insert a new order (called when user places an order) */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    /** Delete all orders (for testing/reset) */
    @Query("DELETE FROM orders")
    suspend fun clearOrders()
}

package com.fooddash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fooddash.domain.model.Order

/**
 * Room Entity for the "orders" table.
 * Each row represents one placed order, saved when the user taps "Place Order".
 */
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")               val id: Int = 0,
    @ColumnInfo(name = "restaurant_name")  val restaurantName: String,
    @ColumnInfo(name = "items")            val items: String,
    @ColumnInfo(name = "total_amount")     val totalAmount: Int,
    @ColumnInfo(name = "item_count")       val itemCount: Int,
    @ColumnInfo(name = "ordered_at")       val orderedAt: Long,
    @ColumnInfo(name = "delivery_address") val deliveryAddress: String, // New for v4
    @ColumnInfo(name = "payment_method")   val paymentMethod: String,   // New for v4
    @ColumnInfo(name = "status")           val status: String = "Delivered"
) {
    fun toDomain(): Order = Order(
        id              = id,
        restaurantName  = restaurantName,
        items           = items,
        totalAmount     = totalAmount,
        itemCount       = itemCount,
        orderedAt       = orderedAt,
        deliveryAddress = deliveryAddress,
        paymentMethod   = paymentMethod,
        status          = status
    )

    companion object {
        fun fromDomain(order: Order): OrderEntity = OrderEntity(
            id              = order.id,
            restaurantName  = order.restaurantName,
            items           = order.items,
            totalAmount     = order.totalAmount,
            itemCount       = order.itemCount,
            orderedAt       = order.orderedAt,
            deliveryAddress = order.deliveryAddress,
            paymentMethod   = order.paymentMethod,
            status          = order.status
        )
    }
}

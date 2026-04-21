package com.fooddash.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fooddash.domain.model.CartItem

/**
 * Room Entity — represents a row in the "cart_items" table.
 *
 * Separation from domain model (CartItem) allows the database schema
 * to evolve independently of the UI-facing model.
 */
@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")            val id: Int = 0,

    @ColumnInfo(name = "menu_item_id")  val menuItemId: String,
    @ColumnInfo(name = "restaurant_id") val restaurantId: String,
    @ColumnInfo(name = "rest_name")     val restaurantName: String,
    @ColumnInfo(name = "name")          val name: String,
    @ColumnInfo(name = "price")         val price: Int,
    @ColumnInfo(name = "quantity")      val quantity: Int,
    @ColumnInfo(name = "image_url")     val imageUrl: String
) {
    /** Maps Room entity → clean domain model */
    fun toDomain(): CartItem = CartItem(
        id             = id,
        menuItemId     = menuItemId,
        restaurantId   = restaurantId,
        restaurantName = restaurantName,
        name           = name,
        price          = price,
        quantity       = quantity,
        imageUrl       = imageUrl
    )

    companion object {
        /** Maps domain model → Room entity (for insert operations) */
        fun fromDomain(item: CartItem): CartEntity = CartEntity(
            id             = item.id,
            menuItemId     = item.menuItemId,
            restaurantId   = item.restaurantId,
            restaurantName = item.restaurantName,
            name           = item.name,
            price          = item.price,
            quantity       = item.quantity,
            imageUrl       = item.imageUrl
        )
    }
}

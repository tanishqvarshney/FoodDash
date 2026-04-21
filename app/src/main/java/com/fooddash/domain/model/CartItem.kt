package com.fooddash.domain.model

/**
 * Domain model for items in the user's cart.
 * Persisted via Room (mapped to CartEntity in the data layer).
 */
data class CartItem(
    val id: Int = 0,              // Room auto-generated primary key
    val menuItemId: String,
    val restaurantId: String,
    val restaurantName: String,
    val name: String,
    val price: Int,               // unit price in ₹
    val quantity: Int,            // number of units
    val imageUrl: String
) {
    /** Computed total for this line item */
    val itemTotal: Int get() = price * quantity
}

package com.fooddash.domain.model

/**
 * Domain model for a single item on a restaurant's menu.
 * Used in the RestaurantDetail screen.
 */
data class MenuItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Int,               // price in ₹
    val imageUrl: String,
    val category: String,         // e.g. "Starters", "Main Course", "Desserts"
    val isVeg: Boolean            // true = veg (green dot), false = non-veg (red dot)
)

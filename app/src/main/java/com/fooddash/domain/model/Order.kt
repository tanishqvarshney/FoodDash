package com.fooddash.domain.model

/**
 * Domain model representing a placed order (stored in order history).
 * Created when user taps "Place Order" in CartFragment.
 */
data class Order(
    val id: Int = 0,
    val restaurantName: String,
    val items: String,           // Comma-separated item names (stored as a single string)
    val totalAmount: Int,        // Grand total in ₹
    val itemCount: Int,          // Total number of items
    val orderedAt: Long,         // Unix timestamp millis
    val deliveryAddress: String, // New for v4
    val paymentMethod: String,   // New for v4
    val status: String = "Delivered"
)

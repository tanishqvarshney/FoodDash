package com.fooddash.domain.model

/**
 * Domain model for a Restaurant.
 * This is a clean Kotlin data class with NO Android/Retrofit/Room imports.
 * It lives in the domain layer and is the single source of truth for the UI.
 */
data class Restaurant(
    val id: String,
    val name: String,
    val cuisine: String,          // e.g. "Indian, Chinese"
    val rating: Double,           // 0.0 – 5.0
    val deliveryTimeMinutes: Int, // estimated delivery in minutes
    val deliveryFee: Int,         // ₹ delivery charge
    val imageUrl: String,
    val isOpen: Boolean,
    val distanceKm: Double,       // distance from user in km
    val priceForTwo: Int          // avg price for 2 people in ₹
)

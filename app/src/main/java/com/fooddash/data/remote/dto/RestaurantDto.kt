package com.fooddash.data.remote.dto

import com.fooddash.domain.model.Restaurant
import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for Restaurant from the API.
 * Uses @SerializedName to map JSON keys → Kotlin properties.
 *
 * Separation from domain model ensures:
 * 1. API contract changes don't break UI
 * 2. Domain model stays clean (no Gson annotations)
 */
data class RestaurantDto(
    @SerializedName("id")                 val id: String,
    @SerializedName("name")               val name: String,
    @SerializedName("cuisine")            val cuisine: String,
    @SerializedName("rating")             val rating: Double,
    @SerializedName("delivery_time")      val deliveryTimeMinutes: Int,
    @SerializedName("delivery_fee")       val deliveryFee: Int,
    @SerializedName("image_url")          val imageUrl: String,
    @SerializedName("is_open")            val isOpen: Boolean,
    @SerializedName("distance_km")        val distanceKm: Double,
    @SerializedName("price_for_two")      val priceForTwo: Int
) {
    /** Maps DTO → clean domain model */
    fun toDomain(): Restaurant = Restaurant(
        id = id,
        name = name,
        cuisine = cuisine,
        rating = rating,
        deliveryTimeMinutes = deliveryTimeMinutes,
        deliveryFee = deliveryFee,
        imageUrl = imageUrl,
        isOpen = isOpen,
        distanceKm = distanceKm,
        priceForTwo = priceForTwo
    )
}

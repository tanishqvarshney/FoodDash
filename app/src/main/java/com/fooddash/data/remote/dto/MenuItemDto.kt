package com.fooddash.data.remote.dto

import com.fooddash.domain.model.MenuItem
import com.google.gson.annotations.SerializedName

/** Data Transfer Object for MenuItem from the API */
data class MenuItemDto(
    @SerializedName("id")              val id: String,
    @SerializedName("restaurant_id")   val restaurantId: String,
    @SerializedName("name")            val name: String,
    @SerializedName("description")     val description: String,
    @SerializedName("price")           val price: Int,
    @SerializedName("image_url")       val imageUrl: String,
    @SerializedName("category")        val category: String,
    @SerializedName("is_veg")          val isVeg: Boolean
) {
    fun toDomain(): MenuItem = MenuItem(
        id = id,
        restaurantId = restaurantId,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        category = category,
        isVeg = isVeg
    )
}

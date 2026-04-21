package com.fooddash.domain.model

/**
 * Domain model for User.
 * Represents the profile of a logged-in user.
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String = "",
    val address: String = ""
)

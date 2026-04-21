package com.fooddash.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Domain model representing a saved delivery address.
 */
@Parcelize
data class Address(
    val id: Int = 0,
    val title: String, // e.g., "Home", "Office"
    val fullAddress: String,
    val isDefault: Boolean = false
) : Parcelable

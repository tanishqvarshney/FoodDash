package com.fooddash.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fooddash.domain.model.Address

/**
 * Room Entity for the "addresses" table.
 */
@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val fullAddress: String,
    val isDefault: Boolean
) {
    fun toDomain(): Address = Address(
        id = id,
        title = title,
        fullAddress = fullAddress,
        isDefault = isDefault
    )

    companion object {
        fun fromDomain(address: Address): AddressEntity = AddressEntity(
            id = address.id,
            title = address.title,
            fullAddress = address.fullAddress,
            isDefault = address.isDefault
        )
    }
}

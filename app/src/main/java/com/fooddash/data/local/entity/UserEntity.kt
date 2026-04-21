package com.fooddash.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fooddash.domain.model.User

/**
 * Room Entity for the "users" table.
 * Stores user profile data locally.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val address: String
) {
    fun toDomain(): User = User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        address = address
    )

    companion object {
        fun fromDomain(user: User): UserEntity = UserEntity(
            id = user.id,
            name = user.name,
            email = user.email,
            phone = user.phone,
            address = user.address
        )
    }
}

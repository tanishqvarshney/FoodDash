package com.fooddash.data.local.dao

import androidx.room.*
import com.fooddash.data.local.entity.AddressEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO specifically for managing user delivery addresses.
 */
@Dao
interface AddressDao {

    @Query("SELECT * FROM addresses ORDER BY isDefault DESC")
    fun getAllAddresses(): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity)

    @Delete
    suspend fun deleteAddress(address: AddressEntity)

    @Query("UPDATE addresses SET isDefault = 0")
    suspend fun clearDefault()

    @Transaction
    suspend fun setDefaultAddress(id: Int) {
        clearDefault()
        // Logic to set a specific ID as default would go here or in a custom query
    }
}

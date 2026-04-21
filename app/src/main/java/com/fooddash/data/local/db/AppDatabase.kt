package com.fooddash.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fooddash.data.local.dao.AddressDao
import com.fooddash.data.local.dao.AuthDao
import com.fooddash.data.local.dao.CartDao
import com.fooddash.data.local.dao.OrderDao
import com.fooddash.data.local.entity.AddressEntity
import com.fooddash.data.local.entity.CartEntity
import com.fooddash.data.local.entity.OrderEntity
import com.fooddash.data.local.entity.UserEntity

/**
 * Room Database — version upgraded:
 * - 1 → 2: Orders table added.
 * - 2 → 3: Users table added.
 * - 3 → 4: Addresses table added + Orders table schema updated.
 */
@Database(
    entities = [
        CartEntity::class, 
        OrderEntity::class, 
        UserEntity::class, 
        AddressEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun authDao(): AuthDao
    abstract fun addressDao(): AddressDao

    companion object {
        const val DATABASE_NAME = "fooddash_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `orders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `restaurant_name` TEXT NOT NULL, `items` TEXT NOT NULL, `total_amount` INTEGER NOT NULL, `item_count` INTEGER NOT NULL, `ordered_at` INTEGER NOT NULL, `status` TEXT NOT NULL DEFAULT 'Delivered')")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` TEXT PRIMARY KEY NOT NULL, `name` TEXT NOT NULL, `email` TEXT NOT NULL, `phone` TEXT NOT NULL, `address` TEXT NOT NULL)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 1. Create addresses table
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `addresses` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `fullAddress` TEXT NOT NULL,
                        `isDefault` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                // 2. Update orders table (SQLite doesn't support easy ADD COLUMN with NOT NULL without default)
                database.execSQL("ALTER TABLE `orders` ADD COLUMN `delivery_address` TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE `orders` ADD COLUMN `payment_method` TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}

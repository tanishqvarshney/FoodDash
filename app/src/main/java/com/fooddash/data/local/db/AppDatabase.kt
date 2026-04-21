package com.fooddash.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fooddash.data.local.dao.CartDao
import com.fooddash.data.local.dao.OrderDao
import com.fooddash.data.local.entity.CartEntity
import com.fooddash.data.local.entity.OrderEntity

/**
 * Room Database — version upgraded from 1 → 2 to add the orders table.
 *
 * Migration strategy:
 * - MIGRATION_1_2 adds the "orders" table without dropping existing cart data.
 * - This is production-correct; never use fallbackToDestructiveMigration() in prod.
 */
@Database(
    entities = [CartEntity::class, OrderEntity::class],  // Added OrderEntity
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao   // New DAO for order history

    companion object {
        const val DATABASE_NAME = "fooddash_db"

        /**
         * Migration from v1 → v2: creates the orders table.
         * SQL mirrors the @Entity annotation schema exactly.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `orders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `restaurant_name` TEXT NOT NULL,
                        `items` TEXT NOT NULL,
                        `total_amount` INTEGER NOT NULL,
                        `item_count` INTEGER NOT NULL,
                        `ordered_at` INTEGER NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'Delivered'
                    )
                    """.trimIndent()
                )
            }
        }
    }
}

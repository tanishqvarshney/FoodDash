package com.fooddash.di

import android.content.Context
import androidx.room.Room
import com.fooddash.data.local.dao.AddressDao
import com.fooddash.data.local.dao.AuthDao
import com.fooddash.data.local.dao.CartDao
import com.fooddash.data.local.dao.OrderDao
import com.fooddash.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module providing Room Database and DAOs.
 * Singleton-scoped so only one DB instance exists throughout the app lifecycle.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /** Provides the Room database instance */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .addMigrations(
            AppDatabase.MIGRATION_1_2, 
            AppDatabase.MIGRATION_2_3, 
            AppDatabase.MIGRATION_3_4
        )
        .build()
    }

    /** Provides CartDao from the database */
    @Provides
    @Singleton
    fun provideCartDao(database: AppDatabase): CartDao {
        return database.cartDao()
    }

    /** Provides OrderDao for order history */
    @Provides
    @Singleton
    fun provideOrderDao(database: AppDatabase): OrderDao {
        return database.orderDao()
    }

    /** Provides AuthDao for user profile */
    @Provides
    @Singleton
    fun provideAuthDao(database: AppDatabase): AuthDao {
        return database.authDao()
    }

    /** Provides AddressDao for delivery addresses */
    @Provides
    @Singleton
    fun provideAddressDao(database: AppDatabase): AddressDao {
        return database.addressDao()
    }
}

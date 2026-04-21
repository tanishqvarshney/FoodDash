package com.fooddash.di

import android.content.Context
import com.fooddash.data.remote.api.FoodDashApi
import com.fooddash.data.remote.interceptor.AssetInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Hilt Module that provides all networking-related dependencies.
 *
 * @InstallIn(SingletonComponent) → these are app-scoped singletons
 * (created once, alive as long as the app lives)
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides the OkHttpClient with:
     * - AssetInterceptor: intercepts calls and returns mock JSON
     * - HttpLoggingInterceptor: logs request/response in Logcat (debug only)
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(AssetInterceptor(context)) // Mock API interceptor — remove in prod
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Provides the Retrofit instance.
     * Base URL doesn't matter since AssetInterceptor short-circuits all calls.
     */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.fooddash.com/v1/")  // Replace with real URL in production
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /** Provides the generated Retrofit implementation of FoodDashApi */
    @Provides
    @Singleton
    fun provideFoodDashApi(retrofit: Retrofit): FoodDashApi {
        return retrofit.create(FoodDashApi::class.java)
    }
}

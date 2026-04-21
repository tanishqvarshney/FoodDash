package com.fooddash

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — required entry point for Hilt DI.
 * Annotating with @HiltAndroidApp triggers Hilt's code generation
 * and creates the application-level dependency container.
 */
@HiltAndroidApp
class FoodDashApplication : Application()

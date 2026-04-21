package com.fooddash

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.fooddash.databinding.ActivityMainBinding
import com.fooddash.presentation.cart.CartViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Single Activity — all screens are Fragments inside NavHostFragment.
 *
 * New features added:
 * 1. SplashScreen API (Android 12+) via installSplashScreen()
 * 2. BadgeDrawable on Cart nav icon showing live cart item count
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // CartViewModel scoped to the Activity — shared with CartFragment for badge updates
    private val cartViewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // ── SPLASH SCREEN: Must be called BEFORE super.onCreate() ────────────────
        // The SplashScreen library handles the transition from splash to app theme.
        installSplashScreen()

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        observeCartBadge()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Top-level destinations: no Up/Back arrow shown in toolbar
        val appBarConfig = AppBarConfiguration(
            setOf(R.id.homeFragment, R.id.cartFragment, R.id.orderHistoryFragment)
        )

        setupActionBarWithNavController(navController, appBarConfig)
        binding.bottomNavigation.setupWithNavController(navController)
    }

    /**
     * Observes cart item count from Room DB and shows a badge on the Cart icon.
     * Uses Material3's BadgeDrawable — automatically shows/hides based on count.
     */
    private fun observeCartBadge() {
        lifecycleScope.launch {
            cartViewModel.cartItemCount.collect { count ->
                val badge = binding.bottomNavigation.getOrCreateBadge(R.id.cartFragment)
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    badge.isVisible = false
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}

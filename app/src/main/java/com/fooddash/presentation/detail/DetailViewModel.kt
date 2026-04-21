package com.fooddash.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.common.UiState
import com.fooddash.domain.model.CartItem
import com.fooddash.domain.model.MenuItem
import com.fooddash.domain.usecase.AddToCartUseCase
import com.fooddash.domain.usecase.GetMenuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for RestaurantDetailFragment.
 * Loads the restaurant menu and handles "Add to Cart" actions.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getMenuUseCase: GetMenuUseCase,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {

    // ─── Menu State ───────────────────────────────────────────────────────────
    private val _menuState = MutableStateFlow<UiState<List<MenuItem>>>(UiState.Loading)
    val menuState: StateFlow<UiState<List<MenuItem>>> = _menuState.asStateFlow()

    // ─── Add to Cart confirmation event ───────────────────────────────────────
    // SharedFlow for one-shot events (like a Snackbar confirmation)
    private val _cartEvent = MutableSharedFlow<String>()
    val cartEvent: SharedFlow<String> = _cartEvent.asSharedFlow()

    /** Load menu items for the given restaurant */
    fun loadMenu(restaurantId: String) {
        viewModelScope.launch {
            getMenuUseCase(restaurantId).collect { state ->
                _menuState.value = state
            }
        }
    }

    /**
     * Adds a menu item to the cart.
     * Emits a one-shot event string for Snackbar confirmation.
     */
    fun addToCart(
        item: MenuItem,
        restaurantId: String,
        restaurantName: String
    ) {
        viewModelScope.launch {
            val cartItem = CartItem(
                menuItemId     = item.id,
                restaurantId   = restaurantId,
                restaurantName = restaurantName,
                name           = item.name,
                price          = item.price,
                quantity       = 1,
                imageUrl       = item.imageUrl
            )
            addToCartUseCase(cartItem)
            _cartEvent.emit("${item.name} added to cart")
        }
    }
}

package com.fooddash.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.domain.model.CartItem
import com.fooddash.domain.repository.CartRepository
import com.fooddash.domain.usecase.GetCartUseCase
import com.fooddash.domain.usecase.PlaceOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for CartFragment.
 *
 * Exposes:
 * - cartItems: live list of items in cart (from Room via Flow)
 * - cartTotal: live total price
 * - cartCount: number of individual units
 *
 * All state automatically updates when Room DB changes.
 */
@HiltViewModel
class CartViewModel @Inject constructor(
    private val getCartUseCase: GetCartUseCase,
    private val placeOrderUseCase: PlaceOrderUseCase,
    private val cartRepository: CartRepository
) : ViewModel() {

    /** Live stream of all cart items */
    val cartItems: StateFlow<List<CartItem>> = getCartUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    /** Live total price (reacts to quantity / item changes) */
    val cartTotal: StateFlow<Int> = cartRepository.getCartTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )

    /** Total item count for badge display */
    val cartItemCount: StateFlow<Int> = cartRepository.getCartItemCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )

    // ─── Cart Actions ─────────────────────────────────────────────────────────

    fun increaseQuantity(item: CartItem) {
        viewModelScope.launch {
            cartRepository.updateQuantity(item.id, item.quantity + 1)
        }
    }

    fun decreaseQuantity(item: CartItem) {
        viewModelScope.launch {
            // If quantity drops to 0, cartRepository.updateQuantity handles removal
            cartRepository.updateQuantity(item.id, item.quantity - 1)
        }
    }

    fun removeItem(cartItemId: Int) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartItemId)
        }
    }

    /**
     * Called when user taps "Place Order".
     * Uses placeOrderUseCase to save an order snapshot to history and clear the cart.
     */
    fun placeOrder() {
        val currentItems = cartItems.value
        if (currentItems.isEmpty()) return

        viewModelScope.launch {
            // We use the first item's restaurantName as a simplified logic for this mock app
            val firstItem = currentItems.first()
            placeOrderUseCase(
                cartItems = currentItems,
                total = grandTotal,
                restaurantName = "Restaurant Name" // This should ideally be passed from detail or stored in Entity
            )
        }
    }

    // ─── Computed values ──────────────────────────────────────────────────────

    /** Delivery fee: fixed ₹40, free above ₹500 */
    val deliveryFee: Int get() = if ((cartTotal.value) >= 500) 0 else 40

    /** Grand total = items total + delivery fee */
    val grandTotal: Int get() = cartTotal.value + deliveryFee
}

package com.fooddash.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fooddash.common.UiState
import com.fooddash.domain.model.Address
import com.fooddash.domain.model.CartItem
import com.fooddash.domain.usecase.GetCartUseCase
import com.fooddash.domain.usecase.PlaceOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val getCartUseCase: GetCartUseCase,
    private val placeOrderUseCase: PlaceOrderUseCase
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _orderPlaced = MutableSharedFlow<Unit>()
    val orderPlaced: SharedFlow<Unit> = _orderPlaced.asSharedFlow()

    init {
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            getCartUseCase().collectLatest { items ->
                _cartItems.value = items
            }
        }
    }

    fun placeOrder(address: String, paymentMethod: String) {
        viewModelScope.launch {
            // In a real app, restaurantName would come from the cart items' common ID
            val restaurantName = _cartItems.value.firstOrNull()?.restaurantId ?: "Restaurant"
            
            placeOrderUseCase(
                restaurantName = restaurantName,
                address = address,
                paymentMethod = paymentMethod
            )
            _orderPlaced.emit(Unit)
        }
    }
}

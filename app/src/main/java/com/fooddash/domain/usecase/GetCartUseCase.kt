package com.fooddash.domain.usecase

import com.fooddash.domain.model.CartItem
import com.fooddash.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Use case: Observe all items in the cart as a live Flow */
class GetCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    operator fun invoke(): Flow<List<CartItem>> = cartRepository.getCartItems()
}

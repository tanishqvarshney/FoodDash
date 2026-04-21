package com.fooddash.domain.usecase

import com.fooddash.domain.model.CartItem
import com.fooddash.domain.repository.CartRepository
import javax.inject.Inject

/** Use case: Add a MenuItem to the cart */
class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(item: CartItem) = cartRepository.addToCart(item)
}

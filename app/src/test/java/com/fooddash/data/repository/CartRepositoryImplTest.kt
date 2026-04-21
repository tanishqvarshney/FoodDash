package com.fooddash.data.repository

import com.fooddash.data.local.dao.CartDao
import com.fooddash.data.local.entity.CartEntity
import com.fooddash.domain.model.CartItem
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartRepositoryImplTest {

    private lateinit var cartDao: CartDao
    private lateinit var repository: CartRepositoryImpl

    @Before
    fun setup() {
        cartDao = mockk(relaxed = true)
        repository = CartRepositoryImpl(cartDao)
    }

    @Test
    fun `addToCart - when item exists, quantity should increment`() = runTest {
        // Arrange
        val menuItem = CartItem(id = 0, menuItemId = "item1", name = "Pizza", price = 200, quantity = 1, imageUrl = "", restaurantId = "r1")
        val existingEntity = CartEntity(id = 1, menuItemId = "item1", name = "Pizza", price = 200, quantity = 2, imageUrl = "", restaurantId = "r1")
        
        coEvery { cartDao.getCartItemByMenuId("item1") } returns existingEntity

        // Act
        repository.addToCart(menuItem)

        // Assert
        coVerify { cartDao.updateQuantity(1, 3) }
        coVerify(exactly = 0) { cartDao.insertCartItem(any()) }
    }

    @Test
    fun `addToCart - when item is new, should insert new entity`() = runTest {
        // Arrange
        val menuItem = CartItem(id = 0, menuItemId = "new_item", name = "Burger", price = 100, quantity = 1, imageUrl = "", restaurantId = "r1")
        
        coEvery { cartDao.getCartItemByMenuId("new_item") } returns null

        // Act
        repository.addToCart(menuItem)

        // Assert
        coVerify { cartDao.insertCartItem(any()) }
        coVerify(exactly = 0) { cartDao.updateQuantity(any(), any()) }
    }

    @Test
    fun `updateQuantity - when new quantity is 0, should remove item`() = runTest {
        // Act
        repository.updateQuantity(1, 0)

        // Assert
        coVerify { cartDao.removeFromCart(1) }
        coVerify(exactly = 0) { cartDao.updateQuantity(any(), any()) }
    }
}

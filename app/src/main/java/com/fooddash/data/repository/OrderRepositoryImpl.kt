package com.fooddash.data.repository

import com.fooddash.data.local.dao.OrderDao
import com.fooddash.data.local.entity.OrderEntity
import com.fooddash.domain.model.Order
import com.fooddash.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room-backed implementation of OrderRepository */
class OrderRepositoryImpl @Inject constructor(
    private val orderDao: OrderDao
) : OrderRepository {

    override fun getOrderHistory(): Flow<List<Order>> {
        return orderDao.getAllOrders().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveOrder(order: Order) {
        orderDao.insertOrder(OrderEntity.fromDomain(order))
    }
}

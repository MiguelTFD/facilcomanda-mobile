package com.facilcomanda.mobile.data.repository

import com.facilcomanda.mobile.data.local.dao.OrderDao
import com.facilcomanda.mobile.data.local.entity.OrderEntity
import com.facilcomanda.mobile.data.local.entity.OrderItemEntity
import com.facilcomanda.mobile.data.mapper.toEntity
import com.facilcomanda.mobile.data.mapper.toItemEntities
import com.facilcomanda.mobile.data.remote.ApiService
import com.facilcomanda.mobile.data.remote.dto.OrderItemRequestDto
import com.facilcomanda.mobile.data.remote.dto.OrderRequestDto
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

interface OrderRepository {
    fun observeActiveOrders(): Flow<List<OrderEntity>>
    suspend fun getOrderItems(orderId: Long): List<OrderItemEntity>
    suspend fun syncOrders(): AppResult<Unit>
    suspend fun createOrder(tableId: Long, items: List<OrderItemRequestDto>): AppResult<Unit>
}

class OrderRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val orderDao: OrderDao
) : OrderRepository {
    override fun observeActiveOrders() = orderDao.observeActiveOrders()
    override suspend fun getOrderItems(orderId: Long) = orderDao.getItems(orderId)

    override suspend fun syncOrders(): AppResult<Unit> = safeCall {
        val orders = api.getOrders()
        orderDao.replaceAll(
            orders = orders.map { it.toEntity() },
            items = orders.flatMap { it.toItemEntities() }
        )
    }

    override suspend fun createOrder(tableId: Long, items: List<OrderItemRequestDto>): AppResult<Unit> = safeCall {
        api.createOrder(
            OrderRequestDto(
                restaurantTableId = tableId,
                idempotencyKey = UUID.randomUUID().toString(),
                items = items
            )
        )
        syncOrders()
    }
}

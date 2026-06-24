package com.facilcomanda.mobile.data.remote.dto

data class OrderRequestDto(
    val restaurantTableId: Long,
    val type: String = "DINE_IN",
    val idempotencyKey: String,
    val items: List<OrderItemRequestDto>
)

data class OrderItemRequestDto(
    val productId: Long,
    val quantity: Int,
    val comments: String?
)

data class OrderDto(
    val id: Long,
    val restaurantTableId: Long,
    val tableName: String?,
    val floorName: String?,
    val type: String,
    val status: String,
    val total: Double,
    val orderDate: String,
    val items: List<OrderItemDto>
)

data class OrderItemDto(
    val id: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val subtotal: Double,
    val comments: String?
)

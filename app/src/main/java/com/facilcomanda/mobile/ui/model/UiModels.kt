package com.facilcomanda.mobile.ui.model

import com.facilcomanda.mobile.data.local.entity.ProductEntity

data class UiOrderItem(
    val name: String,
    val quantity: Int,
    val comments: String?
)

data class UiTable(
    val id: Long,
    val name: String,
    val floorId: Long,
    val floorName: String?,
    val isOccupied: Boolean,
    val orderId: Long?,
    val orderDate: String?,
    val items: List<UiOrderItem>,
    val comments: String
)

data class CartItem(
    val product: ProductEntity,
    val quantity: Int
)

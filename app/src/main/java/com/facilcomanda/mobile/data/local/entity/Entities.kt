package com.facilcomanda.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String?,
    val parentCategoryId: Long?
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String?,
    val stock: Int,
    val unitPrice: Double,
    val discount: Double,
    val expirationDate: String?,
    val categoryIds: List<Long>,
    val categoryNames: List<String>
)

@Entity(tableName = "restaurant_floors")
data class RestaurantFloorEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String?,
    val organizationId: Long
)

@Entity(tableName = "restaurant_tables")
data class RestaurantTableEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String?,
    val state: String,
    val chairs: Int,
    val organizationId: Long,
    val floorId: Long,
    val floorName: String?
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: Long,
    val restaurantTableId: Long,
    val tableName: String?,
    val floorName: String?,
    val type: String,
    val status: String,
    val total: Double,
    val orderDate: String,
    val itemSummary: String,
    val commentsSummary: String
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey val id: Long,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val subtotal: Double,
    val comments: String?
)

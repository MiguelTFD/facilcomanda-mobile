package com.facilcomanda.mobile.data.mapper

import com.facilcomanda.mobile.data.local.entity.CategoryEntity
import com.facilcomanda.mobile.data.local.entity.OrderEntity
import com.facilcomanda.mobile.data.local.entity.OrderItemEntity
import com.facilcomanda.mobile.data.local.entity.ProductEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantFloorEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantTableEntity
import com.facilcomanda.mobile.data.remote.dto.CategoryDto
import com.facilcomanda.mobile.data.remote.dto.OrderDto
import com.facilcomanda.mobile.data.remote.dto.ProductDto
import com.facilcomanda.mobile.data.remote.dto.RestaurantFloorDto
import com.facilcomanda.mobile.data.remote.dto.RestaurantTableDto

fun CategoryDto.toEntity() = CategoryEntity(id, name, description, parentCategoryId)
fun ProductDto.toEntity() = ProductEntity(id, name, description, stock, unitPrice, discount, expirationDate, categoryIds, categoryNames)
fun RestaurantFloorDto.toEntity() = RestaurantFloorEntity(id, name, description, organizationId)
fun RestaurantTableDto.toEntity() = RestaurantTableEntity(id, name, description, state, chairs, organizationId, floorId, floorName)
fun OrderDto.toEntity() = OrderEntity(
    id = id,
    restaurantTableId = restaurantTableId,
    tableName = tableName,
    floorName = floorName,
    type = type,
    status = status,
    total = total,
    orderDate = orderDate,
    itemSummary = items.joinToString("\n") { "${it.productName}|${it.quantity}|${it.comments.orEmpty()}" },
    commentsSummary = items.mapNotNull { it.comments }.filter { it.isNotBlank() }.joinToString(", ")
)
fun OrderDto.toItemEntities() = items.map { item ->
    OrderItemEntity(item.id, id, item.productId, item.productName, item.quantity, item.subtotal, item.comments)
}

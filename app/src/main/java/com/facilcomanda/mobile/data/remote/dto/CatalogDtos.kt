package com.facilcomanda.mobile.data.remote.dto

data class CategoryDto(
    val id: Long,
    val name: String,
    val description: String?,
    val parentCategoryId: Long?
)

data class ProductDto(
    val id: Long,
    val name: String,
    val description: String?,
    val stock: Int,
    val unitPrice: Double,
    val discount: Double,
    val expirationDate: String?,
    val categoryIds: List<Long>,
    val categoryNames: List<String>
)

data class RestaurantFloorDto(
    val id: Long,
    val name: String,
    val description: String?,
    val organizationId: Long
)

data class RestaurantTableDto(
    val id: Long,
    val name: String,
    val description: String?,
    val state: String,
    val chairs: Int,
    val organizationId: Long,
    val floorId: Long,
    val floorName: String?
)

package com.facilcomanda.mobile.data.remote

import com.facilcomanda.mobile.data.remote.dto.CategoryDto
import com.facilcomanda.mobile.data.remote.dto.LoginRequestDto
import com.facilcomanda.mobile.data.remote.dto.LoginResponseDto
import com.facilcomanda.mobile.data.remote.dto.OrderDto
import com.facilcomanda.mobile.data.remote.dto.OrderRequestDto
import com.facilcomanda.mobile.data.remote.dto.ProductDto
import com.facilcomanda.mobile.data.remote.dto.RestaurantFloorDto
import com.facilcomanda.mobile.data.remote.dto.RestaurantTableDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto

    @GET("/api/categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("/api/products")
    suspend fun getProducts(): List<ProductDto>

    @GET("/api/restaurant-floors")
    suspend fun getFloors(): List<RestaurantFloorDto>

    @GET("/api/tables")
    suspend fun getTables(): List<RestaurantTableDto>

    @GET("/api/orders")
    suspend fun getOrders(): List<OrderDto>

    @POST("/api/orders")
    suspend fun createOrder(@Body request: OrderRequestDto): OrderDto
}

package com.facilcomanda.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.facilcomanda.mobile.data.local.entity.CategoryEntity
import com.facilcomanda.mobile.data.local.entity.OrderEntity
import com.facilcomanda.mobile.data.local.entity.OrderItemEntity
import com.facilcomanda.mobile.data.local.entity.ProductEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantFloorEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantTableEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    suspend fun clear()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name")
    fun observeAll(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProductEntity>)

    @Query("DELETE FROM products")
    suspend fun clear()
}

@Dao
interface RestaurantFloorDao {
    @Query("SELECT * FROM restaurant_floors ORDER BY name")
    fun observeAll(): Flow<List<RestaurantFloorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<RestaurantFloorEntity>)

    @Query("DELETE FROM restaurant_floors")
    suspend fun clear()
}

@Dao
interface RestaurantTableDao {
    @Query("SELECT * FROM restaurant_tables ORDER BY name")
    fun observeAll(): Flow<List<RestaurantTableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<RestaurantTableEntity>)

    @Query("DELETE FROM restaurant_tables")
    suspend fun clear()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders WHERE status NOT IN ('COMPLETED', 'CANCELLED') ORDER BY orderDate DESC")
    fun observeActiveOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId ORDER BY id")
    suspend fun getItems(orderId: Long): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(items: List<OrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<OrderItemEntity>)

    @Query("DELETE FROM orders")
    suspend fun clearOrders()

    @Query("DELETE FROM order_items")
    suspend fun clearItems()

    @Transaction
    suspend fun replaceAll(orders: List<OrderEntity>, items: List<OrderItemEntity>) {
        clearItems()
        clearOrders()
        upsertOrders(orders)
        upsertItems(items)
    }
}

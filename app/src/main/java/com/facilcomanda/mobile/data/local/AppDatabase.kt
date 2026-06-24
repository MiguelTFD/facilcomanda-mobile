package com.facilcomanda.mobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.facilcomanda.mobile.data.local.dao.CategoryDao
import com.facilcomanda.mobile.data.local.dao.OrderDao
import com.facilcomanda.mobile.data.local.dao.ProductDao
import com.facilcomanda.mobile.data.local.dao.RestaurantFloorDao
import com.facilcomanda.mobile.data.local.dao.RestaurantTableDao
import com.facilcomanda.mobile.data.local.entity.CategoryEntity
import com.facilcomanda.mobile.data.local.entity.OrderEntity
import com.facilcomanda.mobile.data.local.entity.OrderItemEntity
import com.facilcomanda.mobile.data.local.entity.ProductEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantFloorEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantTableEntity

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        RestaurantFloorEntity::class,
        RestaurantTableEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun floorDao(): RestaurantFloorDao
    abstract fun tableDao(): RestaurantTableDao
    abstract fun orderDao(): OrderDao
}

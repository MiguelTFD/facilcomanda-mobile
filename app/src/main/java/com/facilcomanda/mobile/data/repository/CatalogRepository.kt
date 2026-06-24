package com.facilcomanda.mobile.data.repository

import com.facilcomanda.mobile.data.local.dao.CategoryDao
import com.facilcomanda.mobile.data.local.dao.ProductDao
import com.facilcomanda.mobile.data.local.dao.RestaurantFloorDao
import com.facilcomanda.mobile.data.local.dao.RestaurantTableDao
import com.facilcomanda.mobile.data.local.entity.CategoryEntity
import com.facilcomanda.mobile.data.local.entity.ProductEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantFloorEntity
import com.facilcomanda.mobile.data.local.entity.RestaurantTableEntity
import com.facilcomanda.mobile.data.mapper.toEntity
import com.facilcomanda.mobile.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface CatalogRepository {
    fun observeCategories(): Flow<List<CategoryEntity>>
    fun observeProducts(): Flow<List<ProductEntity>>
    fun observeFloors(): Flow<List<RestaurantFloorEntity>>
    fun observeTables(): Flow<List<RestaurantTableEntity>>
    suspend fun syncCatalog(): AppResult<Unit>
}

class CatalogRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val floorDao: RestaurantFloorDao,
    private val tableDao: RestaurantTableDao
) : CatalogRepository {
    override fun observeCategories() = categoryDao.observeAll()
    override fun observeProducts() = productDao.observeAll()
    override fun observeFloors() = floorDao.observeAll()
    override fun observeTables() = tableDao.observeAll()

    override suspend fun syncCatalog(): AppResult<Unit> = safeCall {
        val categories = api.getCategories().map { it.toEntity() }
        val products = api.getProducts().map { it.toEntity() }
        val floors = api.getFloors().map { it.toEntity() }
        val tables = api.getTables().map { it.toEntity() }
        categoryDao.clear()
        productDao.clear()
        floorDao.clear()
        tableDao.clear()
        categoryDao.upsertAll(categories)
        productDao.upsertAll(products)
        floorDao.upsertAll(floors)
        tableDao.upsertAll(tables)
    }
}

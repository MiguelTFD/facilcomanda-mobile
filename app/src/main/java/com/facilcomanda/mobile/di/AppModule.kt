package com.facilcomanda.mobile.di

import android.content.Context
import androidx.room.Room
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.data.local.AppDatabase
import com.facilcomanda.mobile.data.remote.ApiService
import com.facilcomanda.mobile.data.remote.AuthInterceptor
import com.facilcomanda.mobile.data.repository.AuthRepository
import com.facilcomanda.mobile.data.repository.AuthRepositoryImpl
import com.facilcomanda.mobile.data.repository.CatalogRepository
import com.facilcomanda.mobile.data.repository.CatalogRepositoryImpl
import com.facilcomanda.mobile.data.repository.OrderRepository
import com.facilcomanda.mobile.data.repository.OrderRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkDatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "facilcomanda.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideCategoryDao(db: AppDatabase) = db.categoryDao()
    @Provides fun provideProductDao(db: AppDatabase) = db.productDao()
    @Provides fun provideFloorDao(db: AppDatabase) = db.floorDao()
    @Provides fun provideTableDao(db: AppDatabase) = db.tableDao()
    @Provides fun provideOrderDao(db: AppDatabase) = db.orderDao()

    @Provides
    @Singleton
    fun provideOkHttp(authInterceptor: AuthInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()

    @Provides
    @Singleton
    fun provideApi(@ApplicationContext context: Context, client: OkHttpClient): ApiService =
        Retrofit.Builder()
            .baseUrl(context.getString(R.string.api_base_url))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository
    @Binds abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}

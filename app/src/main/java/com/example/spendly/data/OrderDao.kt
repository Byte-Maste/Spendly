package com.example.spendly.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY date DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getOrdersByDateRange(startDate: Long, endDate: Long): Flow<List<Order>>

    @Query("SELECT platform, SUM(amount) as total FROM orders WHERE date BETWEEN :startDate AND :endDate GROUP BY platform")
    fun getSpendPerPlatform(startDate: Long, endDate: Long): Flow<List<PlatformSpend>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)
}

data class PlatformSpend(
    val platform: String,
    val total: Double
)

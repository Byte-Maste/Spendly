package com.example.spendly.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val orderId: String,
    val platform: String, // "Zepto", "Swiggy", "Zomato", "Blinkit", "BigBasket"
    val amount: Double,
    val date: Long, // Epoch timestamp
    val itemsStr: String, // JSON string representing list of items
    val status: String = "Completed"
)

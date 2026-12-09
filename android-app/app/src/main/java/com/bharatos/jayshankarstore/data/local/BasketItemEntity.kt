package com.bharatos.jayshankarstore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enquiry_basket")
data class BasketItemEntity(
    @PrimaryKey
    val productId: String,
    val slug: String,
    val name: String,
    val category: String,
    val imageUrl: String? = null,
    val quantityNote: String,
    val addedAt: Long = System.currentTimeMillis()
)

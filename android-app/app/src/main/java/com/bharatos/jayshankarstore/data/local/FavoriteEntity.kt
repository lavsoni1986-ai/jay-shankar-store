package com.bharatos.jayshankarstore.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val productId: String,
    val slug: String,
    val name: String,
    val category: String,
    val brand: String? = null,
    val shortDescription: String = "",
    val imageUrl: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

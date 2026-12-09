package com.bharatos.jayshankarstore.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    // ---- Favorites ----
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :productId)")
    fun isFavorite(productId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :productId")
    suspend fun deleteFavorite(productId: String)

    // ---- Enquiry Basket ----
    @Query("SELECT * FROM enquiry_basket ORDER BY addedAt DESC")
    fun observeBasket(): Flow<List<BasketItemEntity>>

    @Query("SELECT COUNT(*) FROM enquiry_basket")
    fun observeBasketCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBasketItem(item: BasketItemEntity)

    @Query("UPDATE enquiry_basket SET quantityNote = :quantityNote WHERE productId = :productId")
    suspend fun updateQuantityNote(productId: String, quantityNote: String)

    @Query("DELETE FROM enquiry_basket WHERE productId = :productId")
    suspend fun removeBasketItem(productId: String)

    @Query("DELETE FROM enquiry_basket")
    suspend fun clearBasket()
}

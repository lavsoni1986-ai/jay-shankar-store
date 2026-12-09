package com.bharatos.jayshankarstore.data.repository

import com.bharatos.jayshankarstore.data.local.BasketItemEntity
import com.bharatos.jayshankarstore.data.local.FavoriteEntity
import com.bharatos.jayshankarstore.data.local.StoreDao
import com.bharatos.jayshankarstore.data.remote.BrandDto
import com.bharatos.jayshankarstore.data.remote.CategoryDto
import com.bharatos.jayshankarstore.data.remote.NetworkModule
import com.bharatos.jayshankarstore.data.remote.ProductDto
import com.bharatos.jayshankarstore.data.remote.ProductsResponse
import com.bharatos.jayshankarstore.data.remote.StoreApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

class StoreRepository(
    private val api: StoreApiService = NetworkModule.apiService,
    private val storeDao: StoreDao? = null
) {
    // ---- Remote Catalogue APIs ----

    suspend fun fetchProducts(
        category: String? = null,
        brand: String? = null,
        query: String? = null,
        featured: Boolean? = null,
        page: Int = 1,
        limit: Int = 24
    ): ApiResult<ProductsResponse> {
        return safeCall {
            api.getProducts(
                category = category?.takeIf { it.isNotBlank() },
                brand = brand?.takeIf { it.isNotBlank() },
                query = query?.trim()?.take(100)?.takeIf { it.isNotBlank() },
                featured = featured,
                page = page.coerceAtLeast(1),
                limit = limit.coerceIn(1, 50)
            )
        }
    }

    suspend fun fetchProductBySlug(slug: String): ApiResult<ProductDto?> {
        return when (val res = fetchProducts(page = 1, limit = 50)) {
            is ApiResult.Success -> {
                val found = res.data.products.firstOrNull { it.slug == slug }
                if (found != null) {
                    ApiResult.Success(found)
                } else if (res.data.pagination.totalPages > 1) {
                    var page = 2
                    while (page <= res.data.pagination.totalPages) {
                        val next = fetchProducts(page = page, limit = 50)
                        if (next is ApiResult.Success) {
                            val match = next.data.products.firstOrNull { it.slug == slug }
                            if (match != null) return ApiResult.Success(match)
                        }
                        page++
                    }
                    ApiResult.Success(null)
                } else {
                    ApiResult.Success(null)
                }
            }
            is ApiResult.Error -> res
        }
    }

    suspend fun fetchCategories(): ApiResult<List<CategoryDto>> {
        return safeCall { api.getCategories().categories }
    }

    suspend fun fetchBrands(): ApiResult<List<BrandDto>> {
        return safeCall { api.getBrands().brands }
    }

    // ---- Local Room Favorites ----

    fun observeFavorites(): Flow<List<FavoriteEntity>> =
        storeDao?.observeFavorites() ?: emptyFlow()

    fun isFavorite(productId: String): Flow<Boolean> =
        storeDao?.isFavorite(productId) ?: emptyFlow()

    suspend fun toggleFavorite(product: ProductDto) {
        val dao = storeDao ?: return
        val currentlyFav = dao.isFavorite(product.id).first()
        if (currentlyFav) {
            dao.deleteFavorite(product.id)
        } else {
            dao.upsertFavorite(
                FavoriteEntity(
                    productId = product.id,
                    slug = product.slug,
                    name = product.name,
                    category = product.category,
                    brand = product.brand,
                    shortDescription = product.shortDescription.orEmpty(),
                    imageUrl = product.httpsImages().firstOrNull()
                )
            )
        }
    }

    suspend fun removeFavorite(productId: String) {
        storeDao?.deleteFavorite(productId)
    }

    // ---- Local Room Enquiry Basket ----

    fun observeBasket(): Flow<List<BasketItemEntity>> =
        storeDao?.observeBasket() ?: emptyFlow()

    fun observeBasketCount(): Flow<Int> =
        storeDao?.observeBasketCount() ?: emptyFlow()

    suspend fun addOrUpdateBasketItem(product: ProductDto, quantityNote: String) {
        val dao = storeDao ?: return
        val normalizedNote = quantityNote.trim().ifBlank { "1 Parcel" }
        dao.upsertBasketItem(
            BasketItemEntity(
                productId = product.id,
                slug = product.slug,
                name = product.name,
                category = product.category,
                imageUrl = product.httpsImages().firstOrNull(),
                quantityNote = normalizedNote
            )
        )
    }

    suspend fun updateBasketQuantityNote(productId: String, quantityNote: String) {
        val dao = storeDao ?: return
        val normalizedNote = quantityNote.trim().ifBlank { "1 Parcel" }
        dao.updateQuantityNote(productId, normalizedNote)
    }

    suspend fun removeFromBasket(productId: String) {
        storeDao?.removeBasketItem(productId)
    }

    suspend fun clearBasket() {
        storeDao?.clearBasket()
    }

    private suspend inline fun <T> safeCall(crossinline block: suspend () -> T): ApiResult<T> {
        return try {
            ApiResult.Success(block())
        } catch (_: IOException) {
            ApiResult.Error("नेटवर्क उपलब्ध नहीं है। कृपया इंटरनेट जांचें और पुनः प्रयास करें।\nNetwork unavailable. Please check your connection and retry.")
        } catch (_: Exception) {
            ApiResult.Error("डेटा लोड करने में समस्या आई। कृपया पुनः प्रयास करें।\nUnable to load catalogue right now. Please retry.")
        }
    }
}

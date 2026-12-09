package com.bharatos.jayshankarstore.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface StoreApiService {
    @GET("api/public/products")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("brand") brand: String? = null,
        @Query("q") query: String? = null,
        @Query("featured") featured: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 24
    ): ProductsResponse

    @GET("api/public/categories")
    suspend fun getCategories(): CategoriesResponse

    @GET("api/public/brands")
    suspend fun getBrands(): BrandsResponse
}

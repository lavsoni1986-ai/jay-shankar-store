package com.bharatos.jayshankarstore.data.remote

import com.google.gson.annotations.SerializedName

data class ProductsResponse(
    @SerializedName("products")
    val products: List<ProductDto> = emptyList(),
    @SerializedName("pagination")
    val pagination: PaginationDto = PaginationDto()
)

data class PaginationDto(
    @SerializedName("page")
    val page: Int = 1,
    @SerializedName("limit")
    val limit: Int = 24,
    @SerializedName("total")
    val total: Int = 0,
    @SerializedName("totalPages")
    val totalPages: Int = 0
)

data class ProductDto(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("slug")
    val slug: String = "",
    @SerializedName("category")
    val category: String = "",
    @SerializedName("brand")
    val brand: String? = null,
    @SerializedName("shortDescription")
    val shortDescription: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("images")
    val images: List<String>? = null,
    @SerializedName("tags")
    val tags: List<String>? = null,
    @SerializedName("isWholesale")
    val isWholesale: Boolean = true,
    @SerializedName("isFeatured")
    val isFeatured: Boolean = false,
    @SerializedName("enquiryAvailable")
    val enquiryAvailable: Boolean = true
) {
    fun httpsImages(): List<String> =
        images.orEmpty().map { it.trim() }.filter { it.startsWith("https://") }
}

data class CategoriesResponse(
    @SerializedName("categories")
    val categories: List<CategoryDto> = emptyList()
)

data class CategoryDto(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("nameHindi")
    val nameHindi: String? = null,
    @SerializedName("slug")
    val slug: String = "",
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("icon")
    val icon: String? = null,
    @SerializedName("isCore")
    val isCore: Boolean = false,
    @SerializedName("color")
    val color: String? = null
)

data class BrandsResponse(
    @SerializedName("brands")
    val brands: List<BrandDto> = emptyList()
)

data class BrandDto(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("slug")
    val slug: String = "",
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("logoPlaceholder")
    val logoPlaceholder: String? = null,
    @SerializedName("logoUrl")
    val logoUrl: String? = null,
    @SerializedName("accentColor")
    val accentColor: String? = null
) {
    fun httpsLogoUrl(): String? =
        logoUrl?.trim()?.takeIf { it.startsWith("https://") }
}

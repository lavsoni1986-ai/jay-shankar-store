package com.bharatos.jayshankarstore.data.remote

data class ProductsResponse(
    val products: List<ProductDto> = emptyList(),
    val pagination: PaginationDto = PaginationDto()
)

data class PaginationDto(
    val page: Int = 1,
    val limit: Int = 24,
    val total: Int = 0,
    val totalPages: Int = 0
)

data class ProductDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val category: String = "",
    val brand: String? = null,
    val shortDescription: String? = null,
    val description: String? = null,
    val images: List<String>? = null,
    val tags: List<String>? = null,
    val isWholesale: Boolean = true,
    val isFeatured: Boolean = false,
    val enquiryAvailable: Boolean = true
) {
    fun httpsImages(): List<String> =
        images.orEmpty().map { it.trim() }.filter { it.startsWith("https://") }
}

data class CategoriesResponse(
    val categories: List<CategoryDto> = emptyList()
)

data class CategoryDto(
    val id: String = "",
    val name: String = "",
    val nameHindi: String? = null,
    val slug: String = "",
    val description: String? = null,
    val icon: String? = null,
    val isCore: Boolean = false,
    val color: String? = null
)

data class BrandsResponse(
    val brands: List<BrandDto> = emptyList()
)

data class BrandDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String? = null,
    val logoPlaceholder: String? = null,
    val logoUrl: String? = null,
    val accentColor: String? = null
) {
    fun httpsLogoUrl(): String? =
        logoUrl?.trim()?.takeIf { it.startsWith("https://") }
}

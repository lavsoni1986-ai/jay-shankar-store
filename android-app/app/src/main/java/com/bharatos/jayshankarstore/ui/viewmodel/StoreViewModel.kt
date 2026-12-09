package com.bharatos.jayshankarstore.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bharatos.jayshankarstore.JayShankarApp
import com.bharatos.jayshankarstore.data.local.BasketItemEntity
import com.bharatos.jayshankarstore.data.local.FavoriteEntity
import com.bharatos.jayshankarstore.data.remote.BrandDto
import com.bharatos.jayshankarstore.data.remote.CategoryDto
import com.bharatos.jayshankarstore.data.remote.ProductDto
import com.bharatos.jayshankarstore.data.repository.ApiResult
import com.bharatos.jayshankarstore.data.repository.StoreRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoreRepository =
        (application.applicationContext as JayShankarApp).repository

    val favorites: StateFlow<List<FavoriteEntity>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val basketItems: StateFlow<List<BasketItemEntity>> = repository.observeBasket()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val basketCount: StateFlow<Int> = repository.observeBasketCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    var isHomeLoading by mutableStateOf(false)
        private set
    var homeError by mutableStateOf<String?>(null)
        private set
    var featuredProducts by mutableStateOf<List<ProductDto>>(emptyList())
        private set
    var categories by mutableStateOf<List<CategoryDto>>(emptyList())
        private set
    var brands by mutableStateOf<List<BrandDto>>(emptyList())
        private set

    var isCatalogLoading by mutableStateOf(false)
        private set
    var isCatalogLoadingMore by mutableStateOf(false)
        private set
    var catalogError by mutableStateOf<String?>(null)
        private set
    var catalogProducts by mutableStateOf<List<ProductDto>>(emptyList())
        private set
    var catalogPage by mutableStateOf(1)
        private set
    var catalogTotalPages by mutableStateOf(1)
        private set
    var catalogTotal by mutableStateOf(0)
        private set

    var selectedCategory by mutableStateOf<String?>(null)
        private set
    var selectedBrand by mutableStateOf<String?>(null)
        private set
    var searchQuery by mutableStateOf("")
        private set

    private var homeLoadedOnce = false
    private var catalogLoadedOnce = false

    fun ensureHomeLoaded() {
        if (homeLoadedOnce || isHomeLoading) return
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            isHomeLoading = true
            homeError = null

            val featDeferred = async { repository.fetchProducts(featured = true, page = 1, limit = 12) }
            val catDeferred = async { repository.fetchCategories() }
            val brandDeferred = async { repository.fetchBrands() }

            val featRes = featDeferred.await()
            val catRes = catDeferred.await()
            val brandRes = brandDeferred.await()

            var firstError: String? = null
            when (featRes) {
                is ApiResult.Success -> featuredProducts = featRes.data.products
                is ApiResult.Error -> firstError = featRes.message
            }
            when (catRes) {
                is ApiResult.Success -> categories = catRes.data
                is ApiResult.Error -> if (firstError == null) firstError = catRes.message
            }
            when (brandRes) {
                is ApiResult.Success -> brands = brandRes.data
                is ApiResult.Error -> if (firstError == null) firstError = brandRes.message
            }

            homeError = if (featuredProducts.isEmpty() && categories.isEmpty() && brands.isEmpty()) {
                firstError
            } else {
                null
            }
            homeLoadedOnce = homeError == null
            isHomeLoading = false
        }
    }

    fun ensureCatalogLoaded() {
        if (catalogLoadedOnce || isCatalogLoading) return
        loadCatalog(reset = true)
    }

    fun applyCatalogFilters(
        category: String? = selectedCategory,
        brand: String? = selectedBrand,
        query: String = searchQuery
    ) {
        selectedCategory = category
        selectedBrand = brand
        searchQuery = query
        loadCatalog(reset = true)
    }

    fun resetCatalogFilters() {
        selectedCategory = null
        selectedBrand = null
        searchQuery = ""
        loadCatalog(reset = true)
    }

    fun loadCatalog(reset: Boolean) {
        if (reset && isCatalogLoading) return
        if (!reset && (isCatalogLoadingMore || catalogPage >= catalogTotalPages)) return

        val targetPage = if (reset) 1 else catalogPage + 1
        viewModelScope.launch {
            if (reset) {
                isCatalogLoading = true
                catalogError = null
            } else {
                isCatalogLoadingMore = true
            }

            when (
                val res = repository.fetchProducts(
                    category = selectedCategory,
                    brand = selectedBrand,
                    query = searchQuery,
                    page = targetPage,
                    limit = 24
                )
            ) {
                is ApiResult.Success -> {
                    catalogPage = res.data.pagination.page
                    catalogTotalPages = res.data.pagination.totalPages
                    catalogTotal = res.data.pagination.total
                    catalogProducts = if (reset) {
                        res.data.products
                    } else {
                        (catalogProducts + res.data.products).distinctBy { it.id }
                    }
                    catalogError = null
                    catalogLoadedOnce = true
                }
                is ApiResult.Error -> {
                    if (reset) {
                        catalogError = res.message
                    }
                }
            }

            isCatalogLoading = false
            isCatalogLoadingMore = false
        }
    }

    fun findProductInMemory(slug: String): ProductDto? {
        return catalogProducts.firstOrNull { it.slug == slug }
            ?: featuredProducts.firstOrNull { it.slug == slug }
    }

    fun findLocalSavedProduct(slug: String): ProductDto? {
        favorites.value.firstOrNull { it.slug == slug }?.let { fav ->
            return ProductDto(
                id = fav.productId,
                name = fav.name,
                slug = fav.slug,
                category = fav.category,
                brand = fav.brand,
                shortDescription = fav.shortDescription,
                description = fav.shortDescription,
                images = listOfNotNull(fav.imageUrl),
                isWholesale = true,
                enquiryAvailable = true
            )
        }
        basketItems.value.firstOrNull { it.slug == slug }?.let { item ->
            return ProductDto(
                id = item.productId,
                name = item.name,
                slug = item.slug,
                category = item.category,
                images = listOfNotNull(item.imageUrl),
                isWholesale = true,
                enquiryAvailable = true
            )
        }
        return null
    }

    suspend fun fetchProductBySlug(slug: String): ApiResult<ProductDto?> {
        findProductInMemory(slug)?.let { return ApiResult.Success(it) }
        return when (val remote = repository.fetchProductBySlug(slug)) {
            is ApiResult.Success -> {
                if (remote.data != null) remote else ApiResult.Success(findLocalSavedProduct(slug))
            }
            is ApiResult.Error -> {
                val localFallback = findLocalSavedProduct(slug)
                if (localFallback != null) ApiResult.Success(localFallback) else remote
            }
        }
    }

    fun isFavorite(productId: String): Flow<Boolean> = repository.isFavorite(productId)

    fun toggleFavorite(product: ProductDto) {
        viewModelScope.launch { repository.toggleFavorite(product) }
    }

    fun removeFavorite(productId: String) {
        viewModelScope.launch { repository.removeFavorite(productId) }
    }

    fun addOrUpdateBasketItem(product: ProductDto, quantityNote: String) {
        viewModelScope.launch { repository.addOrUpdateBasketItem(product, quantityNote) }
    }

    fun updateBasketQuantityNote(productId: String, quantityNote: String) {
        viewModelScope.launch { repository.updateBasketQuantityNote(productId, quantityNote) }
    }

    fun removeFromBasket(productId: String) {
        viewModelScope.launch { repository.removeFromBasket(productId) }
    }

    fun clearBasket() {
        viewModelScope.launch { repository.clearBasket() }
    }
}

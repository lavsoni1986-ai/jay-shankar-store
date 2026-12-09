package com.bharatos.jayshankarstore

import com.bharatos.jayshankarstore.data.remote.NetworkModule
import com.bharatos.jayshankarstore.data.repository.ApiResult
import com.bharatos.jayshankarstore.data.repository.StoreRepository
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StoreApiRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: StoreRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = NetworkModule.createApiService(baseUrl = server.url("/").toString())
        repository = StoreRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun fetchProducts_parsesNullableFieldsAndFiltersHttpsImages() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "products": [
                    {
                      "id": "p1",
                      "name": "V-Gold Saree",
                      "slug": "v-gold-saree",
                      "category": "blouse",
                      "brand": null,
                      "shortDescription": null,
                      "description": "Festive saree",
                      "images": ["https://res.cloudinary.com/demo/a.jpg", "http://insecure.example/b.jpg"],
                      "tags": null,
                      "isWholesale": true,
                      "isFeatured": true,
                      "enquiryAvailable": true
                    }
                  ],
                  "pagination": { "page": 1, "limit": 24, "total": 1, "totalPages": 1 }
                }
                """.trimIndent()
            )
        )

        val res = repository.fetchProducts(category = "blouse", page = 1, limit = 99)
        assertTrue(res is ApiResult.Success)
        val data = (res as ApiResult.Success).data
        assertEquals(1, data.products.size)
        val product = data.products.first()
        assertNull(product.brand)
        assertEquals(listOf("https://res.cloudinary.com/demo/a.jpg"), product.httpsImages())

        val req = server.takeRequest()
        assertTrue(req.path!!.contains("category=blouse"))
        assertTrue(req.path!!.contains("limit=50"))
    }

    @Test
    fun fetchCategoriesAndBrands_parseValidPayloads() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {"categories":[{"id":"c1","name":"Hosiery","nameHindi":"होजरी","slug":"hosiery","isCore":true}]}
                """.trimIndent()
            )
        )
        server.enqueue(
            MockResponse().setBody(
                """
                {"brands":[{"id":"b1","name":"Lux","slug":"lux","logoPlaceholder":"LUX","logoUrl":"http://bad.example/l.png"}]}
                """.trimIndent()
            )
        )

        val cats = repository.fetchCategories()
        assertTrue(cats is ApiResult.Success)
        assertEquals("होजरी", (cats as ApiResult.Success).data.first().nameHindi)

        val brands = repository.fetchBrands()
        assertTrue(brands is ApiResult.Success)
        assertNull((brands as ApiResult.Success).data.first().httpsLogoUrl())
    }

    @Test
    fun fetchProducts_returnsErrorOnHttp500() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))
        val res = repository.fetchProducts()
        assertTrue(res is ApiResult.Error)
    }
}

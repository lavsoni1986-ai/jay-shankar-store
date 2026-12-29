package com.bharatos.jayshankarstore

import com.bharatos.jayshankarstore.data.remote.BrandDto
import com.bharatos.jayshankarstore.data.remote.BrandsResponse
import com.bharatos.jayshankarstore.data.remote.CategoriesResponse
import com.bharatos.jayshankarstore.data.remote.CategoryDto
import com.bharatos.jayshankarstore.data.remote.ProductDto
import com.bharatos.jayshankarstore.data.remote.ProductsResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreDtosGsonTest {

    private val gson = Gson()

    @Test
    fun `deserializes ProductsResponse with nested pagination and nullable fields`() {
        val json = """
            {
              "products": [
                {
                  "id": "p-101",
                  "name": "V-Gold Cotton Saree",
                  "slug": "v-gold-cotton-saree",
                  "category": "sarees",
                  "brand": "V-Gold",
                  "shortDescription": "Wholesale 6-piece box",
                  "description": "Pure cotton saree wholesale pack",
                  "images": ["https://res.cloudinary.com/demo/image/upload/saree.jpg", "http://insecure.example/x.jpg"],
                  "tags": ["cotton", "wholesale"],
                  "isWholesale": true,
                  "isFeatured": true,
                  "enquiryAvailable": true
                },
                {
                  "id": "p-102",
                  "name": "Kids Frock",
                  "slug": "kids-frock",
                  "category": "kids",
                  "brand": null,
                  "shortDescription": null,
                  "description": null,
                  "images": null,
                  "tags": null,
                  "isWholesale": true,
                  "isFeatured": false,
                  "enquiryAvailable": false
                }
              ],
              "pagination": {
                "page": 1,
                "limit": 24,
                "total": 2,
                "totalPages": 1
              }
            }
        """.trimIndent()

        val response = gson.fromJson(json, ProductsResponse::class.java)
        assertEquals(2, response.products.size)
        assertEquals(1, response.pagination.page)
        assertEquals(24, response.pagination.limit)
        assertEquals(2, response.pagination.total)
        assertEquals(1, response.pagination.totalPages)

        val first: ProductDto = response.products[0]
        assertEquals("p-101", first.id)
        assertEquals("V-Gold Cotton Saree", first.name)
        assertEquals("V-Gold", first.brand)
        assertTrue(first.isFeatured)
        assertEquals(listOf("https://res.cloudinary.com/demo/image/upload/saree.jpg"), first.httpsImages())
        assertEquals(listOf("cotton", "wholesale"), first.tags)

        val second: ProductDto = response.products[1]
        assertNull(second.brand)
        assertNull(second.shortDescription)
        assertFalse(second.isFeatured)
        assertFalse(second.enquiryAvailable)
        assertTrue(second.httpsImages().isEmpty())
    }

    @Test
    fun `deserializes CategoriesResponse with Hindi names and optional fields`() {
        val json = """
            {
              "categories": [
                {
                  "id": "cat-1",
                  "name": "Sarees",
                  "nameHindi": "साड़ियाँ",
                  "slug": "sarees",
                  "description": "Wholesale sarees",
                  "icon": "saree",
                  "isCore": true,
                  "color": "#B77B50"
                },
                {
                  "id": "cat-2",
                  "name": "Shirts",
                  "nameHindi": null,
                  "slug": "shirts",
                  "description": null,
                  "icon": null,
                  "isCore": false,
                  "color": null
                }
              ]
            }
        """.trimIndent()

        val response = gson.fromJson(json, CategoriesResponse::class.java)
        assertEquals(2, response.categories.size)
        val first: CategoryDto = response.categories[0]
        assertEquals("साड़ियाँ", first.nameHindi)
        assertTrue(first.isCore)
        assertEquals("#B77B50", first.color)

        val second: CategoryDto = response.categories[1]
        assertNull(second.nameHindi)
        assertFalse(second.isCore)
    }

    @Test
    fun `deserializes BrandsResponse and filters non-https logoUrl`() {
        val json = """
            {
              "brands": [
                {
                  "id": "br-1",
                  "name": "Jay Shankar",
                  "slug": "jay-shankar",
                  "description": "In-house label",
                  "logoPlaceholder": "JS",
                  "logoUrl": "https://res.cloudinary.com/demo/image/upload/logo.png",
                  "accentColor": "#242426"
                },
                {
                  "id": "br-2",
                  "name": "Classic",
                  "slug": "classic",
                  "description": null,
                  "logoPlaceholder": null,
                  "logoUrl": "http://insecure.example/logo.png",
                  "accentColor": null
                }
              ]
            }
        """.trimIndent()

        val response = gson.fromJson(json, BrandsResponse::class.java)
        assertEquals(2, response.brands.size)
        val first: BrandDto = response.brands[0]
        assertEquals("https://res.cloudinary.com/demo/image/upload/logo.png", first.httpsLogoUrl())
        val second: BrandDto = response.brands[1]
        assertNull(second.httpsLogoUrl())
    }
}

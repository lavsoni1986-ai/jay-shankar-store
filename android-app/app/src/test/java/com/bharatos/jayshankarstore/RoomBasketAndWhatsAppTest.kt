package com.bharatos.jayshankarstore

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.bharatos.jayshankarstore.data.local.AppDatabase
import com.bharatos.jayshankarstore.data.local.BasketItemEntity
import com.bharatos.jayshankarstore.data.local.StoreDao
import com.bharatos.jayshankarstore.data.remote.BrandsResponse
import com.bharatos.jayshankarstore.data.remote.CategoriesResponse
import com.bharatos.jayshankarstore.data.remote.ProductDto
import com.bharatos.jayshankarstore.data.remote.ProductsResponse
import com.bharatos.jayshankarstore.data.remote.StoreApiService
import com.bharatos.jayshankarstore.data.repository.StoreRepository
import com.bharatos.jayshankarstore.util.WhatsAppHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomBasketAndWhatsAppTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var dao: StoreDao
    private lateinit var repository: StoreRepository

    private val dummyApi = object : StoreApiService {
        override suspend fun getProducts(
            category: String?,
            brand: String?,
            query: String?,
            featured: Boolean?,
            page: Int,
            limit: Int
        ): ProductsResponse = ProductsResponse()

        override suspend fun getCategories(): CategoriesResponse = CategoriesResponse()
        override suspend fun getBrands(): BrandsResponse = BrandsResponse()
    }

    private fun sampleProduct(
        id: String = "prod-1",
        name: String = "Cotton Kurta Set",
        slug: String = "cotton-kurta-set",
        category: String = "Men's Wear",
        brand: String? = "Jay Shankar",
        shortDescription: String? = "Wholesale pack of 6",
        image: String = "https://jay-shankar-store.vercel.app/images/kurta.jpg"
    ) = ProductDto(
        id = id,
        name = name,
        slug = slug,
        category = category,
        brand = brand,
        shortDescription = shortDescription,
        images = listOf(image)
    )

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.storeDao()
        repository = StoreRepository(dummyApi, dao)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `01 favorite insert and retrieve`() = runBlocking {
        val product = sampleProduct()
        repository.toggleFavorite(product)

        val favorites = dao.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("prod-1", favorites[0].productId)
        assertEquals("Cotton Kurta Set", favorites[0].name)
        assertTrue(dao.isFavorite("prod-1").first())
    }

    @Test
    fun `02 favorite delete removes item`() = runBlocking {
        val product = sampleProduct()
        repository.toggleFavorite(product)
        assertTrue(dao.isFavorite("prod-1").first())

        repository.toggleFavorite(product)
        assertFalse(dao.isFavorite("prod-1").first())
        assertTrue(dao.observeFavorites().first().isEmpty())
    }

    @Test
    fun `03 database file reopen persists favorites and basket`() = runBlocking {
        val dbName = "reopen_persistence_test_${System.currentTimeMillis()}.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val firstDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val firstRepo = StoreRepository(dummyApi, firstDb.storeDao())
        firstRepo.toggleFavorite(sampleProduct(id = "fav-reopen", name = "Banarasi Saree"))
        firstRepo.addOrUpdateBasketItem(
            sampleProduct(id = "bsk-reopen", name = "Kids Hoodie"),
            quantityNote = "2 boxes"
        )
        firstDb.close()

        val secondDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val favorites = secondDb.storeDao().observeFavorites().first()
            val basket = secondDb.storeDao().observeBasket().first()
            assertEquals(1, favorites.size)
            assertEquals("Banarasi Saree", favorites[0].name)
            assertEquals(1, basket.size)
            assertEquals("Kids Hoodie", basket[0].name)
            assertEquals("2 boxes", basket[0].quantityNote)
        } finally {
            secondDb.close()
            File(dbFile.path).delete()
        }
    }

    @Test
    fun `04 basket insert stores item and note`() = runBlocking {
        val product = sampleProduct(id = "prod-2", name = "Formal Shirt", slug = "formal-shirt")
        repository.addOrUpdateBasketItem(product, quantityNote = "10 pcs")

        val items = dao.observeBasket().first()
        assertEquals(1, items.size)
        assertEquals("prod-2", items[0].productId)
        assertEquals("Formal Shirt", items[0].name)
        assertEquals("10 pcs", items[0].quantityNote)
    }

    @Test
    fun `05 duplicate basket product updates without creating duplicate row`() = runBlocking {
        val product = sampleProduct(id = "prod-dup", name = "Denim Jeans")
        repository.addOrUpdateBasketItem(product, quantityNote = "1 dozen")
        repository.addOrUpdateBasketItem(product, quantityNote = "3 dozen")

        val items = dao.observeBasket().first()
        assertEquals(1, items.size)
        assertEquals("3 dozen", items[0].quantityNote)
    }

    @Test
    fun `06 update basket quantity note updates existing row`() = runBlocking {
        val product = sampleProduct(id = "prod-qty", name = "T-Shirt Pack")
        repository.addOrUpdateBasketItem(product, quantityNote = "5 pcs")
        repository.updateBasketQuantityNote("prod-qty", "25 pcs assorted")

        val items = dao.observeBasket().first()
        assertEquals(1, items.size)
        assertEquals("25 pcs assorted", items[0].quantityNote)
    }

    @Test
    fun `07 remove basket item deletes only targeted item`() = runBlocking {
        repository.addOrUpdateBasketItem(sampleProduct(id = "p1", name = "Item 1"), "1 set")
        repository.addOrUpdateBasketItem(sampleProduct(id = "p2", name = "Item 2"), "2 sets")

        repository.removeFromBasket("p1")

        val items = dao.observeBasket().first()
        assertEquals(1, items.size)
        assertEquals("p2", items[0].productId)
    }

    @Test
    fun `08 clear basket removes all items`() = runBlocking {
        repository.addOrUpdateBasketItem(sampleProduct(id = "p1", name = "Item 1"), "1 set")
        repository.addOrUpdateBasketItem(sampleProduct(id = "p2", name = "Item 2"), "2 sets")

        repository.clearBasket()

        assertTrue(dao.observeBasket().first().isEmpty())
        assertEquals(0, dao.observeBasketCount().first())
    }

    @Test
    fun `09 basket count flow updates across insert duplicate and delete`() = runBlocking {
        assertEquals(0, dao.observeBasketCount().first())

        repository.addOrUpdateBasketItem(sampleProduct(id = "c1"), "1")
        assertEquals(1, dao.observeBasketCount().first())

        repository.addOrUpdateBasketItem(sampleProduct(id = "c1"), "2")
        assertEquals(1, dao.observeBasketCount().first())

        repository.addOrUpdateBasketItem(sampleProduct(id = "c2"), "5")
        assertEquals(2, dao.observeBasketCount().first())

        repository.removeFromBasket("c1")
        assertEquals(1, dao.observeBasketCount().first())
    }

    @Test
    fun `10 combined WhatsApp message includes numbered items and quantity notes`() {
        val items = listOf(
            BasketItemEntity(
                productId = "w1",
                slug = "kurta-1",
                name = "Cotton Kurta",
                category = "Men's Wear",
                imageUrl = null,
                quantityNote = "2 dozen",
                addedAt = 100L
            ),
            BasketItemEntity(
                productId = "w2",
                slug = "frock-2",
                name = "Kids Party Frock",
                category = "Kids Wear",
                imageUrl = null,
                quantityNote = "",
                addedAt = 200L
            )
        )

        val message = WhatsAppHelper.buildCombinedEnquiryMessage(items)
        assertNotNull(message)
        val text = message!!
        assertTrue(text.contains("Jay Shankar Readymade Store"))
        assertTrue(text.contains("1. Cotton Kurta"))
        assertTrue(text.contains("Quantity: 2 dozen"))
        assertTrue(text.contains("2. Kids Party Frock"))
        assertTrue(text.contains("Quantity: 1 Parcel"))
        assertTrue(text.contains("Thank you."))
    }

    @Test
    fun `11 combined WhatsApp URL encodes Hindi spaces and special characters`() {
        val items = listOf(
            BasketItemEntity(
                productId = "h1",
                slug = "hindi-item",
                name = "कॉटन कुर्ता & शर्ट",
                category = "Men's & Kids",
                imageUrl = null,
                quantityNote = "10 पीस + GST?",
                addedAt = 100L
            )
        )

        val url = WhatsAppHelper.buildCombinedEnquiryUrl(items)
        assertNotNull(url)
        val rawUrl = url!!
        assertTrue(rawUrl.startsWith("https://wa.me/917000766562?text="))
        val encodedQuery = rawUrl.substringAfter("?text=")
        assertFalse(encodedQuery.contains(" "))
        assertFalse(encodedQuery.contains("\n"))
        val decoded = URLDecoder.decode(encodedQuery, StandardCharsets.UTF_8.name())
        assertTrue(decoded.contains("कॉटन कुर्ता & शर्ट"))
        assertTrue(decoded.contains("10 पीस + GST?"))
    }

    @Test
    fun `12 empty basket returns null for combined WhatsApp message and URL`() {
        assertNull(WhatsAppHelper.buildCombinedEnquiryMessage(emptyList()))
        assertNull(WhatsAppHelper.buildCombinedEnquiryUrl(emptyList()))
    }
}

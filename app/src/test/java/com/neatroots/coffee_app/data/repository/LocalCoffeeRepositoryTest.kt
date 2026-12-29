package com.neatroots.coffee_app.data.repository

import com.neatroots.coffee_app.domain.model.CoffeeCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCoffeeRepositoryTest {

    private val repository = LocalCoffeeRepository()

    @Test
    fun catalog_hasAtLeastTwentyUniqueCoffees() = runBlocking {
        val products = repository.observeProducts().first()

        assertTrue("Expected at least 26 coffees, got ${products.size}", products.size >= 26)
        assertEquals(products.size, products.map { it.id }.distinct().size)
        assertTrue(products.all { it.basePriceInr > 0.0 })
        assertTrue(products.all { it.name.isNotBlank() && it.ingredients.isNotEmpty() })
    }

    @Test
    fun catalog_coversAllSevenCategories() = runBlocking {
        val categoriesPresent = repository.observeProducts().first().map { it.category }.toSet()
        assertEquals(CoffeeCategory.entries.toSet(), categoriesPresent)
    }

    @Test
    fun getProductById_returnsMatchingOrNull() = runBlocking {
        val found = repository.getProductById(1)
        assertNotNull(found)
        assertEquals("Classic Espresso", found?.name)

        val missing = repository.getProductById(9999)
        assertNull(missing)
    }
}

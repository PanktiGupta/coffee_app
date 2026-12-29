package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CoffeeCategory
import com.neatroots.coffee_app.domain.model.CoffeeProduct
import com.neatroots.coffee_app.domain.model.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterCoffeesUseCaseTest {

    private val useCase = FilterCoffeesUseCase()

    private val sampleProducts = listOf(
        CoffeeProduct(
            id = 1,
            name = "Classic Espresso",
            shortDescription = "Bold single shot",
            fullDescription = "Rich crema espresso",
            basePriceInr = 140.0,
            category = CoffeeCategory.ESPRESSO,
            imageRes = 0,
            ingredients = listOf("Arabica Espresso"),
            isPopular = true,
        ),
        CoffeeProduct(
            id = 2,
            name = "Vanilla Latte",
            shortDescription = "Silky steamed milk",
            fullDescription = "Sweet vanilla latte",
            basePriceInr = 240.0,
            category = CoffeeCategory.LATTE,
            imageRes = 0,
            ingredients = listOf("Espresso", "Steamed Milk", "Vanilla Syrup"),
            isNewArrival = true,
        ),
        CoffeeProduct(
            id = 3,
            name = "Dark Mocha",
            shortDescription = "Rich cocoa blend",
            fullDescription = "Chocolate espresso drink",
            basePriceInr = 280.0,
            category = CoffeeCategory.MOCHA,
            imageRes = 0,
            ingredients = listOf("Espresso", "Dark Chocolate", "Steamed Milk"),
            isBestSeller = true,
        ),
        CoffeeProduct(
            id = 4,
            name = "Iced Cold Brew",
            shortDescription = "Slow-steeped chilled coffee",
            fullDescription = "18-hour cold brew",
            basePriceInr = 200.0,
            category = CoffeeCategory.COLD_COFFEE,
            imageRes = 0,
            ingredients = listOf("Cold Brew", "Ice"),
            isNewArrival = true,
            isPopular = true,
        ),
    )

    @Test
    fun searchByName_isCaseInsensitive() {
        val result = useCase(sampleProducts, query = "mocha")
        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun searchByIngredient_findsMatchingProducts() {
        val result = useCase(sampleProducts, query = "vanilla")
        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun searchByCategoryName_matchesCategory() {
        val result = useCase(sampleProducts, query = "cold coffee")
        assertEquals(listOf(4), result.map { it.id })
    }

    @Test
    fun filterByCategory_returnsOnlyMatchingCategory() {
        val result = useCase(sampleProducts, selectedCategory = CoffeeCategory.LATTE)
        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun noMatchingQuery_returnsEmptyList() {
        val result = useCase(sampleProducts, query = "matcha green tea")
        assertTrue(result.isEmpty())
    }

    @Test
    fun sortByPriceLowToHigh_ordersAscending() {
        val result = useCase(sampleProducts, sortOption = SortOption.PRICE_LOW_TO_HIGH)
        assertEquals(listOf(140.0, 200.0, 240.0, 280.0), result.map { it.basePriceInr })
    }

    @Test
    fun sortByPriceHighToLow_ordersDescending() {
        val result = useCase(sampleProducts, sortOption = SortOption.PRICE_HIGH_TO_LOW)
        assertEquals(listOf(280.0, 240.0, 200.0, 140.0), result.map { it.basePriceInr })
    }

    @Test
    fun sortByNewArrivals_placesNewItemsFirst() {
        val result = useCase(sampleProducts, sortOption = SortOption.NEW_ARRIVALS)
        assertTrue(result.take(2).all { it.isNewArrival })
    }

    @Test
    fun combinedCategoryAndQuery_filtersBoth() {
        val result = useCase(
            products = sampleProducts,
            query = "ice",
            selectedCategory = CoffeeCategory.MOCHA,
        )
        assertTrue(result.isEmpty())
    }
}

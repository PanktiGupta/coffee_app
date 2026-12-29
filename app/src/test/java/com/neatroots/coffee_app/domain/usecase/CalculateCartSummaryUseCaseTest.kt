package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeSize
import com.neatroots.coffee_app.domain.model.MilkOption
import com.neatroots.coffee_app.domain.model.SugarLevel
import com.neatroots.coffee_app.domain.model.buildCustomizationKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateCartSummaryUseCaseTest {

    private val useCase = CalculateCartSummaryUseCase()

    @Test
    fun emptyCart_returnsZeroTotals() {
        val summary = useCase(emptyList())
        assertTrue(summary.isEmpty)
        assertEquals(0, summary.totalQuantity)
        assertEquals(0.0, summary.subtotalInr, 0.001)
        assertEquals(0.0, summary.taxInr, 0.001)
        assertEquals(0.0, summary.deliveryFeeInr, 0.001)
        assertEquals(0.0, summary.totalInr, 0.001)
    }

    @Test
    fun belowFreeDeliveryThreshold_addsGstAndDeliveryFee() {
        val items = listOf(
            CartItem(
                id = 1,
                productId = 1,
                productName = "Classic Espresso",
                productImageRes = 0,
                customization = CoffeeCustomization(quantity = 2),
                unitPriceInr = 170.0, // line = 340
            ),
        )
        val summary = useCase(items)
        // Subtotal: 340, GST 5%: 17, Delivery: 40, Total: 397
        assertEquals(2, summary.totalQuantity)
        assertEquals(340.0, summary.subtotalInr, 0.001)
        assertEquals(17.0, summary.taxInr, 0.001)
        assertEquals(40.0, summary.deliveryFeeInr, 0.001)
        assertFalse(summary.qualifiesForFreeDelivery)
        assertEquals(397.0, summary.totalInr, 0.001)
    }

    @Test
    fun atOrAboveFreeDeliveryThreshold_waivesDeliveryFee() {
        val items = listOf(
            CartItem(
                id = 1,
                productId = 4,
                productName = "Classic Cappuccino",
                productImageRes = 0,
                customization = CoffeeCustomization(quantity = 2),
                unitPriceInr = 260.0, // line = 520
            ),
        )
        val summary = useCase(items)
        // Subtotal: 520, GST 5%: 26, Delivery: 0, Total: 546
        assertEquals(520.0, summary.subtotalInr, 0.001)
        assertEquals(26.0, summary.taxInr, 0.001)
        assertEquals(0.0, summary.deliveryFeeInr, 0.001)
        assertTrue(summary.qualifiesForFreeDelivery)
        assertEquals(546.0, summary.totalInr, 0.001)
    }

    @Test
    fun customizationKey_mergesDuplicatesAndSeparatesDifferentOptions() {
        val c1 = CoffeeCustomization(size = CoffeeSize.MEDIUM, milk = MilkOption.OAT, sugarLevel = SugarLevel.LESS)
        val c2 = CoffeeCustomization(size = CoffeeSize.MEDIUM, milk = MilkOption.OAT, sugarLevel = SugarLevel.LESS, quantity = 4)
        val c3 = CoffeeCustomization(size = CoffeeSize.LARGE, milk = MilkOption.OAT, sugarLevel = SugarLevel.LESS)

        assertEquals(buildCustomizationKey(5, c1), buildCustomizationKey(5, c2))
        assertNotEquals(buildCustomizationKey(5, c1), buildCustomizationKey(5, c3))
        assertNotEquals(buildCustomizationKey(5, c1), buildCustomizationKey(6, c1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeUnitPrice_throwsIllegalArgumentException() {
        useCase(
            listOf(
                CartItem(1, 1, "Bad Item", 0, CoffeeCustomization(), unitPriceInr = -10.0),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidQuantity_throwsIllegalArgumentException() {
        useCase(
            listOf(
                CartItem(1, 1, "Bad Qty", 0, CoffeeCustomization(quantity = 0), unitPriceInr = 100.0),
            ),
        )
    }
}

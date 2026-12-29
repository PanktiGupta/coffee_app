package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.CoffeeSize
import com.neatroots.coffee_app.domain.model.MilkOption
import com.neatroots.coffee_app.domain.model.SugarLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateCoffeePriceUseCaseTest {

    private val useCase = CalculateCoffeePriceUseCase()

    @Test
    fun basePrice_smallRegularNoExtras_returnsBasePrice() {
        val customization = CoffeeCustomization(
            size = CoffeeSize.SMALL,
            milk = MilkOption.REGULAR,
            sugarLevel = SugarLevel.NONE,
            extraEspressoShot = false,
            extraWhippedCream = false,
            quantity = 1,
        )

        val unitPrice = useCase.calculateUnitPrice(200.0, customization)
        val totalPrice = useCase.calculateTotalPrice(200.0, customization)

        assertEquals(200.0, unitPrice, 0.001)
        assertEquals(200.0, totalPrice, 0.001)
    }

    @Test
    fun allCustomizations_addsSizeMilkAndExtrasCorrectly() {
        val customization = CoffeeCustomization(
            size = CoffeeSize.LARGE,        // +60
            milk = MilkOption.ALMOND,       // +50
            sugarLevel = SugarLevel.LESS,   // +0
            extraEspressoShot = true,       // +45
            extraWhippedCream = true,       // +35
            quantity = 3,
        )

        val unitPrice = useCase.calculateUnitPrice(210.0, customization)
        val totalPrice = useCase.calculateTotalPrice(210.0, customization)

        assertEquals(400.0, unitPrice, 0.001)
        assertEquals(1200.0, totalPrice, 0.001)
    }

    @Test
    fun mediumOatMilk_addsSeventyInr() {
        val customization = CoffeeCustomization(
            size = CoffeeSize.MEDIUM,   // +30
            milk = MilkOption.OAT,      // +40
            quantity = 2,
        )

        assertEquals(270.0, useCase.calculateUnitPrice(200.0, customization), 0.001)
        assertEquals(540.0, useCase.calculateTotalPrice(200.0, customization), 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeBasePrice_throwsIllegalArgumentException() {
        useCase.calculateUnitPrice(-50.0, CoffeeCustomization())
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroQuantity_throwsIllegalArgumentException() {
        useCase.calculateTotalPrice(150.0, CoffeeCustomization(quantity = 0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun quantityAboveMax_throwsIllegalArgumentException() {
        useCase.calculateTotalPrice(150.0, CoffeeCustomization(quantity = 21))
    }
}

package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CoffeeCustomization

class CalculateCoffeePriceUseCase {

    fun calculateUnitPrice(
        basePriceInr: Double,
        customization: CoffeeCustomization,
    ): Double {
        require(basePriceInr >= 0.0) { "Base price cannot be negative: $basePriceInr" }

        val shotExtra = if (customization.extraEspressoShot) EXTRA_SHOT_PRICE_INR else 0.0
        val creamExtra = if (customization.extraWhippedCream) EXTRA_WHIPPED_CREAM_PRICE_INR else 0.0

        return basePriceInr +
            customization.size.extraPriceInr +
            customization.milk.extraPriceInr +
            shotExtra +
            creamExtra
    }

    fun calculateTotalPrice(
        basePriceInr: Double,
        customization: CoffeeCustomization,
    ): Double {
        require(customization.quantity in MIN_QUANTITY..MAX_QUANTITY) {
            "Quantity must be between $MIN_QUANTITY and $MAX_QUANTITY, got ${customization.quantity}"
        }
        return calculateUnitPrice(basePriceInr, customization) * customization.quantity
    }

    companion object {
        const val EXTRA_SHOT_PRICE_INR = 45.0
        const val EXTRA_WHIPPED_CREAM_PRICE_INR = 35.0
        const val MIN_QUANTITY = 1
        const val MAX_QUANTITY = 20
    }
}

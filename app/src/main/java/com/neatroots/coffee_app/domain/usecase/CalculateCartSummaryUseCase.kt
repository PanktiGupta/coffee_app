package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CartSummary
import kotlin.math.roundToInt

/**
 * Computes consistent INR cart totals:
 * - GST / Tax: 5% of subtotal, rounded to nearest rupee.
 * - Delivery fee: ₹40 flat, waived (₹0) when subtotal >= ₹499 or cart is empty.
 */
class CalculateCartSummaryUseCase {

    operator fun invoke(items: List<CartItem>): CartSummary {
        if (items.isEmpty()) return CartSummary()

        items.forEach { item ->
            require(item.unitPriceInr >= 0.0) { "Unit price cannot be negative: ${item.unitPriceInr}" }
            require(item.customization.quantity in CalculateCoffeePriceUseCase.MIN_QUANTITY..CalculateCoffeePriceUseCase.MAX_QUANTITY) {
                "Invalid quantity ${item.customization.quantity} for ${item.productName}"
            }
        }

        val subtotal = items.sumOf { it.lineTotalInr }
        val tax = (subtotal * GST_RATE).roundToInt().toDouble()
        val deliveryFee = if (subtotal >= FREE_DELIVERY_THRESHOLD_INR) 0.0 else STANDARD_DELIVERY_FEE_INR
        val totalQuantity = items.sumOf { it.customization.quantity }

        return CartSummary(
            items = items,
            totalQuantity = totalQuantity,
            subtotalInr = subtotal,
            taxInr = tax,
            deliveryFeeInr = deliveryFee,
            totalInr = subtotal + tax + deliveryFee,
        )
    }

    companion object {
        const val GST_RATE = 0.05
        const val STANDARD_DELIVERY_FEE_INR = 40.0
        const val FREE_DELIVERY_THRESHOLD_INR = 499.0
    }
}

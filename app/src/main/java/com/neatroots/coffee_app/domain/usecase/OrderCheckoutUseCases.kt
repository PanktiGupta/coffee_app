package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CheckoutTotals
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.OrderStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure Kotlin checkout pricing & coupon rules (INR):
 * - GST: 5% of subtotal, rounded to nearest rupee.
 * - Delivery fee: ₹0 for Pick Up or subtotal >= ₹499, otherwise ₹40.
 * - Coupons:
 *   - NEAT10: 10% off subtotal (min ₹150, max ₹150 discount)
 *   - BREW50: ₹50 flat off (min ₹299)
 *   - FREEDEL: waives delivery fee on Deliver orders
 */
class CalculateCheckoutTotalsUseCase {

    operator fun invoke(
        items: List<CartItem>,
        deliveryType: DeliveryType,
        couponInput: String = "",
    ): CheckoutTotals {
        if (items.isEmpty()) return CheckoutTotals()

        val subtotal = items.sumOf { it.lineTotalInr }
        val tax = (subtotal * CalculateCartSummaryUseCase.GST_RATE).roundToInt().toDouble()
        var deliveryFee = when {
            deliveryType == DeliveryType.PICK_UP -> 0.0
            subtotal >= CalculateCartSummaryUseCase.FREE_DELIVERY_THRESHOLD_INR -> 0.0
            else -> CalculateCartSummaryUseCase.STANDARD_DELIVERY_FEE_INR
        }

        val code = couponInput.trim().uppercase(Locale.US)
        var discount = 0.0
        var appliedCode: String? = null
        var couponMessage: String? = null
        var isCouponError = false

        if (code.isNotEmpty()) {
            when (code) {
                COUPON_NEAT10 -> {
                    if (subtotal >= 150.0) {
                        discount = (subtotal * 0.10).roundToInt().toDouble().coerceAtMost(150.0)
                        appliedCode = COUPON_NEAT10
                        couponMessage = "10% off applied!"
                    } else {
                        couponMessage = "Add ₹${(150.0 - subtotal).roundToInt()} more to use $COUPON_NEAT10."
                        isCouponError = true
                    }
                }
                COUPON_BREW50 -> {
                    if (subtotal >= 299.0) {
                        discount = 50.0
                        appliedCode = COUPON_BREW50
                        couponMessage = "₹50 flat discount applied!"
                    } else {
                        couponMessage = "Add ₹${(299.0 - subtotal).roundToInt()} more to use $COUPON_BREW50."
                        isCouponError = true
                    }
                }
                COUPON_FREEDEL -> {
                    if (deliveryType == DeliveryType.PICK_UP) {
                        couponMessage = "Pick Up already has free delivery."
                        isCouponError = true
                    } else if (deliveryFee == 0.0) {
                        couponMessage = "You already unlocked free delivery!"
                        isCouponError = true
                    } else {
                        deliveryFee = 0.0
                        appliedCode = COUPON_FREEDEL
                        couponMessage = "Free delivery applied!"
                    }
                }
                else -> {
                    couponMessage = "Invalid code. Try NEAT10, BREW50, or FREEDEL."
                    isCouponError = true
                }
            }
        }

        val total = (subtotal + tax + deliveryFee - discount).coerceAtLeast(0.0)

        return CheckoutTotals(
            subtotalInr = subtotal,
            taxInr = tax,
            deliveryFeeInr = deliveryFee,
            discountInr = discount,
            appliedCouponCode = appliedCode,
            couponMessage = couponMessage,
            isCouponError = isCouponError,
            totalInr = total,
        )
    }

    companion object {
        const val COUPON_NEAT10 = "NEAT10"
        const val COUPON_BREW50 = "BREW50"
        const val COUPON_FREEDEL = "FREEDEL"
    }
}

class GenerateOrderIdUseCase {
    operator fun invoke(timestampMs: Long = System.currentTimeMillis()): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestampMs))
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = buildString {
            repeat(4) { append(chars[Random.nextInt(chars.length)]) }
        }
        return "NR-$datePart-$suffix"
    }
}

object OrderStatusRules {
    fun nextStatus(current: OrderStatus): OrderStatus? = when (current) {
        OrderStatus.ORDER_PLACED -> OrderStatus.CONFIRMED
        OrderStatus.CONFIRMED -> OrderStatus.PREPARING
        OrderStatus.PREPARING -> OrderStatus.READY_OR_OUT
        OrderStatus.READY_OR_OUT -> OrderStatus.DELIVERED
        OrderStatus.DELIVERED, OrderStatus.CANCELLED -> null
    }

    fun canCancel(current: OrderStatus): Boolean =
        current == OrderStatus.ORDER_PLACED || current == OrderStatus.CONFIRMED
}

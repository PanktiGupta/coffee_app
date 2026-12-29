package com.neatroots.coffee_app.domain.usecase

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CoffeeCustomization
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderCheckoutUseCasesTest {

    private val checkoutTotals = CalculateCheckoutTotalsUseCase()
    private val generateOrderId = GenerateOrderIdUseCase()

    private fun sampleItems(unitPrice: Double, qty: Int = 1): List<CartItem> = listOf(
        CartItem(
            id = 1L,
            productId = 4,
            productName = "Classic Cappuccino",
            productImageRes = 0,
            customization = CoffeeCustomization(quantity = qty),
            unitPriceInr = unitPrice,
        ),
    )

    @Test
    fun pickUp_alwaysWaivesDeliveryFee() {
        val totals = checkoutTotals(sampleItems(200.0), DeliveryType.PICK_UP)
        assertEquals(200.0, totals.subtotalInr, 0.001)
        assertEquals(10.0, totals.taxInr, 0.001)
        assertEquals(0.0, totals.deliveryFeeInr, 0.001)
        assertEquals(210.0, totals.totalInr, 0.001)
    }

    @Test
    fun deliverBelowThreshold_addsStandardDeliveryFee() {
        val totals = checkoutTotals(sampleItems(200.0), DeliveryType.DELIVER)
        assertEquals(40.0, totals.deliveryFeeInr, 0.001)
        assertEquals(250.0, totals.totalInr, 0.001)
    }

    @Test
    fun neat10Coupon_appliesTenPercentAndCapsAt150() {
        val regular = checkoutTotals(sampleItems(300.0), DeliveryType.DELIVER, couponInput = "neat10")
        assertFalse(regular.isCouponError)
        assertEquals("NEAT10", regular.appliedCouponCode)
        assertEquals(30.0, regular.discountInr, 0.001)
        // 300 + 15 GST + 40 delivery - 30 discount = 325
        assertEquals(325.0, regular.totalInr, 0.001)

        val capped = checkoutTotals(sampleItems(2000.0), DeliveryType.DELIVER, couponInput = "NEAT10")
        assertEquals(150.0, capped.discountInr, 0.001)
    }

    @Test
    fun brew50Coupon_checksMinimumSubtotal() {
        val tooLow = checkoutTotals(sampleItems(200.0), DeliveryType.DELIVER, couponInput = "BREW50")
        assertTrue(tooLow.isCouponError)
        assertEquals(0.0, tooLow.discountInr, 0.001)

        val valid = checkoutTotals(sampleItems(320.0), DeliveryType.DELIVER, couponInput = "BREW50")
        assertFalse(valid.isCouponError)
        assertEquals(50.0, valid.discountInr, 0.001)
    }

    @Test
    fun freeDelCoupon_waivesDeliveryFeeForDeliverOrders() {
        val totals = checkoutTotals(sampleItems(220.0), DeliveryType.DELIVER, couponInput = "FREEDEL")
        assertFalse(totals.isCouponError)
        assertEquals(0.0, totals.deliveryFeeInr, 0.001)
        assertEquals(231.0, totals.totalInr, 0.001)
    }

    @Test
    fun invalidCoupon_reportsErrorWithoutDiscount() {
        val totals = checkoutTotals(sampleItems(250.0), DeliveryType.DELIVER, couponInput = "BADCODE")
        assertTrue(totals.isCouponError)
        assertNull(totals.appliedCouponCode)
        assertEquals(0.0, totals.discountInr, 0.001)
    }

    @Test
    fun generateOrderId_matchesExpectedFormat() {
        val id1 = generateOrderId()
        val id2 = generateOrderId()
        assertTrue(id1.matches(Regex("^NR-\\d{8}-[A-Z2-9]{4}$")))
        assertNotEquals(id1, id2)
    }

    @Test
    fun orderStatusRules_progressAndCancelCorrectly() {
        assertEquals(OrderStatus.CONFIRMED, OrderStatusRules.nextStatus(OrderStatus.ORDER_PLACED))
        assertEquals(OrderStatus.PREPARING, OrderStatusRules.nextStatus(OrderStatus.CONFIRMED))
        assertEquals(OrderStatus.READY_OR_OUT, OrderStatusRules.nextStatus(OrderStatus.PREPARING))
        assertEquals(OrderStatus.DELIVERED, OrderStatusRules.nextStatus(OrderStatus.READY_OR_OUT))
        assertNull(OrderStatusRules.nextStatus(OrderStatus.DELIVERED))
        assertNull(OrderStatusRules.nextStatus(OrderStatus.CANCELLED))

        assertTrue(OrderStatusRules.canCancel(OrderStatus.ORDER_PLACED))
        assertTrue(OrderStatusRules.canCancel(OrderStatus.CONFIRMED))
        assertFalse(OrderStatusRules.canCancel(OrderStatus.PREPARING))
        assertFalse(OrderStatusRules.canCancel(OrderStatus.DELIVERED))
    }
}

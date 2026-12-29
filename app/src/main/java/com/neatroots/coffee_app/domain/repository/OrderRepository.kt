package com.neatroots.coffee_app.domain.repository

import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CheckoutTotals
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.model.OrderStatus
import com.neatroots.coffee_app.domain.model.PaymentMethod
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun observeOrders(): Flow<List<Order>>
    fun observeOrderById(orderId: String): Flow<Order?>
    suspend fun placeOrder(
        items: List<CartItem>,
        totals: CheckoutTotals,
        deliveryType: DeliveryType,
        deliveryAddress: String,
        paymentMethod: PaymentMethod,
    ): Order
    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus)
}

package com.neatroots.coffee_app.data.repository

import androidx.room.withTransaction
import com.neatroots.coffee_app.data.local.db.CartDao
import com.neatroots.coffee_app.data.local.db.NeatRootDatabase
import com.neatroots.coffee_app.data.local.db.OrderDao
import com.neatroots.coffee_app.data.local.db.OrderEntity
import com.neatroots.coffee_app.data.local.db.OrderItemEntity
import com.neatroots.coffee_app.domain.model.CartItem
import com.neatroots.coffee_app.domain.model.CheckoutTotals
import com.neatroots.coffee_app.domain.model.DeliveryType
import com.neatroots.coffee_app.domain.model.Order
import com.neatroots.coffee_app.domain.model.OrderItem
import com.neatroots.coffee_app.domain.model.OrderStatus
import com.neatroots.coffee_app.domain.model.PaymentMethod
import com.neatroots.coffee_app.domain.repository.OrderRepository
import com.neatroots.coffee_app.domain.usecase.GenerateOrderIdUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomOrderRepository(
    private val database: NeatRootDatabase,
    private val orderDao: OrderDao,
    private val cartDao: CartDao,
    private val generateOrderIdUseCase: GenerateOrderIdUseCase = GenerateOrderIdUseCase(),
) : OrderRepository {

    override fun observeOrders(): Flow<List<Order>> =
        orderDao.observeOrders().map { entities ->
            entities.map { entity ->
                val items = orderDao.getItemsForOrder(entity.orderId)
                entity.toDomain(items)
            }
        }

    override fun observeOrderById(orderId: String): Flow<Order?> =
        orderDao.observeOrderById(orderId).map { entity ->
            entity?.let {
                val items = orderDao.getItemsForOrder(it.orderId)
                it.toDomain(items)
            }
        }

    override suspend fun placeOrder(
        items: List<CartItem>,
        totals: CheckoutTotals,
        deliveryType: DeliveryType,
        deliveryAddress: String,
        paymentMethod: PaymentMethod,
    ): Order {
        require(items.isNotEmpty()) { "Cannot place an order with an empty bag." }

        val now = System.currentTimeMillis()
        val orderId = generateOrderIdUseCase(now)
        val addressText = if (deliveryType == DeliveryType.PICK_UP) {
            "NeatRoot Café Counter Pickup"
        } else {
            deliveryAddress.trim().ifBlank { "Indiranagar, Bengaluru" }
        }

        val orderEntity = OrderEntity(
            orderId = orderId,
            statusName = OrderStatus.ORDER_PLACED.name,
            subtotalInr = totals.subtotalInr,
            taxInr = totals.taxInr,
            deliveryFeeInr = totals.deliveryFeeInr,
            totalInr = totals.totalInr,
            paymentMethod = paymentMethod.name,
            deliveryType = deliveryType.name,
            deliveryAddress = addressText,
            createdAtEpochMs = now,
        )

        val itemEntities = items.map { item ->
            OrderItemEntity(
                orderId = orderId,
                productId = item.productId,
                productName = item.productName,
                productImageRes = item.productImageRes,
                customizationSummary = item.customizationSummary,
                unitPriceInr = item.unitPriceInr,
                quantity = item.customization.quantity,
            )
        }

        // Insert order, items, and clear bag atomically so partial orders can never happen.
        database.withTransaction {
            orderDao.insertOrder(orderEntity)
            orderDao.insertOrderItems(itemEntities)
            cartDao.clearAll()
        }

        return orderEntity.toDomain(itemEntities)
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        orderDao.updateStatus(orderId, newStatus.name)
    }

    private fun OrderEntity.toDomain(itemEntities: List<OrderItemEntity>): Order {
        val discount = (subtotalInr + taxInr + deliveryFeeInr - totalInr).coerceAtLeast(0.0)
        return Order(
            orderId = orderId,
            status = OrderStatus.fromName(statusName),
            items = itemEntities.map {
                OrderItem(
                    productId = it.productId,
                    productName = it.productName,
                    productImageRes = it.productImageRes,
                    customizationSummary = it.customizationSummary,
                    unitPriceInr = it.unitPriceInr,
                    quantity = it.quantity,
                )
            },
            subtotalInr = subtotalInr,
            taxInr = taxInr,
            deliveryFeeInr = deliveryFeeInr,
            discountInr = discount,
            totalInr = totalInr,
            paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }
                .getOrDefault(PaymentMethod.CASH_ON_DELIVERY),
            deliveryType = runCatching { DeliveryType.valueOf(deliveryType) }
                .getOrDefault(DeliveryType.DELIVER),
            deliveryAddress = deliveryAddress,
            createdAtEpochMs = createdAtEpochMs,
        )
    }
}

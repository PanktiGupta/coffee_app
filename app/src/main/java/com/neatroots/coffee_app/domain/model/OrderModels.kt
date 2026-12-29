package com.neatroots.coffee_app.domain.model

enum class DeliveryType(val displayName: String) {
    DELIVER("Deliver"),
    PICK_UP("Pick Up"),
}

enum class PaymentMethod(val displayName: String) {
    CASH_ON_DELIVERY("Cash on Delivery"),
    MOCK_ONLINE("Mock Online Payment (Dev)"),
}

enum class OrderStatus(
    val displayName: String,
    val subtitle: String,
) {
    ORDER_PLACED("Order Placed", "We received your order."),
    CONFIRMED("Confirmed", "The café has confirmed your brew."),
    PREPARING("Preparing", "Our barista is crafting your coffee."),
    READY_OR_OUT("Out for Delivery", "Your order is on the way."),
    DELIVERED("Delivered", "Enjoy your NeatRoot coffee!"),
    CANCELLED("Cancelled", "This order was cancelled.");

    fun displayNameFor(deliveryType: DeliveryType): String =
        if (this == READY_OR_OUT && deliveryType == DeliveryType.PICK_UP) {
            "Ready for Pickup"
        } else {
            displayName
        }

    fun subtitleFor(deliveryType: DeliveryType): String =
        if (this == READY_OR_OUT && deliveryType == DeliveryType.PICK_UP) {
            "Your brew is ready at the counter."
        } else {
            subtitle
        }

    companion object {
        val activeSteps: List<OrderStatus> = listOf(
            ORDER_PLACED,
            CONFIRMED,
            PREPARING,
            READY_OR_OUT,
            DELIVERED,
        )

        fun fromName(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: ORDER_PLACED
    }
}

data class OrderItem(
    val productId: Int,
    val productName: String,
    val productImageRes: Int,
    val customizationSummary: String,
    val unitPriceInr: Double,
    val quantity: Int,
) {
    val lineTotalInr: Double
        get() = unitPriceInr * quantity
}

data class Order(
    val orderId: String,
    val status: OrderStatus,
    val items: List<OrderItem>,
    val subtotalInr: Double,
    val taxInr: Double,
    val deliveryFeeInr: Double,
    val discountInr: Double,
    val totalInr: Double,
    val paymentMethod: PaymentMethod,
    val deliveryType: DeliveryType,
    val deliveryAddress: String,
    val createdAtEpochMs: Long,
) {
    val totalItemCount: Int
        get() = items.sumOf { it.quantity }
}

data class CheckoutTotals(
    val subtotalInr: Double = 0.0,
    val taxInr: Double = 0.0,
    val deliveryFeeInr: Double = 0.0,
    val discountInr: Double = 0.0,
    val appliedCouponCode: String? = null,
    val couponMessage: String? = null,
    val isCouponError: Boolean = false,
    val totalInr: Double = 0.0,
)

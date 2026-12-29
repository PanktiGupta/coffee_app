package com.neatroots.coffee_app.domain.model

data class CartItem(
    val id: Long,
    val productId: Int,
    val productName: String,
    val productImageRes: Int,
    val customization: CoffeeCustomization,
    val unitPriceInr: Double,
) {
    val lineTotalInr: Double
        get() = unitPriceInr * customization.quantity

    val customizationSummary: String
        get() = buildList {
            add(customization.size.displayName)
            add(customization.milk.displayName)
            add("${customization.sugarLevel.displayName} Sugar")
            if (customization.extraEspressoShot) add("+Extra Shot")
            if (customization.extraWhippedCream) add("+Whipped Cream")
        }.joinToString(" · ")
}

data class CartSummary(
    val items: List<CartItem> = emptyList(),
    val totalQuantity: Int = 0,
    val subtotalInr: Double = 0.0,
    val taxInr: Double = 0.0,
    val deliveryFeeInr: Double = 0.0,
    val totalInr: Double = 0.0,
) {
    val isEmpty: Boolean
        get() = items.isEmpty()

    val qualifiesForFreeDelivery: Boolean
        get() = !isEmpty && deliveryFeeInr == 0.0
}

fun buildCustomizationKey(productId: Int, customization: CoffeeCustomization): String =
    listOf(
        productId,
        customization.size.name,
        customization.milk.name,
        customization.sugarLevel.name,
        customization.extraEspressoShot,
        customization.extraWhippedCream,
    ).joinToString("|")

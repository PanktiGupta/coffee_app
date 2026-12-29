package com.neatroots.coffee_app.domain.model

enum class CoffeeCategory(val displayName: String) {
    ESPRESSO("Espresso"),
    CAPPUCCINO("Cappuccino"),
    LATTE("Latte"),
    AMERICANO("Americano"),
    MOCHA("Mocha"),
    COLD_COFFEE("Cold Coffee"),
    FRAPPUCCINO("Frappuccino"),
}

enum class CoffeeSize(
    val shortLabel: String,
    val displayName: String,
    val extraPriceInr: Double,
) {
    SMALL("S", "Small", 0.0),
    MEDIUM("M", "Medium", 30.0),
    LARGE("L", "Large", 60.0),
}

enum class MilkOption(
    val displayName: String,
    val extraPriceInr: Double,
) {
    REGULAR("Regular Milk", 0.0),
    OAT("Oat Milk", 40.0),
    ALMOND("Almond Milk", 50.0),
}

enum class SugarLevel(val displayName: String) {
    NONE("No Sugar"),
    LESS("Less"),
    MEDIUM("Medium"),
    EXTRA("Extra"),
}

enum class SortOption(val displayName: String) {
    POPULAR("Popular"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    NEW_ARRIVALS("New Arrivals"),
}

data class CoffeeProduct(
    val id: Int,
    val name: String,
    val shortDescription: String,
    val fullDescription: String,
    val basePriceInr: Double,
    val category: CoffeeCategory,
    val imageRes: Int,
    val ingredients: List<String>,
    val isPopular: Boolean = false,
    val isBestSeller: Boolean = false,
    val isNewArrival: Boolean = false,
    val isRecommended: Boolean = false,
    val isHotAvailable: Boolean = true,
    val isIcedAvailable: Boolean = true,
    val rating: Double? = null,
)

data class CoffeeCustomization(
    val size: CoffeeSize = CoffeeSize.MEDIUM,
    val milk: MilkOption = MilkOption.REGULAR,
    val sugarLevel: SugarLevel = SugarLevel.MEDIUM,
    val extraEspressoShot: Boolean = false,
    val extraWhippedCream: Boolean = false,
    val quantity: Int = 1,
)
